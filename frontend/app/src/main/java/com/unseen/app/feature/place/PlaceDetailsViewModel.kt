package com.unseen.app.feature.place

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.R
import com.unseen.app.core.domain.repository.EngagementRepository
import com.unseen.app.core.domain.repository.PlaceRepository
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
class PlaceDetailsViewModel @Inject constructor(
    private val placeRepository: PlaceRepository,
    private val engagementRepository: EngagementRepository,
    private val savedRepository: SavedRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val placeId: String = savedStateHandle.get<String>("placeId").orEmpty()

    private val _uiState = MutableStateFlow(PlaceDetailsUiState())
    val uiState: StateFlow<PlaceDetailsUiState> = _uiState.asStateFlow()

    init {
        observeCachedPlace()
        refresh()
    }

    private fun observeCachedPlace() {
        viewModelScope.launch {
            placeRepository.observePlace(placeId)
                .catch { error ->
                    println("[details] could not read the cached place: $error")
                    _uiState.update { it.copy(isLoading = false) }
                }
                .collect { place ->
                    _uiState.update { it.copy(place = place) }
                }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = placeRepository.refreshPlace(placeId)
            result.fold(
                onSuccess = { _uiState.update { it.copy(isLoading = false) } },
                onFailure = { error ->
                    println("[details] refresh failed for $placeId: ${error.message}")
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
            )
        }
    }

    // The like call writes the updated place into Room, so the heart redraws by itself.
    fun onToggleLike() {
        viewModelScope.launch {
            engagementRepository.toggleLike(placeId).onFailure { error ->
                println("[details] like failed: ${error.message}")
                _uiState.update { it.copy(errorMessage = error.message) }
            }
        }
    }

    fun onToggleSave() {
        val place = _uiState.value.place ?: return
        viewModelScope.launch {
            savedRepository.toggleSave(placeId, place.isSaved).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            message = if (place.isSaved) {
                                R.string.saved_removed
                            } else {
                                R.string.saved_added
                            }
                        )
                    }
                },
                onFailure = { error ->
                    println("[details] save failed: ${error.message}")
                    _uiState.update { it.copy(errorMessage = error.message) }
                }
            )
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }
}
