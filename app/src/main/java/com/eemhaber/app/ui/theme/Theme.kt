package com.eemhaber.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.eemhaber.app.data.model.ThemeMode

private val LightColors = lightColorScheme(
    primary = CircuitNavy,
    onPrimary = Color.White,
    primaryContainer = CircuitNavyContainer,
    onPrimaryContainer = OnCircuitNavyContainer,
    secondary = PcbTeal,
    onSecondary = Color.White,
    secondaryContainer = PcbTealContainer,
    onSecondaryContainer = OnPcbTealContainer,
    tertiary = SignalAmber,
    onTertiary = Color.White,
    tertiaryContainer = SignalAmberContainer,
    onTertiaryContainer = OnSignalAmberContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = Color(0xFFD9E3EE)
)

private val DarkColors = darkColorScheme(
    primary = DarkOscilloscopeBlue,
    onPrimary = Color(0xFF041D35),
    primaryContainer = DarkNavyContainer,
    onPrimaryContainer = DarkOnNavyContainer,
    secondary = DarkPcbCyan,
    onSecondary = Color(0xFF042624),
    secondaryContainer = DarkPcbContainer,
    onSecondaryContainer = DarkOnPcbContainer,
    tertiary = DarkSignalAmber,
    onTertiary = Color(0xFF3A1E02),
    tertiaryContainer = DarkAmberContainer,
    onTertiaryContainer = DarkOnAmberContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = Color(0xFF22334D)
)

@Composable
fun EemHaberTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = EemTypography,
        content = content
    )
}
