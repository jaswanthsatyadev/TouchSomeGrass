package com.evolvarc.touchsomegrass.service

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.evolvarc.touchsomegrass.R
import com.evolvarc.touchsomegrass.data.local.entity.NotificationLogEntity
import com.evolvarc.touchsomegrass.data.repository.NotificationRepository
import com.evolvarc.touchsomegrass.data.repository.SettingsRepository
import com.evolvarc.touchsomegrass.utils.Constants
import com.evolvarc.touchsomegrass.utils.DateTimeUtils
import com.evolvarc.touchsomegrass.utils.RoastGenerator
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Sends reality check notifications twice daily
 */
@HiltWorker
class RealityCheckWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val settingsRepository: SettingsRepository,
    private val notificationRepository: NotificationRepository
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val settings = settingsRepository.getSettingsOnce()
            if (settings?.realityCheckEnabled != true) {
                return@withContext Result.success()
            }
            
            val message = RoastGenerator.getRealityCheckMessage().random()
            
            // Send notification
            val notification = NotificationCompat.Builder(applicationContext, Constants.NotificationChannels.REALITY_CHECK_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Reality Check ☀️")
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setAutoCancel(true)
                .build()
            
            NotificationManagerCompat.from(applicationContext).notify(
                3000 + System.currentTimeMillis().toInt(),
                notification
            )
            
            // Log notification
            notificationRepository.insertNotificationLog(
                NotificationLogEntity(
                    timestamp = System.currentTimeMillis(),
                    date = DateTimeUtils.getCurrentDate(),
                    notificationType = Constants.NotificationType.REALITY_CHECK,
                    message = message,
                    wasIgnored = false,
                    packageName = null
                )
            )
            
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
    
    companion object {
        private const val WORK_NAME_MORNING = "reality_check_morning"
        private const val WORK_NAME_AFTERNOON = "reality_check_afternoon"
        
        fun schedule(context: Context) {
            // Morning notification (10 AM)
            scheduleSingleNotification(context, WORK_NAME_MORNING, 10, 0)
            
            // Afternoon notification (4 PM)
            scheduleSingleNotification(context, WORK_NAME_AFTERNOON, 16, 0)
        }
        
        private fun scheduleSingleNotification(context: Context, workName: String, hour: Int, minute: Int) {
            val currentTime = Calendar.getInstance()
            val targetTime = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
            }
            
            // If target time already passed today, schedule for tomorrow
            if (targetTime.before(currentTime)) {
                targetTime.add(Calendar.DAY_OF_YEAR, 1)
            }
            
            val initialDelay = targetTime.timeInMillis - currentTime.timeInMillis
            
            val workRequest = PeriodicWorkRequestBuilder<RealityCheckWorker>(
                1, TimeUnit.DAYS
            )
                .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                .build()
            
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                workName,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }
    }
}
