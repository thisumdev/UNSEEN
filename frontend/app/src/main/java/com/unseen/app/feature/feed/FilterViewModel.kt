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

    // Applying a new filter re-reads the cache, so the old collection has to be stopped first.
    private var placesJob: Job? = null

    init {
        observeCachedPlaces()
    }

    // Picking the same province again removes it; the fourth one is refused with a message,
    // because the API and the cache query only understand one value each.
    fun onProvinceSelected(province: Province) {
        val current = _uiState.value.selectedProvinces
        when {
            current.contains(province) ->
                _uiState.update { it.copy(selectedProvinces = current - province) }

            current.size >= MAX_PICKS -> {
                println("[filter] province limit reached, ignoring $province")
                _uiState.update { it.copy(message = R.string.filter_limit_reached) }
            }

            else -> _uiState.update { it.copy(selectedProvinces = current + province) }
        }
    }

    fun onCategorySelected(category: PlaceCategory) {
        val current = _uiState.value.selectedCategories
        when {
            current.contains(category) ->
                _uiState.update { it.copy(selectedCategories = current - category) }

            current.size >= MAX_PICKS -> {
                println("[filter] category limit reached, ignoring $category")
                _uiState.update { it.copy(message = R.string.filter_limit_reached) }
            }

            else -> _uiState.update { it.copy(selectedCategories = current + category) }
        }
    }

    fun onRemoveProvince(province: Province) {
        _uiState.update { it.copy(selectedProvinces = it.selectedProvinces - province) }
    }

    fun onRemoveCategory(category: PlaceCategory) {
        _uiState.update { it.copy(selectedCategories = it.selectedCategories - category) }
    }

    fun onApply() {
        val state = _uiState.value
        println(
            "[filter] applying provinces=${state.selectedProvinces.size} " +
                "categories=${state.selectedCategories.size}"
        )
        _uiState.update {
            it.copy(
                appliedProvinces = it.selectedProvinces,
                appliedCategories = it.selectedCategories
            )
        }
        observeCachedPlaces()
        refresh()
    }

    fun onClear() {
        println("[filter] filters cleared")
        _uiState.update {
            it.copy(
                selectedProvinces = emptyList(),
                selectedCategories = emptyList(),
                appliedProvinces = emptyList(),
                appliedCategories = emptyList()
            )
        }
        observeCachedPlaces()
        refresh()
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
        refresh()
    }

    // The whole cache is read and narrowed here, because the Room query takes only one province
    // and one category and the user may now pick three of each.
    private fun observeCachedPlaces() {
        placesJob?.cancel()
        placesJob = viewModelScope.launch {
            placeRepository.observePlaces(null, null)
                .catch { error ->
                    println("[filter] could not read the cached places: $error")
                    _uiState.update { it.copy(isLoading = false) }
                }
                .collect { places ->
                    _uiState.update { it.copy(places = matching(places, it)) }
                }
        }
    }

    private fun matching(places: List<Place>, state: FilterUiState): List<Place> {
        val provinces = state.appliedProvinces.map { it.apiName }
        val categories = state.appliedCategories.map { it.apiName }

        return places.filter { place ->
            val provinceOk = provinces.isEmpty() || place.province in provinces
            // A place can carry up to three categories, so one match is enough.
            val categoryOk = categories.isEmpty() || place.categories.any { it in categories }
            provinceOk && categoryOk
        }
    }

    // Nothing is passed to the server any more: a filtered refresh would only bring back part of
    // the feed, and the narrowing now happens on the phone.
    private fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = placeRepository.refreshPlaces(null, null)
            result.fold(
                onSuccess = { _uiState.update { it.copy(isLoading = false) } },
                onFailure = { error ->
                    println("[filter] refresh failed: ${error.message}")
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
            )
        }
    }

    private companion object {
        // The spec allows three provinces and three categories in one filter.
        const val MAX_PICKS = 3
    }
}
