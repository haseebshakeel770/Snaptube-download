package com.pro.videodownloader.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * ============================================================
 * Theme.kt — Material 3 Theme
 * ============================================================
 *
 * Wraps the whole app in Material 3 theming.
 * Supports three modes: Dark (default), Light, System.
 *
 * The system bars (status + navigation) are automatically
 * styled to be transparent with light/dark icons matching
 * the current theme.
 */

// ============================================================
// DARK SCHEME (default — premium purple/blue/black)
// ============================================================
private val PremiumDarkColorScheme = darkColorScheme(
    primary = BrandPurple,
    onPrimary = PureWhite,
    primaryContainer = BrandPurpleDark,
    onPrimaryContainer = BrandPurpleLight,

    secondary = BrandBlue,
    onSecondary = PureWhite,
    secondaryContainer = BrandBlueDark,
    onSecondaryContainer = BrandBlueLight,

    tertiary = BrandCyan,
    onTertiary = PureBlack,
    tertiaryContainer = BrandCyan.copy(alpha = 0.3f),
    onTertiaryContainer = BrandCyan,

    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceTint = BrandPurple,
    inverseSurface = DarkOnSurface,
    inverseOnSurface = DarkSurface,
    inversePrimary = BrandPurpleDark,

    error = Error,
    onError = PureWhite,
    errorContainer = ErrorDark,
    onErrorContainer = ErrorLight,

    outline = DarkBorder,
    outlineVariant = DarkDivider,

    scrim = OverlayStrong
)

// ============================================================
// LIGHT SCHEME
// ============================================================
private val PremiumLightColorScheme = lightColorScheme(
    primary = BrandPurple,
    onPrimary = PureWhite,
    primaryContainer = BrandPurpleLight,
    onPrimaryContainer = BrandPurpleDark,

    secondary = BrandBlue,
    onSecondary = PureWhite,
    secondaryContainer = BrandBlueLight,
    onSecondaryContainer = BrandBlueDark,

    tertiary = BrandCyan,
    onTertiary = PureWhite,
    tertiaryContainer = BrandCyan.copy(alpha = 0.2f),
    onTertiaryContainer = BrandCyan,

    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceTint = BrandPurple,
    inverseSurface = LightOnSurface,
    inverseOnSurface = LightSurface,
    inversePrimary = BrandPurpleLight,

    error = Error,
    onError = PureWhite,
    errorContainer = ErrorLight,
    onErrorContainer = ErrorDark,

    outline = LightBorder,
    outlineVariant = LightDivider,

    scrim = OverlayStrong
)

// ============================================================
// THEME COMPOSABLE
// ============================================================

@Composable
fun VideoDownloaderTheme(
    themeMode: String = "dark",
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }

    val context = LocalContext.current

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        isDark -> PremiumDarkColorScheme
        else -> PremiumLightColorScheme
    }

    // Style system bars (status bar + nav bar)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.setDecorFitsSystemWindows(window, false)
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !isDark
                isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
