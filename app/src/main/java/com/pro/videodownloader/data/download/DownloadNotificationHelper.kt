package com.pro.videodownloader.data.download

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.pro.videodownloader.MainActivity
import com.pro.videodownloader.R
import com.pro.videodownloader.data.local.DownloadEntity
import com.pro.videodownloader.utils.Constants
import com.pro.videodownloader.utils.formatFileSize
import kotlin.math.roundToInt

/**
 * ============================================================
 * DownloadNotificationHelper — Builds download notifications
 * ============================================================
 *
 * Provides:
 *  - Ongoing progress notification (with pause/cancel actions)
 *  - Completion notification (with open/share actions)
 *  - Failure notification
 *
 * All actions use PendingIntents so they work from notification shade.
 */
class DownloadNotificationHelper(private val context: Context) {

    private val notificationManager = NotificationManagerCompat.from(context)

    // ============================================================
    // PROGRESS NOTIFICATION
    // ============================================================

    /**
     * Build an ongoing "Downloading…" notification.
     * Shows progress bar + file name + size + percentage.
     */
    fun buildProgressNotification(
        download: DownloadEntity,
        speedBytesPerSec: Long = 0L
    ): Notification {
        val openIntent = buildOpenAppIntent()
        val pauseIntent = buildServiceActionIntent(download.id, Constants.DOWNLOAD_SERVICE_ACTION_PAUSE)
        val cancelIntent = buildServiceActionIntent(download.id, Constants.DOWNLOAD_SERVICE_ACTION_CANCEL)

        val downloadedText = download.fileSizeDownloaded.formatFileSize()
        val totalText = if (download.fileSizeTotal > 0) download.fileSizeTotal.formatFileSize() else "…"
        val speedText = if (speedBytesPerSec > 0) speedBytesPerSec.formatFileSize() + "/s" else ""

        val contentText = buildString {
            append("$downloadedText / $totalText")
            if (speedText.isNotBlank()) append(" • $speedText")
        }

        return NotificationCompat.Builder(context, Constants.CHANNEL_DOWNLOADS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(download.fileName)
            .setContentText(contentText)
            .setContentIntent(openIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setSilent(true)
            .setProgress(100, download.progress, download.fileSizeTotal <= 0L)
            .addAction(
                R.drawable.ic_pause_notification,
                context.getString(R.string.download_pause),
                pauseIntent
            )
            .addAction(
                R.drawable.ic_error_notification,
                context.getString(R.string.download_cancel),
                cancelIntent
            )
            .build()
    }

    // ============================================================
    // COMPLETED NOTIFICATION
    // ============================================================

    /**
     * Build a "Download complete" notification.
     */
    fun buildCompletedNotification(download: DownloadEntity): Notification {
        val openIntent = buildOpenAppIntent()
        val shareIntent = buildShareIntent(download.filePath)

        val sizeText = download.fileSizeTotal.formatFileSize()

        return NotificationCompat.Builder(context, Constants.CHANNEL_DOWNLOADS)
            .setSmallIcon(R.drawable.ic_download_notification)
            .setContentTitle(context.getString(R.string.notification_download_complete))
            .setContentText("${download.fileName} • $sizeText")
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .apply {
                if (shareIntent != null) {
                    addAction(R.drawable.ic_download_arrow, context.getString(R.string.download_share), shareIntent)
                }
            }
            .build()
    }

    // ============================================================
    // FAILED NOTIFICATION
    // ============================================================

    /**
     * Build a "Download failed" notification.
     */
    fun buildFailedNotification(download: DownloadEntity, error: String?): Notification {
        val openIntent = buildOpenAppIntent()

        return NotificationCompat.Builder(context, Constants.CHANNEL_DOWNLOADS)
            .setSmallIcon(R.drawable.ic_error_notification)
            .setContentTitle(context.getString(R.string.notification_download_failed))
            .setContentText(error ?: download.fileName)
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
    }

    // ============================================================
    // SHOW / CANCEL
    // ============================================================

    fun showProgressNotification(download: DownloadEntity, speed: Long = 0L) {
        if (!canPostNotifications()) return
        notificationManager.notify(download.id.toInt(), buildProgressNotification(download, speed))
    }

    fun showCompletedNotification(download: DownloadEntity) {
        if (!canPostNotifications()) return
        notificationManager.cancel(download.id.toInt())
        notificationManager.notify(
            Constants.NOTIFICATION_ID_DOWNLOAD_COMPLETE,
            buildCompletedNotification(download)
        )
    }

    fun showFailedNotification(download: DownloadEntity, error: String?) {
        if (!canPostNotifications()) return
        notificationManager.cancel(download.id.toInt())
        notificationManager.notify(
            Constants.NOTIFICATION_ID_DOWNLOAD_FAILED,
            buildFailedNotification(download, error)
        )
    }

    fun cancelNotification(downloadId: Long) {
        notificationManager.cancel(downloadId.toInt())
    }

    // ============================================================
    // HELPERS
    // ============================================================

    private fun canPostNotifications(): Boolean {
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    private fun buildOpenAppIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildServiceActionIntent(downloadId: Long, action: String): PendingIntent {
        val intent = Intent(context, DownloadForegroundService::class.java).apply {
            this.action = action
            putExtra(Constants.EXTRA_DOWNLOAD_ID, downloadId)
        }
        return PendingIntent.getService(
            context,
            (downloadId + action.hashCode()).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildShareIntent(filePath: String?): PendingIntent? {
        if (filePath.isNullOrBlank()) return null
        val file = java.io.File(filePath)
        if (!file.exists()) return null

        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "video/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return PendingIntent.getActivity(
            context,
            1000,
            Intent.createChooser(share, context.getString(R.string.download_share)),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
