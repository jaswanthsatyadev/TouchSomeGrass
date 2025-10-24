package com.evolvarc.touchsomegrass.ui.screens.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.evolvarc.touchsomegrass.ui.components.GrassButton
import com.evolvarc.touchsomegrass.ui.components.FadeInContent
import com.google.accompanist.pager.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalPagerApi::class)
@Composable
fun OnboardingScreen(
    navController: NavController,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val pagerState = rememberPagerState()
    val pages = listOf(
        OnboardingPage.Welcome,
        OnboardingPage.HowItWorks,
        OnboardingPage.Permissions,
        OnboardingPage.Setup
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Pager
            HorizontalPager(
                count = pages.size,
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                when (pages[page]) {
                    OnboardingPage.Welcome -> WelcomePage()
                    OnboardingPage.HowItWorks -> HowItWorksPage()
                    OnboardingPage.Permissions -> PermissionsPage(viewModel)
                    OnboardingPage.Setup -> SetupPage(viewModel)
                }
            }

            // Bottom section with indicator and button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Page indicator
                HorizontalPagerIndicator(
                    pagerState = pagerState,
                    activeColor = MaterialTheme.colorScheme.primary,
                    inactiveColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Navigation button
                val scope = rememberCoroutineScope()
                val buttonText = when (pagerState.currentPage) {
                    0 -> "I Need This"
                    1 -> "I Accept My Fate"
                    2 -> "Let Me In"
                    3 -> "Let's Go Touch Grass"
                    else -> "Next"
                }

                GrassButton(
                    text = buttonText,
                    onClick = {
                        if (pagerState.currentPage < pages.size - 1) {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        } else {
                            // Complete onboarding
                            viewModel.completeOnboarding()
                            navController.navigate("home") {
                                popUpTo("onboarding") { inclusive = true }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Skip button for first pages
                if (pagerState.currentPage < 2) {
                    TextButton(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(2)
                            }
                        },
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text("Skip", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomePage() {
    // Grass growing animation
    val grassScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "grass_scale"
    )

    // Pulsating glow
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    FadeInContent {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App logo with grass character
            Box(
                contentAlignment = Alignment.Center
            ) {
                // Glow effect
                Box(
                    modifier = Modifier
                        .size((200 * grassScale).dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = glowAlpha),
                            shape = CircleShape
                        )
                )

                // Main emoji
                Text(
                    text = "🌱",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = (MaterialTheme.typography.displayLarge.fontSize.value * 3f).sp
                    ),
                    modifier = Modifier.scale(grassScale)
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "Welcome to\nTouch Some Grass",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "The app that judges you\nfor being chronically online",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Text(
                    text = "\"It's not blocking, it's just very annoying\" - The Creator",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun HowItWorksPage() {
    FadeInContent {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "How It Works",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Step 1
            StepCard(
                number = 1,
                emoji = "📱",
                title = "Track Your Screen Time",
                description = "We'll watch how much time you spend on reels (with roasting)"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Step 2
            StepCard(
                number = 2,
                emoji = "🔔",
                title = "Get Annoyed by Notifications",
                description = "When you hit your limit, we spam you until you go outside"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Step 3
            StepCard(
                number = 3,
                emoji = "🌿",
                title = "Touch Grass to Continue",
                description = "Take a photo of grass to unlock another hour of scrolling"
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "💡", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "The more you ignore us, the more we judge you",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun StepCard(
    number: Int,
    emoji: String,
    title: String,
    description: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Number badge
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = emoji, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PermissionsPage(viewModel: OnboardingViewModel) {
    val permissionsState by viewModel.permissionsState.collectAsState()

    FadeInContent {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🔐 Permissions Needed",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "We need these to properly judge you:",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Usage Stats Permission
            PermissionCard(
                emoji = "📊",
                title = "Usage Stats",
                description = "To track and judge your screen time",
                granted = permissionsState.usageStatsGranted,
                onGrant = { viewModel.requestUsageStatsPermission() }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Notifications Permission
            PermissionCard(
                emoji = "🔔",
                title = "Notifications",
                description = "To send you reminders (tap Settings → Notifications → Enable)",
                granted = permissionsState.notificationsGranted,
                onGrant = { viewModel.requestNotificationPermission() }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Camera Permission
            PermissionCard(
                emoji = "📷",
                title = "Camera",
                description = "To verify grass photos (tap Permissions → Camera → Allow)",
                granted = permissionsState.cameraGranted,
                onGrant = { viewModel.requestCameraPermission() }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Accessibility Permission
            PermissionCard(
                emoji = "👁️",
                title = "Accessibility Service",
                description = "Find \"Touch Some Grass\" in the list and enable it",
                granted = permissionsState.accessibilityGranted,
                onGrant = { viewModel.requestAccessibilityPermission() }
            )
        }
    }
}

@Composable
private fun PermissionCard(
    emoji: String,
    title: String,
    description: String,
    granted: Boolean,
    onGrant: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (granted) 
                MaterialTheme.colorScheme.primaryContainer
            else 
                MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = emoji, style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (granted) {
                    Text(
                        text = "✅",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            }

            if (!granted) {
                Spacer(modifier = Modifier.height(12.dp))
                GrassButton(
                    text = "Grant Permission",
                    onClick = onGrant,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SetupPage(viewModel: OnboardingViewModel) {
    val setupState by viewModel.setupState.collectAsState()

    FadeInContent {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "⚙️ Setup",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Daily Limit Selector
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "⏱️ Daily Reels Limit",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${setupState.dailyLimitMinutes} minutes",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Slider(
                        value = setupState.dailyLimitMinutes.toFloat(),
                        onValueChange = { viewModel.updateDailyLimit(it.toInt()) },
                        valueRange = 30f..180f,
                        steps = 9,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    Text(
                        text = "30 min - 3 hours",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Roast Intensity Selector
            Text(
                text = "🔥 Choose Your Roast Intensity",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RoastIntensityButton(
                    emoji = "😊",
                    label = "Mild",
                    selected = setupState.roastIntensity == "mild",
                    onClick = { viewModel.updateRoastIntensity("mild") },
                    modifier = Modifier.weight(1f)
                )

                RoastIntensityButton(
                    emoji = "💀",
                    label = "Medium",
                    selected = setupState.roastIntensity == "medium",
                    onClick = { viewModel.updateRoastIntensity("medium") },
                    modifier = Modifier.weight(1f)
                )

                RoastIntensityButton(
                    emoji = "🔥",
                    label = "Savage",
                    selected = setupState.roastIntensity == "savage",
                    onClick = { viewModel.updateRoastIntensity("savage") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🎯 You're all set!",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "We'll monitor Instagram & Snapchat by default.\nYou can change this in settings later.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun RoastIntensityButton(
    emoji: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.05f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "roast_scale"
    )

    Card(
        onClick = onClick,
        modifier = modifier.scale(scale),
        colors = CardDefaults.cardColors(
            containerColor = if (selected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (selected) 8.dp else 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = emoji,
                style = MaterialTheme.typography.displaySmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
            )
        }
    }
}

sealed class OnboardingPage {
    object Welcome : OnboardingPage()
    object HowItWorks : OnboardingPage()
    object Permissions : OnboardingPage()
    object Setup : OnboardingPage()
}
