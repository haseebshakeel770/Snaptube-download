package com.pro.videodownloader.data.download

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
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
 *
 * Handles actions from notifications:
 *  - ACTION_PAUSE: pause the download
 *  - ACTION_CANCEL: cancel and remove
 *  - ACTION_START: start (used rarely)
 *
 * Since minSdk = 26, we declare foregroundServiceType="dataSync"
 * in the manifest to comply with Android 14 requirements.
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

        // Enter foreground immediately (Android 12+ requires this within 5s)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                downloadId.toInt().coerceAtLeast(1),
                null,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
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
