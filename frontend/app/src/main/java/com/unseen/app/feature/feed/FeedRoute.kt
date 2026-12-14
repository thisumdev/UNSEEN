package com.unseen.app.feature.feed

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.ui.screens.place.FeedScreen

// Connects the Feed screen to its ViewModel and passes navigation back up to the nav graph.
@Composable
fun FeedRoute(
    onOpenPlace: (String) -> Unit,
    onOpenFilter: () -> Unit,
    onCreatePlace: () -> Unit,
    viewModel: FeedViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FeedScreen(
        uiState = uiState,
        onOpenPlace = onOpenPlace,
        onOpenFilter = onOpenFilter,
        onCreatePlace = onCreatePlace,
        onToggleSave = viewModel::onToggleSave,
        onRetry = viewModel::refresh,
        onMessageShown = viewModel::onMessageShown
    )
}
