package com.evolvarc.touchsomegrass.utils

/**
 * App-wide constants
 */
object Constants {
    
    // Notification types
    object NotificationType {
        const val LIMIT_WARNING = "LIMIT_WARNING"
        const val BARRAGE = "BARRAGE"
        const val MEME = "MEME"
        const val REALITY_CHECK = "REALITY_CHECK"
        const val LEVEL_UP = "LEVEL_UP"
        const val DEMOTION = "DEMOTION"
        const val ACHIEVEMENT = "ACHIEVEMENT"
    }
    
    // Roast intensity levels
    object RoastIntensity {
        const val MILD = "MILD"
        const val MEDIUM = "MEDIUM"
        const val SAVAGE = "SAVAGE"
    }
    
    // User ranks
    object UserRank {
        const val SCREEN_GOBLIN = "SCREEN_GOBLIN"
        const val DOOM_SCROLLER = "DOOM_SCROLLER"
        const val CASUAL_BROWSER = "CASUAL_BROWSER"
        const val GRASS_CURIOUS = "GRASS_CURIOUS"
        const val OUTSIDE_ENJOYER = "OUTSIDE_ENJOYER"
    }
    
    // User levels
    object UserLevel {
        const val SCREEN_GOBLIN = 1
        const val RECOVERING_GOBLIN = 2
        const val GRASS_APPRENTICE = 3
        const val NATURE_ENTHUSIAST = 4
        const val OUTDOOR_CHAMPION = 5
        const val GRASS_LORD = 6
    }
    
    // Time constants
    object Time {
        const val MINUTE_IN_MILLIS = 60_000L
        const val HOUR_IN_MILLIS = 3_600_000L
        const val DAY_IN_MILLIS = 86_400_000L
        const val WEEK_IN_MILLIS = 604_800_000L
    }
    
    // Default limits
    object Limits {
        const val DEFAULT_DAILY_LIMIT_MINUTES = 60
        const val MIN_DAILY_LIMIT_MINUTES = 30
        const val MAX_DAILY_LIMIT_MINUTES = 180
        const val GRASS_TOUCH_EXTENSION_MINUTES = 60
    }
    
    // Monitored apps (default)
    object MonitoredApps {
        const val INSTAGRAM = "com.instagram.android"
        const val SNAPCHAT = "com.snapchat.android"
        const val TIKTOK = "com.zhiliaoapp.musically"
        const val YOUTUBE_SHORTS = "com.google.android.youtube"
        
        val DEFAULT_APPS = listOf(INSTAGRAM, SNAPCHAT)
    }
    
    // ML Kit
    object MLKit {
        const val CONFIDENCE_THRESHOLD = 0.7f
        val OUTDOOR_LABELS = listOf(
            "grass", "plant", "outdoor", "nature", 
            "tree", "sky", "field", "garden", "park"
        )
        const val MIN_BRIGHTNESS = 50 // 0-255 scale
    }
    
    // Notification barrage timing (in seconds)
    object BarrageTiming {
        const val FIRST_NOTIFICATION_DELAY = 0
        const val SECOND_NOTIFICATION_DELAY = 30
        const val THIRD_NOTIFICATION_DELAY = 60
        const val FOURTH_NOTIFICATION_DELAY = 120
        const val REPEAT_INTERVAL = 30
    }
    
    // Streak thresholds
    object StreakThresholds {
        const val MAX_REELS_TIME_FOR_STREAK_HOURS = 1
        const val LEVEL_2_DAYS = 1
        const val LEVEL_3_DAYS = 8
        const val LEVEL_4_DAYS = 15
        const val LEVEL_5_DAYS = 31
        const val LEVEL_6_DAYS = 61
    }
    
    // Screen time thresholds for ranks (in hours)
    object ScreenTimeThresholds {
        const val SCREEN_GOBLIN_HOURS = 6
        const val DOOM_SCROLLER_HOURS = 4
        const val CASUAL_BROWSER_HOURS = 2
        const val GRASS_CURIOUS_HOURS = 1
    }
    
    // Notification channels
    object NotificationChannels {
        const val BARRAGE_CHANNEL_ID = "barrage_channel"
        const val BARRAGE_CHANNEL_NAME = "Grass Touch Reminders"
        const val MEME_CHANNEL_ID = "meme_channel"
        const val MEME_CHANNEL_NAME = "Meme Notifications"
        const val REALITY_CHECK_CHANNEL_ID = "reality_check_channel"
        const val REALITY_CHECK_CHANNEL_NAME = "Reality Checks"
        const val SERVICE_CHANNEL_ID = "service_channel"
        const val SERVICE_CHANNEL_NAME = "Tracking Service"
    }
    
    // Database
    object Database {
        const val RETENTION_DAYS = 90 // Keep data for 90 days
    }
}
