package com.unseen.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.ui.navigation.UnseenNavGraph
import com.unseen.app.ui.theme.UnseenTheme
import dagger.hilt.android.AndroidEntryPoint

// @AndroidEntryPoint lets Hilt inject into this activity and into the ViewModels its screens use.
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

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

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Null while the stored session is still being read; drawing nothing avoids
                    // showing Login for a frame to someone who is already signed in.
                    if (startDestination != null) {
                        UnseenNavGraph(
                            startDestination = startDestination!!,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}
