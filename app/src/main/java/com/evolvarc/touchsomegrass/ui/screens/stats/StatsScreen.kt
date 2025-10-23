package com.evolvarc.touchsomegrass.ui.screens.stats

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.evolvarc.touchsomegrass.ui.components.AnimatedStatCard
import com.evolvarc.touchsomegrass.ui.components.FadeInContent
import com.evolvarc.touchsomegrass.utils.DateTimeUtils
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottomAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStartAxis
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.common.component.rememberShapeComponent
import com.patrykandpatrick.vico.compose.common.of
import com.patrykandpatrick.vico.compose.common.shader.color
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.patrykandpatrick.vico.core.common.shader.DynamicShader
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    navController: NavController,
    viewModel: StatsViewModel = hiltViewModel()
) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val todayStats by viewModel.todayStats.collectAsState()
    val weekStats by viewModel.weekStats.collectAsState()
    val monthStats by viewModel.monthStats.collectAsState()
    val allTimeStats by viewModel.allTimeStats.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📊 Stats Dashboard") },
                actions = {
                    // Animated Share Button
                    var sharePressed by remember { mutableStateOf(false) }
                    val shareScale by animateFloatAsState(
                        targetValue = if (sharePressed) 0.85f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "share_scale"
                    )
                    
                    IconButton(
                        onClick = { /* TODO: Share stats as image */ },
                        modifier = Modifier.scale(shareScale),
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                            .also {
                                LaunchedEffect(it) {
                                    it.interactions.collect { interaction ->
                                        when (interaction) {
                                            is androidx.compose.foundation.interaction.PressInteraction.Press -> sharePressed = true
                                            is androidx.compose.foundation.interaction.PressInteraction.Release -> sharePressed = false
                                            is androidx.compose.foundation.interaction.PressInteraction.Cancel -> sharePressed = false
                                        }
                                    }
                                }
                            }
                    ) {
                        Icon(Icons.Default.Share, "Share Stats")
                    }
                    
                    // Animated Refresh Button
                    var refreshPressed by remember { mutableStateOf(false) }
                    val refreshScale by animateFloatAsState(
                        targetValue = if (refreshPressed) 0.85f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "refresh_scale"
                    )
                    
                    IconButton(
                        onClick = { viewModel.refreshStats() },
                        modifier = Modifier.scale(refreshScale),
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                            .also {
                                LaunchedEffect(it) {
                                    it.interactions.collect { interaction ->
                                        when (interaction) {
                                            is androidx.compose.foundation.interaction.PressInteraction.Press -> refreshPressed = true
                                            is androidx.compose.foundation.interaction.PressInteraction.Release -> refreshPressed = false
                                            is androidx.compose.foundation.interaction.PressInteraction.Cancel -> refreshPressed = false
                                        }
                                    }
                                }
                            }
                    ) {
                        Icon(Icons.Default.Refresh, "Refresh")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Tab Row
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    text = { Text("Today") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    text = { Text("Week") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { viewModel.selectTab(2) },
                    text = { Text("Month") }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { viewModel.selectTab(3) },
                    text = { Text("All Time") }
                )
            }
            
            // Content
            when (selectedTab) {
                0 -> TodayTab(todayStats)
                1 -> WeekTab(weekStats)
                2 -> MonthTab(monthStats)
                3 -> AllTimeTab(allTimeStats)
            }
        }
    }
}

@Composable
fun TodayTab(stats: TodayStatsData) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Total time card
        item {
            StatCard(
                emoji = "📱",
                title = "Total Screen Time",
                value = DateTimeUtils.formatDuration(stats.totalUsageMillis),
                subtitle = "Reels: ${DateTimeUtils.formatDuration(stats.reelsUsageMillis)}"
            )
        }
        
        // Quick stats row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickStatCard(
                    emoji = "🌱",
                    label = "Grass Touches",
                    value = stats.grassTouches.toString(),
                    modifier = Modifier.weight(1f)
                )
                QuickStatCard(
                    emoji = "💀",
                    label = "Violations",
                    value = stats.violations.toString(),
                    modifier = Modifier.weight(1f),
                    isNegative = stats.violations > 0
                )
            }
        }
        
        // App breakdown
        item {
            Text(
                text = "App Breakdown",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        
        if (stats.appBreakdown.isEmpty()) {
            item {
                EmptyStateCard(
                    emoji = "🤷",
                    message = "No app usage tracked today.\nInstall some reels apps and start doom scrolling!"
                )
            }
        } else {
            items(stats.appBreakdown) { app ->
                AppUsageCard(app, stats.totalUsageMillis)
            }
        }
    }
}

