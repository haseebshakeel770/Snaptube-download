package com.pro.videodownloader

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.pro.videodownloader.presentation.navigation.AppNavigation
import com.pro.videodownloader.ui.theme.VideoDownloaderTheme
import com.pro.videodownloader.utils.Constants
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * ============================================================
 * MainActivity — Premium Entry Point
 * ============================================================
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen BEFORE super.onCreate
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)

        // Keep splash visible briefly so branding is seen
        var keepSplash = true
        splashScreen.setKeepOnScreenCondition { keepSplash }

        lifecycleScope.launch {
            delay(800L)
            keepSplash = false
        }

        // Edge-to-edge (transparent system bars)
        enableEdgeToEdge()

        // Handle shared link (if app was launched via share)
        val sharedLink = extractSharedLink(intent)

        setContent {
            val app = application as VideoDownloaderApp
            val settingsRepo = app.settingsRepository

            // Observe theme mode from DataStore
            val themeMode by settingsRepo.themeModeFlow.collectAsState(initial = Constants.THEME_DARK)

            VideoDownloaderTheme(themeMode = themeMode) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        initialSharedLink = sharedLink,
                        themeMode = themeMode
                    )
                }
            }
        }
    }

    // ✅ FIX: Android 14+ ke liye naya signature
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    /**
     * Extract a text link from ACTION_SEND intent.
     */
    private fun extractSharedLink(intent: Intent?): String? {
        if (intent?.action != Intent.ACTION_SEND) return null
        if (intent.type != "text/plain") return null
        return intent.getStringExtra(Intent.EXTRA_TEXT)
            ?.trim()
            ?.takeIf { it.startsWith("http") }
    }
}
