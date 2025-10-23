package com.evolvarc.touchsomegrass.data.repository

import com.evolvarc.touchsomegrass.data.local.dao.DailyTotal
import com.evolvarc.touchsomegrass.data.local.entity.UsageStatsEntity
import kotlinx.coroutines.flow.Flow

interface UsageStatsRepository {
    suspend fun insertUsageStats(usageStats: UsageStatsEntity)
    suspend fun insertAllUsageStats(usageStats: List<UsageStatsEntity>)
    fun getUsageForDate(date: String): Flow<List<UsageStatsEntity>>
    suspend fun getUsageForAppOnDate(date: String, packageName: String): List<UsageStatsEntity>
    suspend fun getTotalUsageForDate(date: String): Long
    suspend fun getTotalUsageForAppOnDate(date: String, packageName: String): Long
    suspend fun getTotalReelsUsageForDate(date: String): Long
    suspend fun getReelsUsageForDate(date: String): Long
    fun getUsageForDateRange(startDate: String, endDate: String): Flow<List<UsageStatsEntity>>
    suspend fun getDailyTotalsForRange(startDate: String, endDate: String): List<DailyTotal>
    suspend fun deleteOldRecords(beforeDate: String)
    suspend fun deleteAllUsageStats()
}
