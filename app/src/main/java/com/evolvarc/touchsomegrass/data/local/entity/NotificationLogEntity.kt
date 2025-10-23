package com.evolvarc.touchsomegrass.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity to track sent notifications
 * Used for notification barrage system and stats
 */
@Entity(tableName = "notification_logs")
data class NotificationLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val timestamp: Long,                    // Unix timestamp when notification was sent
    val date: String,                       // Date in "yyyy-MM-dd" format
    val notificationType: String,           // LIMIT_WARNING, BARRAGE, MEME, REALITY_CHECK, LEVEL_UP, DEMOTION
    val message: String,                    // The actual notification message
    val wasIgnored: Boolean = false,        // True if user dismissed without action
    val packageName: String? = null         // Which app triggered this (for limit warnings)
)
