package com.vavy.domain.usecase

import com.vavy.data.local.entity.DailyLog
import com.vavy.domain.model.Insight
import com.vavy.domain.model.InsightType
import com.vavy.domain.repository.DailyLogRepository
import com.vavy.domain.repository.PeriodRepository
import com.vavy.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.Calendar

class GenerateInsightsUseCase(
    private val periodRepository: PeriodRepository,
    private val dailyLogRepository: DailyLogRepository
) {

    fun getInsights(): Flow<List<Insight>> {
        return combine(
            periodRepository.getAllPeriods(),
            dailyLogRepository.getAllLogs()
        ) { periods, logs ->
            generateInsights(periods, logs)
        }
    }

    private fun generateInsights(periods: List<com.vavy.data.local.entity.PeriodEntry>, logs: List<DailyLog>): List<Insight> {
        val insights = mutableListOf<Insight>()

        // Get flow dates from logs
        val allFlowDates = logs.filter { it.flow != null && it.flow != "SPOTTING" }.map { it.date }.sorted()
        
        // Build period clusters from flow dates
        val clusters = mutableListOf<List<Long>>()
        if (allFlowDates.isNotEmpty()) {
            var current = mutableListOf(allFlowDates.first())
            for (i in 1 until allFlowDates.size) {
                val gap = allFlowDates[i] - allFlowDates[i - 1]
                if (gap <= 2 * DateUtils.DAY_IN_MILLIS) {
                    current.add(allFlowDates[i])
                } else {
                    clusters.add(current)
                    current = mutableListOf(allFlowDates[i])
                }
            }
            clusters.add(current)
        }

        // Average cycle from flow clusters
        if (clusters.size >= 2) {
            val cycleLengths = mutableListOf<Long>()
            for (i in 1 until clusters.size) {
                val gap = (clusters[i].first() - clusters[i - 1].last()) / DateUtils.DAY_IN_MILLIS
                if (gap > 0 && gap < 60) cycleLengths.add(gap)
            }
            if (cycleLengths.isNotEmpty()) {
                val avg = cycleLengths.average().toInt()
                insights.add(Insight("Average cycle", "Your average cycle length is $avg days", InsightType.CYCLE))
            }
        }

        // Average period duration from clusters
        if (clusters.isNotEmpty()) {
            val avgDuration = clusters.map { it.size }.average().toInt()
            insights.add(Insight("Average period", "Your average period lasts $avgDuration days", InsightType.STATS))
        }

        // Flow patterns
        val flowByDay = mutableMapOf<Int, MutableList<String>>()
        logs.filter { it.flow != null }.forEach { log ->
            val periodDay = findPeriodDay(log.date, periods)
            if (periodDay != null) {
                flowByDay.getOrPut(periodDay) { mutableListOf() }.add(log.flow!!)
            }
        }
        if (flowByDay.isNotEmpty()) {
            val commonFlows = flowByDay.mapValues { it.value.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key }
            val heaviestDay = commonFlows?.maxByOrNull { it.key }?.let { (day, flow) ->
                if (flow == "Heavy" || flow == "Very Heavy") day else null
            }
            if (heaviestDay != null) {
                insights.add(Insight("Flow pattern", "Heaviest flow usually on Day $heaviestDay", InsightType.FLOW))
            }
        }

        // Mood patterns
        val moodByPhase = mutableMapOf<String, MutableList<String>>()
        logs.filter { it.mood != null }.forEach { log ->
            val phase = getCyclePhase(log.date, periods)
            if (phase != null) {
                moodByPhase.getOrPut(phase) { mutableListOf() }.add(log.mood!!)
            }
        }
        val prePeriodMoods = moodByPhase["pre_period"]
        if (prePeriodMoods != null) {
            val negativeMoods = prePeriodMoods.count { it in listOf("Low", "Irritable", "Emotional") }
            if (negativeMoods > prePeriodMoods.size / 2) {
                insights.add(Insight("Mood pattern", "Mood tends to be lower before period", InsightType.MOOD))
            }
        }

        // Energy patterns
        val lowEnergyDays = logs.filter { it.energy == "Low" || it.energy == "Exhausted" }
        if (lowEnergyDays.isNotEmpty()) {
            val lowEnergyPeriodDays = lowEnergyDays.mapNotNull { findPeriodDay(it.date, periods) }.filter { it <= 2 }
            if (lowEnergyPeriodDays.size >= 2) {
                insights.add(Insight("Energy pattern", "Energy lowest during first 2 days of period", InsightType.ENERGY))
            }
        }

        // Total logged days
        if (logs.isNotEmpty()) {
            insights.add(Insight("Tracking", "You have logged ${logs.size} days", InsightType.STATS))
        }

        return insights.take(5)
    }

    private fun findPeriodDay(date: Long, periods: List<com.vavy.data.local.entity.PeriodEntry>): Int? {
        val sortedPeriods = periods.sortedByDescending { it.startDate }
        for (period in sortedPeriods) {
            if (date >= period.startDate && (period.endDate == null || date <= period.endDate)) {
                return ((date - period.startDate) / DateUtils.DAY_IN_MILLIS).toInt() + 1
            }
        }
        return null
    }

    private fun getCyclePhase(date: Long, periods: List<com.vavy.data.local.entity.PeriodEntry>): String? {
        val sortedPeriods = periods.sortedByDescending { it.startDate }
        for (period in sortedPeriods) {
            if (date >= period.startDate && (period.endDate == null || date <= period.endDate)) {
                return "period"
            }
        }
        if (sortedPeriods.isNotEmpty()) {
            val lastPeriod = sortedPeriods.first()
            val daysSince = ((date - lastPeriod.startDate) / DateUtils.DAY_IN_MILLIS).toInt()
            return if (daysSince < 14) "post_period" else "pre_period"
        }
        return null
    }
}
