package com.evolvarc.touchsomegrass.service

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.evolvarc.touchsomegrass.R
import com.evolvarc.touchsomegrass.data.local.entity.NotificationLogEntity
import com.evolvarc.touchsomegrass.data.repository.NotificationRepository
import com.evolvarc.touchsomegrass.data.repository.SettingsRepository
import com.evolvarc.touchsomegrass.utils.Constants
import com.evolvarc.touchsomegrass.utils.DateTimeUtils
import com.evolvarc.touchsomegrass.utils.RoastGenerator
import com.evolvarc.touchsomegrass.utils.UsageStatsHelper
import kotlinx.coroutines.*
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Sends random meme notifications during active reels usage
 */
@Singleton
class MemeNotificationManager @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val notificationRepository: NotificationRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeTimers = mutableMapOf<String, Job>()
    
    /**
     * Start meme notification timer for an app
     */
    fun startMemeTimer(context: Context, packageName: String) {
        if (activeTimers.containsKey(packageName)) return
        
        val job = scope.launch {
            val settings = settingsRepository.getSettingsOnce()
            if (settings?.memeNotificationsEnabled != true) return@launch
            
            // Random interval between 15-20 minutes
            val delayMinutes = Random.nextInt(15, 21)
            delay(delayMinutes * Constants.Time.MINUTE_IN_MILLIS)
            
            sendMemeNotification(context, packageName, settings.roastIntensity)
            
            // Remove from active timers
            activeTimers.remove(packageName)
        }
        
        activeTimers[packageName] = job
    }
    
    /**
     * Stop meme timer when app closed
     */
    fun stopMemeTimer(packageName: String) {
        activeTimers[packageName]?.cancel()
        activeTimers.remove(packageName)
    }
    
    /**
     * Send a random meme notification
     */
    private suspend fun sendMemeNotification(context: Context, packageName: String, intensity: String) {
        val message = RoastGenerator.getMemeNotification(intensity)
        
        val notification = NotificationCompat.Builder(context, Constants.NotificationChannels.MEME_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Just a reminder 👀")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        
        NotificationManagerCompat.from(context).notify(
            4000 + packageName.hashCode(),
            notification
        )
        
        // Log notification
        notificationRepository.insertNotificationLog(
            NotificationLogEntity(
                timestamp = System.currentTimeMillis(),
                date = DateTimeUtils.getCurrentDate(),
                notificationType = Constants.NotificationType.MEME,
                message = message,
                wasIgnored = false,
                packageName = packageName
            )
        )
    }
    
    /**
     * Cancel all active timers
     */
    fun cancelAll() {
        activeTimers.values.forEach { it.cancel() }
        activeTimers.clear()
    }
}
