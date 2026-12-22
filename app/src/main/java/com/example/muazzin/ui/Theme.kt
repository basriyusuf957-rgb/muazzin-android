package com.example.muazzin.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = MuazzinPrimary,
    onPrimary = MuazzinSurfaceLight,
    primaryContainer = MuazzinPrimarySoft,
    onPrimaryContainer = MuazzinPrimary,
    secondary = MuazzinAccent,
    background = MuazzinBgLight,
    onBackground = MuazzinTextLight,
    surface = MuazzinSurfaceLight,
    onSurface = MuazzinTextLight,
    surfaceVariant = MuazzinPrimarySoft,
    onSurfaceVariant = MuazzinMutedLight,
    outline = MuazzinBorderLight
)

private val DarkColorScheme = darkColorScheme(
    primary = MuazzinPrimaryDarkMode,
    onPrimary = MuazzinTextDark,
    primaryContainer = MuazzinPrimarySoftDark,
    onPrimaryContainer = MuazzinTextDark,
    secondary = MuazzinAccent,
    background = MuazzinBgDark,
    onBackground = MuazzinTextDark,
    surface = MuazzinSurfaceDark,
    onSurface = MuazzinTextDark,
    surfaceVariant = MuazzinPrimarySoftDark,
    onSurfaceVariant = MuazzinMutedDark,
    outline = MuazzinBorderDark
)

@Composable
fun MuazzinTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        content = content
    )
}
