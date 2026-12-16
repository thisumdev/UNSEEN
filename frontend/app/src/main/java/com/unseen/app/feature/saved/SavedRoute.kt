package com.unseen.app.feature.saved

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.ui.screens.saved.SavedPlacesScreen

@Composable
fun SavedRoute(
    onOpenPlace: (String) -> Unit,
    viewModel: SavedViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SavedPlacesScreen(
        uiState = uiState,
        onOpenPlace = onOpenPlace,
        onToggleSave = viewModel::onToggleSave,
        onRetry = viewModel::refresh,
        onMessageShown = viewModel::onMessageShown
    )
}
