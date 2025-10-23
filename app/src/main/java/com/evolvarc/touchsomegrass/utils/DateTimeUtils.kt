package com.evolvarc.touchsomegrass.utils

import java.text.SimpleDateFormat
import java.util.*

/**
 * Date and time utility functions
 */
object DateTimeUtils {
    
    private const val DATE_FORMAT = "yyyy-MM-dd"
    private const val DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss"
    private const val DISPLAY_TIME_FORMAT = "h:mm a"
    private const val DISPLAY_DATE_FORMAT = "MMM dd, yyyy"
    
    /**
     * Get current date in yyyy-MM-dd format
     */
    fun getCurrentDate(): String {
        val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
        return sdf.format(Date())
    }
    
    /**
     * Get date from timestamp in yyyy-MM-dd format
     */
    fun getDateFromTimestamp(timestamp: Long): String {
        val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
    
    /**
     * Get date N days ago
     */
    fun getDateDaysAgo(daysAgo: Int): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -daysAgo)
        val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
        return sdf.format(calendar.time)
    }
    
    /**
     * Get start of today in milliseconds
     */
    fun getStartOfToday(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
    
    /**
     * Get end of today in milliseconds
     */
    fun getEndOfToday(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }
    
    /**
     * Get start of date
     */
    fun getStartOfDate(date: String): Long {
        val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
        val parsedDate = sdf.parse(date) ?: return 0L
        val calendar = Calendar.getInstance()
        calendar.time = parsedDate
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
    
    /**
     * Format milliseconds to human-readable duration
     * e.g., "2h 30m" or "45m"
     */
    fun formatDuration(millis: Long): String {
        val hours = millis / Constants.Time.HOUR_IN_MILLIS
        val minutes = (millis % Constants.Time.HOUR_IN_MILLIS) / Constants.Time.MINUTE_IN_MILLIS
        
        return when {
            hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
            hours > 0 -> "${hours}h"
            minutes > 0 -> "${minutes}m"
            else -> "0m"
        }
    }
    
    /**
     * Format milliseconds to hours with decimal
     * e.g., "2.5 hrs"
     */
    fun formatDurationInHours(millis: Long): String {
        val hours = millis.toDouble() / Constants.Time.HOUR_IN_MILLIS
        return String.format("%.1f hrs", hours)
    }
    
    /**
     * Format timestamp to display time
     * e.g., "10:30 AM"
     */
    fun formatDisplayTime(timestamp: Long): String {
        val sdf = SimpleDateFormat(DISPLAY_TIME_FORMAT, Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
    
    /**
     * Format date to display format
     * e.g., "Oct 23, 2025"
     */
    fun formatDisplayDate(date: String): String {
        val inputSdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
        val outputSdf = SimpleDateFormat(DISPLAY_DATE_FORMAT, Locale.getDefault())
        val parsedDate = inputSdf.parse(date) ?: return date
        return outputSdf.format(parsedDate)
    }
    
    /**
     * Check if date is today
     */
    fun isToday(date: String): Boolean {
        return date == getCurrentDate()
    }
    
    /**
     * Get days between two dates
     */
    fun getDaysBetween(startDate: String, endDate: String): Int {
        val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
        val start = sdf.parse(startDate) ?: return 0
        val end = sdf.parse(endDate) ?: return 0
        val diff = end.time - start.time
        return (diff / Constants.Time.DAY_IN_MILLIS).toInt()
    }
    
    /**
     * Get date range for last N days
     */
    fun getDateRangeForLastNDays(days: Int): Pair<String, String> {
        val endDate = getCurrentDate()
        val startDate = getDateDaysAgo(days - 1)
        return Pair(startDate, endDate)
    }
    
    /**
     * Get list of dates for last N days
     */
    fun getDateListForLastNDays(days: Int): List<String> {
        val dates = mutableListOf<String>()
        for (i in (days - 1) downTo 0) {
            dates.add(getDateDaysAgo(i))
        }
        return dates
    }
    
    /**
     * Check if it's past midnight (for streak reset)
     */
    fun isPastMidnight(lastCheckTimestamp: Long): Boolean {
        val lastCheckDate = getDateFromTimestamp(lastCheckTimestamp)
        val currentDate = getCurrentDate()
        return lastCheckDate != currentDate
    }
    
    /**
     * Get previous date in yyyy-MM-dd format
     */
    fun getPreviousDate(currentDate: String): String {
        val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
        val date = sdf.parse(currentDate) ?: return currentDate
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        return sdf.format(calendar.time)
    }
}
