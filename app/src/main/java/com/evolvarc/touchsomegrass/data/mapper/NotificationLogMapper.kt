package com.evolvarc.touchsomegrass.data.mapper

import com.evolvarc.touchsomegrass.data.local.entity.NotificationLogEntity
import com.evolvarc.touchsomegrass.domain.model.NotificationLog
import com.evolvarc.touchsomegrass.domain.model.NotificationType
import com.evolvarc.touchsomegrass.utils.DateTimeUtils

/**
 * Extension functions to map between NotificationLogEntity and NotificationLog domain model
 */

fun NotificationLogEntity.toDomain(): NotificationLog {
    return NotificationLog(
        id = id,
        timestamp = timestamp,
        date = date,
        notificationType = NotificationType.fromString(notificationType),
        message = message,
        wasIgnored = wasIgnored,
        packageName = packageName,
        formattedTime = DateTimeUtils.formatDisplayTime(timestamp)
    )
}

fun NotificationLog.toEntity(): NotificationLogEntity {
    return NotificationLogEntity(
        id = id,
        timestamp = timestamp,
        date = date,
        notificationType = notificationType.name,
        message = message,
        wasIgnored = wasIgnored,
        packageName = packageName
    )
}

fun List<NotificationLogEntity>.toDomainList(): List<NotificationLog> {
    return this.map { it.toDomain() }
}
