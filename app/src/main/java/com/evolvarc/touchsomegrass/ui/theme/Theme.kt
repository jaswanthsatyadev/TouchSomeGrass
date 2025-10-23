package com.evolvarc.touchsomegrass.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = GrassGreenLight,
    onPrimary = OnPrimaryLight,
    primaryContainer = GrassGreenDark,
    onPrimaryContainer = GrassGreenLight,
    
    secondary = SkyBlueLight,
    onSecondary = OnSecondaryLight,
    secondaryContainer = SkyBlueDark,
    onSecondaryContainer = SkyBlueLight,
    
    tertiary = AccentPinkLight,
    onTertiary = OnPrimaryLight,
    tertiaryContainer = AccentPinkDark,
    onTertiaryContainer = AccentPinkLight,
    
    error = ErrorRedLight,
    onError = OnPrimaryLight,
    errorContainer = ErrorRedContainer,
    onErrorContainer = ErrorRed,
    
    background = BackgroundDark,
    onBackground = OnPrimaryLight,
    
    surface = SurfaceDark,
    onSurface = OnPrimaryLight,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnPrimaryLight
)

private val LightColorScheme = lightColorScheme(
    primary = GrassGreen,
    onPrimary = OnPrimaryLight,
    primaryContainer = GrassGreenContainer,
    onPrimaryContainer = GrassGreenDark,
    
    secondary = SkyBlue,
    onSecondary = OnSecondaryLight,
    secondaryContainer = SkyBlueContainer,
    onSecondaryContainer = SkyBlueDark,
    
    tertiary = AccentPink,
    onTertiary = OnPrimaryLight,
    tertiaryContainer = AccentPinkContainer,
    onTertiaryContainer = AccentPinkDark,
    
    error = ErrorRed,
    onError = OnPrimaryLight,
    errorContainer = ErrorRedContainer,
    onErrorContainer = ErrorRed,
    
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    
    // Outline colors
    outline = OnSurfaceVariantLight,
    outlineVariant = SurfaceVariantLight
)

@Composable
fun TouchSomeGrassTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is DISABLED - we want our custom green theme
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}