package com.pro.videodownloader.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.pro.videodownloader.presentation.navigation.Screen
import com.pro.videodownloader.presentation.navigation.bottomNavItems
import com.pro.videodownloader.ui.theme.BrandBlue
import com.pro.videodownloader.ui.theme.BrandGradient
import com.pro.videodownloader.ui.theme.BrandIndigo
import com.pro.videodownloader.ui.theme.BrandPurple

/**
 * ============================================================
 * PremiumBottomBar — Glassy animated bottom navigation
 * ============================================================
 *
 * Design:
 *  - Floating rounded card with blur + border
 *  - Each item has an animated pill indicator when selected
 *  - Icon color animates; label fades in only when selected
 *  - Purple→blue gradient glow under the active item
 */
@Composable
fun PremiumBottomBar(
    navController: NavHostController,
    currentRoute: String?
) {
    val isDark = MaterialTheme.colorScheme.background.luminanceIsDark()

    val surfaceColor = if (isDark) Color(0xFF16161F).copy(alpha = 0.92f)
    else Color(0xFFFFFFFF).copy(alpha = 0.96f)

    val borderColor = if (isDark) Color(0xFF2A2A3A) else Color(0xFFE5E7EB)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Soft gradient glow (behind bar)
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 6.dp)
                .blur(24.dp)
                .background(
                    brush = Brush.horizontalGradient(
                        listOf(
                            BrandPurple.copy(alpha = 0.25f),
                            BrandIndigo.copy(alpha = 0.15f),
                            BrandBlue.copy(alpha = 0.25f)
                        )
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
        )

        // The bar itself
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(surfaceColor)
                .border(1.dp, borderColor, RoundedCornerShape(28.dp))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            bottomNavItems.forEach { screen ->
                BottomBarItem(
                    screen = screen,
                    selected = currentRoute == screen.route,
                    onClick = {
                        if (currentRoute != screen.route) {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun BottomBarItem(
    screen: Screen,
    selected: Boolean,
    onClick: () -> Unit
) {
    val iconColor by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(220),
        label = "iconColor"
    )

    val labelAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(220),
        label = "labelAlpha"
    )

    val indicatorWidth by animateDpAsState(
        targetValue = if (selected) 96.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "indicatorWidth"
    )

    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.92f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "scale"
    )

    val interaction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .weight(1f)
            .height(56.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // Selected pill (gradient)
        if (indicatorWidth > 0.dp) {
            Box(
                modifier = Modifier
                    .width(indicatorWidth)
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(BrandGradient)
            )
        }

        Column(
            modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = screen.icon,
                contentDescription = screen.title,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )

            if (labelAlpha > 0f) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = screen.title,
                    color = iconColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.graphicsLayer { alpha = labelAlpha }
                )
            }
        }
    }
}

/**
 * Tiny helper: is this color dark enough to need a dark-mode surface?
 */
private fun Color.luminanceIsDark(): Boolean {
    val r = red * 0.299f
    val g = green * 0.587f
    val b = blue * 0.114f
    return (r + g + b) < 0.5f
}
