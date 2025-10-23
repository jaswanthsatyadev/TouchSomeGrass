package com.evolvarc.touchsomegrass.data.mapper

import com.evolvarc.touchsomegrass.data.local.entity.GrassTouchEntity
import com.evolvarc.touchsomegrass.domain.model.GrassTouch
import com.evolvarc.touchsomegrass.utils.DateTimeUtils

/**
 * Extension functions to map between GrassTouchEntity and GrassTouch domain model
 */

fun GrassTouchEntity.toDomain(): GrassTouch {
    return GrassTouch(
        id = id,
        timestamp = timestamp,
        date = date,
        photoPath = photoPath,
        mlConfidence = mlConfidence,
        detectedLabels = detectedLabels.split(",").map { it.trim() },
        grantedExtensionMinutes = grantedExtensionMinutes,
        formattedTime = DateTimeUtils.formatDisplayTime(timestamp),
        formattedDate = DateTimeUtils.formatDisplayDate(date)
    )
}

fun GrassTouch.toEntity(): GrassTouchEntity {
    return GrassTouchEntity(
        id = id,
        timestamp = timestamp,
        date = date,
        photoPath = photoPath,
        mlConfidence = mlConfidence,
        detectedLabels = detectedLabels.joinToString(","),
        grantedExtensionMinutes = grantedExtensionMinutes
    )
}

fun List<GrassTouchEntity>.toDomainList(): List<GrassTouch> {
    return this.map { it.toDomain() }
}
