package com.evolvarc.touchsomegrass.domain.model

/**
 * User statistics for display
 */
data class UserStats(
    val todayScreenTime: Long,
    val todayReelsTime: Long,
    val todayGrassTouches: Int,
    val todayViolations: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val currentLevel: Int,
    val currentRank: UserRank,
    val totalGrassTouches: Int,
    val progressToNextLevel: Float,
    val nextLevelName: String
)

/**
 * Weekly stats
 */
data class WeeklyStats(
    val totalScreenTime: Long,
    val totalReelsTime: Long,
    val averageDailyScreenTime: Long,
    val grassTouchCount: Int,
    val dailyBreakdown: List<DailyBreakdown>
)

/**
 * Monthly stats
 */
data class MonthlyStats(
    val totalScreenTime: Long,
    val totalReelsTime: Long,
    val averageDailyScreenTime: Long,
    val grassTouchCount: Int,
    val weeklyBreakdown: List<WeeklyBreakdown>
)

/**
 * Daily breakdown for charts
 */
data class DailyBreakdown(
    val date: String,
    val screenTime: Long,
    val grassTouches: Int,
    val formattedDate: String = ""
)

/**
 * Weekly breakdown for charts
 */
data class WeeklyBreakdown(
    val weekNumber: Int,
    val startDate: String,
    val endDate: String,
    val totalScreenTime: Long
)

/**
 * Achievement data
 */
data class Achievement(
    val id: String,
    val name: String,
    val description: String,
    val emoji: String,
    val isUnlocked: Boolean,
    val unlockedDate: Long? = null,
    val progress: Float = 0f,
    val progressDescription: String = ""
)
