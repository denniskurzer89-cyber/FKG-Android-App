package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val FktDarkColorScheme = darkColorScheme(
    primary = QuantumCyan,
    onPrimary = CosmicBlack,
    primaryContainer = QuantumCyanContainer,
    onPrimaryContainer = QuantumCyanLight,
    secondary = ResonanceGreen,
    onSecondary = CosmicBlack,
    secondaryContainer = ResonanceGreenContainer,
    onSecondaryContainer = ResonanceGreenLight,
    tertiary = FleroviumAmber,
    onTertiary = CosmicBlack,
    tertiaryContainer = FleroviumAmberContainer,
    onTertiaryContainer = FleroviumAmberLight,
    error = MetricSingularityRed,
    onError = CosmicBlack,
    errorContainer = MetricSingularityContainer,
    background = CosmicBlack,
    onBackground = ContinuumTextPrimary,
    surface = BulkPlenumDark,
    onSurface = ContinuumTextPrimary,
    surfaceVariant = MembraneSurface,
    onSurfaceVariant = ContinuumTextSecondary,
    outline = MetricBorder
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = FktDarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = CosmicBlack.toArgb()
                window.navigationBarColor = CosmicBlack.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FktTypography,
        content = content
    )
}
