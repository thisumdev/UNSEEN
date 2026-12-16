package com.unseen.app.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.R
import com.unseen.app.core.domain.model.Place
import com.unseen.app.core.domain.model.PlaceCategory
import com.unseen.app.core.domain.model.Province
import com.unseen.app.core.domain.repository.PlaceRepository
import com.unseen.app.core.domain.repository.SavedRepository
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
class FilterViewModel @Inject constructor(
    private val placeRepository: PlaceRepository,
    private val savedRepository: SavedRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FilterUiState())
    val uiState: StateFlow<FilterUiState> = _uiState.asStateFlow()

    // Applying a new filter starts a new Room query, so the old one has to be stopped first.
    private var placesJob: Job? = null

    init {
        observeCachedPlaces(null, null)
    }

    fun onProvinceSelected(province: Province?) {
        _uiState.update { it.copy(selectedProvince = province) }
    }

    fun onCategorySelected(category: PlaceCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun onApply() {
        val state = _uiState.value
        val province = state.selectedProvince?.apiName
        val category = state.selectedCategory?.apiName
        println("[filter] applying province=$province category=$category")
        observeCachedPlaces(province, category)
        refresh(province, category)
    }

    fun onClear() {
        println("[filter] filters cleared")
        _uiState.update { it.copy(selectedProvince = null, selectedCategory = null) }
        observeCachedPlaces(null, null)
        refresh(null, null)
    }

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
                    println("[filter] save failed: ${error.message}")
                    _uiState.update { it.copy(errorMessage = error.message) }
                }
            )
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }

    fun onRetry() {
        val state = _uiState.value
        refresh(state.selectedProvince?.apiName, state.selectedCategory?.apiName)
    }

    private fun observeCachedPlaces(province: String?, category: String?) {
        placesJob?.cancel()
        placesJob = viewModelScope.launch {
            placeRepository.observePlaces(province, category)
                .catch { error ->
                    println("[filter] could not read the cached places: $error")
                    _uiState.update { it.copy(isLoading = false) }
                }
                .collect { places ->
                    _uiState.update { it.copy(places = places) }
                }
        }
    }

    private fun refresh(province: String?, category: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = placeRepository.refreshPlaces(province, category)
            result.fold(
                onSuccess = { _uiState.update { it.copy(isLoading = false) } },
                onFailure = { error ->
                    println("[filter] refresh failed: ${error.message}")
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
            )
        }
    }
}
