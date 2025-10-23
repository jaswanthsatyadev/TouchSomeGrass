package com.evolvarc.touchsomegrass.data.local.dao

import androidx.room.*
import com.evolvarc.touchsomegrass.data.local.entity.UserSettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserSettingsDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: UserSettingsEntity)
    
    @Query("SELECT * FROM user_settings WHERE id = 1")
    fun getSettings(): Flow<UserSettingsEntity?>
    
    @Query("SELECT * FROM user_settings WHERE id = 1")
    suspend fun getSettingsOnce(): UserSettingsEntity?
    
    @Update
    suspend fun updateSettings(settings: UserSettingsEntity)
    
    @Query("UPDATE user_settings SET currentStreak = :streak WHERE id = 1")
    suspend fun updateStreak(streak: Int)
    
    @Query("UPDATE user_settings SET longestStreak = :streak WHERE id = 1")
    suspend fun updateLongestStreak(streak: Int)
    
    @Query("UPDATE user_settings SET totalGrassTouches = :count WHERE id = 1")
    suspend fun updateTotalGrassTouches(count: Int)
    
    @Query("UPDATE user_settings SET currentLevel = :level, currentRank = :rank WHERE id = 1")
    suspend fun updateLevelAndRank(level: Int, rank: String)
    
    @Query("UPDATE user_settings SET onboardingCompleted = :completed WHERE id = 1")
    suspend fun updateOnboardingStatus(completed: Boolean)
    
    @Query("UPDATE user_settings SET roastIntensity = :intensity WHERE id = 1")
    suspend fun updateRoastIntensity(intensity: String)
    
    @Query("UPDATE user_settings SET dailyLimitMinutes = :limitMinutes WHERE id = 1")
    suspend fun updateDailyLimit(limitMinutes: Int)
    
    @Query("UPDATE user_settings SET monitoredApps = :apps WHERE id = 1")
    suspend fun updateMonitoredApps(apps: Set<String>)
    
    @Query("UPDATE user_settings SET realityCheckEnabled = :enabled WHERE id = 1")
    suspend fun updateRealityCheckEnabled(enabled: Boolean)
    
    @Query("UPDATE user_settings SET memeNotificationsEnabled = :enabled WHERE id = 1")
    suspend fun updateMemeNotificationsEnabled(enabled: Boolean)
    
    @Query("DELETE FROM user_settings")
    suspend fun deleteSettings()
}
