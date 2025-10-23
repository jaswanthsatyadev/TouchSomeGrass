package com.evolvarc.touchsomegrass

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.evolvarc.touchsomegrass.data.repository.SettingsRepository
import com.evolvarc.touchsomegrass.service.DailyAggregationWorker
import com.evolvarc.touchsomegrass.service.RealityCheckWorker
import com.evolvarc.touchsomegrass.service.StreakCheckWorker
import com.evolvarc.touchsomegrass.utils.NotificationChannelManager
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class TouchGrassApplication : Application(), Configuration.Provider {
    
    @Inject
    lateinit var settingsRepository: SettingsRepository
    
    @Inject
    lateinit var workerFactory: HiltWorkerFactory
    
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
    
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
    override fun onCreate() {
        super.onCreate()
        
        // Create notification channels
        NotificationChannelManager.createNotificationChannels(this)
        
        // Initialize database and settings
        applicationScope.launch {
            initializeApp()
        }
        
        // Schedule background tasks
        DailyAggregationWorker.schedule(this)
        RealityCheckWorker.schedule(this)
        StreakCheckWorker.schedule(this)
    }
    
    private suspend fun initializeApp() {
        // Initialize default settings if first time
        settingsRepository.initializeSettings()
    }
}
