package com.pro.videodownloader.utils

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.webkit.URLUtil
import androidx.core.content.ContextCompat
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * ============================================================
 * Extensions.kt
 * ============================================================
 *
 * Pure Kotlin / Android extension functions used across the app.
 * Grouped by purpose:
 *  1. File size + speed formatting
 *  2. Time / duration formatting
 *  3. URL validation + extension detection
 *  4. Clipboard helpers
 *  5. Network detection
 *  6. Storage helpers
 *  7. Intent helpers
 */

// ============================================================
// 1. FILE SIZE + SPEED FORMATTING
// ============================================================

/**
 * Format a byte count to a human-readable size string.
 * Example: 1536 → "1.5 KB", 1234567 → "1.18 MB"
 */
fun Long.formatFileSize(): String {
    if (this <= 0) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    val digitGroups = (kotlin.math.log10(this.toDouble()) / kotlin.math.log10(1024.0)).toInt()
    val value = this / Math.pow(1024.0, digitGroups.toDouble())
    return String.format(Locale.US, "%.2f %s", value, units[digitGroups])
}

/**
 * Format bytes-per-second to a human-readable speed string.
 * Example: 1024 → "1.00 KB/s"
 */
fun Long.formatSpeed(): String = "${this.formatFileSize()}/s"

/**
 * Format remaining seconds to mm:ss or hh:mm:ss.
 */
fun Long.formatEta(): String {
    if (this <= 0L) return "--:--"
    val hours = TimeUnit.SECONDS.toHours(this)
    val minutes = TimeUnit.SECONDS.toMinutes(this) % 60
    val seconds = TimeUnit.SECONDS.toSeconds(this) % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

// ============================================================
// 2. TIME / DURATION FORMATTING
// ============================================================

/**
 * Format milliseconds duration as hh:mm:ss or mm:ss.
 */
fun Long.formatDuration(): String {
    if (this <= 0L) return "00:00"
    val totalSeconds = this / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

/**
 * Format a timestamp (epoch millis) as "Dec 4, 2026 • 3:45 PM".
 */
fun Long.formatDate(): String {
    if (this <= 0L) return "--"
    val sdf = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.US)
    return sdf.format(Date(this))
}

/**
 * Relative time: "Just now", "5m ago", "2h ago", "3d ago", else date.
 */
fun Long.formatRelativeTime(): String {
    if (this <= 0L) return "--"
    val now = System.currentTimeMillis()
    val diff = now - this
    return when {
        diff < 60_000L -> "Just now"
        diff < 3_600_000L -> "${diff / 60_000L}m ago"
        diff < 86_400_000L -> "${diff / 3_600_000L}h ago"
        diff < 604_800_000L -> "${diff / 86_400_000L}d ago"
        else -> formatDate()
    }
}

// ============================================================
// 3. URL VALIDATION + EXTENSION DETECTION
// ============================================================

/**
 * Check if a string looks like a valid http/https URL.
 */
fun String.isValidUrl(): Boolean {
    val trimmed = this.trim()
    if (trimmed.isEmpty()) return false
    if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) return false
    return try {
        val uri = Uri.parse(trimmed)
        !uri.host.isNullOrBlank()
    } catch (_: Exception) {
        false
    }
}

/**
 * Guess the file extension from a URL (e.g. ".mp4", ".mp3").
 * Falls back to URLUtil.guessFileName and returns null if unknown.
 */
fun String.guessExtension(): String? {
    val lower = this.lowercase(Locale.US).substringBefore('?').substringBefore('#')
    val known = Constants.SUPPORTED_VIDEO_EXTENSIONS + Constants.SUPPORTED_AUDIO_EXTENSIONS
    val match = known.firstOrNull { lower.endsWith(it) }
    if (match != null) return match

    // Fallback: try to extract any extension
    val idx = lower.lastIndexOf('.')
    if (idx in 0 until lower.length - 1) {
        val ext = lower.substring(idx)
        if (ext.length in 2..6 && ext.drop(1).all { it.isLetterOrDigit() }) return ext
    }
    return null
}

/**
 * Returns true if the URL points to a supported video file.
 */
fun String.isVideoUrl(): Boolean {
    val ext = guessExtension() ?: return false
    return Constants.SUPPORTED_VIDEO_EXTENSIONS.contains(ext)
}

/**
 * Returns true if the URL points to a supported audio file.
 */
fun String.isAudioUrl(): Boolean {
    val ext = guessExtension() ?: return false
    return Constants.SUPPORTED_AUDIO_EXTENSIONS.contains(ext)
}

/**
 * Returns true if the URL points to any supported media file.
 */
fun String.isSupportedMediaUrl(): Boolean = isVideoUrl() || isAudioUrl()

