package com.evolvarc.touchsomegrass.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import com.evolvarc.touchsomegrass.data.local.dao.UserSettingsDao
import com.evolvarc.touchsomegrass.data.local.entity.UserSettingsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val userSettingsDao: UserSettingsDao,
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {
    
    companion object {
        val FIRST_INSTALL_KEY = longPreferencesKey("first_install_timestamp")
        val ONBOARDING_COMPLETE_KEY = booleanPreferencesKey("onboarding_complete")
    }
    
    override suspend fun initializeSettings() {
        val existingSettings = userSettingsDao.getSettingsOnce()
        
        if (existingSettings == null) {
            // First time setup
            val firstInstallTimestamp = dataStore.data.first()[FIRST_INSTALL_KEY] 
                ?: System.currentTimeMillis()
            
            dataStore.edit { preferences ->
                preferences[FIRST_INSTALL_KEY] = firstInstallTimestamp
            }
            
            val defaultSettings = UserSettingsEntity(
                id = 1,
                monitoredApps = "com.instagram.android,com.snapchat.android",
                dailyLimitMinutes = 60,
                roastIntensity = "MEDIUM",
                realityCheckEnabled = true,
                memeNotificationsEnabled = true,
                firstInstallDate = firstInstallTimestamp,
                onboardingCompleted = false
            )
            
            userSettingsDao.insertSettings(defaultSettings)
        }
    }
    
    override fun getSettings(): Flow<UserSettingsEntity?> {
        return userSettingsDao.getSettings()
    }
    
    override suspend fun getSettingsOnce(): UserSettingsEntity? {
        return userSettingsDao.getSettingsOnce()
    }
    
    override suspend fun updateSettings(settings: UserSettingsEntity) {
        userSettingsDao.updateSettings(settings)
    }
    
    override suspend fun updateStreak(streak: Int) {
        userSettingsDao.updateStreak(streak)
    }
    
    override suspend fun updateLongestStreak(streak: Int) {
        userSettingsDao.updateLongestStreak(streak)
    }
    
    override suspend fun updateTotalGrassTouches(count: Int) {
        userSettingsDao.updateTotalGrassTouches(count)
    }
    
    override suspend fun updateLevelAndRank(level: Int, rank: String) {
        userSettingsDao.updateLevelAndRank(level, rank)
    }
    
    override suspend fun updateOnboardingStatus(completed: Boolean) {
        userSettingsDao.updateOnboardingStatus(completed)
        dataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETE_KEY] = completed
        }
    }
    
    override suspend fun resetAllData() {
        userSettingsDao.deleteSettings()
        dataStore.edit { it.clear() }
    }
    
    override suspend fun updateRoastIntensity(intensity: String) {
        userSettingsDao.updateRoastIntensity(intensity)
    }
    
    override suspend fun updateDailyLimit(limitMinutes: Int) {
        userSettingsDao.updateDailyLimit(limitMinutes)
    }
    
    override suspend fun updateMonitoredApps(apps: List<String>) {
        userSettingsDao.updateMonitoredApps(apps.toSet())
    }
    
    override suspend fun updateRealityCheckEnabled(enabled: Boolean) {
        userSettingsDao.updateRealityCheckEnabled(enabled)
    }
    
    override suspend fun updateMemeNotificationsEnabled(enabled: Boolean) {
        userSettingsDao.updateMemeNotificationsEnabled(enabled)
    }
    
    // Onboarding helpers
    override suspend fun setOnboardingComplete(completed: Boolean) {
        updateOnboardingStatus(completed)
    }
    
    override suspend fun setDailyLimitMinutes(minutes: Int) {
        updateDailyLimit(minutes)
    }
    
    override suspend fun setRoastIntensity(intensity: String) {
        updateRoastIntensity(intensity.uppercase())
    }
    
    override suspend fun setMonitoredApps(apps: List<String>) {
        updateMonitoredApps(apps)
    }
    
    override suspend fun isOnboardingComplete(): Boolean {
        // Check both Room database and DataStore
        val settings = userSettingsDao.getSettingsOnce()
        return settings?.onboardingCompleted == true
    }
}
