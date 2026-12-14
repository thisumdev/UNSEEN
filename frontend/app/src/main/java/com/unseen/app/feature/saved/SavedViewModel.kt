package com.unseen.app.feature.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.R
import com.unseen.app.core.domain.model.Place
import com.unseen.app.core.domain.repository.SavedRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SavedViewModel @Inject constructor(
    private val savedRepository: SavedRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavedUiState())
    val uiState: StateFlow<SavedUiState> = _uiState.asStateFlow()

    init {
        observeSaved()
        refresh()
    }

    private fun observeSaved() {
        viewModelScope.launch {
            savedRepository.observeSaved()
                .catch { error ->
                    println("[saved] could not read the cached bookmarks: $error")
                    _uiState.update { it.copy(isLoading = false) }
                }
                .collect { places ->
                    println("[saved] showing ${places.size} saved places")
                    _uiState.update { it.copy(places = places) }
                }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            savedRepository.refreshSaved().fold(
                onSuccess = { _uiState.update { it.copy(isLoading = false) } },
                onFailure = { error ->
                    println("[saved] refresh failed: ${error.message}")
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
            )
        }
    }

    // Tapping the bookmark on this screen always means "remove it from my saved places".
    fun onToggleSave(place: Place) {
        viewModelScope.launch {
            savedRepository.toggleSave(place.id, place.isSaved).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            message = if (place.isSaved) R.string.saved_removed else R.string.saved_added
                        )
                    }
                },
                onFailure = { error ->
                    println("[saved] could not change the bookmark: ${error.message}")
                    _uiState.update { it.copy(errorMessage = error.message) }
                }
            )
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }
}
