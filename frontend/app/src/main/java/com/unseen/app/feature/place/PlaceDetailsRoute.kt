package com.unseen.app.feature.place

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.ui.screens.place.PlaceDetailsScreen

@Composable
fun PlaceDetailsRoute(
    onBack: () -> Unit,
    onOpenGallery: (String) -> Unit,
    viewModel: PlaceDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PlaceDetailsScreen(
        uiState = uiState,
        onBack = onBack,
        onOpenGallery = onOpenGallery,
        onRetry = viewModel::refresh
    )
}
