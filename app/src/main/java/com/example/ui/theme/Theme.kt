package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = SafetyOrangePrimary,
    onPrimary = OnSafetyOrange,
    primaryContainer = SafetyOrangeContainer,
    onPrimaryContainer = OnSafetyOrangeContainer,
    secondary = SteelSecondary,
    onSecondary = OnSteelSecondary,
    secondaryContainer = SteelSecondaryContainer,
    onSecondaryContainer = OnSteelSecondaryContainer,
    background = ToolSteelBackground,
    onBackground = OnToolSteelBackground,
    surface = ToolSteelBackground,
    onSurface = OnToolSteelBackground,
    surfaceVariant = SurfaceContainerHighest,
    onSurfaceVariant = SteelSecondary,
    outline = OutlineColor,
    outlineVariant = OutlineVariant,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest
)

private val LightColorScheme = DarkColorScheme // Default to high-contrast dark industrial theme

@Composable
fun WorkshopProTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}

