package com.unseen.app.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.core.domain.model.UserRole
import com.unseen.app.ui.screens.auth.LoginScreen

// Connects the Login screen to its ViewModel and turns a successful login into navigation.
// The screen itself lives in ui/screens and knows nothing about either.
@Composable
fun LoginRoute(
    onSignedIn: (UserRole) -> Unit,
    onGoToRegister: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.signedInAs) {
        uiState.signedInAs?.let(onSignedIn)
    }

    LoginScreen(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
        onToggleKeepSignedIn = viewModel::onToggleKeepSignedIn,
        onSubmit = viewModel::onSubmit,
        onGoToRegister = onGoToRegister
    )
}
