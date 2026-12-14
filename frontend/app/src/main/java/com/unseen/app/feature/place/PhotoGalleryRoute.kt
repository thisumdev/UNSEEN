package com.unseen.app.feature.place

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.ui.screens.place.PhotoGalleryScreen

@Composable
fun PhotoGalleryRoute(
    onBack: () -> Unit,
    viewModel: PhotoGalleryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PhotoGalleryScreen(uiState = uiState, onBack = onBack)
}
