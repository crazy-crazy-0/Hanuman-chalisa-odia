package com.hanumanchalisa.odia.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = SaffronDeep,
    onPrimary = Color.White,
    primaryContainer = SaffronSoft,
    onPrimaryContainer = SaffronInk,
    secondary = GoldDeep,
    onSecondary = Color.White,
    secondaryContainer = SaffronSoft,
    onSecondaryContainer = SaffronInk,
    background = CreamPaper,
    onBackground = InkBrown,
    surface = CreamPaper,
    onSurface = InkBrown,
    surfaceVariant = CreamSurface,
    onSurfaceVariant = InkMuted,
    surfaceContainer = CreamSurface,
    outline = OutlineWarm,
    outlineVariant = OutlineWarm,
)

private val DarkColors = darkColorScheme(
    primary = SaffronLight,
    onPrimary = SaffronInk,
    primaryContainer = SaffronContainerDark,
    onPrimaryContainer = OnSaffronContainerDark,
    secondary = SaffronLight,
    onSecondary = SaffronInk,
    secondaryContainer = SaffronContainerDark,
    onSecondaryContainer = OnSaffronContainerDark,
    background = NightPaper,
    onBackground = NightInk,
    surface = NightPaper,
    onSurface = NightInk,
    surfaceVariant = NightSurface,
    onSurfaceVariant = NightMuted,
    surfaceContainer = NightSurface,
    outline = NightOutline,
    outlineVariant = NightOutline,
)

@Composable
fun HanumanChalisaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = ChalisaTypography,
        content = content,
    )
}
