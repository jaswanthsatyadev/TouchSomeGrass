package com.evolvarc.touchsomegrass.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

/**
 * Create notification channels
 */
object NotificationChannelManager {
    
    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            
            // Barrage channel (high importance)
            val barrageChannel = NotificationChannel(
                Constants.NotificationChannels.BARRAGE_CHANNEL_ID,
                Constants.NotificationChannels.BARRAGE_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders to touch grass when limit reached"
                enableVibration(true)
                setShowBadge(true)
            }
            
            // Meme channel (default importance)
            val memeChannel = NotificationChannel(
                Constants.NotificationChannels.MEME_CHANNEL_ID,
                Constants.NotificationChannels.MEME_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Funny roasts during reels usage"
                enableVibration(false)
                setShowBadge(false)
            }
            
            // Reality check channel (low importance)
            val realityCheckChannel = NotificationChannel(
                Constants.NotificationChannels.REALITY_CHECK_CHANNEL_ID,
                Constants.NotificationChannels.REALITY_CHECK_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Gentle reality check reminders"
                enableVibration(false)
                setShowBadge(false)
            }
            
            // Service channel (low importance)
            val serviceChannel = NotificationChannel(
                Constants.NotificationChannels.SERVICE_CHANNEL_ID,
                Constants.NotificationChannels.SERVICE_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Background tracking service"
                enableVibration(false)
                setShowBadge(false)
            }
            
            notificationManager.createNotificationChannels(listOf(
                barrageChannel,
                memeChannel,
                realityCheckChannel,
                serviceChannel
            ))
        }
    }
}
