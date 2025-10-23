package com.evolvarc.touchsomegrass.data.repository

import com.evolvarc.touchsomegrass.data.local.dao.NotificationLogDao
import com.evolvarc.touchsomegrass.data.local.entity.NotificationLogEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    private val notificationLogDao: NotificationLogDao
) : NotificationRepository {
    
    override suspend fun insertNotificationLog(log: NotificationLogEntity) {
        notificationLogDao.insertNotificationLog(log)
    }
    
    override fun getRecentNotifications(limit: Int): Flow<List<NotificationLogEntity>> {
        return notificationLogDao.getRecentNotifications(limit)
    }
    
    override suspend fun getNotificationsForDate(date: String): List<NotificationLogEntity> {
        return notificationLogDao.getNotificationsForDate(date)
    }
    
    override suspend fun getIgnoredNotificationCount(date: String): Int {
        return notificationLogDao.getIgnoredNotificationCount(date)
    }
    
    override suspend fun getIgnoredNotificationsForDate(date: String): Int {
        return notificationLogDao.getIgnoredNotificationCount(date)
    }
    
    override suspend fun getNotificationCountByType(date: String, type: String): Int {
        return notificationLogDao.getNotificationCountByType(date, type)
    }
    
    override suspend fun deleteOldLogs(beforeDate: String) {
        notificationLogDao.deleteOldLogs(beforeDate)
    }
    
    override suspend fun deleteAllLogs() {
        notificationLogDao.deleteAllLogs()
    }
}
