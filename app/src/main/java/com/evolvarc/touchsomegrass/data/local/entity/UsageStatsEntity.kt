package com.evolvarc.touchsomegrass.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity to track app usage sessions
 * Stores individual usage records for monitored apps
 */
@Entity(tableName = "usage_stats")
data class UsageStatsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val packageName: String,           // e.g., "com.instagram.android"
    val appName: String,                // e.g., "Instagram"
    val startTime: Long,                // Unix timestamp in milliseconds
    val endTime: Long,                  // Unix timestamp in milliseconds
    val durationMillis: Long,           // Duration = endTime - startTime
    val date: String,                   // Date in "yyyy-MM-dd" format for easy querying
    val isReelsApp: Boolean = true      // Track if this is a monitored reels app
)
