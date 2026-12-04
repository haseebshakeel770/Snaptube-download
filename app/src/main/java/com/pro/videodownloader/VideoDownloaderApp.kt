package com.pro.videodownloader

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.work.Configuration
import androidx.work.WorkManager
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.pro.videodownloader.data.download.DownloadManager
import com.pro.videodownloader.data.download.DownloadNotificationHelper
import com.pro.videodownloader.data.local.AppDatabase
import com.pro.videodownloader.data.repository.DownloadRepository
import com.pro.videodownloader.data.repository.SettingsRepository
import com.pro.videodownloader.utils.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * ============================================================
 * VideoDownloaderApp
 * ============================================================
 *
 * Custom Application class — the very first entry point of the app.
 *
 * Responsibilities:
 *  1. Initialize Google Mobile Ads SDK (with test config in debug).
 *  2. Create notification channels (downloads, errors, completion).
 *  3. Build the singleton dependency graph (simple manual DI — no Hilt
 *     to keep the project lightweight and easy to build).
 *  4. Warm up WorkManager for background downloads.
 *  5. Handle global uncaught exceptions gracefully.
 *
 * This class is registered in AndroidManifest.xml as:
 *     android:name=".VideoDownloaderApp"
 */
class VideoDownloaderApp : Application() {

    companion object {
        private const val TAG = "VideoDownloaderApp"

        /**
         * Global application instance — used by helper classes that need
         * a context but can't easily receive one (e.g. notification builder).
         * Kept as a lateinit var; assigned in onCreate().
         */
        lateinit var instance: VideoDownloaderApp
            private set
    }

    /**
     * Application-wide coroutine scope.
     * SupervisorJob ensures one failing child doesn't cancel the whole scope.
     * Used for fire-and-forget init work (AdMob, DB warm-up, etc.)
     */
    val applicationScope: CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // ============================================================
    // LAZY SINGLETONS (manual dependency injection)
    // ============================================================

    /** Room database — created once, reused everywhere. */
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

    /** Repository for download records (Room-backed). */
    val downloadRepository: DownloadRepository by lazy {
        DownloadRepository(database.downloadDao())
    }

    /** Repository for user settings (DataStore-backed). */
    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(this)
    }

    /** Central download engine — manages active downloads. */
    val downloadManager: DownloadManager by lazy {
        DownloadManager(
            context = this,
            repository = downloadRepository,
            notificationHelper = DownloadNotificationHelper(this)
        )
    }

    // ============================================================
    // LIFECYCLE
    // ============================================================

    override fun onCreate() {
        super.onCreate()
        instance = this

        Log.d(TAG, "Application starting…")

        createNotificationChannels()
        initAdMob()
        initWorkManager()
        installGlobalExceptionHandler()

        Log.d(TAG, "Application ready.")
    }

    // ============================================================
    // NOTIFICATION CHANNELS
    // ============================================================

    /**
     * Create notification channels for Android 8.0+ (API 26+).
     * Since minSdk = 26, this always runs.
     *
     * Channels:
     *  - DOWNLOADS:  progress, completion, failures
     *  - GENERAL:    app-wide info (not used yet, reserved)
     */
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val downloadsChannel = NotificationChannel(
            Constants.CHANNEL_DOWNLOADS,
            getString(R.string.notification_channel_downloads),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_downloads_desc)
            setShowBadge(true)
            enableLights(false)
            enableVibration(false)
            setSound(null, null)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }

        val generalChannel = NotificationChannel(
            Constants.CHANNEL_GENERAL,
            "General",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "General app notifications"
            setShowBadge(false)
        }

        manager.createNotificationChannel(downloadsChannel)
        manager.createNotificationChannel(generalChannel)

        Log.d(TAG, "Notification channels created.")
    }

    // ============================================================
    // GOOGLE MOBILE ADS
    // ============================================================

    /**
     * Initialize AdMob SDK on a background thread (recommended by Google).
     * In debug builds, force test ads so we never click real ads during dev.
     */
    private fun initAdMob() {
        applicationScope.launch {
            try {
                // In debug: register this device as a test device.
                if (BuildConfig.DEBUG) {
                    val testConfig = RequestConfiguration.Builder()
                        .setTestDeviceIds(listOf(Constants.ADMOB_TEST_DEVICE_ID))
                        .build()
                    MobileAds.setRequestConfiguration(testConfig)
                }

                MobileAds.initialize(this@VideoDownloaderApp) { status ->
                    Log.d(TAG, "AdMob initialized: ${status.adapterStatusMap.keys}")
                }
            } catch (t: Throwable) {
                Log.e(TAG, "AdMob init failed", t)
            }
        }
    }

    // ============================================================
    // WORK MANAGER
    // ============================================================

    /**
     * Initialize WorkManager with a custom configuration.
     * WorkManager is used for scheduled / background downloads and cleanup.
     */
    private fun initWorkManager() {
        try {
            val config = Configuration.Builder()
                .setMinimumLoggingLevel(if (BuildConfig.DEBUG) Log.DEBUG else Log.ERROR)
                .setMaxSchedulerLimit(8)
                .build()

            WorkManager.initialize(this, config)
            Log.d(TAG, "WorkManager initialized.")
        } catch (t: Throwable) {
            // WorkManager.initialize can throw if called twice; safe to ignore.
            Log.w(TAG, "WorkManager init warning: ${t.message}")
        }
    }

    // ============================================================
    // GLOBAL EXCEPTION HANDLER
    // ============================================================

    /**
     * Install a global uncaught exception handler.
     * In debug, log the exception and rethrow to default handler.
     * In release, we could upload to a crash service — left as TODO
     * for you to integrate Firebase Crashlytics later.
     */
    private fun installGlobalExceptionHandler() {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()

        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Log.e(TAG, "Uncaught exception on ${thread.name}", throwable)
            // Forward to default handler so the system handles the crash properly.
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }
}
