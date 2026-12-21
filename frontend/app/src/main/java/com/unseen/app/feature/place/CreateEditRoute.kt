package com.unseen.app.feature.place

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.unseen.app.ui.screens.place.CreateEditPlaceScreen

// Owns the photo picker and the system back button, because both need a Composable to live in.
@Composable
fun CreateEditRoute(
    // Null on the Create tab, which has nowhere to go back to; Edit passes a real one.
    onBack: (() -> Unit)?,
    onSaved: (String) -> Unit,
    viewModel: CreateEditViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(MAX_PICK)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.onPhotosPicked(uris.map { it.toString() })
        }
    }

    LaunchedEffect(uiState.savedPlaceId) {
        uiState.savedPlaceId?.let(onSaved)
    }

    LaunchedEffect(uiState.leaveWithoutSaving) {
        if (uiState.leaveWithoutSaving) onBack?.invoke()
    }

    // The system back button must ask the same question as the arrow in the top bar, but
    // only on Edit - on the Create tab back belongs to the tab bar.
    if (onBack != null) {
        BackHandler { viewModel.onBackPressed() }
    }

    CreateEditPlaceScreen(
        uiState = uiState,
        onBack = if (onBack != null) viewModel::onBackPressed else null,
        onTitleChange = viewModel::onTitleChange,
        onProvinceSelected = viewModel::onProvinceSelected,
        onCategorySelected = viewModel::onCategorySelected,
        onRemoveCategory = viewModel::onRemoveCategory,
        onLocationChange = viewModel::onLocationChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onAddPhotos = {
            photoPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        },
        onRemoveNewPhoto = viewModel::onRemoveNewPhoto,
        onRemoveExistingPhoto = viewModel::onRemoveExistingPhoto,
        onSubmit = viewModel::onSubmit,
        onConfirmSave = viewModel::onConfirmSave,
        onConfirmDiscard = viewModel::onConfirmDiscard,
        onDismissDialog = viewModel::onDismissDialog
    )
}

// The spec allows five photos per place, so the picker never offers more than that at once.
private const val MAX_PICK = 5
