package com.evolvarc.touchsomegrass.ui.screens

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.evolvarc.touchsomegrass.ui.screens.settings.SettingsViewModel
import com.evolvarc.touchsomegrass.ui.components.FadeInContent
import com.evolvarc.touchsomegrass.ui.components.GrassButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    var showAppSelectionDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Apps Section
            item {
                FadeInContent {
                    SettingsSection(title = "📱 Monitored Apps") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "Apps to Monitor",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${settings?.monitoredApps?.size ?: 0} apps selected",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            GrassButton(
                                text = "Select Apps",
                                emoji = "📝",
                                onClick = { showAppSelectionDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
            }
            
            // Limits Section
            item {
                SettingsSection(title = "⏱️ Daily Limits") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Daily Usage Limit",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${settings?.dailyLimitMinutes ?: 60} minutes",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Slider(
                                value = (settings?.dailyLimitMinutes ?: 60).toFloat(),
                                onValueChange = { viewModel.updateDailyLimit(it.toInt()) },
                                valueRange = 30f..180f,
                                steps = 29,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("30 min", style = MaterialTheme.typography.bodySmall)
                                Text("180 min", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            
            // Roast Intensity Section
            item {
                SettingsSection(title = "🔥 Roast Intensity") {
                    RoastIntensitySelector(
                        currentIntensity = settings?.roastIntensity?.name?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "Medium",
                        onIntensitySelected = { viewModel.updateRoastIntensity(it) }
                    )
                }
            }
            
            // Notifications Section
            item {
                SettingsSection(title = "🔔 Notifications") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Reality Check Toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Reality Check Notifications",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Get reminders at 10 AM & 4 PM",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = settings?.realityCheckEnabled ?: true,
                                    onCheckedChange = { viewModel.updateRealityCheckEnabled(it) }
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Meme Notifications Toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Meme Notifications",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Random daily grass memes",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = settings?.memeNotificationsEnabled ?: true,
                                    onCheckedChange = { viewModel.updateMemeNotificationsEnabled(it) }
                                )
                            }
                        }
                    }
                }
            }
            
            // Danger Zone Section
            item {
                SettingsSection(title = "⚠️ Danger Zone") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Reset All Stats",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "This will delete all your progress, stats, and streak data.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            GrassButton(
                                text = "Reset All Data",
                                emoji = "⚠️",
                                onClick = { showResetDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                )
                            )
                        }
                    }
                }
            }
            
            // About Section
            item {
                SettingsSection(title = "ℹ️ About") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Touch Some Grass",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Version 1.0.0",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "A meme wellness app that encourages you to touch grass and reduce screen time.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
    
    // App Selection Dialog
    if (showAppSelectionDialog) {
        AppSelectionDialog(
            installedApps = installedApps,
            selectedApps = settings?.monitoredApps?.toSet() ?: emptySet(),
            onDismiss = { showAppSelectionDialog = false },
            onConfirm = { selectedApps ->
                viewModel.updateMonitoredApps(selectedApps)
                showAppSelectionDialog = false
            }
        )
    }
    
    // Reset Confirmation Dialog
    if (showResetDialog) {
        ResetStatsDialog(
            onDismiss = { showResetDialog = false },
            onConfirm = {
                viewModel.resetAllStats()
                showResetDialog = false
            }
        )
    }
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

@Composable
fun RoastIntensitySelector(
    currentIntensity: String,
    onIntensitySelected: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RoastIntensityButton(
            intensity = "Mild",
            emoji = "😊",
            isSelected = currentIntensity == "Mild",
            onClick = { onIntensitySelected("Mild") },
            modifier = Modifier.weight(1f)
        )
        RoastIntensityButton(
            intensity = "Medium",
            emoji = "😐",
            isSelected = currentIntensity == "Medium",
            onClick = { onIntensitySelected("Medium") },
            modifier = Modifier.weight(1f)
        )
        RoastIntensityButton(
            intensity = "Savage",
            emoji = "💀",
            isSelected = currentIntensity == "Savage",
            onClick = { onIntensitySelected("Savage") },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun RoastIntensityButton(
    intensity: String,
    emoji: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(100.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) 
                MaterialTheme.colorScheme.primaryContainer 
            else 
                MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 8.dp else 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = emoji,
                style = MaterialTheme.typography.displayMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = intensity,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) 
                    MaterialTheme.colorScheme.onPrimaryContainer 
                else 
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

data class AppInfo(
    val packageName: String,
    val name: String
)

@Composable
fun AppSelectionDialog(
    installedApps: List<com.evolvarc.touchsomegrass.ui.screens.settings.InstalledApp>,
    selectedApps: Set<String>,
    onDismiss: () -> Unit,
    onConfirm: (List<String>) -> Unit
) {
    var tempSelectedApps by remember { mutableStateOf(selectedApps) }
    val context = LocalContext.current
    val packageManager = context.packageManager
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Apps to Monitor") },
        text = {
            Column {
                Text(
                    text = "Choose which apps to track (minimum 1)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(400.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(installedApps) { appInfo ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    tempSelectedApps = if (appInfo.packageName in tempSelectedApps) {
                                        tempSelectedApps - appInfo.packageName
                                    } else {
                                        tempSelectedApps + appInfo.packageName
                                    }
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = appInfo.packageName in tempSelectedApps,
                                onCheckedChange = { checked ->
                                    tempSelectedApps = if (checked) {
                                        tempSelectedApps + appInfo.packageName
                                    } else {
                                        tempSelectedApps - appInfo.packageName
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = appInfo.appName,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { 
                    if (tempSelectedApps.isNotEmpty()) {
                        onConfirm(tempSelectedApps.toList())
                    }
                },
                enabled = tempSelectedApps.isNotEmpty()
            ) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ResetStatsDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(48.dp)
            )
        },
        title = { 
            Text(
                "Reset All Stats?",
                color = MaterialTheme.colorScheme.error
            ) 
        },
        text = {
            Text(
                "Are you sure you want to reset everything?\n\n" +
                "This will delete:\n" +
                "• Your current streak\n" +
                "• All grass touch records\n" +
                "• Usage statistics\n" +
                "• Notification logs\n\n" +
                "This action cannot be undone!",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text("Reset Everything")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
