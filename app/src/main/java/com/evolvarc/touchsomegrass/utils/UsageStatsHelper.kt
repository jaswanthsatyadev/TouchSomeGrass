package com.evolvarc.touchsomegrass.utils

import android.app.AppOpsManager
import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.os.Process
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
     * Uses both AppOpsManager and actual query to verify permission
     */
    fun hasUsageStatsPermission(context: Context): Boolean {
        return try {
            // Method 1: Check using AppOpsManager (most reliable)
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
            if (appOps != null) {
                val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    appOps.unsafeCheckOpNoThrow(
                        AppOpsManager.OPSTR_GET_USAGE_STATS,
                        Process.myUid(),
                        context.packageName
                    )
                } else {
                    @Suppress("DEPRECATION")
                    appOps.checkOpNoThrow(
                        AppOpsManager.OPSTR_GET_USAGE_STATS,
                        Process.myUid(),
                        context.packageName
                    )
                }
                
                if (mode == AppOpsManager.MODE_ALLOWED) {
                    return true
                }
            }
            
            // Method 2: Try to actually query usage stats as fallback
            val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            if (usageStatsManager != null) {
                val endTime = System.currentTimeMillis()
                val startTime = endTime - (1000 * 60 * 60 * 24) // Last 24 hours
                
                val usageStats = usageStatsManager.queryUsageStats(
                    UsageStatsManager.INTERVAL_DAILY,
                    startTime,
                    endTime
                )
                
                // If we get a non-null result (even if empty), permission is granted
                return usageStats != null
            }
            
            false
        } catch (e: Exception) {
            false
        }
    }
}
