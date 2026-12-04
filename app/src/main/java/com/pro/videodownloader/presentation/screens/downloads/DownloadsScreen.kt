package com.pro.videodownloader.presentation.screens.downloads

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pro.videodownloader.VideoDownloaderApp
import com.pro.videodownloader.data.local.DownloadEntity
import com.pro.videodownloader.presentation.components.EmptyState
import com.pro.videodownloader.presentation.components.PremiumCard
import com.pro.videodownloader.ui.theme.BrandBlue
import com.pro.videodownloader.ui.theme.BrandPurple
import com.pro.videodownloader.ui.theme.Dimens
import com.pro.videodownloader.ui.theme.Error
import com.pro.videodownloader.ui.theme.Success
import com.pro.videodownloader.ui.theme.Warning
import com.pro.videodownloader.utils.formatFileSize
import com.pro.videodownloader.utils.formatRelativeTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

/**
 * ============================================================
 * DownloadsScreen — Manage all downloads
 * ============================================================
 * Tabs: All / Active / Completed / Failed / Videos / Audio
 * Live updates from Room via Flow.
 */
@Composable
fun DownloadsScreen(
    onOpenPlayer: (String) -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as VideoDownloaderApp
    val scope = remember { CoroutineScope(Dispatchers.Main) }

    // Collect all downloads
    val downloads by app.downloadRepository.observeAll().collectAsState(initial = emptyList())
    
    // Filter state
    var selectedTab by remember { mutableStateOf("All") }
    val tabs = listOf("All", "Active", "Completed", "Failed", "Videos", "Audio")

    // Apply filter
    val filteredDownloads = when (selectedTab) {
        "Active" -> downloads.filter { 
            it.status == DownloadEntity.STATUS_DOWNLOADING || 
            it.status == DownloadEntity.STATUS_PENDING || 
            it.status == DownloadEntity.STATUS_PAUSED 
        }
        "Completed" -> downloads.filter { it.status == DownloadEntity.STATUS_COMPLETED }
        "Failed" -> downloads.filter { it.status == DownloadEntity.STATUS_FAILED }
        "Videos" -> downloads.filter { !it.isAudioOnly }
        "Audio" -> downloads.filter { it.isAudioOnly }
        else -> downloads
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // ============================================================
        // HEADER
        // ============================================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.screenPaddingH, vertical = Dimens.spaceMD),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Downloads",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (downloads.any { it.status == DownloadEntity.STATUS_COMPLETED }) {
                Text(
                    text = "Clear Completed",
                    fontSize = 12.sp,
                    color = Error,
                    modifier = Modifier
                        .clickable { scope.launch { app.downloadRepository.clearCompleted() } }
                        .padding(8.dp)
                )
            }
        }

        // ============================================================
        // TABS
        // ============================================================
        LazyRow(
            contentPadding = PaddingValues(horizontal = Dimens.screenPaddingH),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs) { tab ->
                val isSelected = selectedTab == tab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (isSelected) BrandPurple else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { selectedTab = tab }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = tab,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(Dimens.spaceLG))

        // ============================================================
        // LIST
        // ============================================================
        if (filteredDownloads.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(
                    icon = Icons.Filled.Download,
                    title = "No Downloads",
                    subtitle = "Downloads in this category will appear here."
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = Dimens.screenPaddingH,
                    end = Dimens.screenPaddingH,
                    bottom = 90.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredDownloads, key = { it.id }) { download ->
                    DownloadItem(
                        download = download,
                        onOpen = { path ->
                            if (path.isNotBlank()) onOpenPlayer(path)
                        },
                        onPause = { app.downloadManager.pause(download.id) },
                        onResume = { app.downloadManager.start(download.id) },
                        onCancel = { app.downloadManager.cancel(download.id) },
                        onRetry = { scope.launch { app.downloadManager.retry(download.id) } },
                        onDelete = { scope.launch { app.downloadManager.delete(download.id) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadItem(
    download: DownloadEntity,
    onOpen: (String) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    val statusColor = when (download.status) {
        DownloadEntity.STATUS_COMPLETED -> Success
        DownloadEntity.STATUS_FAILED -> Error
        DownloadEntity.STATUS_PAUSED -> Warning
        DownloadEntity.STATUS_DOWNLOADING -> BrandBlue
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    PremiumCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable { 
                if (download.status == DownloadEntity.STATUS_COMPLETED) {
                    onOpen(download.filePath ?: "") 
                } else {
                    expanded = !expanded 
                }
            }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Icon
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(statusColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (download.isAudioOnly) Icons.Filled.AudioFile else Icons.Filled.Movie,
                        contentDescription = null,
                        tint = statusColor
                    )
                }
                
                Spacer(Modifier.width(12.dp))
                
                // Details
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = download.fileName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = download.status,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                        if (download.status == DownloadEntity.STATUS_COMPLETED) {
                            Text(
                                text = " • ${download.fileSizeTotal.formatFileSize()}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else if (download.status == DownloadEntity.STATUS_DOWNLOADING) {
                            Text(
                                text = " • ${download.progress}%",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Actions (Quick)
                if (download.status == DownloadEntity.STATUS_DOWNLOADING) {
                    IconButton(onClick = onPause) {
                        Icon(Icons.Filled.Pause, "Pause", tint = Warning)
                    }
                } else if (download.status == DownloadEntity.STATUS_PAUSED) {
                    IconButton(onClick = onResume) {
                        Icon(Icons.Filled.PlayArrow, "Resume", tint = BrandBlue)
                    }
                } else if (download.status == DownloadEntity.STATUS_FAILED) {
                    IconButton(onClick = onRetry) {
                        Icon(Icons.Filled.Refresh, "Retry", tint = BrandBlue)
                    }
                } else if (download.status == DownloadEntity.STATUS_COMPLETED) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, "Delete", tint = Error)
                    }
                }
            }

            // Progress Bar
            if (download.status == DownloadEntity.STATUS_DOWNLOADING) {
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { download.progress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = BrandBlue,
                    trackColor = BrandBlue.copy(alpha = 0.2f)
                )
            }

            // Expanded actions
            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (download.status == DownloadEntity.STATUS_DOWNLOADING) {
                            ActionText("Cancel", Error, onCancel)
                        } else if (download.status == DownloadEntity.STATUS_COMPLETED) {
                            ActionText("Share", BrandPurple) {
                                // Share logic (FileProvider)
                                val context = androidx.compose.ui.platform.LocalContext.current
                                val file = File(download.filePath ?: return@ActionText)
                                if (file.exists()) {
                                    val uri = androidx.core.content.FileProvider.getUriForFile(
                                        context, "${context.packageName}.fileprovider", file
                                    )
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = if (download.isAudioOnly) "audio/*" else "video/*"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share via"))
                                }
                            }
                            Spacer(Modifier.width(16.dp))
                            ActionText("Delete", Error, onDelete)
                        } else {
                            ActionText("Delete", Error, onDelete)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionText(text: String, color: Color, onClick: () -> Unit) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    )
}
