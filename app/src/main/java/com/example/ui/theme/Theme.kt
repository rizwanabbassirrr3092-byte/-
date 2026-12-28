package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LuxuryDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = DeepEmeraldBg,
    primaryContainer = GoldContainer,
    onPrimaryContainer = GoldLight,
    secondary = StatusPaid,
    onSecondary = DeepEmeraldBg,
    secondaryContainer = EmeraldSurfaceElevated,
    onSecondaryContainer = IvoryText,
    tertiary = InfoBlue,
    onTertiary = DeepNavySurface,
    tertiaryContainer = InfoBlueContainer,
    onTertiaryContainer = IvoryText,
    background = DeepEmeraldBg,
    onBackground = IvoryText,
    surface = EmeraldSurface,
    onSurface = IvoryText,
    surfaceVariant = EmeraldSurfaceElevated,
    onSurfaceVariant = SilverSageText,
    surfaceContainerLowest = DeepEmeraldBg,
    surfaceContainerLow = EmeraldSurface,
    surfaceContainer = EmeraldSurfaceElevated,
    surfaceContainerHigh = EmeraldSurfaceHigh,
    surfaceContainerHighest = DeepNavySurface,
    outline = EmeraldBorder,
    outlineVariant = GoldBorder.copy(alpha = 0.45f),
    error = StatusLate,
    onError = IvoryText,
    errorContainer = StatusLateContainer,
    onErrorContainer = StatusLate
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CommitteeTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    // Force complete Urdu Right-To-Left layout across the entire application
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = LuxuryDarkColorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
