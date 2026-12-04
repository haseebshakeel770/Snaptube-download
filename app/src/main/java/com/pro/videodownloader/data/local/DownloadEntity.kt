package com.pro.videodownloader.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * ============================================================
 * DownloadEntity — Room Database Entity
 * ============================================================
 *
 * Represents a single download record stored in the local database.
 * Used by Download Manager screen to show history even after app restart.
 */
@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    // Basic info
    val url: String,
    val fileName: String,
    val filePath: String?,        // null while downloading
    val mimeType: String,         // "video/mp4", "audio/mp3", etc.
    val fileSizeTotal: Long = 0L, // total bytes (0 if unknown)
    val fileSizeDownloaded: Long = 0L,

    // State
    val status: String,           // "PENDING", "DOWNLOADING", "PAUSED", "COMPLETED", "FAILED", "CANCELLED"
    val progress: Int = 0,        // 0..100
    val errorMessage: String? = null,

    // Metadata
    val title: String? = null,
    val thumbnailUrl: String? = null,
    val quality: String? = null,  // "360p", "720p", "audio", etc.
    val durationMs: Long = 0L,

    // Timestamps
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,

    // Flags
    val isAudioOnly: Boolean = false,
    val retryCount: Int = 0
) {
    companion object {
        const val STATUS_PENDING = "PENDING"
        const val STATUS_DOWNLOADING = "DOWNLOADING"
        const val STATUS_PAUSED = "PAUSED"
        const val STATUS_COMPLETED = "COMPLETED"
        const val STATUS_FAILED = "FAILED"
        const val STATUS_CANCELLED = "CANCELLED"
    }
}