/**
 * Suggest a filename from the URL, falling back to a timestamped name.
 */
fun String.suggestFileName(defaultExt: String = ".mp4"): String {
    val guessed = try {
        URLUtil.guessFileName(this, null, null)
    } catch (_: Exception) {
        null
    }
    return if (!guessed.isNullOrBlank() && guessed != "downloadfile") {
        guessed
    } else {
        "video_${System.currentTimeMillis()}$defaultExt"
    }
}

// ============================================================
// 4. CLIPBOARD HELPERS
// ============================================================

/**
 * Safely read text from the system clipboard.
 * Returns null if clipboard is empty or unavailable.
 */
fun Context.readClipboardText(): String? {
    return try {
        val cm = ContextCompat.getSystemService(this, ClipboardManager::class.java)
        val clip = cm?.primaryClip
        if (clip != null && clip.itemCount > 0) {
            clip.getItemAt(0).text?.toString()?.trim()
        } else null
    } catch (_: Exception) {
        null
    }
}

/**
 * Copy text to the clipboard.
 */
fun Context.copyToClipboard(text: String) {
    try {
        val cm = ContextCompat.getSystemService(this, ClipboardManager::class.java)
        cm?.setPrimaryClip(android.content.ClipData.newPlainText("link", text))
    } catch (_: Exception) {
    }
}

// ============================================================
// 5. NETWORK DETECTION
// ============================================================

/**
 * Returns true if the device currently has an active internet connection.
 */
fun Context.isNetworkAvailable(): Boolean {
    return try {
        val cm = ContextCompat.getSystemService(this, ConnectivityManager::class.java) ?: return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } else {
            @Suppress("DEPRECATION")
            cm.activeNetworkInfo?.isConnectedOrConnecting == true
        }
    } catch (_: Exception) {
        false
    }
}

/**
 * Returns true if the device is on Wi-Fi.
 */
fun Context.isOnWifi(): Boolean {
    return try {
        val cm = ContextCompat.getSystemService(this, ConnectivityManager::class.java) ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    } catch (_: Exception) {
        false
    }
}

// ============================================================
// 6. STORAGE HELPERS
// ============================================================

/**
 * Returns the public Downloads directory for this app
 * (e.g. /storage/emulated/0/Download/VideoDownloader).
 */
fun getDownloadsDirectory(): File {
    val base = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
    val dir = File(base, Constants.DOWNLOAD_FOLDER_NAME)
    if (!dir.exists()) dir.mkdirs()
    return dir
}

/**
 * Returns the public Movies directory for this app.
 */
fun getMoviesDirectory(): File {
    val base = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES)
    val dir = File(base, Constants.DOWNLOAD_FOLDER_NAME)
    if (!dir.exists()) dir.mkdirs()
    return dir
}

/**
 * Returns the public Music directory for this app.
 */
fun getMusicDirectory(): File {
    val base = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
    val dir = File(base, Constants.DOWNLOAD_FOLDER_NAME)
    if (!dir.exists()) dir.mkdirs()
    return dir
}

/**
 * Returns free bytes on the external storage volume.
 */
fun getFreeStorageBytes(): Long {
    return try {
        val stat = android.os.StatFs(Environment.getExternalStorageDirectory().path)
        stat.availableBlocksLong * stat.blockSizeLong
    } catch (_: Exception) {
        0L
    }
}

// ============================================================
// 7. INTENT HELPERS
// ============================================================

/**
 * Open a URL in the default browser.
 */
fun Context.openUrl(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    } catch (_: Exception) {
    }
}

/**
 * Open the app's Play Store listing.
 */
fun Context.openPlayStore() {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    } catch (_: Exception) {
        openUrl(Constants.PLAY_STORE_URL)
    }
}

/**
 * Open app settings (for permissions management).
 */
fun Context.openAppSettings() {
    try {
        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    } catch (_: Exception) {
    }
}

/**
 * Share plain text.
 */
fun Context.shareText(text: String, chooserTitle: String = "Share via") {
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    } catch (_: Exception) {
    }
}

// ============================================================
// 8. MISC
// ============================================================

/**
 * Sanitize a filename so it's safe on all file systems.
 */
fun String.sanitizeFileName(): String {
    return this
        .replace(Regex("[\\\\/:*?\"<>|]"), "_")
        .replace(Regex("\\s+"), " ")
        .trim()
        .take(120)
        .ifBlank { "download_${System.currentTimeMillis()}" }
}

/**
 * Returns a percentage int 0..100 for current/total.
 */
fun computePercent(current: Long, total: Long): Int {
    if (total <= 0L) return 0
    val p = (current * 100L / total).toInt()
    return p.coerceIn(0, 100)
}
