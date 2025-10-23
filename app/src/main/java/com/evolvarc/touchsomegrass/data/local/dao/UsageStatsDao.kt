package com.evolvarc.touchsomegrass.data.local.dao

import androidx.room.*
import com.evolvarc.touchsomegrass.data.local.entity.UsageStatsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsageStatsDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsageStats(usageStats: UsageStatsEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllUsageStats(usageStats: List<UsageStatsEntity>)
    
    @Query("SELECT * FROM usage_stats WHERE date = :date ORDER BY startTime DESC")
    fun getUsageForDate(date: String): Flow<List<UsageStatsEntity>>
    
    @Query("SELECT * FROM usage_stats WHERE date = :date AND packageName = :packageName")
    suspend fun getUsageForAppOnDate(date: String, packageName: String): List<UsageStatsEntity>
    
    @Query("SELECT SUM(durationMillis) FROM usage_stats WHERE date = :date")
    suspend fun getTotalUsageForDate(date: String): Long?
    
    @Query("SELECT SUM(durationMillis) FROM usage_stats WHERE date = :date AND packageName = :packageName")
    suspend fun getTotalUsageForAppOnDate(date: String, packageName: String): Long?
    
    @Query("SELECT SUM(durationMillis) FROM usage_stats WHERE date = :date AND isReelsApp = 1")
    suspend fun getTotalReelsUsageForDate(date: String): Long?
    
    @Query("SELECT * FROM usage_stats WHERE date >= :startDate AND date <= :endDate ORDER BY startTime DESC")
    fun getUsageForDateRange(startDate: String, endDate: String): Flow<List<UsageStatsEntity>>
    
    @Query("SELECT date, SUM(durationMillis) as totalDuration FROM usage_stats WHERE date >= :startDate AND date <= :endDate GROUP BY date ORDER BY date ASC")
    suspend fun getDailyTotalsForRange(startDate: String, endDate: String): List<DailyTotal>
    
    @Query("DELETE FROM usage_stats WHERE date < :beforeDate")
    suspend fun deleteOldRecords(beforeDate: String)
    
    @Query("DELETE FROM usage_stats")
    suspend fun deleteAllUsageStats()
}

data class DailyTotal(
    val date: String,
    val totalDuration: Long
)
