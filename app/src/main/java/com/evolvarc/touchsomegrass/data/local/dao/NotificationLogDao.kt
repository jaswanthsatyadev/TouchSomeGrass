package com.evolvarc.touchsomegrass.data.local.dao

import androidx.room.*
import com.evolvarc.touchsomegrass.data.local.entity.NotificationLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationLogDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotificationLog(log: NotificationLogEntity)
    
    @Query("SELECT * FROM notification_logs ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentNotifications(limit: Int = 50): Flow<List<NotificationLogEntity>>
    
    @Query("SELECT * FROM notification_logs WHERE date = :date ORDER BY timestamp DESC")
    suspend fun getNotificationsForDate(date: String): List<NotificationLogEntity>
    
    @Query("SELECT COUNT(*) FROM notification_logs WHERE date = :date AND wasIgnored = 1")
    suspend fun getIgnoredNotificationCount(date: String): Int
    
    @Query("SELECT COUNT(*) FROM notification_logs WHERE date = :date AND notificationType = :type")
    suspend fun getNotificationCountByType(date: String, type: String): Int
    
    @Query("DELETE FROM notification_logs WHERE date < :beforeDate")
    suspend fun deleteOldLogs(beforeDate: String)
    
    @Query("DELETE FROM notification_logs")
    suspend fun deleteAllLogs()
}
