package com.unseen.app.feature.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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

    // The picker needs a Composable to live in, so it belongs here and not in the ViewModel.
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onPhotoPicked(uri.toString())
        }
    }

    ProfileScreen(
        uiState = uiState,
        onOpenMyUploads = onOpenMyUploads,
        onOpenSettings = onOpenSettings,
        onRetry = viewModel::refresh,
        onEditClicked = viewModel::onEditClicked,
        onEditedNameChange = viewModel::onEditedNameChange,
        onEditedBioChange = viewModel::onEditedBioChange,
        onSaveProfile = viewModel::onSaveProfile,
        onCancelEdit = viewModel::onCancelEdit,
        onChangePhoto = {
            photoPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    )
}
