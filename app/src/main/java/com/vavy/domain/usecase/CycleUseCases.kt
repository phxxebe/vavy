package com.vavy.domain.usecase

import com.vavy.data.local.entity.DailyLog
import com.vavy.data.local.entity.PeriodEntry
import com.vavy.domain.model.CycleData
import com.vavy.domain.model.Confidence
import com.vavy.domain.model.Prediction
import com.vavy.domain.repository.DailyLogRepository
import com.vavy.domain.repository.PeriodRepository
import com.vavy.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlin.math.max
import kotlin.math.min

class CalculateCycleUseCase(
    private val periodRepository: PeriodRepository,
    private val dailyLogRepository: DailyLogRepository? = null
) {

    fun getCycleData(): Flow<CycleData> {
        return if (dailyLogRepository != null) {
            combine(
                periodRepository.getAllPeriods(),
                dailyLogRepository.getAllLogs()
            ) { periods, logs -> calculateCycleData(periods, logs) }
        } else {
            periodRepository.getAllPeriods().map { periods -> calculateCycleData(periods, emptyList()) }
        }
    }

    private fun calculateCycleData(periods: List<PeriodEntry>, logs: List<DailyLog>): CycleData {
        val today = DateUtils.getStartOfDay(System.currentTimeMillis())

        // Use flow dates from logs as the primary source
        val flowDates = logs.filter { it.flow != null && it.flow != "SPOTTING" }.map { DateUtils.getStartOfDay(it.date) }.sorted().distinct()

        // If no logs, use period entries as fallback
        val allFlowDays = if (flowDates.isNotEmpty()) {
            flowDates
        } else {
            periods.map { it.startDate }.sorted()
        }

        if (allFlowDays.isEmpty()) {
            return CycleData(0, 0, null, null, false, null)
        }

        // Find groups of consecutive days (gap <= 1 day = same period)
        val periodGroups = mutableListOf<List<Long>>()
        if (allFlowDays.isNotEmpty()) {
            var currentGroup = mutableListOf(allFlowDays.first())
            for (i in 1 until allFlowDays.size) {
                val gap = allFlowDays[i] - allFlowDays[i - 1]
                if (gap <= DateUtils.DAY_IN_MILLIS * 2) {
                    currentGroup.add(allFlowDays[i])
                } else {
                    periodGroups.add(currentGroup)
                    currentGroup = mutableListOf(allFlowDays[i])
                }
            }
            periodGroups.add(currentGroup)
        }

        // Current/last period is the last group - count all days in the group
        val currentPeriodGroup = periodGroups.lastOrNull() ?: emptyList()
        val periodStartDate = currentPeriodGroup.firstOrNull() ?: allFlowDays.lastOrNull() ?: 0L
        val periodEndDate = currentPeriodGroup.lastOrNull() ?: allFlowDays.lastOrNull() ?: 0L

        // Total period days = size of the current period group
        val currentPeriodDuration = currentPeriodGroup.size

        // Check if actively on period:
        // If there's a period entry that's open (no endDate), always show as on period
        // Otherwise, if recent flow (within last 3 days), show as on period
        val openPeriod = periods.firstOrNull { it.endDate == null }
        val lastFlowDaysAgo = ((today - periodEndDate) / DateUtils.DAY_IN_MILLIS).toInt()
        
        val isOnPeriod = openPeriod != null || (lastFlowDaysAgo <= 3 && lastFlowDaysAgo >= 0)

        // Calculate period day (day number within current period group)
        val periodDayNumber = if (isOnPeriod && currentPeriodGroup.isNotEmpty()) {
            // Find the last day in group that is <= today (count up to today, not from start of period)
            val dayIndex = currentPeriodGroup.indexOfLast { it <= today }
            if (dayIndex >= 0) dayIndex + 1 else currentPeriodGroup.size.coerceAtLeast(1)
        } else null

        // Calculate cycle day (days since start of current period)
        val currentCycleDay = ((today - periodStartDate) / DateUtils.DAY_IN_MILLIS).toInt() + 1

        // Calculate avg cycle length from gaps between groups
        val cycleLengths = mutableListOf<Int>()
        for (i in 1 until periodGroups.size) {
            val gap = (periodGroups[i].first() - periodGroups[i - 1].last()) / DateUtils.DAY_IN_MILLIS
            if (gap > 20 && gap < 60) cycleLengths.add(gap.toInt())
        }
        val avgCycleLength = if (cycleLengths.isNotEmpty()) cycleLengths.average().toInt() else null

        // Calculate avg period duration
        val durations = periodGroups.map { it.size }
        val avgDuration = if (durations.isNotEmpty()) durations.average().toInt() else null

        // Days since last flow
        val daysSinceLastPeriod = ((today - periodEndDate) / DateUtils.DAY_IN_MILLIS).toInt()

        return CycleData(
            currentCycleDay = if (currentCycleDay > 0) currentCycleDay else 0,
            daysSinceLastPeriod = daysSinceLastPeriod.coerceAtLeast(0),
            averageCycleLength = avgCycleLength,
            averagePeriodDuration = avgDuration,
            isOnPeriod = isOnPeriod,
            periodDayNumber = periodDayNumber
        )
    }
}

