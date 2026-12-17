package com.vajrajee.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val VajraDarkColorScheme = darkColorScheme(
    primary = PhysicsCyan,
    onPrimary = VoidBlack,
    secondary = ChemistryEmerald,
    onSecondary = VoidBlack,
    tertiary = MathAmber,
    onTertiary = VoidBlack,
    background = VoidBlack,
    onBackground = PrimaryText,
    surface = ObsidianCard,
    onSurface = PrimaryText,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = MutedText,
    outline = SubtleBorder,
    error = AlertCrimson,
    onError = PrimaryText
)

@Composable
fun VajraJEETheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            window?.let {
                it.statusBarColor = VoidBlack.toArgb()
                it.navigationBarColor = VoidBlack.toArgb()
                WindowCompat.getInsetsController(it, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = VajraDarkColorScheme,
        typography = VajraTypography,
        content = content
    )
}
