package com.unseen.app.feature.uploads

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.ui.screens.uploads.MyUploadsScreen

@Composable
fun UploadsRoute(
    onBack: () -> Unit,
    onOpenPlace: (String) -> Unit,
    onEditPlace: (String) -> Unit,
    viewModel: UploadsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MyUploadsScreen(
        uiState = uiState,
        onBack = onBack,
        onOpenPlace = onOpenPlace,
        onEditPlace = onEditPlace,
        onDeleteClicked = viewModel::onDeleteClicked,
        onConfirmDelete = viewModel::onConfirmDelete,
        onDismissDialog = viewModel::onDismissDialog,
        onRetry = viewModel::refresh,
        onMessageShown = viewModel::onMessageShown
    )
}
