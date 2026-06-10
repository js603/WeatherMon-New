package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RetroColorScheme = darkColorScheme(
    primary = RetroGreen,
    secondary = RetroYellow,
    tertiary = RetroSkyBlue,
    background = CosmicBackground,
    surface = TerminalSurface,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = OnRetroBackground,
    onSurface = OnTerminalSurface,
    surfaceVariant = TerminalBorder,
    onSurfaceVariant = OnRetroBackground
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RetroColorScheme,
        typography = Typography,
        content = content
    )
}
