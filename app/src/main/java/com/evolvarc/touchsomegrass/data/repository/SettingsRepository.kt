package com.evolvarc.touchsomegrass.data.repository

import com.evolvarc.touchsomegrass.data.local.entity.UserSettingsEntity
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    suspend fun initializeSettings()
    fun getSettings(): Flow<UserSettingsEntity?>
    suspend fun getSettingsOnce(): UserSettingsEntity?
    suspend fun updateSettings(settings: UserSettingsEntity)
    suspend fun updateStreak(streak: Int)
    suspend fun updateLongestStreak(streak: Int)
    suspend fun updateTotalGrassTouches(count: Int)
    suspend fun updateLevelAndRank(level: Int, rank: String)
    suspend fun updateOnboardingStatus(completed: Boolean)
    suspend fun updateRoastIntensity(intensity: String)
    suspend fun updateDailyLimit(limitMinutes: Int)
    suspend fun updateMonitoredApps(apps: List<String>)
    suspend fun updateRealityCheckEnabled(enabled: Boolean)
    suspend fun updateMemeNotificationsEnabled(enabled: Boolean)
    suspend fun resetAllData()
    
    // Onboarding helpers
    suspend fun setOnboardingComplete(completed: Boolean)
    suspend fun setDailyLimitMinutes(minutes: Int)
    suspend fun setRoastIntensity(intensity: String)
    suspend fun setMonitoredApps(apps: List<String>)
    suspend fun isOnboardingComplete(): Boolean
}
