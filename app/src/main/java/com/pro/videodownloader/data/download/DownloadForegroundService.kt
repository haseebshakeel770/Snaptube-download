package com.pro.videodownloader.data.download

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.pro.videodownloader.VideoDownloaderApp
import com.pro.videodownloader.utils.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * ============================================================
 * DownloadForegroundService
 * ============================================================
 *
 * Keeps the download running in the foreground so Android doesn't
 * kill it when the app goes to background.
 */
class DownloadForegroundService : Service() {

    companion object {
        private const val TAG = "DownloadService"
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        val downloadId = intent?.getLongExtra(Constants.EXTRA_DOWNLOAD_ID, -1L) ?: -1L

        // ✅ FIX: startForeground ke liye ek placeholder notification banaya gaya hai
        val placeholderNotification = createPlaceholderNotification()

        // Enter foreground immediately (Android 12+ requires this within 5s)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                downloadId.toInt().coerceAtLeast(1),
                placeholderNotification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(downloadId.toInt().coerceAtLeast(1), placeholderNotification)
        }

        val app = application as VideoDownloaderApp
        val manager = app.downloadManager

        when (action) {
            Constants.DOWNLOAD_SERVICE_ACTION_PAUSE -> {
                Log.d(TAG, "Pause requested for #$downloadId")
                if (downloadId > 0) {
                    manager.pause(downloadId)
                }
                stopForegroundIfNoActive()
            }

            Constants.DOWNLOAD_SERVICE_ACTION_CANCEL -> {
                Log.d(TAG, "Cancel requested for #$downloadId")
                if (downloadId > 0) {
                    serviceScope.launch { manager.delete(downloadId) }
                }
                stopForegroundIfNoActive()
            }

            Constants.DOWNLOAD_SERVICE_ACTION_START -> {
                if (downloadId > 0) manager.start(downloadId)
            }
        }

        return START_NOT_STICKY
    }

    /**
     * Creates a minimal placeholder notification required to start foreground service.
     */
    private fun createPlaceholderNotification(): Notification {
        val channelId = Constants.CHANNEL_DOWNLOADS
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Downloads", NotificationManager.IMPORTANCE_LOW)
            notificationManager.createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Preparing download...")
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    /**
     * If no downloads are active anymore, leave the foreground state.
     */
    private fun stopForegroundIfNoActive() {
        val app = application as VideoDownloaderApp
        if (app.downloadManager.activeIds.value.isEmpty()) {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
