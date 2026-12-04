package com.pro.videodownloader.presentation.screens.home

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pro.videodownloader.data.local.DownloadEntity
import com.pro.videodownloader.presentation.components.GradientButton
import com.pro.videodownloader.presentation.components.PremiumCard
import com.pro.videodownloader.presentation.components.SectionHeader
import com.pro.videodownloader.presentation.components.StatChip
import com.pro.videodownloader.ui.theme.AuroraGlow
import com.pro.videodownloader.ui.theme.BrandBlue
import com.pro.videodownloader.ui.theme.BrandPurple
import com.pro.videodownloader.ui.theme.Dimens
import com.pro.videodownloader.ui.theme.HeroCardGradient
import com.pro.videodownloader.utils.Constants
import com.pro.videodownloader.utils.readClipboardText

@Composable
fun HomeScreen(
    initialSharedLink: String? = null,
    onNavigateToAnalysis: (String) -> Unit,
    onNavigateToDownloads: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    var linkText by remember { mutableStateOf(initialSharedLink ?: "") }
    var clipboardSuggestion by remember { mutableStateOf<String?>(null) }

    // Auto-detect clipboard on first launch
    LaunchedEffect(Unit) {
        if (linkText.isBlank()) {
            val clip = context.readClipboardText()
            if (!clip.isNullOrBlank() && clip.startsWith("http")) {
                clipboardSuggestion = clip
            }
        }
    }

    val recentDownloads = remember {
        listOf(
            DownloadEntity(
                id = 1,
                url = "",
                fileName = "Interstellar_Trailer.mp4",
                mimeType = "video/mp4",
                fileSizeTotal = 45_000_000,
                fileSizeDownloaded = 45_000_000,
                status = DownloadEntity.STATUS_COMPLETED,
                progress = 100,
                title = "Interstellar Trailer",
                quality = "1080p"
            ),
            DownloadEntity(
                id = 2,
                url = "",
                fileName = "LoFi_Beats.mp3",
                mimeType = "audio/mp3",
                fileSizeTotal = 8_000_000,
                fileSizeDownloaded = 8_000_000,
                status = DownloadEntity.STATUS_COMPLETED,
                progress = 100,
                title = "LoFi Beats",
                quality = "audio",
                isAudioOnly = true
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // ============================================================
        // TOP BAR
        // ============================================================
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.screenPaddingH, vertical = Dimens.spaceMD),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Good Morning 👋",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Video Downloader",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(
                    onClick = onNavigateToSettings,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ============================================================
        // HERO CARD (PREMIUM GRADIENT)
        // ============================================================
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.screenPaddingH)
                    .height(200.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(HeroCardGradient)
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
            ) {
                // Aurora glow decoration
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .align(Alignment.TopEnd)
                        .background(AuroraGlow)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "PREMIUM",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.7f),
                            letterSpacing = 2.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Download your\nfavorite videos",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            lineHeight = 30.sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatChip(
                            text = "HD Quality",
                            color = Color.White,
                            modifier = Modifier.background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
                        )
                        StatChip(
                            text = "Fast Speed",
                            color = Color.White,
                            modifier = Modifier.background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(Dimens.spaceXL)) }

        // ============================================================
        // LINK INPUT
        // ============================================================
        item {
            Column(modifier = Modifier.padding(horizontal = Dimens.screenPaddingH)) {
                Text(
                    text = "Paste Video Link",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(8.dp))
                
                // Input Field
                TextField(
                    value = linkText,
                    onValueChange = { linkText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp)),
                    placeholder = { Text("https://example.com/video.mp4") },
                    leadingIcon = {
                        Icon(Icons.Outlined.Link, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                    trailingIcon = {
                        Row {
                            IconButton(onClick = {
                                val text = context.readClipboardText()
                                if (!text.isNullOrBlank()) linkText = text
                            }) {
                                Icon(Icons.Filled.ContentPaste, contentDescription = "Paste")
                            }
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    maxLines = 1
                )

                AnimatedVisibility(visible = clipboardSuggestion != null) {
                    if (clipboardSuggestion != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrandPurple.copy(alpha = 0.1f))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Link detected in clipboard",
                                fontSize = 12.sp,
                                color = BrandPurple,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "USE",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandBlue,
                                modifier = Modifier
                                    .clickable {
                                        linkText = clipboardSuggestion ?: ""
                                        clipboardSuggestion = null
                                    }
                                    .padding(4.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                
                GradientButton(
                    text = "Analyze Link",
                    icon = Icons.Outlined.Search,
                    onClick = {
                        if (linkText.isNotBlank()) onNavigateToAnalysis(linkText)
                    },
                    enabled = linkText.isNotBlank()
                )
            }
        }

        item { Spacer(Modifier.height(Dimens.space3XL)) }

        // ============================================================
        // QUICK ACTIONS
        // ============================================================
        item {
            Column(modifier = Modifier.padding(horizontal = Dimens.screenPaddingH)) {
                SectionHeader(title = "Quick Access")
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        title = "Videos",
                        icon = Icons.Filled.Movie,
                        gradient = Brush.linearGradient(listOf(BrandPurple, BrandBlue)),
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToDownloads
                    )
                    QuickActionCard(
                        title = "Audio",
                        icon = Icons.Filled.MusicNote,
                        gradient = Brush.linearGradient(listOf(Color(0xFF06B6D4), BrandBlue)),
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToDownloads
                    )
                }
            }
        }

        item { Spacer(Modifier.height(Dimens.space2XL)) }

        // ============================================================
        // RECENT DOWNLOADS
        // ============================================================
        item {
            Column {
                Row(modifier = Modifier.padding(horizontal = Dimens.screenPaddingH)) {
                    SectionHeader(
                        title = "Recent Downloads",
                        actionText = "See All",
                        onActionClick = onNavigateToDownloads
                    )
                }
                Spacer(Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = Dimens.screenPaddingH),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recentDownloads) { download ->
                        RecentDownloadCard(download)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gradient: Brush,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    PremiumCard(modifier = modifier.clickable(onClick = onClick)) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(gradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
private fun RecentDownloadCard(download: DownloadEntity) {
    PremiumCard(modifier = Modifier.width(140.dp)) {
        Column {
            // Thumbnail placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (download.isAudioOnly) Icons.Filled.MusicNote else Icons.Filled.Movie,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = download.fileName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "1080p • 45 MB",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
