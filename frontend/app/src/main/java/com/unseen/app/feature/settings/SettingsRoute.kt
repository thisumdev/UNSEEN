package com.unseen.app.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.ui.screens.settings.SettingsScreen

@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    onOpenLegal: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) onLoggedOut()
    }

    SettingsScreen(
        uiState = uiState,
        onBack = onBack,
        onOpenLegal = onOpenLegal,
        onThemeSelected = viewModel::onThemeSelected,
        onEditNameClicked = viewModel::onEditNameClicked,
        onEditedNameChange = viewModel::onEditedNameChange,
        onSaveName = viewModel::onSaveName,
        onCancelEditName = viewModel::onCancelEditName,
        onLogoutClicked = viewModel::onLogoutClicked,
        onConfirmLogout = viewModel::onConfirmLogout,
        onDismissDialog = viewModel::onDismissDialog
    )
}
