package com.example.portfobalance.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldSecondary,
    onPrimaryContainer = EmeraldPrimaryContainer,
    secondary = EmeraldSecondary,
    onSecondary = EmeraldOnSecondary,
    secondaryContainer = EmeraldOnSecondaryContainer,
    onSecondaryContainer = EmeraldSecondaryContainer,
    background = Color(0xFF0C1914),
    surface = Color(0xFF12231C),
    surfaceVariant = Color(0xFF1B3027),
    onBackground = Color(0xFFE5F2EC),
    onSurface = Color(0xFFE5F2EC),
    onSurfaceVariant = Color(0xFFA5BDB4),
    outline = Color(0xFF2C483B),
    error = EmeraldError,
    errorContainer = EmeraldErrorContainer,
    onErrorContainer = EmeraldOnErrorContainer
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldPrimaryContainer,
    onPrimaryContainer = EmeraldOnPrimaryContainer,
    secondary = EmeraldSecondary,
    onSecondary = EmeraldOnSecondary,
    secondaryContainer = EmeraldSecondaryContainer,
    onSecondaryContainer = EmeraldOnSecondaryContainer,
    background = EmeraldBackground,
    surface = EmeraldSurface,
    surfaceVariant = EmeraldSurfaceVariant,
    onBackground = EmeraldOnBackground,
    onSurface = EmeraldOnSurface,
    onSurfaceVariant = EmeraldOnSurfaceVariant,
    outline = EmeraldOutline,
    error = EmeraldError,
    errorContainer = EmeraldErrorContainer,
    onErrorContainer = EmeraldOnErrorContainer
)

@Composable
fun PortfoBalanceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set default dynamicColor to false so wallpaper colors don't override the emerald theme
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
