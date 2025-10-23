package com.evolvarc.touchsomegrass.data.mapper

import com.evolvarc.touchsomegrass.data.local.entity.UsageStatsEntity
import com.evolvarc.touchsomegrass.domain.model.AppUsage
import com.evolvarc.touchsomegrass.utils.DateTimeUtils

/**
 * Extension functions to map between UsageStatsEntity and AppUsage domain model
 */

fun UsageStatsEntity.toDomain(): AppUsage {
    return AppUsage(
        id = id,
        packageName = packageName,
        appName = appName,
        startTime = startTime,
        endTime = endTime,
        durationMillis = durationMillis,
        date = date,
        isReelsApp = isReelsApp,
        formattedDuration = DateTimeUtils.formatDuration(durationMillis)
    )
}

fun AppUsage.toEntity(): UsageStatsEntity {
    return UsageStatsEntity(
        id = id,
        packageName = packageName,
        appName = appName,
        startTime = startTime,
        endTime = endTime,
        durationMillis = durationMillis,
        date = date,
        isReelsApp = isReelsApp
    )
}

fun List<UsageStatsEntity>.toDomainList(): List<AppUsage> {
    return this.map { it.toDomain() }
}
