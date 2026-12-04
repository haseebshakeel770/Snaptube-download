package com.pro.videodownloader.utils

/**
 * ============================================================
 * Constants
 * ============================================================
 *
 * Central place for all app-wide constants.
 * Keeping these here avoids magic strings scattered across the codebase.
 */
object Constants {

    // ============================================================
    // NOTIFICATION CHANNELS
    // ============================================================
    const val CHANNEL_DOWNLOADS = "channel_downloads"
    const val CHANNEL_GENERAL = "channel_general"

    // Notification IDs
    const val NOTIFICATION_ID_DOWNLOAD_PROGRESS = 1001
    const val NOTIFICATION_ID_DOWNLOAD_COMPLETE = 1002
    const val NOTIFICATION_ID_DOWNLOAD_FAILED = 1003

    // ============================================================
    // FOREGROUND SERVICE
    // ============================================================
    const val DOWNLOAD_SERVICE_ACTION_START = "action_start_download"
    const val DOWNLOAD_SERVICE_ACTION_CANCEL = "action_cancel_download"
    const val DOWNLOAD_SERVICE_ACTION_PAUSE = "action_pause_download"

    const val EXTRA_DOWNLOAD_ID = "extra_download_id"
    const val EXTRA_DOWNLOAD_URL = "extra_download_url"
    const val EXTRA_DOWNLOAD_TITLE = "extra_download_title"
    const val EXTRA_DOWNLOAD_MIME = "extra_download_mime"

    // ============================================================
    // DOWNLOAD DEFAULTS
    // ============================================================
    const val DEFAULT_BUFFER_SIZE = 8 * 1024          // 8 KB
    const val DEFAULT_PROGRESS_UPDATE_INTERVAL = 300L // ms
    const val MAX_RETRY_COUNT = 3
    const val CONNECT_TIMEOUT_SECONDS = 30L
    const val READ_TIMEOUT_SECONDS = 60L

    // ============================================================
    // FILE PATHS
    // ============================================================
    const val DOWNLOAD_FOLDER_NAME = "VideoDownloader"
    const val VIDEO_SUBFOLDER = "Movies/$DOWNLOAD_FOLDER_NAME"
    const val AUDIO_SUBFOLDER = "Music/$DOWNLOAD_FOLDER_NAME"
    const val GENERAL_SUBFOLDER = "Download/$DOWNLOAD_FOLDER_NAME"
    const val TEMP_SUBFOLDER = "temp"

    // ============================================================
    // DATASTORE KEYS (Settings)
    // ============================================================
    const val DATASTORE_NAME = "settings"
    const val PREF_THEME_MODE = "pref_theme_mode"
    const val PREF_DEFAULT_VIDEO_QUALITY = "pref_default_video_quality"
    const val PREF_DEFAULT_AUDIO_FORMAT = "pref_default_audio_format"
    const val PREF_DOWNLOAD_LOCATION = "pref_download_location"
    const val PREF_NOTIFICATIONS_ENABLED = "pref_notifications_enabled"
    const val PREF_LAST_CLIPBOARD_LINK = "pref_last_clipboard_link"

    // ============================================================
    // ROOM DATABASE
    // ============================================================
    const val DATABASE_NAME = "video_downloader.db"

    // ============================================================
    // ADMOB
    // ============================================================
    // ⚠️ These are Google's official TEST IDs.
    //    Replace them in production with your real AdMob unit IDs.
    const val ADMOB_BANNER_ID = "ca-app-pub-3940256099942544/6300978111"
    const val ADMOB_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
    const val ADMOB_REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"
    const val ADMOB_TEST_DEVICE_ID = "EMULATOR" // Register real device in prod

    // ============================================================
    // SUPPORTED FORMATS
    // ============================================================
    val SUPPORTED_VIDEO_EXTENSIONS = listOf(
        ".mp4", ".webm", ".mkv", ".mov", ".avi", ".3gp", ".flv", ".m4v"
    )
    val SUPPORTED_AUDIO_EXTENSIONS = listOf(
        ".mp3", ".m4a", ".aac", ".ogg", ".wav", ".flac", ".opus"
    )

    // ============================================================
    // QUALITY LABELS
    // ============================================================
    const val QUALITY_360P = "360p"
    const val QUALITY_480P = "480p"
    const val QUALITY_720P = "720p"
    const val QUALITY_1080P = "1080p"
    const val QUALITY_ORIGINAL = "original"
    const val QUALITY_AUDIO = "audio"

    val VIDEO_QUALITIES = listOf(
        QUALITY_360P, QUALITY_480P, QUALITY_720P, QUALITY_1080P, QUALITY_ORIGINAL
    )

    // ============================================================
    // AUDIO FORMATS
    // ============================================================
    val AUDIO_FORMATS = listOf("mp3", "m4a", "aac")

    // ============================================================
    // THEME MODES
    // ============================================================
    const val THEME_DARK = "dark"
    const val THEME_LIGHT = "light"
    const val THEME_SYSTEM = "system"

    // ============================================================
    // MISC
    // ============================================================
    const val APP_VERSION = "1.0.0"
    const val PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=com.pro.videodownloader"
    const val PRIVACY_POLICY_URL = "https://example.com/privacy"
    const val SUPPORT_EMAIL = "support@example.com"

    // Minimum duration between two clipboard auto-detects
    const val CLIPBOARD_CHECK_MIN_INTERVAL_MS = 1500L

    // ============================================================
    // SUPPORTED SOURCE HOSTS (for UI display only)
    // ============================================================
    val SUPPORTED_SOURCE_HINTS = listOf(
        "Direct MP4 / WebM / MKV links",
        "Direct MP3 / M4A audio links",
        "Any URL ending in a media extension"
    )
}