@Composable
fun WeekTab(stats: WeekStatsData) {
    val modelProducer = remember { CartesianChartModelProducer.build() }
    
    LaunchedEffect(stats.dailyData) {
        if (stats.dailyData.isNotEmpty()) {
            val hours = stats.dailyData.map { 
                it.totalMillis.toFloat() / (1000 * 60 * 60) 
            }
            modelProducer.tryRunTransaction {
                lineSeries { series(hours) }
            }
        }
    }
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Weekly totals
        item {
            StatCard(
                emoji = "📅",
                title = "This Week",
                value = DateTimeUtils.formatDuration(stats.weekTotal),
                subtitle = "Daily Average: ${DateTimeUtils.formatDuration(stats.weekAverage)}"
            )
        }
        
        // Grass touches
        item {
            QuickStatCard(
                emoji = "🌱",
                label = "Grass Touches This Week",
                value = stats.grassTouches.toString(),
                modifier = Modifier.fillMaxWidth()
            )
        }
        
        // Line chart
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Daily Usage Trend 📈",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    if (stats.dailyData.isNotEmpty()) {
                        CartesianChartHost(
                            chart = rememberCartesianChart(
                                rememberLineCartesianLayer(
                                    lines = listOf(
                                        rememberLineComponent(
                                            color = MaterialTheme.colorScheme.primary,
                                            thickness = 3.dp
                                        )
                                    )
                                ),
                                startAxis = rememberStartAxis(
                                    title = "Hours"
                                ),
                                bottomAxis = rememberBottomAxis(
                                    title = "Days",
                                    valueFormatter = { value, _, _ ->
                                        val index = value.toInt()
                                        if (index in stats.dailyData.indices) {
                                            val sdf = SimpleDateFormat("EEE", Locale.getDefault())
                                            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                                .parse(stats.dailyData[index].date)
                                            date?.let { sdf.format(it) } ?: ""
                                        } else ""
                                    }
                                )
                            ),
                            modelProducer = modelProducer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                        )
                    } else {
                        EmptyChartPlaceholder()
                    }
                }
            }
        }
        
        // Daily breakdown list
        item {
            Text(
                text = "Daily Breakdown",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        
        items(stats.dailyData) { day ->
            DailyUsageBar(day, stats.dailyData.maxOfOrNull { it.totalMillis } ?: 1L)
        }
    }
}

@Composable
fun rememberTextComponent(
    color: Color,
    margins: com.patrykandpatrick.vico.core.common.Dimensions
) = rememberShapeComponent(
    color = color
)

@Composable
fun MonthTab(stats: MonthStatsData) {
    val modelProducer = remember { CartesianChartModelProducer.build() }
    
    LaunchedEffect(stats.weeklyData) {
        if (stats.weeklyData.isNotEmpty()) {
            val hours = stats.weeklyData.map { 
                it.totalMillis.toFloat() / (1000 * 60 * 60) 
            }
            modelProducer.tryRunTransaction {
                columnSeries { series(hours) }
            }
        }
    }
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Monthly total
        item {
            StatCard(
                emoji = "📆",
                title = "This Month",
                value = DateTimeUtils.formatDuration(stats.monthTotal),
                subtitle = "${stats.grassTouches} grass touches"
            )
        }
        
        // Bar chart
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Weekly Totals 📊",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    if (stats.weeklyData.isNotEmpty()) {
                        CartesianChartHost(
                            chart = rememberCartesianChart(
                                rememberColumnCartesianLayer(
                                    columns = listOf(
                                        rememberLineComponent(
                                            color = MaterialTheme.colorScheme.primary,
                                            thickness = 16.dp,
                                            shape = com.patrykandpatrick.vico.core.common.shape.Shape.rounded(
                                                topLeftPercent = 40,
                                                topRightPercent = 40
                                            )
                                        )
                                    )
                                ),
                                startAxis = rememberStartAxis(
                                    title = "Hours"
                                ),
                                bottomAxis = rememberBottomAxis(
                                    title = "Weeks",
                                    valueFormatter = { value, _, _ ->
                                        val index = value.toInt()
                                        if (index in stats.weeklyData.indices) {
                                            "W${stats.weeklyData[index].weekNumber}"
                                        } else ""
                                    }
                                )
                            ),
                            modelProducer = modelProducer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                        )
                    } else {
                        EmptyChartPlaceholder()
                    }
                }
            }
        }
        
        // Weekly breakdown
        item {
            Text(
                text = "Weekly Breakdown",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        
        items(stats.weeklyData) { week ->
            WeeklyUsageCard(week)
        }
    }
}

