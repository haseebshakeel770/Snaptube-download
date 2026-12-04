package com.pro.videodownloader.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pro.videodownloader.utils.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * ============================================================
 * SettingsRepository — DataStore-backed user settings
 * ============================================================
 *
 * Stores:
 *  - Theme mode (dark / light / system)
 *  - Default video quality
 *  - Default audio format
 *  - Notification toggle
 *  - Download location
 *  - Last clipboard link
 *
 * All settings are exposed as `Flow` so UI reacts to changes.
 */

// DataStore instance tied to application context
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = Constants.DATASTORE_NAME
)

class SettingsRepository(private val context: Context) {

    // ============================================================
    // PREFERENCE KEYS
    // ============================================================
    private object Keys {
        val THEME_MODE = stringPreferencesKey(Constants.PREF_THEME_MODE)
        val DEFAULT_VIDEO_QUALITY = stringPreferencesKey(Constants.PREF_DEFAULT_VIDEO_QUALITY)
        val DEFAULT_AUDIO_FORMAT = stringPreferencesKey(Constants.PREF_DEFAULT_AUDIO_FORMAT)
        val DOWNLOAD_LOCATION = stringPreferencesKey(Constants.PREF_DOWNLOAD_LOCATION)
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey(Constants.PREF_NOTIFICATIONS_ENABLED)
        val LAST_CLIPBOARD_LINK = stringPreferencesKey(Constants.PREF_LAST_CLIPBOARD_LINK)
    }

    // ============================================================
    // SAFE FLOW (handles IOException by falling back to empty prefs)
    // ============================================================
    private val safeData: Flow<Preferences> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences())
            else throw exception
        }

    // ============================================================
    // THEME MODE
    // ============================================================
    val themeModeFlow: Flow<String> = safeData.map { prefs ->
        prefs[Keys.THEME_MODE] ?: Constants.THEME_DARK
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode
        }
    }

    // ============================================================
    // DEFAULT VIDEO QUALITY
    // ============================================================
    val defaultVideoQualityFlow: Flow<String> = safeData.map { prefs ->
        prefs[Keys.DEFAULT_VIDEO_QUALITY] ?: Constants.QUALITY_720P
    }

    suspend fun setDefaultVideoQuality(quality: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DEFAULT_VIDEO_QUALITY] = quality
        }
    }

    // ============================================================
    // DEFAULT AUDIO FORMAT
    // ============================================================
    val defaultAudioFormatFlow: Flow<String> = safeData.map { prefs ->
        prefs[Keys.DEFAULT_AUDIO_FORMAT] ?: "mp3"
    }

    suspend fun setDefaultAudioFormat(format: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DEFAULT_AUDIO_FORMAT] = format
        }
    }

    // ============================================================
    // DOWNLOAD LOCATION
    // ============================================================
    val downloadLocationFlow: Flow<String> = safeData.map { prefs ->
        prefs[Keys.DOWNLOAD_LOCATION] ?: Constants.GENERAL_SUBFOLDER
    }

    suspend fun setDownloadLocation(location: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DOWNLOAD_LOCATION] = location
        }
    }

    // ============================================================
    // NOTIFICATIONS ENABLED
    // ============================================================
    val notificationsEnabledFlow: Flow<Boolean> = safeData.map { prefs ->
        prefs[Keys.NOTIFICATIONS_ENABLED] ?: true
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    // ============================================================
    // LAST CLIPBOARD LINK (for "did you mean to paste?" prompts)
    // ============================================================
    val lastClipboardLinkFlow: Flow<String?> = safeData.map { prefs ->
        prefs[Keys.LAST_CLIPBOARD_LINK]
    }

    suspend fun setLastClipboardLink(link: String?) {
        context.dataStore.edit { prefs ->
            if (link.isNullOrBlank()) prefs.remove(Keys.LAST_CLIPBOARD_LINK)
            else prefs[Keys.LAST_CLIPBOARD_LINK] = link
        }
    }

    // ============================================================
    // BULK OPERATIONS
    // ============================================================

    /** Reset everything to defaults. */
    suspend fun resetToDefaults() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
