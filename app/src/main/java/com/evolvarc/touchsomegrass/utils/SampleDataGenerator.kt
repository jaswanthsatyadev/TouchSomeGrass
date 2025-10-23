package com.evolvarc.touchsomegrass.utils

import com.evolvarc.touchsomegrass.data.local.entity.GrassTouchEntity
import com.evolvarc.touchsomegrass.data.local.entity.NotificationLogEntity
import com.evolvarc.touchsomegrass.data.local.entity.UsageStatsEntity
import com.evolvarc.touchsomegrass.data.local.entity.UserSettingsEntity
import kotlin.random.Random

/**
 * Generate sample data for testing
 */
object SampleDataGenerator {
    
    /**
     * Generate sample usage stats for testing
     */
    fun generateSampleUsageStats(daysBack: Int = 7): List<UsageStatsEntity> {
        val usageStats = mutableListOf<UsageStatsEntity>()
        val apps = listOf(
            "com.instagram.android" to "Instagram",
            "com.snapchat.android" to "Snapchat"
        )
        
        for (day in 0 until daysBack) {
            val date = DateTimeUtils.getDateDaysAgo(day)
            val startOfDay = DateTimeUtils.getStartOfDate(date)
            
            apps.forEach { (packageName, appName) ->
                // Generate 3-5 sessions per app per day
                val sessionCount = Random.nextInt(3, 6)
                
                for (session in 0 until sessionCount) {
                    val sessionStart = startOfDay + (session * 3 * Constants.Time.HOUR_IN_MILLIS) + 
                                      Random.nextLong(0, Constants.Time.HOUR_IN_MILLIS)
                    val sessionDuration = Random.nextLong(
                        5 * Constants.Time.MINUTE_IN_MILLIS,
                        45 * Constants.Time.MINUTE_IN_MILLIS
                    )
                    val sessionEnd = sessionStart + sessionDuration
                    
                    usageStats.add(
                        UsageStatsEntity(
                            packageName = packageName,
                            appName = appName,
                            startTime = sessionStart,
                            endTime = sessionEnd,
                            durationMillis = sessionDuration,
                            date = date,
                            isReelsApp = true
                        )
                    )
                }
            }
        }
        
        return usageStats
    }
    
    /**
     * Generate sample grass touches
     */
    fun generateSampleGrassTouches(count: Int = 5): List<GrassTouchEntity> {
        val grassTouches = mutableListOf<GrassTouchEntity>()
        
        for (i in 0 until count) {
            val daysAgo = Random.nextInt(0, 14)
            val date = DateTimeUtils.getDateDaysAgo(daysAgo)
            val timestamp = DateTimeUtils.getStartOfDate(date) + 
                           Random.nextLong(8 * Constants.Time.HOUR_IN_MILLIS, 20 * Constants.Time.HOUR_IN_MILLIS)
            
            grassTouches.add(
                GrassTouchEntity(
                    timestamp = timestamp,
                    date = date,
                    photoPath = null,
                    mlConfidence = Random.nextFloat() * 0.3f + 0.7f, // 0.7-1.0
                    detectedLabels = listOf("grass", "outdoor", "plant", "nature").shuffled().take(3).joinToString(","),
                    grantedExtensionMinutes = 60
                )
            )
        }
        
        return grassTouches.sortedByDescending { it.timestamp }
    }
    
    /**
     * Generate sample notification logs
     */
    fun generateSampleNotificationLogs(daysBack: Int = 7): List<NotificationLogEntity> {
        val notifications = mutableListOf<NotificationLogEntity>()
        val types = listOf(
            Constants.NotificationType.LIMIT_WARNING,
            Constants.NotificationType.BARRAGE,
            Constants.NotificationType.MEME,
            Constants.NotificationType.REALITY_CHECK
        )
        
        for (day in 0 until daysBack) {
            val date = DateTimeUtils.getDateDaysAgo(day)
            val startOfDay = DateTimeUtils.getStartOfDate(date)
            
            // 5-10 notifications per day
            val notificationCount = Random.nextInt(5, 11)
            
            for (i in 0 until notificationCount) {
                val timestamp = startOfDay + Random.nextLong(0, Constants.Time.DAY_IN_MILLIS)
                val type = types.random()
                
                notifications.add(
                    NotificationLogEntity(
                        timestamp = timestamp,
                        date = date,
                        notificationType = type,
                        message = getSampleMessage(type),
                        wasIgnored = Random.nextBoolean(),
                        packageName = if (type == Constants.NotificationType.LIMIT_WARNING) 
                            "com.instagram.android" else null
                    )
                )
            }
        }
        
        return notifications.sortedByDescending { it.timestamp }
    }
    
    /**
     * Generate default user settings
     */
    fun generateDefaultSettings(): UserSettingsEntity {
        return UserSettingsEntity(
            id = 1,
            monitoredApps = Constants.MonitoredApps.DEFAULT_APPS.joinToString(","),
            dailyLimitMinutes = Constants.Limits.DEFAULT_DAILY_LIMIT_MINUTES,
            roastIntensity = Constants.RoastIntensity.MEDIUM,
            realityCheckEnabled = true,
            memeNotificationsEnabled = true,
            firstInstallDate = System.currentTimeMillis(),
            onboardingCompleted = false,
            currentStreak = 0,
            longestStreak = 0,
            lastStreakDate = "",
            totalGrassTouches = 0,
            currentLevel = 1,
            currentRank = Constants.UserRank.SCREEN_GOBLIN
        )
    }
    
    private fun getSampleMessage(type: String): String {
        return when (type) {
            Constants.NotificationType.LIMIT_WARNING -> "Hey, touch some grass and upload an image! 🌱"
            Constants.NotificationType.BARRAGE -> "Your ancestors are watching 👀"
            Constants.NotificationType.MEME -> "POV: You've been scrolling for 20 minutes"
            Constants.NotificationType.REALITY_CHECK -> "The sun is out btw ☀️"
            else -> "Notification"
        }
    }
}
