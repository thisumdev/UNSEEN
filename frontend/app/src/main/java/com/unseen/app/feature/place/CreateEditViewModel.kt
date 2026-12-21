package com.unseen.app.feature.place

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.R
import com.unseen.app.core.domain.model.PlaceCategory
import com.unseen.app.core.domain.model.PlaceForm
import com.unseen.app.core.domain.model.Province
import com.unseen.app.core.domain.repository.PlaceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// The same screen creates a new place and edits an existing one; the route argument decides which.
@HiltViewModel
class CreateEditViewModel @Inject constructor(
    private val placeRepository: PlaceRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val placeId: String? = savedStateHandle.get<String>("placeId")

    private val _uiState = MutableStateFlow(CreateEditUiState(isEditing = placeId != null))
    val uiState: StateFlow<CreateEditUiState> = _uiState.asStateFlow()

    init {
        if (placeId != null) {
            loadPlace(placeId)
        }
    }

    private fun loadPlace(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            // Best effort: if the refresh fails the cached copy is still good enough to edit.
            placeRepository.refreshPlace(id)
            val place = placeRepository.observePlace(id).firstOrNull()

            if (place == null) {
                println("[create] place $id could not be loaded")
                _uiState.update { it.copy(isLoading = false, errorMessage = "Could not open this post.") }
                return@launch
            }

            println("[create] editing ${place.id}")
            _uiState.update {
                it.copy(
                    isLoading = false,
                    title = place.title,
                    province = Province.entries.firstOrNull { entry -> entry.apiName == place.province },
                    categories = place.categories.mapNotNull { name ->
                        PlaceCategory.entries.firstOrNull { entry -> entry.apiName == name }
                    },
                    exactLocation = place.exactLocation,
                    description = place.description,
                    existingPhotoUrls = place.photoUrls
                )
            }
        }
    }

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(title = value, titleError = null, hasChanges = true) }
    }

    fun onProvinceSelected(province: Province) {
        _uiState.update { it.copy(province = province, provinceError = null, hasChanges = true) }
    }

    // Picking the same category again removes it, and the fourth one is refused: the backend
    // keeps all of them in one short text field.
    fun onCategorySelected(category: PlaceCategory) {
        val current = _uiState.value.categories
        when {
            current.contains(category) ->
                _uiState.update { it.copy(categories = current - category, hasChanges = true) }

            current.size >= MAX_CATEGORIES -> {
                println("[create] category limit reached, ignoring $category")
                _uiState.update { it.copy(categoryError = R.string.error_category_limit) }
            }

            else -> _uiState.update {
                it.copy(categories = current + category, categoryError = null, hasChanges = true)
            }
        }
    }

    fun onRemoveCategory(category: PlaceCategory) {
        _uiState.update { it.copy(categories = it.categories - category, hasChanges = true) }
    }

    fun onLocationChange(value: String) {
        _uiState.update { it.copy(exactLocation = value, locationError = null, hasChanges = true) }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(description = value, descriptionError = null, hasChanges = true) }
    }

    fun onPhotosPicked(uris: List<String>) {
        val state = _uiState.value
        val room = MAX_PHOTOS - photoCount(state)
        if (room <= 0) {
            _uiState.update { it.copy(photoError = R.string.error_photo_limit) }
            return
        }

        // Quietly keep only as many as still fit, and say so if some were dropped.
        val accepted = uris.take(room)
        println("[create] picked ${uris.size} photos, keeping ${accepted.size}")
        _uiState.update {
            it.copy(
                newPhotoUris = it.newPhotoUris + accepted,
                photoError = if (accepted.size < uris.size) R.string.error_photo_limit else null,
                hasChanges = true
            )
        }
    }

    fun onRemoveNewPhoto(uri: String) {
        _uiState.update {
            it.copy(newPhotoUris = it.newPhotoUris - uri, photoError = null, hasChanges = true)
        }
    }

    fun onRemoveExistingPhoto(url: String) {
        _uiState.update {
            it.copy(
                existingPhotoUrls = it.existingPhotoUrls - url,
                removedPhotoUrls = it.removedPhotoUrls + url,
                photoError = null,
                hasChanges = true
            )
        }
    }

    // D1 / D2: validate first, so the dialog only appears for a form that can actually be sent.
    fun onSubmit() {
        val state = _uiState.value
        val titleError = if (state.title.trim().length !in 3..120) R.string.error_title_length else null
        val provinceError = if (state.province == null) R.string.error_province_required else null
        val categoryError = if (state.categories.isEmpty()) R.string.error_category_required else null
        val locationError =
            if (state.exactLocation.trim().length !in 3..200) R.string.error_location_length else null
        val descriptionError =
            if (state.description.trim().length !in 10..2000) R.string.error_description_length else null

        val hasError = listOfNotNull(
            titleError, provinceError, categoryError, locationError, descriptionError
        ).isNotEmpty()

        if (hasError) {
            println("[create] blocked by validation")
            _uiState.update {
                it.copy(
                    titleError = titleError,
                    provinceError = provinceError,
                    categoryError = categoryError,
                    locationError = locationError,
                    descriptionError = descriptionError
                )
            }
            return
        }

        _uiState.update { it.copy(dialog = CreateEditDialog.CONFIRM_SAVE) }
    }

    fun onConfirmSave() {
        val state = _uiState.value
        val province = state.province ?: return
        if (state.categories.isEmpty()) return

        val form = PlaceForm(
            title = state.title,
            province = province.apiName,
            exactLocation = state.exactLocation,
            // The API takes one short text, so the chosen categories go in comma separated.
            category = state.categories.joinToString(", ") { it.apiName },
            description = state.description
        )

        viewModelScope.launch {
            _uiState.update { it.copy(dialog = null, isSaving = true, errorMessage = null) }

            val result = if (placeId == null) {
                placeRepository.createPlace(form, state.newPhotoUris)
            } else {
                placeRepository.updatePlace(
                    placeId = placeId,
                    form = form,
                    newPhotoUris = state.newPhotoUris,
                    removedPhotoUrls = state.removedPhotoUrls
                )
            }

            result.fold(
                onSuccess = { savedId ->
                    println("[create] saved $savedId")
                    _uiState.update { it.copy(isSaving = false, savedPlaceId = savedId) }
                },
                onFailure = { error ->
                    println("[create] save failed: ${error.message}")
                    _uiState.update { it.copy(isSaving = false, errorMessage = error.message) }
                }
            )
        }
    }

    // D3: leaving with unsaved input asks first; an untouched form just closes.
    fun onBackPressed() {
        if (_uiState.value.hasChanges) {
            _uiState.update { it.copy(dialog = CreateEditDialog.DISCARD) }
        } else {
            _uiState.update { it.copy(leaveWithoutSaving = true) }
        }
    }

    fun onConfirmDiscard() {
        println("[create] changes discarded")
        _uiState.update { it.copy(dialog = null, leaveWithoutSaving = true) }
    }

    fun onDismissDialog() {
        _uiState.update { it.copy(dialog = null) }
    }

    private fun photoCount(state: CreateEditUiState) =
        state.existingPhotoUrls.size + state.newPhotoUris.size

    private companion object {
        // The backend refuses more than this, so the form stops the user earlier.
        const val MAX_PHOTOS = 5

        // Three category names joined with commas still fit the backend's 40 character field.
        const val MAX_CATEGORIES = 3
    }
}
