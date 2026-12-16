package com.unseen.app.feature.admin.reports

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.ui.screens.admin.ReportReviewScreen

@Composable
fun ReportReviewRoute(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ReportReviewViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Once the decision is saved and its snackbar has been read, the queue is the right place
    // to be: it reloads itself and the post is gone from it.
    LaunchedEffect(uiState.isResolved) {
        if (uiState.isResolved) {
            onBack()
        }
    }

    ReportReviewScreen(
        uiState = uiState,
        onBack = onBack,
        onLogout = onLogout,
        onRemoveClicked = viewModel::onRemoveClicked,
        onKeepClicked = viewModel::onKeepClicked,
        onConfirmDialog = viewModel::onConfirmDialog,
        onDismissDialog = viewModel::onDismissDialog,
        onRetry = viewModel::load,
        onMessageShown = viewModel::onMessageShown
    )
}
