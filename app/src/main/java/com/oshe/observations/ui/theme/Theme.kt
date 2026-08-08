package com.oshe.observations.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = OshePrimary,
    onPrimary = Color.White,
    secondary = OsheAmber,
    onSecondary = Color.White,
    tertiary = OsheGreen,
    error = OsheRed,
    onError = Color.White,
    background = OsheSurfaceLight,
    surface = OsheSurfaceLight,
)

private val DarkColors = darkColorScheme(
    primary = OsheGreen,
    onPrimary = Color.Black,
    secondary = OsheAmber,
    onSecondary = Color.Black,
    tertiary = OshePrimary,
    error = OsheRed,
    onError = Color.Black,
    background = OsheSurfaceDark,
    surface = OsheSurfaceDark,
)

@Composable
fun OsheObservationsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
