package com.unseen.app.feature.uploads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.R
import com.unseen.app.core.domain.model.Place
import com.unseen.app.core.domain.repository.AuthRepository
import com.unseen.app.core.domain.repository.PlaceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UploadsViewModel @Inject constructor(
    private val placeRepository: PlaceRepository,
    authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UploadsUiState())
    val uiState: StateFlow<UploadsUiState> = _uiState.asStateFlow()

    // The query needs the signed-in member's id, which arrives from the stored session.
    private var placesJob: Job? = null

    init {
        viewModelScope.launch {
            authRepository.session.collect { session ->
                val userId = session?.userId
                if (userId != null) {
                    observeMyPlaces(userId)
                }
            }
        }
        refresh()
    }

    private fun observeMyPlaces(userId: String) {
        placesJob?.cancel()
        placesJob = viewModelScope.launch {
            placeRepository.observeMyPlaces(userId)
                .catch { error ->
                    println("[uploads] could not read my places: $error")
                    _uiState.update { it.copy(isLoading = false) }
                }
                .collect { places ->
                    println("[uploads] showing ${places.size} of my posts")
                    _uiState.update { it.copy(places = places) }
                }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            placeRepository.refreshPlaces(null, null).fold(
                onSuccess = { _uiState.update { it.copy(isLoading = false) } },
                onFailure = { error ->
                    println("[uploads] refresh failed: ${error.message}")
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
            )
        }
    }

    fun onDeleteClicked(place: Place) {
        _uiState.update { it.copy(pendingDelete = place) }
    }

    fun onDismissDialog() {
        _uiState.update { it.copy(pendingDelete = null) }
    }

    // D4: the post and its photos are gone for good once this succeeds.
    fun onConfirmDelete() {
        val place = _uiState.value.pendingDelete ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(pendingDelete = null) }
            placeRepository.deletePlace(place.id).fold(
                onSuccess = {
                    println("[uploads] deleted ${place.id}")
                    _uiState.update { it.copy(message = R.string.uploads_deleted) }
                },
                onFailure = { error ->
                    println("[uploads] delete failed: ${error.message}")
                    _uiState.update { it.copy(errorMessage = error.message) }
                }
            )
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }
}
