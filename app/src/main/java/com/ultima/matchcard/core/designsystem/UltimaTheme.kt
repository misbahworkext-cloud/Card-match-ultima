package com.ultima.matchcard.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkScheme = darkColorScheme(
    primary = UltimaColors.PurplePrimary,
    onPrimary = Color.White,
    secondary = UltimaColors.PinkAccent,
    onSecondary = Color.White,
    tertiary = UltimaColors.Amber,
    onTertiary = Color(0xFF3A2B00),
    error = UltimaColors.Error,
    background = UltimaColors.BackgroundDark,
    onBackground = UltimaColors.TextOnDark,
    surface = UltimaColors.SurfaceDark,
    onSurface = UltimaColors.TextOnDark,
    surfaceVariant = UltimaColors.SurfaceRaised,
    onSurfaceVariant = UltimaColors.TextMuted
)

private val LightScheme = lightColorScheme(
    primary = UltimaColors.PurplePrimary,
    onPrimary = Color.White,
    secondary = UltimaColors.PinkAccent,
    tertiary = UltimaColors.Amber,
    error = UltimaColors.Error,
    background = Color(0xFFF6F1FF),
    onBackground = Color(0xFF1D1440),
    surface = Color.White,
    onSurface = Color(0xFF1D1440),
    surfaceVariant = Color(0xFFE9DFFF),
    onSurfaceVariant = Color(0xFF4A3E78)
)

/**
 * The single theme used by the whole game. Screens always read colors
 * from MaterialTheme so a palette change updates every screen at once.
 */
@Composable
fun UltimaTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = UltimaTypography,
        content = content
    )
}
