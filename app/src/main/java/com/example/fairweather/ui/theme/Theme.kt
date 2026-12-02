package com.example.fairweather.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FairColorScheme = darkColorScheme(
    primary = FairAccent,
    onPrimary = FairNight,
    primaryContainer = FairNightHero,
    onPrimaryContainer = FairPaper,
    secondary = FairAccentSoft,
    onSecondary = FairNight,
    background = FairNight,
    onBackground = FairPaper,
    surface = FairNightCard,
    onSurface = FairPaper,
    surfaceVariant = FairNightHero,
    onSurfaceVariant = FairMist,
    outline = FairOutline
)

@Composable
fun FairWeatherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FairColorScheme,
        typography = FairTypography,
        content = content
    )
}
