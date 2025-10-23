package com.evolvarc.touchsomegrass.ui.screens.onboarding

import android.app.Application
import android.content.Intent
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.evolvarc.touchsomegrass.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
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
    }

    private fun checkPermissions() {
        viewModelScope.launch {
            // Check all permissions and update state
            // This will be implemented when we have proper permission helpers
            _permissionsState.value = _permissionsState.value.copy(
                // TODO: Implement actual permission checks
                usageStatsGranted = false,
                notificationsGranted = false,
                cameraGranted = false,
                accessibilityGranted = false
            )
        }
    }

    fun requestUsageStatsPermission() {
        try {
            val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            application.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun requestNotificationPermission() {
        // This will be handled by MainActivity with permission launcher
        // For now, just mark as granted for onboarding flow
        _permissionsState.value = _permissionsState.value.copy(
            notificationsGranted = true
        )
    }

    fun requestCameraPermission() {
        // This will be handled by MainActivity with permission launcher
        _permissionsState.value = _permissionsState.value.copy(
            cameraGranted = true
        )
    }

    fun requestAccessibilityPermission() {
        try {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            application.startActivity(intent)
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
