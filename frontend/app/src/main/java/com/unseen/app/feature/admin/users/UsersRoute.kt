package com.unseen.app.feature.admin.users

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.ui.screens.admin.UserManagementScreen

@Composable
fun UsersRoute(
    onLogout: () -> Unit,
    viewModel: UsersViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    UserManagementScreen(
        uiState = uiState,
        onLogout = onLogout,
        onDeleteClicked = viewModel::onDeleteClicked,
        onConfirmDelete = viewModel::onConfirmDelete,
        onDismissDialog = viewModel::onDismissDialog,
        onRetry = viewModel::load,
        onMessageShown = viewModel::onMessageShown
    )
}
