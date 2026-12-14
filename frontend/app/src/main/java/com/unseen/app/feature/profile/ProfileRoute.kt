package com.unseen.app.feature.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.ui.screens.profile.ProfileScreen

@Composable
fun ProfileRoute(
    onOpenMyUploads: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ProfileScreen(
        uiState = uiState,
        onOpenMyUploads = onOpenMyUploads,
        onOpenSettings = onOpenSettings,
        onRetry = viewModel::refresh
    )
}
