package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ScamtorciiDarkColorScheme = darkColorScheme(
    primary = GoldVipPrimary,
    onPrimary = ObsidianBackground,
    primaryContainer = GoldVipSecondary,
    onPrimaryContainer = ObsidianBackground,
    secondary = CyberCyan,
    onSecondary = ObsidianBackground,
    background = ObsidianBackground,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = ObsidianCardBorder,
    error = EmergencyRed,
    onError = TextPrimary
)

@Composable
fun ScamtorciiProTheme(
    darkTheme: Boolean = true, // Default to sleek 3D dark theme
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ScamtorciiDarkColorScheme,
        typography = Typography,
        content = content
    )
}
