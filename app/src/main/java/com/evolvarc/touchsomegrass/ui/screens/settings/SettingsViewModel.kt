package com.evolvarc.touchsomegrass.ui.screens.settings

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.evolvarc.touchsomegrass.data.repository.GrassTouchRepository
import com.evolvarc.touchsomegrass.data.repository.NotificationRepository
import com.evolvarc.touchsomegrass.data.repository.SettingsRepository
import com.evolvarc.touchsomegrass.data.repository.UsageStatsRepository
import com.evolvarc.touchsomegrass.domain.model.RoastIntensity
import com.evolvarc.touchsomegrass.domain.model.UserRank
import com.evolvarc.touchsomegrass.domain.model.UserSettings
import com.evolvarc.touchsomegrass.utils.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val usageStatsRepository: UsageStatsRepository,
    private val grassTouchRepository: GrassTouchRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {
    
    val settings: StateFlow<UserSettings?> = settingsRepository.getSettings()
        .map { entity -> 
            entity?.let { 
                UserSettings(
                    monitoredApps = it.monitoredApps.split(",").filter { it.isNotBlank() },
                    dailyLimitMinutes = it.dailyLimitMinutes,
                    roastIntensity = RoastIntensity.fromString(it.roastIntensity),
                    realityCheckEnabled = it.realityCheckEnabled,
                    memeNotificationsEnabled = it.memeNotificationsEnabled,
                    firstInstallDate = it.firstInstallDate,
                    onboardingCompleted = it.onboardingCompleted,
                    currentStreak = it.currentStreak,
                    longestStreak = it.longestStreak,
                    lastStreakDate = it.lastStreakDate,
                    totalGrassTouches = it.totalGrassTouches,
                    currentLevel = it.currentLevel,
                    currentRank = UserRank.fromString(it.currentRank)
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _showResetDialog = MutableStateFlow(false)
    val showResetDialog: StateFlow<Boolean> = _showResetDialog.asStateFlow()
    
    private val _showAppSelectionDialog = MutableStateFlow(false)
    val showAppSelectionDialog: StateFlow<Boolean> = _showAppSelectionDialog.asStateFlow()
    
    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()
    
    /**
     * Update roast intensity
     */
    fun updateRoastIntensity(intensity: String) {
        viewModelScope.launch {
            settingsRepository.updateRoastIntensity(intensity)
        }
    }
    
    /**
     * Update daily limit (in minutes)
     */
    fun updateDailyLimit(limitMinutes: Int) {
        // Validate limit is within bounds
        val validatedLimit = limitMinutes.coerceIn(
            Constants.Limits.MIN_DAILY_LIMIT_MINUTES,
            Constants.Limits.MAX_DAILY_LIMIT_MINUTES
        )
        
        viewModelScope.launch {
            settingsRepository.updateDailyLimit(validatedLimit)
        }
    }
    
    /**
     * Update monitored apps list
     */
    fun updateMonitoredApps(apps: List<String>) {
        // Validate at least one app is selected
        if (apps.isEmpty()) {
            return
        }
        
        viewModelScope.launch {
            settingsRepository.updateMonitoredApps(apps)
        }
    }
    
    /**
     * Toggle reality check notifications
     */
    fun toggleRealityCheck(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateRealityCheckEnabled(enabled)
        }
    }
    
    /**
     * Alias for UI compatibility
     */
    fun updateRealityCheckEnabled(enabled: Boolean) = toggleRealityCheck(enabled)
    
    /**
     * Toggle meme notifications
     */
    fun toggleMemeNotifications(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateMemeNotificationsEnabled(enabled)
        }
    }
    
    /**
     * Alias for UI compatibility
     */
    fun updateMemeNotificationsEnabled(enabled: Boolean) = toggleMemeNotifications(enabled)
    
    /**
     * Show/hide reset confirmation dialog
     */
    fun showResetDialog(show: Boolean) {
        _showResetDialog.value = show
    }
    
    /**
     * Reset all stats (requires confirmation)
     */
    fun resetAllStats() {
        viewModelScope.launch {
            // Reset streak and level
            settingsRepository.updateStreak(0)
            settingsRepository.updateLevelAndRank(
                level = Constants.UserLevel.SCREEN_GOBLIN,
                rank = Constants.UserRank.SCREEN_GOBLIN
            )
            
            // Delete all usage stats
            usageStatsRepository.deleteAllUsageStats()
            
            // Delete all grass touches
            grassTouchRepository.deleteAllGrassTouches()
            
            // Delete all notification logs
            notificationRepository.deleteAllLogs()
            
            _showResetDialog.value = false
        }
    }
    
    /**
     * Show app selection dialog
     */
    fun showAppSelectionDialog(show: Boolean) {
        _showAppSelectionDialog.value = show
    }
    
    /**
     * Load installed apps (social media focused)
     */
    fun loadInstalledApps(context: Context) {
        viewModelScope.launch {
            val packageManager = context.packageManager
            val apps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
                .filter { appInfo ->
                    // Filter for user-installed apps or known social media apps
                    (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) == 0 ||
                    isSocialMediaApp(appInfo.packageName)
                }
                .map { appInfo ->
                    InstalledApp(
                        packageName = appInfo.packageName,
                        appName = appInfo.loadLabel(packageManager).toString(),
                        icon = appInfo.loadIcon(packageManager)
                    )
                }
                .sortedBy { it.appName }
            
            _installedApps.value = apps
        }
    }
    
    /**
     * Check if package is a known social media app
     */
    private fun isSocialMediaApp(packageName: String): Boolean {
        return packageName in listOf(
            Constants.MonitoredApps.INSTAGRAM,
            Constants.MonitoredApps.SNAPCHAT,
            Constants.MonitoredApps.TIKTOK,
            Constants.MonitoredApps.YOUTUBE_SHORTS,
            "com.facebook.katana",
            "com.twitter.android",
            "com.reddit.frontpage"
        )
    }
    
    /**
     * Open Usage Access Settings
     */
    fun openUsageAccessSettings(context: Context) {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)
    }
    
    /**
     * Open Notification Settings
     */
    fun openNotificationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        intent.putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)
    }
}

data class InstalledApp(
    val packageName: String,
    val appName: String,
    val icon: android.graphics.drawable.Drawable
)
