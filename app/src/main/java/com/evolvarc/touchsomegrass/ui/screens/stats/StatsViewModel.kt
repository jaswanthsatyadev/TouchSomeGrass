package com.evolvarc.touchsomegrass.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.evolvarc.touchsomegrass.data.repository.GrassTouchRepository
import com.evolvarc.touchsomegrass.data.repository.NotificationRepository
import com.evolvarc.touchsomegrass.data.repository.SettingsRepository
import com.evolvarc.touchsomegrass.data.repository.UsageStatsRepository
import com.evolvarc.touchsomegrass.utils.Constants
import com.evolvarc.touchsomegrass.utils.DateTimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val usageStatsRepository: UsageStatsRepository,
    private val grassTouchRepository: GrassTouchRepository,
    private val notificationRepository: NotificationRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()
    
    private val _todayStats = MutableStateFlow(TodayStatsData())
    val todayStats: StateFlow<TodayStatsData> = _todayStats.asStateFlow()
    
    private val _weekStats = MutableStateFlow(WeekStatsData())
    val weekStats: StateFlow<WeekStatsData> = _weekStats.asStateFlow()
    
    private val _monthStats = MutableStateFlow(MonthStatsData())
    val monthStats: StateFlow<MonthStatsData> = _monthStats.asStateFlow()
    
    private val _allTimeStats = MutableStateFlow(AllTimeStatsData())
    val allTimeStats: StateFlow<AllTimeStatsData> = _allTimeStats.asStateFlow()
    
    init {
        loadAllStats()
    }
    
    fun selectTab(index: Int) {
        _selectedTab.value = index
    }
    
    private fun loadAllStats() {
        viewModelScope.launch {
            loadTodayStats()
            loadWeekStats()
            loadMonthStats()
            loadAllTimeStats()
        }
    }
    
    private suspend fun loadTodayStats() {
        val today = DateTimeUtils.getCurrentDate()
        
        // Total usage
        val totalUsage = usageStatsRepository.getTotalUsageForDate(today)
        val reelsUsage = usageStatsRepository.getReelsUsageForDate(today)
        
        // Per-app breakdown
        val usageList = usageStatsRepository.getUsageForDate(today).first()
        val appBreakdown = usageList
            .groupBy { it.packageName }
            .map { (packageName, stats) ->
                AppUsageData(
                    packageName = packageName,
                    appName = stats.firstOrNull()?.appName ?: packageName,
                    totalMillis = stats.sumOf { it.durationMillis }
                )
            }
            .sortedByDescending { it.totalMillis }
        
        // Grass touches
        val grassTouches = grassTouchRepository.getGrassTouchCountForDate(today)
        
        // Violations
        val violations = notificationRepository.getIgnoredNotificationsForDate(today)
        
        _todayStats.value = TodayStatsData(
            totalUsageMillis = totalUsage,
            reelsUsageMillis = reelsUsage,
            appBreakdown = appBreakdown,
            grassTouches = grassTouches,
            violations = violations
        )
    }
    
    private suspend fun loadWeekStats() {
        val endDate = DateTimeUtils.getCurrentDate()
        val startDate = DateTimeUtils.getDateDaysAgo(6)
        
        // Daily totals for chart
        val dailyTotals = usageStatsRepository.getDailyTotalsForRange(startDate, endDate)
        
        val dailyData = (0..6).map { daysAgo ->
            val date = DateTimeUtils.getDateDaysAgo(6 - daysAgo)
            val total = dailyTotals.find { it.date == date }?.totalDuration ?: 0L
            DailyUsageData(
                date = date,
                totalMillis = total
            )
        }
        
        // Weekly totals
        val weekTotal = dailyData.sumOf { it.totalMillis }
        val weekAverage = weekTotal / 7
        
        // Grass touches this week
        val grassTouches = grassTouchRepository.getGrassTouchCountForRange(startDate, endDate)
        
        _weekStats.value = WeekStatsData(
            dailyData = dailyData,
            weekTotal = weekTotal,
            weekAverage = weekAverage,
            grassTouches = grassTouches
        )
    }
    
    private suspend fun loadMonthStats() {
        val endDate = DateTimeUtils.getCurrentDate()
        val startDate = DateTimeUtils.getDateDaysAgo(29)
        
        // Weekly totals for chart
        val weeklyData = (0..3).map { weekIndex ->
            val weekEndDate = DateTimeUtils.getDateDaysAgo(weekIndex * 7)
            val weekStartDate = DateTimeUtils.getDateDaysAgo((weekIndex + 1) * 7 - 1)
            
            val dailyTotals = usageStatsRepository.getDailyTotalsForRange(weekStartDate, weekEndDate)
            val weekTotal = dailyTotals.sumOf { it.totalDuration }
            
            WeeklyUsageData(
                weekNumber = 4 - weekIndex,
                startDate = weekStartDate,
                endDate = weekEndDate,
                totalMillis = weekTotal
            )
        }.reversed()
        
        // Monthly total
        val monthTotal = weeklyData.sumOf { it.totalMillis }
        
        // Grass touches this month
        val grassTouches = grassTouchRepository.getGrassTouchCountForRange(startDate, endDate)
        
        _monthStats.value = MonthStatsData(
            weeklyData = weeklyData,
            monthTotal = monthTotal,
            grassTouches = grassTouches
        )
    }
    
    private suspend fun loadAllTimeStats() {
        val settings = settingsRepository.getSettingsOnce()
        
        if (settings == null) {
            return
        }
        
        val installDate = DateTimeUtils.getDateFromTimestamp(settings.firstInstallDate)
        val today = DateTimeUtils.getCurrentDate()
        
        // Total all-time stats
        val totalGrassTouches = grassTouchRepository.getTotalGrassTouchCount()
        val longestStreak = settings.longestStreak
        val currentStreak = settings.currentStreak
        
        // Before/After comparison
        val firstWeekEnd = DateTimeUtils.getDateFromTimestamp(
            DateTimeUtils.getStartOfDate(installDate) + (7 * Constants.Time.DAY_IN_MILLIS)
        )
        
        val firstWeekDailyTotals = usageStatsRepository.getDailyTotalsForRange(installDate, firstWeekEnd)
        val firstWeekAverage = if (firstWeekDailyTotals.isNotEmpty()) {
            firstWeekDailyTotals.sumOf { it.totalDuration } / firstWeekDailyTotals.size
        } else {
            0L
        }
        
        // Last 7 days average
        val lastWeekStart = DateTimeUtils.getDateDaysAgo(6)
        val lastWeekDailyTotals = usageStatsRepository.getDailyTotalsForRange(lastWeekStart, today)
        val lastWeekAverage = if (lastWeekDailyTotals.isNotEmpty()) {
            lastWeekDailyTotals.sumOf { it.totalDuration } / lastWeekDailyTotals.size
        } else {
            0L
        }
        
        // Reduction percentage
        val reductionPercentage = if (firstWeekAverage > 0) {
            ((firstWeekAverage - lastWeekAverage).toFloat() / firstWeekAverage * 100).toInt()
        } else {
            0
        }
        
        _allTimeStats.value = AllTimeStatsData(
            totalGrassTouches = totalGrassTouches,
            longestStreak = longestStreak,
            currentStreak = currentStreak,
            firstWeekAverage = firstWeekAverage,
            lastWeekAverage = lastWeekAverage,
            reductionPercentage = reductionPercentage,
            installDate = installDate
        )
    }
    
    fun refreshStats() {
        loadAllStats()
    }
}

