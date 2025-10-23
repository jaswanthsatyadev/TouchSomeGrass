package com.evolvarc.touchsomegrass.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.evolvarc.touchsomegrass.ui.theme.GrassGreen
import com.evolvarc.touchsomegrass.ui.theme.GrassGreenDark
import com.evolvarc.touchsomegrass.ui.theme.GrassGreenLight

/**
 * Custom pill-shaped button with press animation
 * Scales down to 0.95x when pressed for tactile feedback
 */
@Composable
fun GrassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    emoji: String? = null,
    colors: ButtonColors = ButtonDefaults.buttonColors()
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "button_scale"
    )
    
    Button(
        onClick = onClick,
        modifier = modifier.scale(scale),
        enabled = enabled,
        shape = RoundedCornerShape(100.dp), // Pill shape
        colors = colors,
        interactionSource = interactionSource,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    ) {
        if (emoji != null) {
            Text(
                text = emoji,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(end = 8.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Animated stat card with emoji icon and large number
 * Card lifts (elevation increases) on press
 */
@Composable
fun AnimatedStatCard(
    emoji: String,
    title: String,
    value: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val elevation by animateDpAsState(
        targetValue = if (isPressed) 8.dp else 4.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "card_elevation"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "card_scale"
    )
    
    Card(
        modifier = modifier
            .scale(scale)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Animated emoji with bounce
            val infiniteTransition = rememberInfiniteTransition(label = "emoji_bounce")
            val bounceOffset by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = -8f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1000, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bounce"
            )
            
            Box(modifier = Modifier.offset(y = bounceOffset.dp)) {
                Text(
                    text = emoji,
                    style = MaterialTheme.typography.displayMedium
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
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

/**
 * Circular rank badge with gradient and rotation animation
 */
@Composable
fun AnimatedRankBadge(
    rankEmoji: String,
    rankName: String,
    level: Int,
    modifier: Modifier = Modifier,
    size: Dp = 120.dp
) {
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        isVisible = true
    }
    
    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "badge_scale"
    )
    
    val rotation by animateFloatAsState(
        targetValue = if (isVisible) 0f else -180f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "badge_rotation"
    )
    
    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GrassGreenLight,
                        GrassGreen,
                        GrassGreenDark
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = rankEmoji,
                style = MaterialTheme.typography.displayMedium,
                modifier = Modifier.graphicsLayer { rotationZ = rotation }
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Level $level",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Animated progress bar with gradient fill
 */
@Composable
fun AnimatedProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 12.dp,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    progressColors: List<Color> = listOf(
        GrassGreen,
        GrassGreenLight
    )
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(
            durationMillis = 1000,
            easing = FastOutSlowInEasing
        ),
        label = "progress"
    )
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .fillMaxHeight()
                .background(
                    brush = Brush.horizontalGradient(progressColors),
                    shape = RoundedCornerShape(height / 2)
                )
        )
    }
}

/**
 * Pulsating dot indicator (for notifications)
 */
@Composable
fun PulsatingDot(
    color: Color = MaterialTheme.colorScheme.error,
    size: Dp = 8.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    
    Box(
        modifier = Modifier
            .size(size)
            .scale(scale)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha))
    )
}

/**
 * Animated counter that counts up to target value
 */
@Composable
fun AnimatedCounter(
    targetValue: Int,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineLarge
) {
    var count by remember { mutableStateOf(0) }
    
    LaunchedEffect(targetValue) {
        val step = if (targetValue > 100) targetValue / 20 else 1
        while (count < targetValue) {
            count = (count + step).coerceAtMost(targetValue)
            kotlinx.coroutines.delay(30)
        }
        count = targetValue
    }
    
    Text(
        text = count.toString(),
        style = style,
        modifier = modifier
    )
}

/**
 * Shake animation for violations/errors
 */
@Composable
fun ShakeAnimation(
    trigger: Boolean,
    content: @Composable () -> Unit
) {
    var shakeOffset by remember { mutableStateOf(0f) }
    
    LaunchedEffect(trigger) {
        if (trigger) {
            val shakeValues = listOf(0f, -10f, 10f, -10f, 10f, -5f, 5f, 0f)
            shakeValues.forEach { offset ->
                shakeOffset = offset
                kotlinx.coroutines.delay(50)
            }
        }
    }
    
    Box(modifier = Modifier.offset(x = shakeOffset.dp)) {
        content()
    }
}

