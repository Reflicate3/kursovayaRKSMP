package com.example.kursovaya_tours.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = AccentYellowDark,
    onPrimary = Color(0xFF1F1A0A),
    primaryContainer = AccentYellowContainerDark,
    onPrimaryContainer = Color(0xFFFFEAB4),
    secondary = Color(0xFFB7A98A),
    onSecondary = Color(0xFF1F1A0A),
    background = AppBackgroundDark,
    onBackground = AppOnSurfaceDark,
    surface = AppSurfaceDark,
    onSurface = AppOnSurfaceDark,
    surfaceVariant = Color(0xFF242424),
    onSurfaceVariant = Color(0xFFD8D8D8),
    outline = AppOutlineDark,
    outlineVariant = AppOutlineDark,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

private val LightColorScheme = lightColorScheme(
    primary = AccentYellowLight,
    onPrimary = Color(0xFF161304),
    primaryContainer = AccentYellowContainerLight,
    onPrimaryContainer = Color(0xFF211A00),
    secondary = Color(0xFF746547),
    onSecondary = Color(0xFFFFFFFF),
    background = AppBackgroundLight,
    onBackground = AppOnSurfaceLight,
    surface = AppSurfaceLight,
    onSurface = AppOnSurfaceLight,
    surfaceVariant = AppSurfaceLight,
    onSurfaceVariant = Color(0xFF2B2B2B),
    outline = AppOutlineLight,
    outlineVariant = AppOutlineLight,
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF)
)

@Composable
fun Kursovaya_toursTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
