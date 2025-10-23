package com.evolvarc.touchsomegrass.service

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.evolvarc.touchsomegrass.MainActivity
import com.evolvarc.touchsomegrass.R
import com.evolvarc.touchsomegrass.data.local.entity.NotificationLogEntity
import com.evolvarc.touchsomegrass.data.repository.NotificationRepository
import com.evolvarc.touchsomegrass.data.repository.SettingsRepository
import com.evolvarc.touchsomegrass.data.repository.UsageStatsRepository
import com.evolvarc.touchsomegrass.utils.Constants
import com.evolvarc.touchsomegrass.utils.DateTimeUtils
import com.evolvarc.touchsomegrass.utils.RoastGenerator
import kotlinx.coroutines.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages notification barrage system
 */
@Singleton
class NotificationBarrageManager @Inject constructor(
    private val usageStatsRepository: UsageStatsRepository,
    private val settingsRepository: SettingsRepository,
    private val notificationRepository: NotificationRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeBarrages = mutableMapOf<String, BarrageState>()
    
    companion object {
        const val ACTION_TAKE_PHOTO = "com.evolvarc.touchsomegrass.ACTION_TAKE_PHOTO"
        const val ACTION_DISMISS = "com.evolvarc.touchsomegrass.ACTION_DISMISS"
        const val EXTRA_PACKAGE_NAME = "package_name"
        
        private const val NOTIFICATION_ID_BASE = 2000
    }
    
    /**
     * Check limits for all monitored apps
     */
    suspend fun checkLimitsAndTrigger(context: Context) {
        val settings = settingsRepository.getSettingsOnce() ?: return
        val today = DateTimeUtils.getCurrentDate()
        val limitMillis = settings.dailyLimitMinutes * Constants.Time.MINUTE_IN_MILLIS
        
        val monitoredApps = settings.monitoredApps.split(",").map { it.trim() }
        
        monitoredApps.forEach { packageName ->
            val usage = usageStatsRepository.getTotalUsageForAppOnDate(today, packageName)
            
            if (usage >= limitMillis) {
                // Check if barrage already active
                if (!activeBarrages.containsKey(packageName)) {
                    startBarrage(context, packageName, settings.roastIntensity)
                }
            } else {
                // Under limit, stop any active barrage
                stopBarrage(packageName)
            }
        }
    }
    
    /**
     * Start notification barrage for an app
     */
    private fun startBarrage(context: Context, packageName: String, intensity: String) {
        val state = BarrageState(
            packageName = packageName,
            intensity = intensity,
            attemptNumber = 0
        )
        activeBarrages[packageName] = state
        
        // Send first notification immediately
        scope.launch {
            sendBarrageNotification(context, state)
            scheduleNextNotification(context, state)
        }
    }
    
    /**
     * Schedule next notification in sequence
     */
    private fun scheduleNextNotification(context: Context, state: BarrageState) {
        val delay = when (state.attemptNumber) {
            0 -> Constants.BarrageTiming.SECOND_NOTIFICATION_DELAY * 1000L
            1 -> (Constants.BarrageTiming.THIRD_NOTIFICATION_DELAY - Constants.BarrageTiming.SECOND_NOTIFICATION_DELAY) * 1000L
            2 -> (Constants.BarrageTiming.FOURTH_NOTIFICATION_DELAY - Constants.BarrageTiming.THIRD_NOTIFICATION_DELAY) * 1000L
            else -> Constants.BarrageTiming.REPEAT_INTERVAL * 1000L
        }
        
        state.job?.cancel()
        state.job = scope.launch {
            delay(delay)
            
            // Check if barrage still active
            if (activeBarrages[state.packageName] != null) {
                state.attemptNumber++
                sendBarrageNotification(context, state)
                scheduleNextNotification(context, state)
            }
        }
    }
    
    /**
     * Send a barrage notification
     */
    private suspend fun sendBarrageNotification(context: Context, state: BarrageState) {
        val message = RoastGenerator.getBarrageMessage(state.attemptNumber, state.intensity)
        
        val takePhotoIntent = Intent(context, NotificationReceiver::class.java).apply {
            action = ACTION_TAKE_PHOTO
            putExtra(EXTRA_PACKAGE_NAME, state.packageName)
        }
        val takePhotoPendingIntent = PendingIntent.getBroadcast(
            context,
            state.packageName.hashCode(),
            takePhotoIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        val dismissIntent = Intent(context, NotificationReceiver::class.java).apply {
            action = ACTION_DISMISS
            putExtra(EXTRA_PACKAGE_NAME, state.packageName)
        }
        val dismissPendingIntent = PendingIntent.getBroadcast(
            context,
            state.packageName.hashCode() + 1,
            dismissIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        val notification = NotificationCompat.Builder(context, Constants.NotificationChannels.BARRAGE_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Touch Some Grass! 🌱")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(false)
            .setOngoing(true)
            .addAction(R.drawable.ic_launcher_foreground, "Take Photo", takePhotoPendingIntent)
            .addAction(0, "I'm Weak", dismissPendingIntent)
            .build()
        
        NotificationManagerCompat.from(context).notify(
            NOTIFICATION_ID_BASE + state.packageName.hashCode(),
            notification
        )
        
        // Log notification
        notificationRepository.insertNotificationLog(
            NotificationLogEntity(
                timestamp = System.currentTimeMillis(),
                date = DateTimeUtils.getCurrentDate(),
                notificationType = Constants.NotificationType.BARRAGE,
                message = message,
                wasIgnored = false,
                packageName = state.packageName
            )
        )
    }
    
    /**
     * Stop barrage for an app
     */
    fun stopBarrage(packageName: String) {
        activeBarrages[packageName]?.let { state ->
            state.job?.cancel()
            activeBarrages.remove(packageName)
        }
    }
    
    /**
     * Handle dismissal (mark as ignored)
     */
    suspend fun handleDismiss(context: Context, packageName: String) {
        // Log as ignored
        notificationRepository.insertNotificationLog(
            NotificationLogEntity(
                timestamp = System.currentTimeMillis(),
                date = DateTimeUtils.getCurrentDate(),
                notificationType = Constants.NotificationType.BARRAGE,
                message = "Dismissed",
                wasIgnored = true,
                packageName = packageName
            )
        )
        
        // Cancel notification but keep barrage active
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID_BASE + packageName.hashCode())
        
        // Immediately send next notification
        activeBarrages[packageName]?.let { state ->
            state.attemptNumber++
            sendBarrageNotification(context, state)
            scheduleNextNotification(context, state)
        }
    }
    
    /**
     * Handle grass touch success (stop barrage, grant extension)
     */
    fun handleGrassTouch(context: Context, packageName: String) {
        stopBarrage(packageName)
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID_BASE + packageName.hashCode())
    }
    
    /**
     * Cancel all active barrages (e.g., midnight reset)
     */
    fun cancelAllBarrages(context: Context) {
        activeBarrages.keys.toList().forEach { packageName ->
            stopBarrage(packageName)
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID_BASE + packageName.hashCode())
        }
    }
    
    /**
     * Check if barrage is active for app
     */
    fun isBarrageActive(packageName: String): Boolean {
        return activeBarrages.containsKey(packageName)
    }
    
    data class BarrageState(
        val packageName: String,
        val intensity: String,
        var attemptNumber: Int,
        var job: Job? = null
    )
}
