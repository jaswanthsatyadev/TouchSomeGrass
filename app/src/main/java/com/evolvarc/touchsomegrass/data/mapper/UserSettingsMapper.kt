package com.evolvarc.touchsomegrass.data.mapper

import com.evolvarc.touchsomegrass.data.local.entity.UserSettingsEntity
import com.evolvarc.touchsomegrass.domain.model.RoastIntensity
import com.evolvarc.touchsomegrass.domain.model.UserRank
import com.evolvarc.touchsomegrass.domain.model.UserSettings

/**
 * Extension functions to map between UserSettingsEntity and UserSettings domain model
 */

fun UserSettingsEntity.toDomain(): UserSettings {
    return UserSettings(
        monitoredApps = monitoredApps.split(",").map { it.trim() }.filter { it.isNotEmpty() },
        dailyLimitMinutes = dailyLimitMinutes,
        roastIntensity = RoastIntensity.fromString(roastIntensity),
        realityCheckEnabled = realityCheckEnabled,
        memeNotificationsEnabled = memeNotificationsEnabled,
        firstInstallDate = firstInstallDate,
        onboardingCompleted = onboardingCompleted,
        currentStreak = currentStreak,
        longestStreak = longestStreak,
        lastStreakDate = lastStreakDate,
        totalGrassTouches = totalGrassTouches,
        currentLevel = currentLevel,
        currentRank = UserRank.fromString(currentRank)
    )
}

fun UserSettings.toEntity(): UserSettingsEntity {
    return UserSettingsEntity(
        id = 1, // Always 1 for singleton settings
        monitoredApps = monitoredApps.joinToString(","),
        dailyLimitMinutes = dailyLimitMinutes,
        roastIntensity = roastIntensity.name,
        realityCheckEnabled = realityCheckEnabled,
        memeNotificationsEnabled = memeNotificationsEnabled,
        firstInstallDate = firstInstallDate,
        onboardingCompleted = onboardingCompleted,
        currentStreak = currentStreak,
        longestStreak = longestStreak,
        lastStreakDate = lastStreakDate,
        totalGrassTouches = totalGrassTouches,
        currentLevel = currentLevel,
        currentRank = currentRank.name
    )
}
