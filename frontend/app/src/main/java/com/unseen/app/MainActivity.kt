package com.unseen.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.unseen.app.ui.theme.UnseenTheme
import dagger.hilt.android.AndroidEntryPoint

// @AndroidEntryPoint lets Hilt inject into this activity and into the ViewModels its screens use.
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UnseenTheme {
                // The NavHost takes this place once the Login and Register screens exist.
                Scaffold(modifier = Modifier.fillMaxSize()) { }
            }
        }
    }
}
