package com.evolvarc.touchsomegrass.service

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.evolvarc.touchsomegrass.R
import com.evolvarc.touchsomegrass.data.local.entity.NotificationLogEntity
import com.evolvarc.touchsomegrass.data.repository.GrassTouchRepository
import com.evolvarc.touchsomegrass.data.repository.NotificationRepository
import com.evolvarc.touchsomegrass.data.repository.SettingsRepository
import com.evolvarc.touchsomegrass.data.repository.UsageStatsRepository
import com.evolvarc.touchsomegrass.utils.Constants
import com.evolvarc.touchsomegrass.utils.DateTimeUtils
import com.evolvarc.touchsomegrass.utils.RankCalculator
import com.evolvarc.touchsomegrass.utils.RoastGenerator
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/**
 * Checks streak status and updates level/rank at midnight
 */
@HiltWorker
class StreakCheckWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val usageStatsRepository: UsageStatsRepository,
    private val grassTouchRepository: GrassTouchRepository,
    private val settingsRepository: SettingsRepository,
    private val notificationRepository: NotificationRepository
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val yesterday = DateTimeUtils.getDateDaysAgo(1)
            val settings = settingsRepository.getSettingsOnce() ?: return@withContext Result.success()
            
            // Get yesterday's reels usage
            val yesterdayReelsUsage = usageStatsRepository.getReelsUsageForDate(yesterday)
            
            // Check if grass was touched yesterday
            val grassTouches = grassTouchRepository.getGrassTouchesForDate(yesterday)
            val grassTouchCompleted = grassTouches.isNotEmpty()
            
            // Determine if streak continues
            val streakContinues = RankCalculator.shouldContinueStreak(
                reelsUsageMillis = yesterdayReelsUsage,
                grassTouchCompleted = grassTouchCompleted
            )
            
            val oldLevel = RankCalculator.calculateLevel(settings.currentStreak)
            
            if (streakContinues) {
                // Continue streak
                val newStreak = settings.currentStreak + 1
                settingsRepository.updateStreak(newStreak)
                
                // Check for level up
                val newLevel = RankCalculator.calculateLevel(newStreak)
                if (newLevel > oldLevel) {
                    sendLevelUpNotification(newLevel, settings.roastIntensity)
                }
            } else {
                // Streak broken - reset and demote
                settingsRepository.updateStreak(0)
                
                // Send demotion notification
                val newLevel = RankCalculator.calculateLevel(0)
                if (newLevel < oldLevel) {
                    sendDemotionNotification(newLevel, settings.roastIntensity)
                }
            }
            
            // Update rank based on yesterday's total screen time
            val yesterdayTotalUsage = usageStatsRepository.getTotalUsageForDate(yesterday)
            val newRank = RankCalculator.calculateRank(yesterdayTotalUsage)
            settingsRepository.updateLevelAndRank(
                level = RankCalculator.calculateLevel(settings.currentStreak),
                rank = newRank
            )
            
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
    
    private suspend fun sendLevelUpNotification(newLevel: Int, intensity: String) {
        val message = RoastGenerator.getLevelUpMessage(newLevel)
        val levelName = RankCalculator.getLevelName(newLevel)
        val emoji = RankCalculator.getLevelEmoji(newLevel)
        
        val notification = NotificationCompat.Builder(
            applicationContext,
            Constants.NotificationChannels.REALITY_CHECK_CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("LEVEL UP! $emoji")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        
        NotificationManagerCompat.from(applicationContext).notify(
            5000 + newLevel,
            notification
        )
        
        // Log notification
        notificationRepository.insertNotificationLog(
            NotificationLogEntity(
                timestamp = System.currentTimeMillis(),
                date = DateTimeUtils.getCurrentDate(),
                notificationType = Constants.NotificationType.LEVEL_UP,
                message = message,
                wasIgnored = false,
                packageName = null
            )
        )
    }
    
    private suspend fun sendDemotionNotification(newLevel: Int, intensity: String) {
        val message = RoastGenerator.getDemotionMessage(newLevel)
        
        val notification = NotificationCompat.Builder(
            applicationContext,
            Constants.NotificationChannels.REALITY_CHECK_CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Demoted 💀")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        
        NotificationManagerCompat.from(applicationContext).notify(
            6000,
            notification
        )
        
        // Log notification
        notificationRepository.insertNotificationLog(
            NotificationLogEntity(
                timestamp = System.currentTimeMillis(),
                date = DateTimeUtils.getCurrentDate(),
                notificationType = Constants.NotificationType.DEMOTION,
                message = message,
                wasIgnored = false,
                packageName = null
            )
        )
    }
    
    companion object {
        private const val WORK_NAME = "streak_check_worker"
        
        fun schedule(context: Context) {
            // Run daily at midnight
            val currentTime = java.util.Calendar.getInstance()
            val targetTime = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, 0)
                set(java.util.Calendar.MINUTE, 5) // 5 minutes after midnight
                set(java.util.Calendar.SECOND, 0)
            }
            
            if (targetTime.before(currentTime)) {
                targetTime.add(java.util.Calendar.DAY_OF_YEAR, 1)
            }
            
            val initialDelay = targetTime.timeInMillis - currentTime.timeInMillis
            
            val workRequest = PeriodicWorkRequestBuilder<StreakCheckWorker>(
                1, TimeUnit.DAYS
            )
                .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                .build()
            
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }
    }
}
