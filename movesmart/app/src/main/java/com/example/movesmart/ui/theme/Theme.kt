/*
 * This file defines the core visual theme for the MoveSmart application, configuring the colour schemes and applying the typography.
 */

package com.example.movesmart.ui.theme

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * This code defines the dark mode colour palette for the application, ensuring high contrast and readability in low light.
 */
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlue,
    secondary = PrimaryGreen,
    tertiary = Pink80,
    background = AppBackground,
    surface = SurfaceWhite,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
)

/**
 * This code defines the light mode colour palette for the application, providing a clean and bright aesthetic.
 */
private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    secondary = PrimaryGreen,
    tertiary = Pink40,
    background = AppBackground,
    surface = SurfaceWhite,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
)

/**
 * This code performs the application of the custom MoveSmart theme to the UI, handling both light and dark modes.
 */
@Composable
fun MoveSmartTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // This code allows for dynamic system-driven colours on Android 12 and above
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    // This code selects the appropriate colour scheme based on the system setting and OS version
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    // This code manages the status bar appearance to match the current theme background
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // This code sets the status bar colour to match the application background
            window.statusBarColor = colorScheme.background.toArgb()
            // This code ensures the status bar icons are clearly visible against the background colour
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    // This code applies the selected colour scheme and typography to the Material Design components
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

/**
 * This code performs the creation of a vertical gradient brush using the provided colour list.
 */
fun verticalGradient(colors: List<Color>) = Brush.verticalGradient(colors)

/**
 * This code performs the creation of a linear gradient brush from the provided colour list.
 */
fun linearGradient(colors: List<Color>) = Brush.linearGradient(colors)

/**
 * This code performs the creation of a diagonal gradient brush spanning from the top-left to the bottom-right.
 */
fun diagonalGradient(colors: List<Color>) = Brush.linearGradient(
    colors = colors,
    start = androidx.compose.ui.geometry.Offset(0f, 0f),
    end = androidx.compose.ui.geometry.Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
)