@Composable
fun AllTimeTab(stats: AllTimeStatsData) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Before/After comparison
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (stats.reductionPercentage > 0) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    }
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Before vs After",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "First Week",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = DateTimeUtils.formatDuration(stats.firstWeekAverage),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "per day",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Last Week",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = DateTimeUtils.formatDuration(stats.lastWeekAverage),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "per day",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = if (stats.reductionPercentage >= 0) {
                            "📉 ${stats.reductionPercentage}% reduction"
                        } else {
                            "📈 ${-stats.reductionPercentage}% increase (oof)"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        
        // All-time stats
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickStatCard(
                    emoji = "🌱",
                    label = "Total Grass Touches",
                    value = stats.totalGrassTouches.toString(),
                    modifier = Modifier.weight(1f)
                )
                QuickStatCard(
                    emoji = "🔥",
                    label = "Longest Streak",
                    value = "${stats.longestStreak} days",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        
        // Fun comparison
        if (stats.lastWeekAverage > 0) {
            item {
                FunComparisonCard(stats.lastWeekAverage * 7)
            }
        }
    }
}

// Helper Composables
@Composable
fun StatCard(
    emoji: String,
    title: String,
    value: String,
    subtitle: String? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, style = MaterialTheme.typography.displayMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun QuickStatCard(
    emoji: String,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    isNegative: Boolean = false
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (isNegative) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AppUsageCard(app: AppUsageData, totalMillis: Long) {
    val percentage = if (totalMillis > 0) {
        (app.totalMillis.toFloat() / totalMillis * 100).toInt()
    } else {
        0
    }
    
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = DateTimeUtils.formatDuration(app.totalMillis),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                text = "$percentage%",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        LinearProgressIndicator(
            progress = percentage / 100f,
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
        )
    }
}

@Composable
fun DailyUsageBar(day: DailyUsageData, maxMillis: Long) {
    val sdf = SimpleDateFormat("EEE", Locale.getDefault())
    val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(day.date)
    val dayName = if (date != null) sdf.format(date) else day.date
    
    val progress = if (maxMillis > 0) (day.totalMillis.toFloat() / maxMillis) else 0f
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = dayName,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(50.dp)
        )
        
        Box(
            modifier = Modifier
                .weight(1f)
                .height(32.dp)
                .background(
                    MaterialTheme.colorScheme.surfaceVariant,
                    RoundedCornerShape(4.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .background(
                        MaterialTheme.colorScheme.primary,
                        RoundedCornerShape(4.dp)
                    )
            )
            Text(
                text = DateTimeUtils.formatDuration(day.totalMillis),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp)
            )
        }
    }
}

@Composable
fun WeeklyUsageCard(week: WeeklyUsageData) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Week ${week.weekNumber}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = DateTimeUtils.formatDuration(week.totalMillis),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
fun FunComparisonCard(weeklyMillis: Long) {
    val hours = weeklyMillis.toDouble() / (1000 * 60 * 60)
    val movies = (hours / 2).toInt()
    val kmWalked = (hours * 5).toInt()
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Fun Fact 💡",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "With that screen time, you could've:",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "• Watched $movies movies 🎬",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "• Walked ${kmWalked}km 🚶",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun EmptyStateCard(emoji: String, message: String) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = emoji,
                style = MaterialTheme.typography.displayMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun EmptyChartPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "📊",
                style = MaterialTheme.typography.displayMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "No data yet",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
