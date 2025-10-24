package com.evolvarc.touchsomegrass.ui.screens.home

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.evolvarc.touchsomegrass.service.UsageTrackingService
import com.evolvarc.touchsomegrass.ui.components.*
import com.evolvarc.touchsomegrass.utils.DateTimeUtils
import com.evolvarc.touchsomegrass.utils.RankCalculator
import com.evolvarc.touchsomegrass.utils.RoastGenerator
import com.evolvarc.touchsomegrass.utils.UsageStatsHelper
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var hasPermission by remember { mutableStateOf(UsageStatsHelper.hasUsageStatsPermission(context)) }
    
    val lifecycleOwner = LocalLifecycleOwner.current
    
    // Re-check permission when screen becomes visible (user returns from settings)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // Re-check permission every time screen resumes
                hasPermission = UsageStatsHelper.hasUsageStatsPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🌱 Touch Some Grass") },
                actions = {
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Text("🏠", style = MaterialTheme.typography.headlineMedium) },
                    label = { Text("Home") },
                    selected = true,
                    onClick = { /* Already on home */ }
                )
                NavigationBarItem(
                    icon = { Text("📊", style = MaterialTheme.typography.headlineMedium) },
                    label = { Text("Stats") },
                    selected = false,
                    onClick = { navController.navigate("stats") }
                )
                NavigationBarItem(
                    icon = { Text("📸", style = MaterialTheme.typography.headlineMedium) },
                    label = { Text("Touch Grass") },
                    selected = false,
                    onClick = { navController.navigate("camera") }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            if (!hasPermission) {
                FadeInContent {
                    PermissionCard(context)
                }
            } else {
                if (uiState.isLoading) {
                    CircularProgressIndicator()
                } else {
                    FadeInContent {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            // Animated Rank Badge
                            AnimatedRankBadge(
                                rankEmoji = uiState.settings?.currentRank?.getEmoji() ?: "👹",
                                rankName = uiState.settings?.currentRank?.getDisplayName() ?: "Screen Goblin",
                                level = uiState.settings?.currentLevel ?: 1,
                                size = 140.dp
                            )
                            
                            // Today's Stats Card
                            StatsCard(uiState)
                            
                            // Quick Stats Grid
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                QuickStatCard(
                                    emoji = "🌱",
                                    value = uiState.todayGrassTouches.toString(),
                                    label = "Touches Today",
                                    modifier = Modifier.weight(1f)
                                )
                                
                                ShakeAnimation(trigger = uiState.todayViolations > 0) {
                                    QuickStatCard(
                                        emoji = "💀",
                                        value = uiState.todayViolations.toString(),
                                        label = "Violations",
                                        modifier = Modifier.weight(1f),
                                        isWarning = uiState.todayViolations > 0
                                    )
                                }
                            }
                            
                            // Service Control Button
                            GrassButton(
                                text = "Start Tracking Service",
                                emoji = "📡",
                                onClick = { UsageTrackingService.start(context) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PermissionCard(context: android.content.Context) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "⚠️",
                style = MaterialTheme.typography.displayMedium
            )
            Text(
                text = "Permission Required",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Text(
                text = "This app needs Usage Access permission to track your screen time and help you touch grass! 🌱\n\nAfter granting permission in Settings, come back here.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            GrassButton(
                text = "Open Settings",
                emoji = "⚙️",
                onClick = {
                    val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            )
        }
    }
}

@Composable
fun StatsCard(uiState: HomeUiState) {
    val settings = uiState.settings ?: return
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Rank and Level
            Text(
                text = "${settings.currentRank.getEmoji()} ${settings.currentRank.getDisplayName()}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            Text(
                text = "Level ${settings.currentLevel}: ${RankCalculator.getLevelName(settings.currentLevel)}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            // Level progress bar with animation
            val progress = RankCalculator.getProgressToNextLevel(settings.currentStreak)
            val nextLevel = settings.currentLevel + 1
            val nextLevelName = if (nextLevel <= 6) {
                RankCalculator.getLevelName(nextLevel)
            } else {
                "MAX LEVEL"
            }
            
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Progress to $nextLevelName",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                AnimatedProgressBar(
                    progress = progress,
                    height = 12.dp
                )
            }
            
            Divider()
            
            // Today's Stats
            Text(
                text = "📱 ${DateTimeUtils.formatDuration(uiState.todayScreenTimeMillis)}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Screen time today",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "� ${settings.currentStreak} day${if (settings.currentStreak != 1) "s" else ""} streak",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            
            Divider()
            
            // Roast Message
            val hourOfDay = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val roast = RoastGenerator.getWidgetRoast(
                uiState.todayScreenTimeMillis,
                settings.roastIntensity.name,
                hourOfDay
            )
            
            Text(
                text = roast,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )
        }
    }
}

@Composable
fun QuickStatCard(
    emoji: String,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    isWarning: Boolean = false
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (isWarning) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.primaryContainer
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = emoji,
                style = MaterialTheme.typography.displaySmall
            )
            AnimatedCounter(
                targetValue = value.toIntOrNull() ?: 0,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

