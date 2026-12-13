package com.unseen.app.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.core.domain.model.UserRole
import com.unseen.app.ui.screens.auth.RegisterScreen

// Registering signs the new member straight in, so this route navigates the same way Login does.
@Composable
fun RegisterRoute(
    onSignedIn: (UserRole) -> Unit,
    onGoToLogin: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.signedInAs) {
        uiState.signedInAs?.let(onSignedIn)
    }

    RegisterScreen(
        uiState = uiState,
        onFullNameChange = viewModel::onFullNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
        onTermsChange = viewModel::onTermsChange,
        onSubmit = viewModel::onSubmit,
        onGoToLogin = onGoToLogin
    )
}
