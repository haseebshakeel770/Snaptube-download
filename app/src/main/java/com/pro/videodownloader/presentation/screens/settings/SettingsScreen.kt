package com.pro.videodownloader.presentation.screens.settings

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pro.videodownloader.VideoDownloaderApp
import com.pro.videodownloader.presentation.components.PremiumCard
import com.pro.videodownloader.ui.theme.BrandPurple
import com.pro.videodownloader.ui.theme.Dimens
import com.pro.videodownloader.ui.theme.Error
import com.pro.videodownloader.utils.Constants
import com.pro.videodownloader.utils.openPlayStore
import com.pro.videodownloader.utils.openUrl
import com.pro.videodownloader.utils.shareText
import kotlinx.coroutines.launch

/**
 * ============================================================
 * SettingsScreen — Appearance, Downloads, Notifications, About
 * ============================================================
 */
@Composable
fun SettingsScreen(
    themeMode: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as VideoDownloaderApp
    val scope = rememberCoroutineScope()

    // Observe settings
    val notificationsEnabled by app.settingsRepository.notificationsEnabledFlow.collectAsState(initial = true)
    val currentTheme by app.settingsRepository.themeModeFlow.collectAsState(initial = Constants.THEME_DARK)
    
    var showClearHistoryDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // ============================================================
        // HEADER
        // ============================================================
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.screenPaddingH, vertical = Dimens.spaceMD),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.width(16.dp))
                Text(
                    text = "Settings",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // ============================================================
        // APPEARANCE
        // ============================================================
        item {
            SettingsSection(title = "Appearance") {
                SettingsClickableItem(
                    icon = Icons.Filled.Palette,
                    title = "Theme",
                    subtitle = currentTheme.replaceFirstChar { it.uppercase() },
                    onClick = {
                        val nextMode = when (currentTheme) {
                            Constants.THEME_DARK -> Constants.THEME_LIGHT
                            Constants.THEME_LIGHT -> Constants.THEME_SYSTEM
                            else -> Constants.THEME_DARK
                        }
                        scope.launch { app.settingsRepository.setThemeMode(nextMode) }
                    }
                )
            }
        }

        // ============================================================
        // DOWNLOADS
        // ============================================================
        item {
            SettingsSection(title = "Downloads") {
                SettingsClickableItem(
                    icon = Icons.Filled.Storage,
                    title = "Download Location",
                    subtitle = "Movies/VideoDownloader",
                    onClick = { /* Open file picker in future */ }
                )
                SettingsClickableItem(
                    icon = Icons.Filled.Delete,
                    title = "Clear Download History",
                    subtitle = "Remove all record of downloaded files",
                    isDestructive = true,
                    onClick = { showClearHistoryDialog = true }
                )
            }
        }

        // ============================================================
        // NOTIFICATIONS
        // ============================================================
        item {
            SettingsSection(title = "Notifications") {
                SettingsSwitchItem(
                    icon = Icons.Filled.Notifications,
                    title = "Download Notifications",
                    subtitle = "Show progress & completion alerts",
                    isChecked = notificationsEnabled,
                    onCheckedChange = { 
                        scope.launch { app.settingsRepository.setNotificationsEnabled(it) }
                    }
                )
            }
        }

        // ============================================================
        // ABOUT
        // ============================================================
        item {
            SettingsSection(title = "About") {
                SettingsClickableItem(
                    icon = Icons.Filled.Info,
                    title = "Privacy Policy",
                    onClick = { context.openUrl(Constants.PRIVACY_POLICY_URL) }
                )
                SettingsClickableItem(
                    icon = Icons.Filled.Info,
                    title = "App Version",
                    subtitle = Constants.APP_VERSION,
                    showArrow = false,
                    onClick = { }
                )
                SettingsClickableItem(
                    icon = Icons.Filled.Share,
                    title = "Share App",
                    onClick = { context.shareText(Constants.PLAY_STORE_URL) }
                )
                SettingsClickableItem(
                    icon = Icons.Filled.Star,
                    title = "Rate App",
                    onClick = { context.openPlayStore() }
                )
            }
        }
    }

    // ============================================================
    // CLEAR HISTORY DIALOG
    // ============================================================
    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            title = { Text("Clear History?") },
            text = { Text("This will remove all download records from the app. Downloaded files will NOT be deleted from storage.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch { app.downloadRepository.clearAll() }
                        showClearHistoryDialog = false
                    }
                ) {
                    Text("Clear", color = Error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = Dimens.screenPaddingH, vertical = Dimens.spaceMD)) {
        Text(
            text = title.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )
        PremiumCard {
            Column {
                content()
            }
        }
    }
}

@Composable
private fun SettingsClickableItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String? = null,
    showArrow: Boolean = true,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isDestructive) Error else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (isDestructive) Error else MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (showArrow) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SettingsSwitchItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String? = null,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!isChecked) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = BrandPurple
            )
        )
    }
}
