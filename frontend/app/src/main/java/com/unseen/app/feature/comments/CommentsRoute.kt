package com.unseen.app.feature.comments

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.ui.screens.comments.CommentsScreen

@Composable
fun CommentsRoute(
    onBack: () -> Unit,
    viewModel: CommentsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CommentsScreen(
        uiState = uiState,
        onBack = onBack,
        onInputChange = viewModel::onInputChange,
        onSend = viewModel::onSend,
        onStartEdit = viewModel::onStartEdit,
        onCancelEdit = viewModel::onCancelEdit,
        onDeleteClicked = viewModel::onDeleteClicked,
        onConfirmDelete = viewModel::onConfirmDelete,
        onDismissDialog = viewModel::onDismissDialog,
        onToggleLike = viewModel::onToggleLike,
        onRetry = viewModel::loadComments,
        onMessageShown = viewModel::onMessageShown
    )
}
