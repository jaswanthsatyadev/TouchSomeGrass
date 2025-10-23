package com.evolvarc.touchsomegrass.domain.model

/**
 * Domain model for app usage data
 * Used in UI layer, mapped from UsageStatsEntity
 */
data class AppUsage(
    val id: Long = 0,
    val packageName: String,
    val appName: String,
    val startTime: Long,
    val endTime: Long,
    val durationMillis: Long,
    val date: String,
    val isReelsApp: Boolean = true,
    val formattedDuration: String = "",
    val iconResourceId: Int? = null
)

/**
 * Aggregated usage data for a specific date
 */
data class DailyUsageSummary(
    val date: String,
    val totalDurationMillis: Long,
    val reelsDurationMillis: Long,
    val appUsageList: List<AppUsage>,
    val formattedTotalDuration: String = "",
    val formattedReelsDuration: String = "",
    val limitViolations: Int = 0,
    val grassTouchCount: Int = 0
)

/**
 * Usage comparison data
 */
data class UsageComparison(
    val beforeAverageMillis: Long,
    val afterAverageMillis: Long,
    val reductionPercentage: Float,
    val timeSavedMillis: Long
)
