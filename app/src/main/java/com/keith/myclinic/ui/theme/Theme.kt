package com.keith.myclinic.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val ModernObsidianColorScheme = darkColorScheme(
    primary = SupabaseEmerald,
    onPrimary = ObsidianBackground,
    primaryContainer = DarkSurfaceVariant,
    onPrimaryContainer = SupabaseEmeraldBright,
    secondary = SupabaseTeal,
    onSecondary = ObsidianBackground,
    tertiary = CyberCyan,
    background = ObsidianBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = DarkSurfaceBorder,
    error = ColorConflict,
    onError = TextPrimary
)

@Composable
fun MyclinicTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = ModernObsidianColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = ObsidianBackground.toArgb()
            window.navigationBarColor = ObsidianBackground.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
