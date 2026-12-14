package com.unseen.app.feature.place

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.core.domain.repository.PlaceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// The gallery only shows photos that are already cached, so it never calls the network itself.
@HiltViewModel
class PhotoGalleryViewModel @Inject constructor(
    placeRepository: PlaceRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val placeId: String = savedStateHandle.get<String>("placeId").orEmpty()

    private val _uiState = MutableStateFlow(PlaceDetailsUiState())
    val uiState: StateFlow<PlaceDetailsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            placeRepository.observePlace(placeId)
                .catch { error ->
                    println("[gallery] could not read the cached place: $error")
                    _uiState.update { it.copy(isLoading = false) }
                }
                .collect { place ->
                    _uiState.update { it.copy(place = place, isLoading = false) }
                }
        }
    }
}
