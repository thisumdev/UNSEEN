package com.unseen.app.feature.place

import androidx.annotation.StringRes
import com.unseen.app.core.domain.model.PlaceCategory
import com.unseen.app.core.domain.model.Province

// Which confirmation is on screen, if any. D1 and D2 share one entry because the screen
// is the same form in create and edit mode; D3 is the discard warning.
enum class CreateEditDialog { CONFIRM_SAVE, DISCARD }

// Everything the Create / Edit Place form draws. Photos already on the server are kept apart
// from newly picked ones, because only the new ones still have to be uploaded.
data class CreateEditUiState(
    val isEditing: Boolean = false,
    val title: String = "",
    val province: Province? = null,
    // One province per place, but up to three categories.
    val categories: List<PlaceCategory> = emptyList(),
    val exactLocation: String = "",
    val description: String = "",
    val existingPhotoUrls: List<String> = emptyList(),
    val newPhotoUris: List<String> = emptyList(),
    val removedPhotoUrls: List<String> = emptyList(),
    val hasChanges: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    @param:StringRes val titleError: Int? = null,
    @param:StringRes val provinceError: Int? = null,
    @param:StringRes val categoryError: Int? = null,
    @param:StringRes val locationError: Int? = null,
    @param:StringRes val descriptionError: Int? = null,
    @param:StringRes val photoError: Int? = null,
    val errorMessage: String? = null,
    val dialog: CreateEditDialog? = null,
    // Set once the post is saved; the screen uses it to open the new Place Details.
    val savedPlaceId: String? = null,
    val leaveWithoutSaving: Boolean = false
)
