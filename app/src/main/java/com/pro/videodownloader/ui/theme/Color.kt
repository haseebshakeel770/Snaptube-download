package com.pro.videodownloader.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * ============================================================
 * Color.kt — Premium Purple / Blue / Black palette
 * ============================================================
 *
 * Every color used in the app is defined here so the theme
 * stays consistent. Includes:
 *  - Brand colors
 *  - Dark theme tokens
 *  - Light theme tokens
 *  - Semantic colors (success, error, warning)
 *  - Download status colors
 *  - Reusable gradient brushes
 */

// ============================================================
// BRAND
// ============================================================
val BrandPurple = Color(0xFF8B5CF6)
val BrandPurpleLight = Color(0xFFA78BFA)
val BrandPurpleDark = Color(0xFF6D28D9)
val BrandBlue = Color(0xFF3B82F6)
val BrandBlueLight = Color(0xFF60A5FA)
val BrandBlueDark = Color(0xFF1D4ED8)
val BrandCyan = Color(0xFF06B6D4)
val BrandPink = Color(0xFFEC4899)
val BrandIndigo = Color(0xFF6366F1)

// ============================================================
// DARK THEME TOKENS
// ============================================================
val DarkBackground = Color(0xFF0A0A0F)
val DarkSurface = Color(0xFF12121A)
val DarkSurfaceVariant = Color(0xFF1A1A26)
val DarkSurfaceElevated = Color(0xFF22222F)
val DarkCard = Color(0xFF16161F)
val DarkCardElevated = Color(0xFF1E1E2A)
val DarkBorder = Color(0xFF2A2A3A)
val DarkDivider = Color(0xFF1F1F2E)
val DarkOnBackground = Color(0xFFF5F5FA)
val DarkOnSurface = Color(0xFFE8E8F0)
val DarkOnSurfaceVariant = Color(0xFF9CA3AF)
val DarkOnSurfaceMuted = Color(0xFF6B7280)

// ============================================================
// LIGHT THEME TOKENS
// ============================================================
val LightBackground = Color(0xFFFAFAFC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF3F4F8)
val LightSurfaceElevated = Color(0xFFFFFFFF)
val LightCard = Color(0xFFFFFFFF)
val LightCardElevated = Color(0xFFFFFFFF)
val LightBorder = Color(0xFFE5E7EB)
val LightDivider = Color(0xFFF1F2F6)
val LightOnBackground = Color(0xFF0A0A0F)
val LightOnSurface = Color(0xFF12121A)
val LightOnSurfaceVariant = Color(0xFF4B5563)
val LightOnSurfaceMuted = Color(0xFF9CA3AF)

// ============================================================
// SEMANTIC
// ============================================================
val Success = Color(0xFF10B981)
val SuccessLight = Color(0xFF34D399)
val SuccessDark = Color(0xFF059669)
val Warning = Color(0xFFF59E0B)
val WarningLight = Color(0xFFFBBF24)
val Error = Color(0xFFEF4444)
val ErrorLight = Color(0xFFF87171)
val ErrorDark = Color(0xFFDC2626)
val Info = Color(0xFF3B82F6)

// ============================================================
// DOWNLOAD STATUS
// ============================================================
val StatusPending = Color(0xFF9CA3AF)
val StatusDownloading = BrandBlue
val StatusPaused = Warning
val StatusCompleted = Success
val StatusFailed = Error
val StatusCancelled = Color(0xFF6B7280)

// ============================================================
// OVERLAYS / SCRIMS
// ============================================================
val OverlaySoft = Color(0x33000000)
val OverlayMedium = Color(0x66000000)
val OverlayStrong = Color(0x99000000)
val White10 = Color(0x1AFFFFFF)
val White20 = Color(0x33FFFFFF)
val White40 = Color(0x66FFFFFF)
val White60 = Color(0x99FFFFFF)
val Black20 = Color(0x33000000)
val Black40 = Color(0x66000000)
val Black60 = Color(0x99000000)

// ============================================================
// COMMON
// ============================================================
val PureWhite = Color(0xFFFFFFFF)
val PureBlack = Color(0xFF000000)
val Transparent = Color(0x00000000)

// ============================================================
// GRADIENT BRUSHES (premium UI touches)
// ============================================================

/** Primary brand gradient: purple → indigo → blue. */
val BrandGradient = Brush.linearGradient(
    colors = listOf(BrandPurple, BrandIndigo, BrandBlue)
)

/** Reversed brand gradient (blue → purple). */
val BrandGradientReverse = Brush.linearGradient(
    colors = listOf(BrandBlue, BrandIndigo, BrandPurple)
)

/** Soft vertical gradient for hero cards on dark bg. */
val HeroCardGradient = Brush.linearGradient(
    colors = listOf(
        BrandPurple.copy(alpha = 0.35f),
        BrandIndigo.copy(alpha = 0.25f),
        BrandBlue.copy(alpha = 0.35f)
    )
)

/** Aurora glow used behind hero text. */
val AuroraGlow = Brush.radialGradient(
    colors = listOf(
        BrandPurple.copy(alpha = 0.55f),
        BrandBlue.copy(alpha = 0.25f),
        Transparent
    )
)

/** Download progress gradient. */
val ProgressGradient = Brush.horizontalGradient(
    colors = listOf(BrandPurple, BrandIndigo, BrandBlue)
)

/** Completed badge gradient. */
val SuccessGradient = Brush.linearGradient(
    colors = listOf(SuccessLight, Success)
)

/** Failed badge gradient. */
val ErrorGradient = Brush.linearGradient(
    colors = listOf(ErrorLight, Error)
)

/** Card border gradient (subtle purple→blue at low alpha). */
val CardBorderGradient = Brush.linearGradient(
    colors = listOf(
        BrandPurple.copy(alpha = 0.45f),
        BrandBlue.copy(alpha = 0.25f),
        Transparent
    )
)

/** Audio-only accent gradient (cyan → blue). */
val AudioGradient = Brush.linearGradient(
    colors = listOf(BrandCyan, BrandBlue)
)

/** Video-only accent gradient (pink → purple). */
val VideoGradient = Brush.linearGradient(
    colors = listOf(BrandPink, BrandPurple)
)

/** Soft bottom fade over thumbnails. */
val ThumbnailFade = Brush.verticalGradient(
    colors = listOf(Transparent, Black60)
)
