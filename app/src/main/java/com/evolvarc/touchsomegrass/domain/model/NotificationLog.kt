package com.evolvarc.touchsomegrass.domain.model

/**
 * Domain model for notification log
 */
data class NotificationLog(
    val id: Long = 0,
    val timestamp: Long,
    val date: String,
    val notificationType: NotificationType,
    val message: String,
    val wasIgnored: Boolean = false,
    val packageName: String? = null,
    val formattedTime: String = ""
)

/**
 * Notification type enum
 */
enum class NotificationType {
    LIMIT_WARNING,
    BARRAGE,
    MEME,
    REALITY_CHECK,
    LEVEL_UP,
    DEMOTION,
    ACHIEVEMENT;
    
    companion object {
        fun fromString(value: String): NotificationType {
            return values().find { it.name == value } ?: BARRAGE
        }
    }
}

/**
 * Notification statistics
 */
data class NotificationStats(
    val totalSent: Int,
    val totalIgnored: Int,
    val barrageCount: Int,
    val memeCount: Int,
    val realityCheckCount: Int
)
