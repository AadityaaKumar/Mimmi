package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = LavenderPrimaryDark,
    secondary = LavenderSecondaryDark,
    tertiary = PinkAccentDark,
    background = DarkMidnightBg,
    surface = DarkSurfaceCard,
    onPrimary = Color(0xFF13111C),
    onSecondary = Color(0xFF13111C),
    onTertiary = Color(0xFF13111C),
    onBackground = Color(0xFFE9E5F3),
    onSurface = Color(0xFFE9E5F3),
    surfaceVariant = DarkSurfaceCardSecondary,
    onSurfaceVariant = Color(0xFFC7C2D6)
)

private val LightColorScheme = lightColorScheme(
    primary = LavenderPrimary,
    secondary = LavenderSecondary,
    tertiary = PinkAccent,
    background = SoftCreamBg,
    surface = PureCreamBg,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF241E30),
    onSurface = Color(0xFF241E30),
    surfaceVariant = SoftLavenderCard,
    onSurfaceVariant = Color(0xFF4C3E63)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
