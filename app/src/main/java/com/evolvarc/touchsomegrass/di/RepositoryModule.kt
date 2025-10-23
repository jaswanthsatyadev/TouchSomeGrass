package com.evolvarc.touchsomegrass.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.evolvarc.touchsomegrass.data.local.dao.*
import com.evolvarc.touchsomegrass.data.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "touch_grass_prefs")

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    
    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.dataStore
    }
    
    @Provides
    @Singleton
    fun provideUsageStatsRepository(
        usageStatsDao: UsageStatsDao
    ): UsageStatsRepository {
        return UsageStatsRepositoryImpl(usageStatsDao)
    }
    
    @Provides
    @Singleton
    fun provideGrassTouchRepository(
        grassTouchDao: GrassTouchDao
    ): GrassTouchRepository {
        return GrassTouchRepositoryImpl(grassTouchDao)
    }
    
    @Provides
    @Singleton
    fun provideSettingsRepository(
        userSettingsDao: UserSettingsDao,
        dataStore: DataStore<Preferences>
    ): SettingsRepository {
        return SettingsRepositoryImpl(userSettingsDao, dataStore)
    }
    
    @Provides
    @Singleton
    fun provideNotificationRepository(
        notificationLogDao: NotificationLogDao
    ): NotificationRepository {
        return NotificationRepositoryImpl(notificationLogDao)
    }
}
