package com.unseen.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.core.domain.repository.AuthRepository
import com.unseen.app.core.domain.repository.ProfileRepository
import com.unseen.app.core.domain.repository.SyncRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val authRepository: AuthRepository,
    syncRepository: SyncRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            profileRepository.theme.collect { theme ->
                _uiState.update { it.copy(theme = theme) }
            }
        }
        viewModelScope.launch {
            syncRepository.pendingCount.collect { count ->
                _uiState.update { it.copy(pendingCount = count) }
            }
        }
        viewModelScope.launch {
            profileRepository.observeProfile().collect { profile ->
                if (profile != null) {
                    _uiState.update {
                        it.copy(displayName = profile.displayName, email = profile.email)
                    }
                }
            }
        }
    }

    fun onEditNameClicked() {
        _uiState.update { it.copy(editedName = it.displayName) }
    }

    fun onEditedNameChange(value: String) {
        _uiState.update { it.copy(editedName = value) }
    }

    fun onCancelEditName() {
        _uiState.update { it.copy(editedName = null) }
    }

    fun onSaveName() {
        val name = _uiState.value.editedName?.trim().orEmpty()
        // The backend rejects anything outside this range, so a bad name never leaves the phone.
        if (name.length !in 2..60) {
            println("[settings] name rejected by validation")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(editedName = null) }
            profileRepository.saveDisplayName(name).onFailure { error ->
                println("[settings] name not saved: ${error.message}")
                _uiState.update { it.copy(errorMessage = error.message) }
            }
        }
    }

    // The choice is stored on the phone first, so the screen redraws even if the server call fails.
    fun onThemeSelected(theme: String) {
        viewModelScope.launch {
            profileRepository.saveTheme(theme).onFailure { error ->
                println("[settings] theme not saved on the server: ${error.message}")
                _uiState.update { it.copy(errorMessage = error.message) }
            }
        }
    }

    fun onLogoutClicked() {
        val dialog = if (_uiState.value.pendingCount > 0) {
            SettingsDialog.UNSYNCED_LOG_OUT
        } else {
            SettingsDialog.LOG_OUT
        }
        _uiState.update { it.copy(dialog = dialog) }
    }

    fun onDismissDialog() {
        _uiState.update { it.copy(dialog = null) }
    }

    fun onConfirmLogout() {
        viewModelScope.launch {
            _uiState.update { it.copy(dialog = null) }
            // Logging out clears the token, the cache and the outbox, as the specification requires.
            authRepository.logout()
            println("[settings] logged out")
            _uiState.update { it.copy(isLoggedOut = true) }
        }
    }
}
