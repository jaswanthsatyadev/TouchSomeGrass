package com.evolvarc.touchsomegrass.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity to track successful grass touch verifications
 * Each record represents a verified outdoor photo
 */
@Entity(tableName = "grass_touches")
data class GrassTouchEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val timestamp: Long,                    // Unix timestamp when photo was verified
    val date: String,                       // Date in "yyyy-MM-dd" format
    val photoPath: String? = null,          // Optional: path to saved photo
    val mlConfidence: Float,                // ML Kit confidence score (0.0 - 1.0)
    val detectedLabels: String,             // Comma-separated labels detected (e.g., "grass,outdoor,plant")
    val grantedExtensionMinutes: Int = 60   // How many minutes were granted (default 60)
)
