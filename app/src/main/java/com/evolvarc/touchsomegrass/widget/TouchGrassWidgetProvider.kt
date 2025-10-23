package com.evolvarc.touchsomegrass.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.evolvarc.touchsomegrass.MainActivity
import com.evolvarc.touchsomegrass.R
import com.evolvarc.touchsomegrass.data.repository.GrassTouchRepository
import com.evolvarc.touchsomegrass.data.repository.NotificationRepository
import com.evolvarc.touchsomegrass.data.repository.SettingsRepository
import com.evolvarc.touchsomegrass.data.repository.UsageStatsRepository
import com.evolvarc.touchsomegrass.utils.DateTimeUtils
import com.evolvarc.touchsomegrass.utils.RankCalculator
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@AndroidEntryPoint
class TouchGrassWidgetProvider : AppWidgetProvider() {
    
    @Inject
    lateinit var settingsRepository: SettingsRepository
    
    @Inject
    lateinit var usageStatsRepository: UsageStatsRepository
    
    @Inject
    lateinit var grassTouchRepository: GrassTouchRepository
    
    @Inject
    lateinit var notificationRepository: NotificationRepository
    
    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // Update all widget instances
        appWidgetIds.forEach { appWidgetId ->
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }
    
    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        // Schedule hourly updates via WorkManager
        WidgetUpdateWorker.scheduleUpdate(context)
    }
    
    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        // Cancel scheduled updates
        WidgetUpdateWorker.cancelUpdate(context)
    }
    
    private fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        coroutineScope.launch {
            try {
                // Fetch widget data
                val settings = settingsRepository.getSettings().first()
                val today = com.evolvarc.touchsomegrass.utils.DateTimeUtils.getCurrentDate()
                val todayStats = usageStatsRepository.getTotalUsageForDate(today)
                val todayGrassTouches = grassTouchRepository.getGrassTouchesForDate(today).size
                val todayViolations = 0 // TODO: Implement violation tracking
                
                val rank = RankCalculator.calculateRank(todayStats)
                val level = settings?.currentLevel ?: 1
                val streak = settings?.currentStreak ?: 0
                val roastIntensity = settings?.roastIntensity ?: "MEDIUM"
                
                // Generate roast message
                val hourOfDay = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                val roast = generateWidgetRoast(todayStats, roastIntensity, hourOfDay)
                
                // Get widget size options
                val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
                val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)
                
                // Choose layout based on size
                val views = when {
                    minWidth < 200 -> RemoteViews(context.packageName, R.layout.widget_small)
                    minWidth < 300 -> RemoteViews(context.packageName, R.layout.widget_medium)
                    else -> RemoteViews(context.packageName, R.layout.widget_large)
                }
                
                // Populate widget based on layout
                when {
                    minWidth < 200 -> populateSmallWidget(views, rank, todayStats, streak)
                    minWidth < 300 -> populateMediumWidget(views, rank, level, todayStats, roast, streak, todayViolations)
                    else -> populateLargeWidget(views, rank, level, todayStats, roast, streak, todayGrassTouches, todayViolations)
                }
                
                // Set click intent to open app
                val intent = Intent(context, MainActivity::class.java)
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    0,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_rank_emoji, pendingIntent)
                
                // Update the widget
                appWidgetManager.updateAppWidget(appWidgetId, views)
                
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    private fun populateSmallWidget(
        views: RemoteViews,
        rank: String,
        screenTimeMillis: Long,
        streak: Int
    ) {
        views.setTextViewText(R.id.widget_rank_emoji, RankCalculator.getRankEmoji(rank))
        views.setTextViewText(
            R.id.widget_screen_time,
            DateTimeUtils.formatDuration(screenTimeMillis)
        )
        views.setTextViewText(R.id.widget_streak, "🔥 $streak day${if (streak != 1) "s" else ""}")
    }
    
    private fun populateMediumWidget(
        views: RemoteViews,
        rank: String,
        level: Int,
        screenTimeMillis: Long,
        roast: String,
        streak: Int,
        violations: Int
    ) {
        views.setTextViewText(R.id.widget_rank_emoji_medium, RankCalculator.getRankEmoji(rank))
        views.setTextViewText(R.id.widget_rank_name, RankCalculator.getRankDisplayName(rank))
        views.setTextViewText(R.id.widget_level, "Level $level")
        views.setTextViewText(
            R.id.widget_screen_time_medium,
            "📱 ${DateTimeUtils.formatDuration(screenTimeMillis)} today"
        )
        views.setTextViewText(R.id.widget_roast, roast)
        views.setTextViewText(R.id.widget_streak_medium, "🔥 $streak day${if (streak != 1) "s" else ""}")
        views.setTextViewText(R.id.widget_violations, "💀 $violations violation${if (violations != 1) "s" else ""}")
    }
    
    private fun populateLargeWidget(
        views: RemoteViews,
        rank: String,
        level: Int,
        screenTimeMillis: Long,
        roast: String,
        streak: Int,
        grassTouches: Int,
        violations: Int
    ) {
        val levelName = RankCalculator.getLevelName(level)
        
        views.setTextViewText(R.id.widget_rank_emoji_large, RankCalculator.getRankEmoji(rank))
        views.setTextViewText(R.id.widget_rank_name_large, RankCalculator.getRankDisplayName(rank))
        views.setTextViewText(R.id.widget_level_large, "Level $level: $levelName")
        views.setTextViewText(
            R.id.widget_screen_time_large,
            "📱 ${DateTimeUtils.formatDuration(screenTimeMillis)} screen time today"
        )
        views.setTextViewText(R.id.widget_roast_large, roast)
        views.setTextViewText(R.id.widget_streak_large, streak.toString())
        views.setTextViewText(R.id.widget_grass_touches, grassTouches.toString())
        views.setTextViewText(R.id.widget_violations_large, violations.toString())
    }
    
    private fun generateWidgetRoast(
        screenTimeMillis: Long,
        roastIntensity: String,
        hourOfDay: Int
    ): String {
        val hours = screenTimeMillis / (1000 * 60 * 60)
        val minutes = (screenTimeMillis % (1000 * 60 * 60)) / (1000 * 60)
        
        // Time of day greetings
        val timeGreeting = when (hourOfDay) {
            in 5..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            in 18..21 -> "Good evening"
            else -> "Still awake"
        }
        
        // Generate roast based on intensity and usage
        return when (roastIntensity) {
            "Mild" -> when {
                hours == 0L && minutes < 30 -> "$timeGreeting! Not bad so far. 😊"
                hours == 0L -> "$timeGreeting! ${minutes}min already. Consider a break?"
                hours < 2 -> "${hours}h ${minutes}m today. Maybe touch some grass soon? 🌱"
                hours < 4 -> "${hours}h ${minutes}m... Time for a nature break! 🚶"
                else -> "${hours}h ${minutes}m. Your eyes need a rest! 😴"
            }
            "Savage" -> when {
                hours == 0L && minutes < 30 -> "$timeGreeting. Don't ruin this rare W."
                hours == 0L -> "${minutes}min. Pathetic start to the day."
                hours < 2 -> "${hours}h ${minutes}m. Your ancestors are unimpressed."
                hours < 4 -> "${hours}h ${minutes}m. Touch grass or touch shame. 💀"
                hours < 6 -> "${hours}h ${minutes}m. GRASS. NOW. Your phone is filing for divorce."
                else -> "${hours}h ${minutes}m. Bro. BRO. This is an intervention. 🚨"
            }
            else -> when { // Medium
                hours == 0L && minutes < 30 -> "$timeGreeting! Keep it up! 🌟"
                hours == 0L -> "${minutes}min already. The clock is ticking."
                hours < 2 -> "${hours}h ${minutes}m today. Not terrible, not great."
                hours < 4 -> "${hours}h ${minutes}m. Touch grass bro. 💀"
                hours < 6 -> "${hours}h ${minutes}m. Seriously, go outside."
                else -> "${hours}h ${minutes}m. This is embarrassing. 🤦"
            }
        }
    }
    
    companion object {
        fun updateAllWidgets(context: Context) {
            val intent = Intent(context, TouchGrassWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            }
            val ids = AppWidgetManager.getInstance(context).getAppWidgetIds(
                ComponentName(context, TouchGrassWidgetProvider::class.java)
            )
            intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            context.sendBroadcast(intent)
        }
    }
}
