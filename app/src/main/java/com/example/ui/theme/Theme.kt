package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val CyberColorScheme = darkColorScheme(
    primary = CyberCyan,
    onPrimary = PrimaryNavy,
    primaryContainer = ElectricPurple,
    onPrimaryContainer = PrimaryNavy,
    secondary = SlateContainer,
    onSecondary = ElectricPurple,
    secondaryContainer = IconBadgeBg,
    onSecondaryContainer = Color.White,
    tertiary = NeonGreen,
    onTertiary = Color(0xFF00391A),
    tertiaryContainer = SlateContainer,
    onTertiaryContainer = ElectricPurple,
    background = CyberBackground,
    onBackground = TextPrimary,
    surface = CyberSurface,
    onSurface = TextPrimary,
    surfaceVariant = CyberSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = CyberBorder,
    outlineVariant = CyberBorder,
    error = NeonCrimson,
    onError = Color(0xFF601410)
)

@Composable
fun NexusMapperTheme(
    darkTheme: Boolean = true, // default always gaming dark
    content: @Composable () -> Unit
) {
    val colorScheme = CyberColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            window?.let {
                it.statusBarColor = CyberBackground.toArgb()
                it.navigationBarColor = CyberBackground.toArgb()
                WindowCompat.getInsetsController(it, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
