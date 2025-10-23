package com.evolvarc.touchsomegrass.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.evolvarc.touchsomegrass.data.mapper.toDomain
import com.evolvarc.touchsomegrass.data.repository.GrassTouchRepository
import com.evolvarc.touchsomegrass.data.repository.NotificationRepository
import com.evolvarc.touchsomegrass.data.repository.SettingsRepository
import com.evolvarc.touchsomegrass.data.repository.UsageStatsRepository
import com.evolvarc.touchsomegrass.domain.model.UserSettings
import com.evolvarc.touchsomegrass.utils.DateTimeUtils
import com.evolvarc.touchsomegrass.utils.RankCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val usageStatsRepository: UsageStatsRepository,
    private val grassTouchRepository: GrassTouchRepository,
    private val settingsRepository: SettingsRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    init {
        loadData()
    }
    
    private fun loadData() {
        viewModelScope.launch {
            combine(
                settingsRepository.getSettings().filterNotNull().map { it.toDomain() },
                getTodayUsageFlow(),
                getTodayGrassTouchesFlow(),
                getTodayViolationsFlow()
            ) { settings, todayUsage, grassTouches, violations ->
                HomeUiState(
                    settings = settings,
                    todayScreenTimeMillis = todayUsage,
                    todayGrassTouches = grassTouches,
                    todayViolations = violations,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
    
    private fun getTodayUsageFlow(): Flow<Long> = flow {
        val today = DateTimeUtils.getCurrentDate()
        while (true) {
            val usage = usageStatsRepository.getTotalReelsUsageForDate(today)
            emit(usage)
            kotlinx.coroutines.delay(5000) // Update every 5 seconds
        }
    }
    
    private fun getTodayGrassTouchesFlow(): Flow<Int> = flow {
        val today = DateTimeUtils.getCurrentDate()
        val count = grassTouchRepository.getGrassTouchCountForDate(today)
        emit(count)
    }
    
    private fun getTodayViolationsFlow(): Flow<Int> = flow {
        val today = DateTimeUtils.getCurrentDate()
        val count = notificationRepository.getIgnoredNotificationCount(today)
        emit(count)
    }
}

data class HomeUiState(
    val settings: UserSettings? = null,
    val todayScreenTimeMillis: Long = 0,
    val todayGrassTouches: Int = 0,
    val todayViolations: Int = 0,
    val isLoading: Boolean = true
)
