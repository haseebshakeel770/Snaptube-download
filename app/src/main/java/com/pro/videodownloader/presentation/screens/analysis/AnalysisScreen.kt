package com.pro.videodownloader.presentation.screens.analysis

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pro.videodownloader.VideoDownloaderApp
import com.pro.videodownloader.presentation.components.GradientButton
import com.pro.videodownloader.presentation.components.LoadingOverlay
import com.pro.videodownloader.presentation.components.PremiumCard
import com.pro.videodownloader.presentation.components.StatChip
import com.pro.videodownloader.ui.theme.BrandBlue
import com.pro.videodownloader.ui.theme.BrandPurple
import com.pro.videodownloader.ui.theme.Dimens
import com.pro.videodownloader.utils.Constants
import com.pro.videodownloader.utils.guessExtension
import com.pro.videodownloader.utils.isAudioUrl
import com.pro.videodownloader.utils.isSupportedMediaUrl
import com.pro.videodownloader.utils.isValidUrl
import com.pro.videodownloader.utils.isVideoUrl
import com.pro.videodownloader.utils.suggestFileName
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * ============================================================
 * AnalysisScreen — Link analysis & format selection
 * ============================================================
 * Flow:
 *  1. Validate URL
 *  2. Show analysis loading animation
 *  3. Display detected metadata (type, quality options)
 *  4. User picks quality + format, starts download
 */
@Composable
fun AnalysisScreen(
    url: String,
    onBack: () -> Unit,
    onDownloadStarted: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as VideoDownloaderApp
    val scope = rememberCoroutineScope()

    var isAnalyzing by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isVideo by remember { mutableStateOf(false) }
    var isAudio by remember { mutableStateOf(false) }
    
    // Selected quality & format
    var selectedQuality by remember { mutableStateOf(Constants.QUALITY_720P) }
    var selectedAudioFormat by remember { mutableStateOf("mp3") }
    
    var isDownloading by remember { mutableStateOf(false) }

    // ============================================================
    // VALIDATE & ANALYZE LINK
    // ============================================================
    LaunchedEffect(url) {
        delay(1200L) // Simulate network analysis time for premium feel
        
        if (url.isBlank() || !url.isValidUrl()) {
            errorMessage = "Invalid URL. Please check and try again."
            isAnalyzing = false
            return@LaunchedEffect
        }

        if (!url.isSupportedMediaUrl()) {
            errorMessage = "This link format is not supported.\nOnly direct MP4/MP3/WebM links are allowed."
            isAnalyzing = false
            return@LaunchedEffect
        }

        isVideo = url.isVideoUrl()
        isAudio = url.isAudioUrl()

        // If audio, default to audio selection
        if (isAudio) {
            selectedQuality = Constants.QUALITY_AUDIO
        }

        isAnalyzing = false
    }

    // ============================================================
    // UI LAYOUT
    // ============================================================
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Top Bar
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
                text = "Analyze Link",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = Dimens.screenPaddingH, vertical = Dimens.spaceMD)
        ) {
            if (isAnalyzing) {
                item { LoadingOverlay(message = "Analyzing link…") }
            } 
            else if (errorMessage != null) {
                // ============================================================
                // ERROR STATE
                // ============================================================
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "Analysis Failed",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = errorMessage ?: "",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(24.dp))
                            GradientButton(
                                text = "Go Back",
                                onClick = onBack,
                                modifier = Modifier.fillMaxWidth(0.7f)
                            )
                        }
                    }
                }
            } 
            else {
                // ============================================================
                // SUCCESS STATE
                // ============================================================
                
                // 1. Metadata Card
                item {
                    PremiumCard {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(BrandPurple.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isAudio) Icons.Filled.AudioFile else Icons.Filled.Movie,
                                        contentDescription = null,
                                        tint = BrandPurple
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isAudio) "Audio File Detected" else "Video File Detected",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = url.suggestFileName(),
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                            
                            Spacer(Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatChip(text = "Direct Link", color = BrandBlue)
                                if (isVideo) StatChip(text = "MP4 Format", color = BrandPurple)
                                if (isAudio) StatChip(text = "M4A/MP3", color = BrandBlue)
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(Dimens.spaceXL)) }

                // 2. Video Quality Selection
                if (isVideo) {
                    item {
                        Text(
                            text = "Select Video Quality",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(12.dp))
                        
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Constants.VIDEO_QUALITIES.forEach { quality ->
                                QualityOption(
                                    quality = quality,
                                    isSelected = selectedQuality == quality,
                                    onSelect = { selectedQuality = quality }
                                )
                            }
                        }
                    }
                    item { Spacer(Modifier.height(Dimens.spaceXL)) }
                }

                // 3. Audio Format Selection (if audio, or if extracting audio)
                if (isAudio) {
                    item {
                        Text(
                            text = "Select Audio Format",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(12.dp))
                        
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Constants.AUDIO_FORMATS.forEach { format ->
                                FormatOption(
                                    format = format.uppercase(),
                                    isSelected = selectedAudioFormat == format,
                                    onSelect = { selectedAudioFormat = format }
                                )
                            }
                        }
                    }
                    item { Spacer(Modifier.height(Dimens.spaceXL)) }
                }

                // 4. Download Button
                item {
                    GradientButton(
                        text = if (isAudio) "Download Audio" else "Download Video",
                        icon = Icons.Filled.Download,
                        loading = isDownloading,
                        onClick = {
                            isDownloading = true
                            scope.launch {
                                try {
                                    val isAudioOnly = isAudio || selectedQuality == Constants.QUALITY_AUDIO
                                    val finalMime = if (isAudioOnly) "audio/mp3" else "video/mp4"
                                    
                                    app.downloadManager.enqueue(
                                        url = url,
                                        fileName = url.suggestFileName(),
                                        mimeType = finalMime,
                                        isAudioOnly = isAudioOnly,
                                        quality = selectedQuality
                                    )
                                    delay(500L) // short delay to show loading state
                                    onDownloadStarted()
                                } catch (e: Exception) {
                                    isDownloading = false
                                    errorMessage = e.message
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
private fun QualityOption(
    quality: String,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val borderColor = if (isSelected) BrandPurple else MaterialTheme.colorScheme.outline
    val bgColor = if (isSelected) BrandPurple.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = quality.uppercase(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) BrandPurple else MaterialTheme.colorScheme.onBackground
            )
            if (quality != Constants.QUALITY_ORIGINAL) {
                Text(
                    text = "Estimated size: ${(quality.filter { it.isDigit() }.toIntOrNull() ?: 720) * 2} MB",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        if (isSelected) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Selected",
                tint = BrandPurple
            )
        }
    }
}

@Composable
private fun FormatOption(
    format: String,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val borderColor = if (isSelected) BrandBlue else MaterialTheme.colorScheme.outline
    val bgColor = if (isSelected) BrandBlue.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = format,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) BrandBlue else MaterialTheme.colorScheme.onBackground
        )
        
        if (isSelected) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Selected",
                tint = BrandBlue
            )
        }
    }
}
