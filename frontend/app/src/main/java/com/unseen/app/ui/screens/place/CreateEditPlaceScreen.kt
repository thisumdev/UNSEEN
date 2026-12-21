package com.unseen.app.ui.screens.place

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Row
import coil3.compose.AsyncImage
import com.unseen.app.R
import com.unseen.app.core.domain.model.PlaceCategory
import com.unseen.app.core.domain.model.Province
import com.unseen.app.feature.place.CreateEditDialog
import com.unseen.app.feature.place.CreateEditUiState
import com.unseen.app.ui.components.AppButton
import com.unseen.app.ui.components.AppChip
import com.unseen.app.ui.components.AppDropdownField
import com.unseen.app.ui.components.AppTextField
import com.unseen.app.ui.components.AppTopBar
import com.unseen.app.ui.components.ConfirmDialog
import com.unseen.app.ui.components.LoadingState
import com.unseen.app.ui.theme.Dimens

// Screen 07: one form for both creating and editing a place, with dialogs D1, D2 and D3.
@Composable
fun CreateEditPlaceScreen(
    uiState: CreateEditUiState,
    onBack: (() -> Unit)?,
    onTitleChange: (String) -> Unit,
    onProvinceSelected: (Province) -> Unit,
    onCategorySelected: (PlaceCategory) -> Unit,
    onRemoveCategory: (PlaceCategory) -> Unit,
    onLocationChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onAddPhotos: () -> Unit,
    onRemoveNewPhoto: (String) -> Unit,
    onRemoveExistingPhoto: (String) -> Unit,
    onSubmit: () -> Unit,
    onConfirmSave: () -> Unit,
    onConfirmDiscard: () -> Unit,
    onDismissDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val screenTitle = if (uiState.isEditing) {
        stringResource(R.string.create_title_edit)
    } else {
        stringResource(R.string.create_title_new)
    }

    Scaffold(
        // The nav graph already pads for the system bars; this one must not pad again.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = screenTitle,
                onBack = onBack,
                // As a tab it carries the large green title; as Edit it keeps the small one.
                titleStyle = if (onBack == null) MaterialTheme.typography.titleLarge else null,
                titleColor = if (onBack == null) MaterialTheme.colorScheme.primary else null
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            LoadingState(modifier = Modifier.padding(innerPadding))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Dimens.ScreenPadding)
        ) {
            // The top bar already names the screen, so the form opens with the line of
            // explanation and the mode pill only.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            if (uiState.isEditing) {
                                R.string.create_subtitle_edit
                            } else {
                                R.string.create_subtitle_new
                            }
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                    Text(
                        text = stringResource(
                            if (uiState.isEditing) {
                                R.string.create_mode_edit
                            } else {
                                R.string.create_mode_new
                            }
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(
                            horizontal = Dimens.SpaceMedium,
                            vertical = Dimens.SpaceExtraSmall
                        )
                    )
                }
            }

            Spacer(Modifier.height(Dimens.SpaceLarge))
            AppTextField(
                label = stringResource(R.string.create_field_title),
                value = uiState.title,
                onValueChange = onTitleChange,
                placeholder = stringResource(R.string.create_hint_title),
                error = uiState.titleError?.let { stringResource(it) }
            )

            Spacer(Modifier.height(Dimens.SpaceMedium))
            AppDropdownField(
                label = stringResource(R.string.create_field_category),
                selectedText = if (uiState.categories.isEmpty()) {
                    stringResource(R.string.create_pick_category)
                } else {
                    uiState.categories.joinToString { it.apiName }
                },
                options = PlaceCategory.entries.map { it.apiName },
                onSelect = { index -> onCategorySelected(PlaceCategory.entries[index]) },
                error = uiState.categoryError?.let { stringResource(it) }
            )
            // The chosen categories sit under the picker so they can be dropped one by one.
            if (uiState.categories.isNotEmpty()) {
                Spacer(Modifier.height(Dimens.SpaceSmall))
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)) {
                    uiState.categories.forEach { category ->
                        AppChip(
                            text = category.apiName,
                            onRemove = { onRemoveCategory(category) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(Dimens.SpaceMedium))
            AppDropdownField(
                label = stringResource(R.string.create_field_province),
                selectedText = uiState.province?.apiName
                    ?: stringResource(R.string.create_pick_province),
                options = Province.entries.map { it.apiName },
                onSelect = { index -> onProvinceSelected(Province.entries[index]) },
                error = uiState.provinceError?.let { stringResource(it) }
            )

            Spacer(Modifier.height(Dimens.SpaceMedium))
            AppTextField(
                label = stringResource(R.string.create_field_location),
                value = uiState.exactLocation,
                onValueChange = onLocationChange,
                placeholder = stringResource(R.string.create_hint_location),
                leadingIcon = R.drawable.ic_location,
                error = uiState.locationError?.let { stringResource(it) }
            )

            Spacer(Modifier.height(Dimens.SpaceMedium))
            PhotoRow(
                uiState = uiState,
                onAddPhotos = onAddPhotos,
                onRemoveNewPhoto = onRemoveNewPhoto,
                onRemoveExistingPhoto = onRemoveExistingPhoto
            )

            Spacer(Modifier.height(Dimens.SpaceMedium))
            AppTextField(
                label = stringResource(R.string.create_field_description),
                value = uiState.description,
                onValueChange = onDescriptionChange,
                placeholder = stringResource(R.string.create_hint_description),
                imeAction = ImeAction.Default,
                singleLine = false,
                modifier = Modifier.heightIn(min = Dimens.TouchTarget),
                error = uiState.descriptionError?.let { stringResource(it) },
                helperText = stringResource(R.string.create_description_counter, uiState.description.length)
            )

            if (uiState.errorMessage != null) {
                Spacer(Modifier.height(Dimens.SpaceSmall))
                Text(
                    text = uiState.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(Dimens.SpaceLarge))
            AppButton(
                text = if (uiState.isEditing) {
                    stringResource(R.string.create_action_save)
                } else {
                    stringResource(R.string.create_action_publish)
                },
                onClick = onSubmit,
                isLoading = uiState.isSaving
            )
            Spacer(Modifier.height(Dimens.SpaceLarge))
        }
    }

    // D1 and D2 confirm the save, D3 confirms leaving with unsaved input.
    when (uiState.dialog) {
        CreateEditDialog.CONFIRM_SAVE -> ConfirmDialog(
            title = stringResource(
                if (uiState.isEditing) R.string.dialog_save_title else R.string.dialog_publish_title
            ),
            message = stringResource(
                if (uiState.isEditing) R.string.dialog_save_message else R.string.dialog_publish_message
            ),
            confirmText = stringResource(
                if (uiState.isEditing) R.string.action_save else R.string.action_publish
            ),
            cancelText = stringResource(R.string.action_cancel),
            onConfirm = onConfirmSave,
            onDismiss = onDismissDialog
        )

        CreateEditDialog.DISCARD -> ConfirmDialog(
            title = stringResource(R.string.dialog_discard_title),
            message = stringResource(R.string.dialog_discard_message),
            confirmText = stringResource(R.string.action_discard),
            cancelText = stringResource(R.string.action_keep_editing),
            destructive = true,
            onConfirm = onConfirmDiscard,
            onDismiss = onDismissDialog
        )

        null -> Unit
    }
}

@Composable
private fun PhotoRow(
    uiState: CreateEditUiState,
    onAddPhotos: () -> Unit,
    onRemoveNewPhoto: (String) -> Unit,
    onRemoveExistingPhoto: (String) -> Unit
) {
    val total = uiState.existingPhotoUrls.size + uiState.newPhotoUris.size

    Text(
        text = stringResource(R.string.create_field_photos, total),
        style = MaterialTheme.typography.labelMedium
    )
    Spacer(Modifier.height(Dimens.SpaceSmall))

    LazyRow(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)) {
        items(uiState.existingPhotoUrls, key = { it }) { url ->
            PhotoThumbnail(model = url, onRemove = { onRemoveExistingPhoto(url) })
        }
        items(uiState.newPhotoUris, key = { it }) { uri ->
            PhotoThumbnail(model = uri, onRemove = { onRemoveNewPhoto(uri) })
        }
        item {
            AddPhotoTile(enabled = total < MAX_PHOTOS, onClick = onAddPhotos)
        }
    }

    if (uiState.photoError != null) {
        Spacer(Modifier.height(Dimens.SpaceExtraSmall))
        Text(
            text = stringResource(uiState.photoError),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
private fun PhotoThumbnail(model: String, onRemove: () -> Unit) {
    Box {
        AsyncImage(
            model = model,
            contentDescription = stringResource(R.string.create_photo_description),
            modifier = Modifier
                .size(PhotoTileSize)
                .clip(MaterialTheme.shapes.medium),
            contentScale = ContentScale.Crop
        )
        IconButton(
            onClick = onRemove,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.create_remove_photo),
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun AddPhotoTile(enabled: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .size(PhotoTileSize)
            .border(
                width = BorderWidth,
                color = MaterialTheme.colorScheme.outline,
                shape = MaterialTheme.shapes.medium
            )
            .clickable(enabled = enabled, onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = null,
                    tint = if (enabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Text(
                    text = stringResource(R.string.create_add_photo),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

private val PhotoTileSize = Dimens.TouchTarget * 2
private val BorderWidth = Dimens.SpaceExtraSmall / 4
private const val MAX_PHOTOS = 5
