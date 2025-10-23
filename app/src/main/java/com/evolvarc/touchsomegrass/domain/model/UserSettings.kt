package com.evolvarc.touchsomegrass.domain.model

/**
 * Domain model for user settings
 */
data class UserSettings(
    val monitoredApps: List<String>,
    val dailyLimitMinutes: Int = 60,
    val roastIntensity: RoastIntensity = RoastIntensity.MEDIUM,
    val realityCheckEnabled: Boolean = true,
    val memeNotificationsEnabled: Boolean = true,
    val firstInstallDate: Long,
    val onboardingCompleted: Boolean = false,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastStreakDate: String = "",
    val totalGrassTouches: Int = 0,
    val currentLevel: Int = 1,
    val currentRank: UserRank = UserRank.SCREEN_GOBLIN
)

/**
 * Roast intensity enum
 */
enum class RoastIntensity {
    MILD,
    MEDIUM,
    SAVAGE;
    
    companion object {
        fun fromString(value: String): RoastIntensity {
            return values().find { it.name == value } ?: MEDIUM
        }
    }
}

/**
 * User rank enum
 */
enum class UserRank {
    SCREEN_GOBLIN,
    DOOM_SCROLLER,
    CASUAL_BROWSER,
    GRASS_CURIOUS,
    OUTSIDE_ENJOYER;
    
    companion object {
        fun fromString(value: String): UserRank {
            return values().find { it.name == value } ?: SCREEN_GOBLIN
        }
    }
    
    fun getDisplayName(): String {
        return when (this) {
            SCREEN_GOBLIN -> "Screen Goblin"
            DOOM_SCROLLER -> "Doom Scroller"
            CASUAL_BROWSER -> "Casual Browser"
            GRASS_CURIOUS -> "Grass Curious"
            OUTSIDE_ENJOYER -> "Outside Enjoyer"
        }
    }
    
    fun getEmoji(): String {
        return when (this) {
            SCREEN_GOBLIN -> "👹"
            DOOM_SCROLLER -> "📱"
            CASUAL_BROWSER -> "😐"
            GRASS_CURIOUS -> "🌿"
            OUTSIDE_ENJOYER -> "☀️"
        }
    }
}

/**
 * Monitored app info
 */
data class MonitoredApp(
    val packageName: String,
    val appName: String,
    val isInstalled: Boolean,
    val iconResourceId: Int? = null
)
