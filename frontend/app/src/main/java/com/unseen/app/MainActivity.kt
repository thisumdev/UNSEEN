package com.unseen.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.ui.navigation.UnseenNavGraph
import com.unseen.app.ui.screens.network.NoNetworkScreen
import com.unseen.app.ui.theme.UnseenTheme
import dagger.hilt.android.AndroidEntryPoint

// @AndroidEntryPoint lets Hilt inject into this activity and into the ViewModels its screens use.
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    // Coming back to the app is where a session that sat idle too long gets checked.
    override fun onStart() {
        super.onStart()
        viewModel.onAppResumed()
    }

    // Leaving the app is the moment the idle clock starts counting from.
    override fun onStop() {
        super.onStop()
        viewModel.onAppPaused()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val theme by viewModel.theme.collectAsStateWithLifecycle()

            // Until the member picks a theme in Settings, the system setting decides.
            UnseenTheme(
                darkTheme = when (theme) {
                    "dark" -> true
                    "light" -> false
                    else -> isSystemInDarkTheme()
                }
            ) {
                val startDestination by viewModel.startDestination.collectAsStateWithLifecycle()
                val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
                val sessionExpired by viewModel.sessionExpired.collectAsStateWithLifecycle()

                // A plain Surface, not a Scaffold: the nav graph below already pads for the
                // status and navigation bars, and a second Scaffold here padded them twice.
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Null while the stored session is still being read; the splash screen covers
                    // that wait, so nothing of the real app is shown before the session is known.
                    Box(modifier = Modifier.fillMaxSize()) {
                        UnseenNavGraph(
                            startDestination = startDestination,
                            sessionExpired = sessionExpired,
                            onSessionExpiryHandled = viewModel::onSessionExpiryHandled
                        )

                        // Drawn over the app, not in place of it, so the screen underneath
                        // keeps its state and comes back as soon as the connection returns.
                        if (!isOnline) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .safeDrawingPadding(),
                                color = MaterialTheme.colorScheme.background
                            ) {
                                NoNetworkScreen(onTryAgain = viewModel::recheckConnection)
                            }
                        }
                    }
                }
            }
        }
    }
}
