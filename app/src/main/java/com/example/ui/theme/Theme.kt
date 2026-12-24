package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val EsportsDarkColorScheme = darkColorScheme(
    primary = NeonRed,
    onPrimary = CrispWhite,
    primaryContainer = CrimsonDeep,
    onPrimaryContainer = NeonRedBright,
    secondary = SteelSilver,
    onSecondary = ObsidianBlack,
    secondaryContainer = ElevatedCarbon,
    onSecondaryContainer = CrispWhite,
    tertiary = TacticalGreen,
    onTertiary = ObsidianBlack,
    tertiaryContainer = TacticalGreenDark,
    onTertiaryContainer = TacticalGreen,
    background = ObsidianBlack,
    onBackground = CrispWhite,
    surface = CarbonSurface,
    onSurface = CrispWhite,
    surfaceVariant = SlateSurface,
    onSurfaceVariant = SteelSilver,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = DeepVoid,
    surfaceContainer = CarbonSurface,
    surfaceContainerHigh = SlateSurface,
    surfaceContainerHighest = ElevatedCarbon,
    outline = CrimsonBorder,
    outlineVariant = SubtleBorder,
    error = ErrorCrimson,
    onError = ObsidianBlack,
    errorContainer = CrimsonDarkContainer,
    onErrorContainer = NeonRedBright
)

val EsportsShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun EsportsTeamTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = EsportsDarkColorScheme,
        typography = Typography,
        shapes = EsportsShapes,
        content = content
    )
}
