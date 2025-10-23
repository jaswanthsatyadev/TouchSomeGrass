package com.evolvarc.touchsomegrass.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity to store user preferences and settings
 * Single row database (id = 1)
 */
@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey
    val id: Int = 1,  // Always 1, singleton settings
    
    val monitoredApps: String,              // Comma-separated package names
    val dailyLimitMinutes: Int = 60,        // Daily limit per app in minutes
    val roastIntensity: String = "MEDIUM",  // MILD, MEDIUM, SAVAGE
    val realityCheckEnabled: Boolean = true,
    val memeNotificationsEnabled: Boolean = true,
    val firstInstallDate: Long,             // Unix timestamp of first install
    val onboardingCompleted: Boolean = false,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastStreakDate: String = "",        // "yyyy-MM-dd"
    val totalGrassTouches: Int = 0,
    val currentLevel: Int = 1,              // 1-6
    val currentRank: String = "SCREEN_GOBLIN" // SCREEN_GOBLIN, DOOM_SCROLLER, etc.
)
