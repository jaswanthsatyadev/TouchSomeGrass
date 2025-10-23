package com.evolvarc.touchsomegrass.di

import android.content.Context
import androidx.room.Room
import com.evolvarc.touchsomegrass.data.local.TouchGrassDatabase
import com.evolvarc.touchsomegrass.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideTouchGrassDatabase(
        @ApplicationContext context: Context
    ): TouchGrassDatabase {
        return Room.databaseBuilder(
            context,
            TouchGrassDatabase::class.java,
            TouchGrassDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration() // For development
            .build()
    }
    
    @Provides
    @Singleton
    fun provideUsageStatsDao(database: TouchGrassDatabase): UsageStatsDao {
        return database.usageStatsDao()
    }
    
    @Provides
    @Singleton
    fun provideGrassTouchDao(database: TouchGrassDatabase): GrassTouchDao {
        return database.grassTouchDao()
    }
    
    @Provides
    @Singleton
    fun provideUserSettingsDao(database: TouchGrassDatabase): UserSettingsDao {
        return database.userSettingsDao()
    }
    
    @Provides
    @Singleton
    fun provideNotificationLogDao(database: TouchGrassDatabase): NotificationLogDao {
        return database.notificationLogDao()
    }
}
