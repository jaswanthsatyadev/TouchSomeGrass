package com.evolvarc.touchsomegrass.utils

import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import com.evolvarc.touchsomegrass.data.local.entity.UsageStatsEntity
import java.util.Calendar

/**
 * Helper to query UsageStatsManager
 */
object UsageStatsHelper {
    
    /**
     * Get app usage for today
     */
    fun getTodayUsageStats(context: Context): List<UsageStats> {
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        
        val endTime = System.currentTimeMillis()
        val startTime = DateTimeUtils.getStartOfToday()
        
        return usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        )?.filter { it.totalTimeInForeground > 0 } ?: emptyList()
    }
    
    /**
     * Get usage for specific time range
     */
    fun getUsageStats(context: Context, startTime: Long, endTime: Long): List<UsageStats> {
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        
        return usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        )?.filter { it.totalTimeInForeground > 0 } ?: emptyList()
    }
    
    /**
     * Get usage for specific app on date
     */
    fun getAppUsageForDate(context: Context, packageName: String, date: String): Long {
        val startTime = DateTimeUtils.getStartOfDate(date)
        val endTime = startTime + Constants.Time.DAY_IN_MILLIS
        
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val usageStats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        ) ?: return 0L
        
        return usageStats
            .find { it.packageName == packageName }
            ?.totalTimeInForeground ?: 0L
    }
    
    /**
     * Get currently running app
     */
    fun getForegroundApp(context: Context): String? {
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        
        val endTime = System.currentTimeMillis()
        val startTime = endTime - 1000 // Last second
        
        val usageStats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        ) ?: return null
        
        return usageStats
            .filter { it.lastTimeUsed > 0 }
            .maxByOrNull { it.lastTimeUsed }
            ?.packageName
    }
    
    /**
     * Convert UsageStats to entity list
     */
    fun convertToEntities(usageStats: List<UsageStats>, date: String): List<UsageStatsEntity> {
        return usageStats.map { stats ->
            val appName = stats.packageName.split(".").lastOrNull()?.capitalize() ?: stats.packageName
            
            UsageStatsEntity(
                packageName = stats.packageName,
                appName = appName,
                startTime = stats.firstTimeStamp,
                endTime = stats.lastTimeStamp,
                durationMillis = stats.totalTimeInForeground,
                date = date,
                isReelsApp = false
            )
        }
    }
    
    /**
     * Check if package is in monitored list
     */
    fun isMonitoredApp(packageName: String, monitoredApps: List<String>): Boolean {
        return monitoredApps.contains(packageName)
    }
    
    /**
     * Check if usage stats permission granted
     */
    fun hasUsageStatsPermission(context: Context): Boolean {
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val endTime = System.currentTimeMillis()
        val startTime = endTime - 1000
        
        val usageStats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        )
        
        return !usageStats.isNullOrEmpty()
    }
}
