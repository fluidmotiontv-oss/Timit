package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val GuardianDarkColorScheme = darkColorScheme(
    primary = CyberCyan,
    onPrimary = DarkVoid,
    primaryContainer = CyberCyanDark,
    onPrimaryContainer = CyberCyan,
    secondary = AmberGold,
    onSecondary = DarkVoid,
    secondaryContainer = AmberGoldDark,
    onSecondaryContainer = AmberGold,
    tertiary = ElectricViolet,
    onTertiary = DarkVoid,
    background = DarkVoid,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = CrimsonAlert,
    onError = DarkVoid
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force high-fidelity Cyber Guardian dark palette
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = DarkVoid.toArgb()
                window.navigationBarColor = DarkVoid.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = GuardianDarkColorScheme,
        typography = Typography,
        content = content
    )
}
