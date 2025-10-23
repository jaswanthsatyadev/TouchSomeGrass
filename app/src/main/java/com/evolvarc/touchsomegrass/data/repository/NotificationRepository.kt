package com.evolvarc.touchsomegrass.data.repository

import com.evolvarc.touchsomegrass.data.local.entity.NotificationLogEntity
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    suspend fun insertNotificationLog(log: NotificationLogEntity)
    fun getRecentNotifications(limit: Int = 50): Flow<List<NotificationLogEntity>>
    suspend fun getNotificationsForDate(date: String): List<NotificationLogEntity>
    suspend fun getIgnoredNotificationCount(date: String): Int
    suspend fun getIgnoredNotificationsForDate(date: String): Int
    suspend fun getNotificationCountByType(date: String, type: String): Int
    suspend fun deleteOldLogs(beforeDate: String)
    suspend fun deleteAllLogs()
}
