package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = CamScannerEmerald,
    onPrimary = Color.White,
    primaryContainer = CamScannerEmeraldContainer,
    onPrimaryContainer = Color.White,
    secondary = CamScannerEmerald,
    onSecondary = Color.White,
    tertiary = AmberVip,
    background = DarkBackground,
    onBackground = TextWhite,
    surface = DarkSurface,
    onSurface = TextWhite,
    surfaceVariant = DarkSurfaceElevated,
    outline = TextMuted
)

private val LightColorScheme = DarkColorScheme // Default to sleek CamScanner Dark theme as specified by user

@Composable
fun BanglivoScannerTheme(
    darkTheme: Boolean = true, // Force sleek Dark theme matching user's Flutter UI design
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
