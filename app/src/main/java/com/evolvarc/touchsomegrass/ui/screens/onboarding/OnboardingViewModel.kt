package com.evolvarc.touchsomegrass.ui.screens.onboarding

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.evolvarc.touchsomegrass.data.repository.SettingsRepository
import com.evolvarc.touchsomegrass.utils.UsageStatsHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val application: Application,
    private val settingsRepository: SettingsRepository
) : AndroidViewModel(application) {

    private val _permissionsState = MutableStateFlow(PermissionsState())
    val permissionsState: StateFlow<PermissionsState> = _permissionsState.asStateFlow()

    private val _setupState = MutableStateFlow(SetupState())
    val setupState: StateFlow<SetupState> = _setupState.asStateFlow()

    init {
        checkPermissions()
        // Start periodic permission checking
        startPermissionChecking()
    }
    
    private fun startPermissionChecking() {
        viewModelScope.launch {
            while (true) {
                delay(1000) // Check every second
                checkPermissions()
            }
        }
    }

    private fun checkPermissions() {
        val usageStats = UsageStatsHelper.hasUsageStatsPermission(application)
        val notifications = checkNotificationPermission()
        val camera = checkCameraPermission()
        val accessibility = checkAccessibilityPermission()
        
        _permissionsState.value = _permissionsState.value.copy(
            usageStatsGranted = usageStats,
            notificationsGranted = notifications,
            cameraGranted = camera,
            accessibilityGranted = accessibility
        )
    }
    
    private fun checkNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                application,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            // For older versions, check if notifications are enabled
            NotificationManagerCompat.from(application).areNotificationsEnabled()
        }
    }
    
    private fun checkCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            application,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    private fun checkAccessibilityPermission(): Boolean {
        return try {
            // Check multiple possible formats for the service name
            val packageName = application.packageName
            val serviceName = "com.evolvarc.touchsomegrass.service.TouchSomeGrassAccessibilityService"
            
            val enabledServices = Settings.Secure.getString(
                application.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            
            // Check both with and without package name format
            enabledServices.contains(serviceName) || 
            enabledServices.contains("$packageName/.service.TouchSomeGrassAccessibilityService") ||
            enabledServices.contains("$packageName/com.evolvarc.touchsomegrass.service.TouchSomeGrassAccessibilityService")
        } catch (e: Exception) {
            false
        }
    }

    fun requestUsageStatsPermission() {
        try {
            val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            application.startActivity(intent)
            
            // Re-check permission after a short delay (user might return quickly)
            viewModelScope.launch {
                delay(500)
                checkPermissions()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun requestNotificationPermission() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // For Android 13+, notification permission must be requested via Activity
                // This is a limitation - we'll open app settings instead
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, application.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                application.startActivity(intent)
            } else {
                // For older versions, open notification settings
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, application.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                application.startActivity(intent)
            }
            
            viewModelScope.launch {
                delay(500)
                checkPermissions()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun requestCameraPermission() {
        try {
            // Camera permission must be requested via Activity with permission launcher
            // Open app settings as a workaround for onboarding
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = android.net.Uri.fromParts("package", application.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            application.startActivity(intent)
            
            viewModelScope.launch {
                delay(500)
                checkPermissions()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun requestAccessibilityPermission() {
        try {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            application.startActivity(intent)
            
            viewModelScope.launch {
                delay(500)
                checkPermissions()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateDailyLimit(minutes: Int) {
        _setupState.value = _setupState.value.copy(dailyLimitMinutes = minutes)
    }

    fun updateRoastIntensity(intensity: String) {
        _setupState.value = _setupState.value.copy(roastIntensity = intensity)
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            // Save settings
            settingsRepository.setOnboardingComplete(true)
            settingsRepository.setDailyLimitMinutes(_setupState.value.dailyLimitMinutes)
            settingsRepository.setRoastIntensity(_setupState.value.roastIntensity)
            
            // Set default apps to monitor (Instagram, Snapchat)
            settingsRepository.setMonitoredApps(
                listOf(
                    "com.instagram.android",
                    "com.snapchat.android"
                )
            )
        }
    }
}

data class PermissionsState(
    val usageStatsGranted: Boolean = false,
    val notificationsGranted: Boolean = false,
    val cameraGranted: Boolean = false,
    val accessibilityGranted: Boolean = false
)

data class SetupState(
    val dailyLimitMinutes: Int = 60,
    val roastIntensity: String = "medium"
)
