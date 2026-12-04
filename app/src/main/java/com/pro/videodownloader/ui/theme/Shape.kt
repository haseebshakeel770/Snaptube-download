package com.pro.videodownloader.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * ============================================================
 * Shape.kt — Rounded corners for a premium, friendly UI
 * ============================================================
 *
 * Material 3 shape scale. Larger components use larger radii.
 * This is what gives cards/buttons their "soft premium" feel.
 */
val AppShapes = Shapes(
    // ---------------- EXTRA SMALL ----------------
    extraSmall = RoundedCornerShape(6.dp),

    // ---------------- SMALL ----------------
    small = RoundedCornerShape(10.dp),

    // ---------------- MEDIUM ----------------
    medium = RoundedCornerShape(16.dp),

    // ---------------- LARGE ----------------
    large = RoundedCornerShape(22.dp),

    // ---------------- EXTRA LARGE ----------------
    extraLarge = RoundedCornerShape(28.dp)
)

// ============================================================
// CUSTOM SHAPES (used directly in composables)
// ============================================================
val CardShape = RoundedCornerShape(20.dp)
val ButtonShape = RoundedCornerShape(16.dp)
val InputShape = RoundedCornerShape(18.dp)
val BottomSheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
val PillShape = RoundedCornerShape(50)
val Circle = CircleShape
val ThumbnailShape = RoundedCornerShape(14.dp)
val BadgeShape = RoundedCornerShape(8.dp)
