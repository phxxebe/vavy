package com.vavy.domain.model

data class CycleData(
    val currentCycleDay: Int,
    val daysSinceLastPeriod: Int,
    val averageCycleLength: Int?,
    val averagePeriodDuration: Int?,
    val isOnPeriod: Boolean,
    val periodDayNumber: Int?
)

data class Prediction(
    val predictedStartDate: Long,
    val predictedEndDate: Long,
    val confidence: Confidence
)

enum class Confidence {
    HIGH, MEDIUM, LOW
}

data class Insight(
    val title: String,
    val description: String,
    val type: InsightType
)

enum class InsightType {
    FLOW, MOOD, PAIN, CYCLE, ENERGY, STATS
}
