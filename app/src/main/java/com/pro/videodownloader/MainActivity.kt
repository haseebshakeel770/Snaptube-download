package com.pro.videodownloader

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pro.videodownloader.presentation.navigation.AppNavigation
import com.pro.videodownloader.ui.theme.DarkBackground
import com.pro.videodownloader.ui.theme.VideoDownloaderTheme
import com.pro.videodownloader.utils.Constants
import kotlinx.coroutines.delay

/**
 * ============================================================
 * MainActivity — Premium Entry Point
 * ============================================================
 *
 * Responsibilities:
 *  - Install splash screen (Android 12+ compatible via androidx)
 *  - Enable edge-to-edge drawing
 *  - Observe theme preference from DataStore
 *  - Host the Compose UI (Theme + Navigation)
 *  - Handle initial clipboard detection (on first launch)
 *  - Handle incoming shared links (ACTION_SEND)
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen BEFORE super.onCreate
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)

        // Keep splash visible briefly so branding is seen
        var keepSplash = true
        splashScreen.setKeepOnScreenCondition { keepSplash }

        lifecycleScope.launchWhenCreated {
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

    override fun onNewIntent(intent: android.content.Intent?) {
        super.onNewIntent(intent)
        // If a new link is shared while app is already open, we could
        // broadcast it to the UI — for simplicity we ignore here.
    }

    /**
     * Extract a text link from ACTION_SEND intent.
     */
    private fun extractSharedLink(intent: android.content.Intent?): String? {
        if (intent?.action != android.content.Intent.ACTION_SEND) return null
        if (intent.type != "text/plain") return null
        return intent.getStringExtra(android.content.Intent.EXTRA_TEXT)
            ?.trim()
            ?.takeIf { it.startsWith("http") }
    }
}