// Data classes
data class TodayStatsData(
    val totalUsageMillis: Long = 0L,
    val reelsUsageMillis: Long = 0L,
    val appBreakdown: List<AppUsageData> = emptyList(),
    val grassTouches: Int = 0,
    val violations: Int = 0
)

data class AppUsageData(
    val packageName: String,
    val appName: String,
    val totalMillis: Long
)

data class WeekStatsData(
    val dailyData: List<DailyUsageData> = emptyList(),
    val weekTotal: Long = 0L,
    val weekAverage: Long = 0L,
    val grassTouches: Int = 0
)

data class DailyUsageData(
    val date: String,
    val totalMillis: Long
)

data class MonthStatsData(
    val weeklyData: List<WeeklyUsageData> = emptyList(),
    val monthTotal: Long = 0L,
    val grassTouches: Int = 0
)

data class WeeklyUsageData(
    val weekNumber: Int,
    val startDate: String,
    val endDate: String,
    val totalMillis: Long
)

data class AllTimeStatsData(
    val totalGrassTouches: Int = 0,
    val longestStreak: Int = 0,
    val currentStreak: Int = 0,
    val firstWeekAverage: Long = 0L,
    val lastWeekAverage: Long = 0L,
    val reductionPercentage: Int = 0,
    val installDate: String = ""
)
