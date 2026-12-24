package com.unseen.app.feature.auth

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.core.domain.model.UserRole
import com.unseen.app.ui.screens.auth.AccountSetupScreen
import com.unseen.app.ui.screens.auth.RegisterScreen

// Registering signs the new member straight in, so this route navigates the same way Login does.
// It also owns the photo picker, which needs a Composable to live in.
@Composable
fun RegisterRoute(
    onSignedIn: (UserRole) -> Unit,
    onGoToLogin: () -> Unit,
    onOpenLegal: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.onPhotoPicked(uri.toString())
    }

    LaunchedEffect(uiState.signedInAs) {
        uiState.signedInAs?.let(onSignedIn)
    }

    // On the setup page the system back button returns to the form, not out of registration.
    BackHandler(enabled = uiState.step == RegisterStep.SETUP) {
        viewModel.onBackToDetails()
    }

    if (uiState.step == RegisterStep.SETUP) {
        AccountSetupScreen(
            uiState = uiState,
            onPickPhoto = {
                photoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onBioChange = viewModel::onBioChange,
            onBack = viewModel::onBackToDetails,
            onSubmit = viewModel::onSubmit
        )
    } else {
        RegisterScreen(
            uiState = uiState,
            onFullNameChange = viewModel::onFullNameChange,
            onEmailChange = viewModel::onEmailChange,
            onPasswordChange = viewModel::onPasswordChange,
            onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
            onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
            onTermsChange = viewModel::onTermsChange,
            onOpenLegal = onOpenLegal,
            onSubmit = viewModel::onContinue,
            onGoToLogin = onGoToLogin
        )
    }
}
