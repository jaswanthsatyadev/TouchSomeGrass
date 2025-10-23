package com.evolvarc.touchsomegrass.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.evolvarc.touchsomegrass.MainActivity
import com.evolvarc.touchsomegrass.R
import com.evolvarc.touchsomegrass.data.local.entity.UsageStatsEntity
import com.evolvarc.touchsomegrass.data.repository.SettingsRepository
import com.evolvarc.touchsomegrass.data.repository.UsageStatsRepository
import com.evolvarc.touchsomegrass.utils.Constants
import com.evolvarc.touchsomegrass.utils.DateTimeUtils
import com.evolvarc.touchsomegrass.utils.UsageStatsHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

@AndroidEntryPoint
class UsageTrackingService : Service() {
    
    @Inject
    lateinit var usageStatsRepository: UsageStatsRepository
    
    @Inject
    lateinit var settingsRepository: SettingsRepository
    
    @Inject
    lateinit var barrageManager: NotificationBarrageManager
    
    @Inject
    lateinit var memeNotificationManager: MemeNotificationManager
    
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var trackingJob: Job? = null
    private var limitCheckJob: Job? = null
    
    private val activeAppSessions = mutableMapOf<String, AppSession>()
    private var monitoredApps: List<String> = emptyList()
    
    companion object {
        private const val SERVICE_ID = 1001
        private const val CHECK_INTERVAL = 2000L // Check every 2 seconds
        private const val LIMIT_CHECK_INTERVAL = 10000L // Check limits every 10 seconds
        
        fun start(context: Context) {
            val intent = Intent(context, UsageTrackingService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
        
        fun stop(context: Context) {
            context.stopService(Intent(context, UsageTrackingService::class.java))
        }
    }
    
    override fun onCreate() {
        super.onCreate()
        
        serviceScope.launch {
            val settings = settingsRepository.getSettingsOnce()
            monitoredApps = settings?.monitoredApps?.split(",")?.map { it.trim() } 
                ?: Constants.MonitoredApps.DEFAULT_APPS
        }
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(SERVICE_ID, createNotification())
        startTracking()
        startLimitChecking()
        return START_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onDestroy() {
        super.onDestroy()
        trackingJob?.cancel()
        limitCheckJob?.cancel()
        saveAllActiveSessions()
        barrageManager.cancelAllBarrages(this)
        memeNotificationManager.cancelAll()
        serviceScope.cancel()
    }
    
    private fun startTracking() {
        trackingJob?.cancel()
        trackingJob = serviceScope.launch {
            while (isActive) {
                try {
                    checkCurrentApp()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                delay(CHECK_INTERVAL)
            }
        }
    }
    
    private fun startLimitChecking() {
        limitCheckJob?.cancel()
        limitCheckJob = serviceScope.launch {
            while (isActive) {
                try {
                    barrageManager.checkLimitsAndTrigger(this@UsageTrackingService)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                delay(LIMIT_CHECK_INTERVAL)
            }
        }
    }
    
    private suspend fun checkCurrentApp() {
        val foregroundApp = UsageStatsHelper.getForegroundApp(this) ?: return
        val currentTime = System.currentTimeMillis()
        
        if (UsageStatsHelper.isMonitoredApp(foregroundApp, monitoredApps)) {
            // Monitored app is active
            if (!activeAppSessions.containsKey(foregroundApp)) {
                // Start new session
                activeAppSessions[foregroundApp] = AppSession(
                    packageName = foregroundApp,
                    startTime = currentTime
                )
                // Start meme notification timer
                memeNotificationManager.startMemeTimer(this, foregroundApp)
            } else {
                // Update last seen
                activeAppSessions[foregroundApp]?.lastSeenTime = currentTime
            }
        }
        
        // Check for ended sessions (apps not in foreground for >5 seconds)
        val sessionsToEnd = activeAppSessions.filter { (pkg, session) ->
            pkg != foregroundApp && (currentTime - session.lastSeenTime) > 5000
        }
        
        sessionsToEnd.forEach { (packageName, _) ->
            endSession(packageName)
        }
    }
    
    private suspend fun endSession(packageName: String) {
        val session = activeAppSessions.remove(packageName) ?: return
        
        // Stop meme notification timer
        memeNotificationManager.stopMemeTimer(packageName)
        
        val appName = com.evolvarc.touchsomegrass.utils.AppUtils.getAppName(this, packageName)
        val date = DateTimeUtils.getCurrentDate()
        
        val usageEntity = UsageStatsEntity(
            packageName = packageName,
            appName = appName,
            startTime = session.startTime,
            endTime = session.lastSeenTime,
            durationMillis = session.lastSeenTime - session.startTime,
            date = date,
            isReelsApp = true
        )
        
        usageStatsRepository.insertUsageStats(usageEntity)
    }
    
    private fun saveAllActiveSessions() {
        serviceScope.launch {
            activeAppSessions.keys.toList().forEach { packageName ->
                endSession(packageName)
            }
        }
    }
    
    private fun createNotification(): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_IMMUTABLE
        )
        
        return NotificationCompat.Builder(this, Constants.NotificationChannels.SERVICE_CHANNEL_ID)
            .setContentTitle("Touch Some Grass")
            .setContentText("Tracking your screen time 👀")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }
    
    data class AppSession(
        val packageName: String,
        val startTime: Long,
        var lastSeenTime: Long = startTime
    )
}
