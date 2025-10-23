package com.evolvarc.touchsomegrass.utils

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.evolvarc.touchsomegrass.domain.model.MonitoredApp

/**
 * Utility functions for app package management
 */
object AppUtils {
    
    /**
     * Get app name from package name
     */
    fun getAppName(context: Context, packageName: String): String {
        return try {
            val packageManager = context.packageManager
            val applicationInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(applicationInfo).toString()
        } catch (e: PackageManager.NameNotFoundException) {
            packageName.split(".").lastOrNull()?.capitalize() ?: packageName
        }
    }
    
    /**
     * Check if app is installed
     */
    fun isAppInstalled(context: Context, packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }
    
    /**
     * Get all installed apps
     */
    fun getInstalledApps(context: Context): List<MonitoredApp> {
        val packageManager = context.packageManager
        val installedApps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
        
        return installedApps
            .filter { it.flags and ApplicationInfo.FLAG_SYSTEM == 0 } // Non-system apps
            .map { appInfo ->
                MonitoredApp(
                    packageName = appInfo.packageName,
                    appName = packageManager.getApplicationLabel(appInfo).toString(),
                    isInstalled = true
                )
            }
            .sortedBy { it.appName }
    }
    
    /**
     * Get common social media apps
     */
    fun getCommonSocialMediaApps(context: Context): List<MonitoredApp> {
        val commonApps = listOf(
            "com.instagram.android" to "Instagram",
            "com.snapchat.android" to "Snapchat",
            "com.zhiliaoapp.musically" to "TikTok",
            "com.google.android.youtube" to "YouTube",
            "com.facebook.katana" to "Facebook",
            "com.twitter.android" to "Twitter",
            "com.reddit.frontpage" to "Reddit",
            "com.pinterest" to "Pinterest"
        )
        
        return commonApps.map { (packageName, defaultName) ->
            MonitoredApp(
                packageName = packageName,
                appName = if (isAppInstalled(context, packageName)) 
                    getAppName(context, packageName) else defaultName,
                isInstalled = isAppInstalled(context, packageName)
            )
        }
    }
    
    /**
     * Get monitored apps info
     */
    fun getMonitoredAppsInfo(context: Context, packageNames: List<String>): List<MonitoredApp> {
        return packageNames.map { packageName ->
            MonitoredApp(
                packageName = packageName,
                appName = getAppName(context, packageName),
                isInstalled = isAppInstalled(context, packageName)
            )
        }
    }
    
    /**
     * Format app display name (remove common suffixes)
     */
    fun formatAppDisplayName(appName: String): String {
        return appName
            .replace(" Lite", "")
            .replace(" Beta", "")
            .trim()
    }
}
