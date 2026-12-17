package com.unseen.app.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.R
import com.unseen.app.core.domain.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val MAX_BIO = 200

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        observeProfile()
        refresh()
    }

    private fun observeProfile() {
        viewModelScope.launch {
            profileRepository.observeProfile()
                .catch { error ->
                    println("[profile] could not read the cached profile: $error")
                    _uiState.update { it.copy(isLoading = false) }
                }
                .collect { profile ->
                    _uiState.update { it.copy(profile = profile) }
                }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            profileRepository.refreshProfile().fold(
                onSuccess = { _uiState.update { it.copy(isLoading = false) } },
                onFailure = { error ->
                    println("[profile] refresh failed: ${error.message}")
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
            )
        }
    }

    // The dialog starts from whatever the profile holds now, so nothing looks wiped.
    fun onEditClicked() {
        val profile = _uiState.value.profile ?: return
        _uiState.update {
            it.copy(
                editedName = profile.displayName,
                editedBio = profile.bio.orEmpty(),
                editError = null
            )
        }
    }

    fun onEditedNameChange(value: String) {
        _uiState.update { it.copy(editedName = value, editError = null) }
    }

    fun onEditedBioChange(value: String) {
        if (value.length > MAX_BIO) return
        _uiState.update { it.copy(editedBio = value, editError = null) }
    }

    fun onCancelEdit() {
        _uiState.update { it.copy(editedName = null, editedBio = "", editError = null) }
    }

    fun onSaveProfile() {
        val state = _uiState.value
        val name = state.editedName?.trim() ?: return

        // The same name limits the backend enforces, so a bad form never leaves the phone.
        if (name.length !in 2..60) {
            println("[profile] edit blocked by validation")
            _uiState.update { it.copy(editError = R.string.error_name_length) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            profileRepository.saveProfileDetails(name, state.editedBio.trim()).fold(
                onSuccess = {
                    println("[profile] details saved")
                    _uiState.update {
                        it.copy(isSaving = false, editedName = null, editedBio = "")
                    }
                },
                onFailure = { error ->
                    println("[profile] details not saved: ${error.message}")
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = error.message)
                    }
                }
            )
        }
    }

    fun onPhotoPicked(uri: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            profileRepository.saveAvatar(uri).fold(
                onSuccess = {
                    println("[profile] new photo saved")
                    _uiState.update { it.copy(isSaving = false) }
                },
                onFailure = { error ->
                    println("[profile] photo not saved: ${error.message}")
                    _uiState.update { it.copy(isSaving = false, errorMessage = error.message) }
                }
            )
        }
    }
}
