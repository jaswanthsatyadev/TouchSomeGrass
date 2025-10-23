package com.evolvarc.touchsomegrass.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.evolvarc.touchsomegrass.data.local.dao.*
import com.evolvarc.touchsomegrass.data.local.entity.*

@Database(
    entities = [
        UsageStatsEntity::class,
        GrassTouchEntity::class,
        UserSettingsEntity::class,
        NotificationLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TouchGrassDatabase : RoomDatabase() {
    abstract fun usageStatsDao(): UsageStatsDao
    abstract fun grassTouchDao(): GrassTouchDao
    abstract fun userSettingsDao(): UserSettingsDao
    abstract fun notificationLogDao(): NotificationLogDao
    
    companion object {
        const val DATABASE_NAME = "touch_grass_database"
    }
}
