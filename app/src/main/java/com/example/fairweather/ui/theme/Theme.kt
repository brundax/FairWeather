package com.example.fairweather.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FairColorScheme = lightColorScheme(
    primary = FairGreen700,
    onPrimary = Color.White,
    primaryContainer = FairGreen100,
    onPrimaryContainer = FairGreen900,
    secondary = FairGreen500,
    onSecondary = Color.White,
    background = FairSand,
    onBackground = FairInk,
    surface = FairCard,
    onSurface = FairInk,
    surfaceVariant = FairGreen100,
    onSurfaceVariant = FairInkSoft,
    outline = FairGreen300
)

@Composable
fun FairWeatherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FairColorScheme,
        typography = FairTypography,
        content = content
    )
}
