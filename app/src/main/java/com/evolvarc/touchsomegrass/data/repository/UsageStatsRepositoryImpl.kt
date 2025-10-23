package com.evolvarc.touchsomegrass.data.repository

import com.evolvarc.touchsomegrass.data.local.dao.DailyTotal
import com.evolvarc.touchsomegrass.data.local.dao.UsageStatsDao
import com.evolvarc.touchsomegrass.data.local.entity.UsageStatsEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UsageStatsRepositoryImpl @Inject constructor(
    private val usageStatsDao: UsageStatsDao
) : UsageStatsRepository {
    
    override suspend fun insertUsageStats(usageStats: UsageStatsEntity) {
        usageStatsDao.insertUsageStats(usageStats)
    }
    
    override suspend fun insertAllUsageStats(usageStats: List<UsageStatsEntity>) {
        usageStatsDao.insertAllUsageStats(usageStats)
    }
    
    override fun getUsageForDate(date: String): Flow<List<UsageStatsEntity>> {
        return usageStatsDao.getUsageForDate(date)
    }
    
    override suspend fun getUsageForAppOnDate(date: String, packageName: String): List<UsageStatsEntity> {
        return usageStatsDao.getUsageForAppOnDate(date, packageName)
    }
    
    override suspend fun getTotalUsageForDate(date: String): Long {
        return usageStatsDao.getTotalUsageForDate(date) ?: 0L
    }
    
    override suspend fun getTotalUsageForAppOnDate(date: String, packageName: String): Long {
        return usageStatsDao.getTotalUsageForAppOnDate(date, packageName) ?: 0L
    }
    
    override suspend fun getTotalReelsUsageForDate(date: String): Long {
        return usageStatsDao.getTotalReelsUsageForDate(date) ?: 0L
    }
    
    override suspend fun getReelsUsageForDate(date: String): Long {
        return usageStatsDao.getTotalReelsUsageForDate(date) ?: 0L
    }
    
    override fun getUsageForDateRange(startDate: String, endDate: String): Flow<List<UsageStatsEntity>> {
        return usageStatsDao.getUsageForDateRange(startDate, endDate)
    }
    
    override suspend fun getDailyTotalsForRange(startDate: String, endDate: String): List<DailyTotal> {
        return usageStatsDao.getDailyTotalsForRange(startDate, endDate)
    }
    
    override suspend fun deleteOldRecords(beforeDate: String) {
        usageStatsDao.deleteOldRecords(beforeDate)
    }
    
    override suspend fun deleteAllUsageStats() {
        usageStatsDao.deleteAllUsageStats()
    }
}
