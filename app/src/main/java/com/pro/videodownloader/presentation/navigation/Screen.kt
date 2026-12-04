package com.pro.videodownloader.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * ============================================================
 * Screen.kt — Navigation routes + bottom nav metadata
 * ============================================================
 */
sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    // Bottom nav items
    data object Home : Screen(
        route = "home",
        title = "Home",
        icon = Icons.Filled.Home
    )
    data object Downloads : Screen(
        route = "downloads",
        title = "Downloads",
        icon = Icons.Filled.SwapVert
    )
    data object Player : Screen(
        route = "player",
        title = "Player",
        icon = Icons.Filled.PlayCircle
    )
    data object Settings : Screen(
        route = "settings",
        title = "Settings",
        icon = Icons.Filled.Settings
    )

    // Detail screens (not shown in bottom nav)
    data object Analysis : Screen(
        route = "analysis",
        title = "Analysis",
        icon = Icons.Filled.Home
    )
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.Downloads,
    Screen.Player,
    Screen.Settings
)
