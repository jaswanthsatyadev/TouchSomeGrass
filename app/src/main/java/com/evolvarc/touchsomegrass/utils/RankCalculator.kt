package com.evolvarc.touchsomegrass.utils

import com.evolvarc.touchsomegrass.utils.Constants.ScreenTimeThresholds
import com.evolvarc.touchsomegrass.utils.Constants.StreakThresholds
import com.evolvarc.touchsomegrass.utils.Constants.UserLevel
import com.evolvarc.touchsomegrass.utils.Constants.UserRank

/**
 * Calculate user rank and level based on usage and streak
 */
object RankCalculator {
    
    /**
     * Calculate rank based on total daily screen time
     * @param totalScreenTimeMillis Total screen time in milliseconds
     * @return Rank string (SCREEN_GOBLIN, DOOM_SCROLLER, etc.)
     */
    fun calculateRank(totalScreenTimeMillis: Long): String {
        val hours = totalScreenTimeMillis.toDouble() / Constants.Time.HOUR_IN_MILLIS
        
        return when {
            hours >= ScreenTimeThresholds.SCREEN_GOBLIN_HOURS -> UserRank.SCREEN_GOBLIN
            hours >= ScreenTimeThresholds.DOOM_SCROLLER_HOURS -> UserRank.DOOM_SCROLLER
            hours >= ScreenTimeThresholds.CASUAL_BROWSER_HOURS -> UserRank.CASUAL_BROWSER
            hours >= ScreenTimeThresholds.GRASS_CURIOUS_HOURS -> UserRank.GRASS_CURIOUS
            else -> UserRank.OUTSIDE_ENJOYER
        }
    }
    
    /**
     * Calculate level based on streak
     * @param streak Current streak in days
     * @return Level (1-6)
     */
    fun calculateLevel(streak: Int): Int {
        return when {
            streak >= StreakThresholds.LEVEL_6_DAYS -> UserLevel.GRASS_LORD
            streak >= StreakThresholds.LEVEL_5_DAYS -> UserLevel.OUTDOOR_CHAMPION
            streak >= StreakThresholds.LEVEL_4_DAYS -> UserLevel.NATURE_ENTHUSIAST
            streak >= StreakThresholds.LEVEL_3_DAYS -> UserLevel.GRASS_APPRENTICE
            streak >= StreakThresholds.LEVEL_2_DAYS -> UserLevel.RECOVERING_GOBLIN
            else -> UserLevel.SCREEN_GOBLIN
        }
    }
    
    /**
     * Get rank emoji
     */
    fun getRankEmoji(rank: String): String {
        return when (rank) {
            UserRank.SCREEN_GOBLIN -> "👹"
            UserRank.DOOM_SCROLLER -> "📱"
            UserRank.CASUAL_BROWSER -> "😐"
            UserRank.GRASS_CURIOUS -> "🌿"
            UserRank.OUTSIDE_ENJOYER -> "☀️"
            else -> "❓"
        }
    }
    
    /**
     * Get rank display name
     */
    fun getRankDisplayName(rank: String): String {
        return when (rank) {
            UserRank.SCREEN_GOBLIN -> "Screen Goblin"
            UserRank.DOOM_SCROLLER -> "Doom Scroller"
            UserRank.CASUAL_BROWSER -> "Casual Browser"
            UserRank.GRASS_CURIOUS -> "Grass Curious"
            UserRank.OUTSIDE_ENJOYER -> "Outside Enjoyer"
            else -> "Unknown"
        }
    }
    
    /**
     * Get level name
     */
    fun getLevelName(level: Int): String {
        return when (level) {
            UserLevel.SCREEN_GOBLIN -> "Screen Goblin"
            UserLevel.RECOVERING_GOBLIN -> "Recovering Goblin"
            UserLevel.GRASS_APPRENTICE -> "Grass Apprentice"
            UserLevel.NATURE_ENTHUSIAST -> "Nature Enthusiast"
            UserLevel.OUTDOOR_CHAMPION -> "Outdoor Champion"
            UserLevel.GRASS_LORD -> "Grass Lord"
            else -> "Unknown"
        }
    }
    
    /**
     * Get level emoji
     */
    fun getLevelEmoji(level: Int): String {
        return when (level) {
            UserLevel.SCREEN_GOBLIN -> "👹"
            UserLevel.RECOVERING_GOBLIN -> "😮‍💨"
            UserLevel.GRASS_APPRENTICE -> "🌱"
            UserLevel.NATURE_ENTHUSIAST -> "🌿"
            UserLevel.OUTDOOR_CHAMPION -> "🏆"
            UserLevel.GRASS_LORD -> "👑"
            else -> "❓"
        }
    }
    
    /**
     * Check if streak should continue
     * Streak continues if: reels usage < 1 hour OR grass touch completed
     */
    fun shouldContinueStreak(
        reelsUsageMillis: Long,
        grassTouchCompleted: Boolean
    ): Boolean {
        val reelsUsageHours = reelsUsageMillis.toDouble() / Constants.Time.HOUR_IN_MILLIS
        return reelsUsageHours < StreakThresholds.MAX_REELS_TIME_FOR_STREAK_HOURS || grassTouchCompleted
    }
    
    /**
     * Get progress to next level (0.0 to 1.0)
     */
    fun getProgressToNextLevel(streak: Int): Float {
        val currentLevelThreshold = when {
            streak >= StreakThresholds.LEVEL_6_DAYS -> StreakThresholds.LEVEL_6_DAYS
            streak >= StreakThresholds.LEVEL_5_DAYS -> StreakThresholds.LEVEL_5_DAYS
            streak >= StreakThresholds.LEVEL_4_DAYS -> StreakThresholds.LEVEL_4_DAYS
            streak >= StreakThresholds.LEVEL_3_DAYS -> StreakThresholds.LEVEL_3_DAYS
            streak >= StreakThresholds.LEVEL_2_DAYS -> StreakThresholds.LEVEL_2_DAYS
            else -> 0
        }
        
        val nextLevelThreshold = when {
            streak >= StreakThresholds.LEVEL_6_DAYS -> return 1.0f // Max level
            streak >= StreakThresholds.LEVEL_5_DAYS -> StreakThresholds.LEVEL_6_DAYS
            streak >= StreakThresholds.LEVEL_4_DAYS -> StreakThresholds.LEVEL_5_DAYS
            streak >= StreakThresholds.LEVEL_3_DAYS -> StreakThresholds.LEVEL_4_DAYS
            streak >= StreakThresholds.LEVEL_2_DAYS -> StreakThresholds.LEVEL_3_DAYS
            else -> StreakThresholds.LEVEL_2_DAYS
        }
        
        val range = nextLevelThreshold - currentLevelThreshold
        val progress = streak - currentLevelThreshold
        
        return (progress.toFloat() / range).coerceIn(0f, 1f)
    }
}
