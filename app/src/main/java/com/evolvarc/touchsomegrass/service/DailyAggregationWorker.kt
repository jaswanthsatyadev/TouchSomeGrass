package com.evolvarc.touchsomegrass.service

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.evolvarc.touchsomegrass.data.repository.SettingsRepository
import com.evolvarc.touchsomegrass.data.repository.UsageStatsRepository
import com.evolvarc.touchsomegrass.utils.Constants
import com.evolvarc.touchsomegrass.utils.DateTimeUtils
import com.evolvarc.touchsomegrass.utils.RankCalculator
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/**
 * WorkManager tasks for daily operations
 */
@HiltWorker
class DailyAggregationWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val usageStatsRepository: UsageStatsRepository,
    private val settingsRepository: SettingsRepository
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val today = DateTimeUtils.getCurrentDate()
            val totalUsage = usageStatsRepository.getTotalUsageForDate(today)
            
            // Calculate and update rank
            val rank = RankCalculator.calculateRank(totalUsage)
            val settings = settingsRepository.getSettingsOnce()
            
            if (settings != null) {
                settingsRepository.updateLevelAndRank(
                    settings.currentLevel,
                    rank
                )
            }
            
            // Clean old records (>90 days)
            val cutoffDate = DateTimeUtils.getDateDaysAgo(Constants.Database.RETENTION_DAYS)
            usageStatsRepository.deleteOldRecords(cutoffDate)
            
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
    
    companion object {
        private const val WORK_NAME = "daily_aggregation"
        
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiresBatteryNotLow(true)
                .build()
            
            val dailyWorkRequest = PeriodicWorkRequestBuilder<DailyAggregationWorker>(
                1, TimeUnit.DAYS
            )
                .setConstraints(constraints)
                .setInitialDelay(calculateInitialDelay(), TimeUnit.MILLISECONDS)
                .build()
            
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                dailyWorkRequest
            )
        }
        
        private fun calculateInitialDelay(): Long {
            val now = System.currentTimeMillis()
            val midnight = DateTimeUtils.getStartOfToday() + Constants.Time.DAY_IN_MILLIS
            return midnight - now
        }
    }
}