class PredictPeriodUseCase(
    private val periodRepository: PeriodRepository,
    private val dailyLogRepository: com.vavy.domain.repository.DailyLogRepository? = null
) {

    fun getPrediction(pcosMode: Boolean): Flow<Prediction?> {
        return if (dailyLogRepository != null) {
            kotlinx.coroutines.flow.combine(
                periodRepository.getAllPeriods(),
                dailyLogRepository.getAllLogs()
            ) { periods, logs -> calculatePrediction(periods, logs, pcosMode) }
        } else {
            periodRepository.getAllPeriods().map { periods -> calculatePrediction(periods, emptyList(), pcosMode) }
        }
    }

    private fun calculatePrediction(periods: List<PeriodEntry>, logs: List<com.vavy.data.local.entity.DailyLog>, pcosMode: Boolean): Prediction? {
        // Get ALL flow dates from logs (excluding spotting)
        val allFlowDates = logs.filter { it.flow != null && it.flow != "SPOTTING" }.map { it.date }.sorted()
        
        if (allFlowDates.isEmpty()) return null
        
        // Group consecutive/near-consecutive days into period clusters
        val periodClusters = mutableListOf<List<Long>>()
        if (allFlowDates.isNotEmpty()) {
            var currentCluster = mutableListOf(allFlowDates.first())
            for (i in 1 until allFlowDates.size) {
                val gap = allFlowDates[i] - allFlowDates[i - 1]
                if (gap <= 2 * 86400000L) { // within 2 days = same period
                    currentCluster.add(allFlowDates[i])
                } else {
                    periodClusters.add(currentCluster)
                    currentCluster = mutableListOf(allFlowDates[i])
                }
            }
            periodClusters.add(currentCluster)
        }

        // Need at least 2 period clusters to predict
        if (periodClusters.size < 2) return null

        val lastPeriodStart = periodClusters.last().first()

        // Calculate cycle lengths from gaps between cluster starts
        val cycleLengths = mutableListOf<Long>()
        for (i in 1 until periodClusters.size) {
            val gap = (periodClusters[i].first() - periodClusters[i - 1].last()) / 86400000L
            if (gap > 0 && gap < 60) cycleLengths.add(gap)
        }

        if (cycleLengths.isEmpty()) return null

        val avgCycle = cycleLengths.average()
        val minCycle = cycleLengths.minOrNull() ?: return null
        val maxCycle = cycleLengths.maxOrNull() ?: return null

        // Average duration from clusters
        val avgDuration = periodClusters.map { it.size }.average().toInt().coerceAtLeast(3)

        val predictedStart = lastPeriodStart + (avgCycle * 86400000L).toLong()

        val baseRange = when {
            avgCycle < 25 -> 2
            avgCycle < 32 -> 3
            else -> 5
        }
        val range = if (pcosMode) baseRange + 7 else baseRange

        val predictedEnd = predictedStart + ((avgDuration - 1) * 86400000L).toLong()

        val confidence = when {
            pcosMode -> if (periodClusters.size >= 4) Confidence.MEDIUM else Confidence.LOW
            periodClusters.size >= 6 && calculateStdDev(cycleLengths, avgCycle) < 3.0 -> Confidence.HIGH
            periodClusters.size >= 3 -> Confidence.MEDIUM
            else -> Confidence.LOW
        }

        return Prediction(
            predictedStartDate = predictedStart - (baseRange * DateUtils.DAY_IN_MILLIS).toLong(),
            predictedEndDate = predictedEnd + ((baseRange + if (pcosMode) 7 else 0) * DateUtils.DAY_IN_MILLIS).toLong(),
            confidence = confidence
        )
    }

    private fun calculateStdDev(values: List<Long>, mean: Double): Double {
        if (values.isEmpty()) return 0.0
        val variance = values.map { (it - mean) * (it - mean) }.average()
        return kotlin.math.sqrt(variance)
    }
}