/**
 * Fade in animation for content
 */
@Composable
fun FadeInContent(
    visible: Boolean = true,
    durationMillis: Int = 500,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis)) +
                expandVertically(animationSpec = tween(durationMillis)),
        exit = fadeOut(animationSpec = tween(durationMillis)) +
                shrinkVertically(animationSpec = tween(durationMillis))
    ) {
        content()
    }
}

/**
 * Celebration animation with emoji burst effect
 * Shows floating emojis with scale and fade animations
 */
@Composable
fun CelebrationAnimation(
    visible: Boolean,
    emoji: String = "🎉",
    onDismiss: () -> Unit = {}
) {
    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(
            initialScale = 0.3f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
        ) + fadeIn(),
        exit = fadeOut(animationSpec = tween(500))
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Animated emoji particles
            val emojis = remember { listOf("🎉", "✨", "🌟", "💚", "🌱", "🏆", "🎊", "⭐") }
            
            Box(
                modifier = Modifier.size(300.dp),
                contentAlignment = Alignment.Center
            ) {
                // Main center emoji
                val mainScale by animateFloatAsState(
                    targetValue = if (visible) 1f else 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    label = "main_scale"
                )
                
                Text(
                    text = emoji,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = (MaterialTheme.typography.displayLarge.fontSize.value * 2f).sp
                    ),
                    modifier = Modifier.scale(mainScale)
                )
                
                // Floating emojis around the center
                emojis.forEachIndexed { index, particleEmoji ->
                    val angle = (360f / emojis.size) * index
                    val infiniteTransition = rememberInfiniteTransition(label = "particle_$index")
                    
                    val offsetY by infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = -100f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(2000 + index * 200, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "offset_y_$index"
                    )
                    
                    val alpha by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = 0f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(2000 + index * 200, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "alpha_$index"
                    )
                    
                    if (visible) {
                        Text(
                            text = particleEmoji,
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier
                                .offset(
                                    x = (kotlin.math.cos(Math.toRadians(angle.toDouble())) * 80).dp,
                                    y = ((kotlin.math.sin(Math.toRadians(angle.toDouble())) * 80) + offsetY).dp
                                )
                                .graphicsLayer { this.alpha = alpha }
                        )
                    }
                }
            }
            
            // Dismiss after animation
            LaunchedEffect(visible) {
                if (visible) {
                    kotlinx.coroutines.delay(3000)
                    onDismiss()
                }
            }
        }
    }
}

/**
 * Loading state with animated grass emoji
 */
@Composable
fun LoadingState(
    message: String = "Loading..."
) {
    val infiniteTransition = rememberInfiniteTransition(label = "loading")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "🌱",
            style = MaterialTheme.typography.displayLarge,
            modifier = Modifier.graphicsLayer { rotationZ = rotation }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Empty state with emoji and message
 */
@Composable
fun EmptyState(
    emoji: String = "🌾",
    title: String = "Nothing Here",
    message: String = "Start by touching some grass!",
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    FadeInContent {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = emoji,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = (MaterialTheme.typography.displayLarge.fontSize.value * 2f).sp
                )
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            if (actionText != null && onAction != null) {
                Spacer(modifier = Modifier.height(24.dp))
                GrassButton(
                    text = actionText,
                    onClick = onAction
                )
            }
        }
    }
}

/**
 * Error state with emoji and retry action
 */
@Composable
fun ErrorState(
    emoji: String = "💀",
    title: String = "Skill Issue",
    message: String = "Something went wrong. Try again.",
    actionText: String = "Retry",
    onRetry: () -> Unit
) {
    FadeInContent {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = emoji,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = (MaterialTheme.typography.displayLarge.fontSize.value * 2f).sp
                )
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.error
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            GrassButton(
                text = actionText,
                onClick = onRetry
            )
        }
    }
}
