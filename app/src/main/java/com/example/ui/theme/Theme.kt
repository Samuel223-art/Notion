package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = ElectricGreen,
    secondary = SecondaryTeal,
    tertiary = AccentCrimson,
    background = MidnightBg,
    surface = MidnightSurface,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
    surfaceVariant = DarkAccentGray,
    onSurfaceVariant = LightGrayText
)

private val LightColorScheme = DarkColorScheme // Both light and dark use the pure-black minimalist design

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to true for premium black theme
    // Disable dynamic coloring so our polished custom colors are reliably loaded
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    // Force DarkColorScheme for the whole application to preserve the "black/green minimalist" theme!
    val colorScheme = DarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
