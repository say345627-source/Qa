package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
    darkColorScheme(
        primary = SecondaryGold,
        secondary = TertiaryGreen,
        tertiary = PrimaryGreen,
        background = BackgroundDark,
        surface = SurfaceDark
    )

private val LightColorScheme =
    lightColorScheme(
        primary = PrimaryGreen,
        secondary = SecondaryGold,
        tertiary = TertiaryGreen,
        background = BackgroundLight,
        surface = SurfaceLight
    )

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disabled to ensure consistent Islamic green/gold theme
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
