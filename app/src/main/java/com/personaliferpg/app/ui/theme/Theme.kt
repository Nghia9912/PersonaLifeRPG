package com.personaliferpg.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val P5DarkScheme = darkColorScheme(
    primary = P5Colors.Red,
    secondary = P5Colors.Yellow,
    tertiary = P5Colors.Gold,
    background = P5Colors.Black,
    surface = P5Colors.Surface,
    onPrimary = P5Colors.White,
    onSecondary = P5Colors.Black,
    onTertiary = P5Colors.Black,
    onBackground = P5Colors.White,
    onSurface = P5Colors.White
)

@Composable
fun PersonaLifeRpgTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = P5DarkScheme,
        typography = P5Typography,
        content = content
    )
}
