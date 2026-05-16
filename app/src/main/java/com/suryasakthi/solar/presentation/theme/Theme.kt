package com.suryasakthi.solar.presentation.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = SolarYellow,
    secondary = SolarBlackLighter,
    tertiary = SolarGreen,
    background = SolarBlack,
    surface = SolarBlackLighter,
    onPrimary = SolarBlack,
    onBackground = SolarWhite,
    onSurface = SolarWhite
)

private val LightColorScheme = lightColorScheme(
    primary = SolarYellow,
    secondary = SolarGrayLight,
    tertiary = SolarGreen,
    background = SolarWhite,
    surface = SolarGrayLight,
    onPrimary = SolarWhite,
    onBackground = SolarBlack,
    onSurface = SolarBlack
)

@Composable
fun SolarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
