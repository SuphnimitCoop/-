package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF003300),
    primaryContainer = Color(0xFF1B5E20),
    secondary = Color(0xFFFFD54F),
    tertiary = Color(0xFF80CBC4),
    background = Color(0xFF121412),
    surface = Color(0xFF1E211E),
    surfaceVariant = Color(0xFF2B302B)
)

private val LightColorScheme = lightColorScheme(
    primary = CoopGreenDark,
    onPrimary = Color.White,
    primaryContainer = CoopGreenLight,
    onPrimaryContainer = CoopGreenDark,
    secondary = CoopGold,
    onSecondary = Color.White,
    secondaryContainer = CoopGoldLight,
    onSecondaryContainer = Color(0xFFE65100),
    tertiary = CoopTeal,
    background = BackgroundLight,
    surface = SurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    error = CoopDanger,
    errorContainer = CoopDangerLight
)

@Composable
fun SupphanimitCoopTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

