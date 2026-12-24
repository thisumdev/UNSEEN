package com.unseen.app.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.R
import com.unseen.app.core.domain.model.Place
import com.unseen.app.core.domain.model.PlaceCategory
import com.unseen.app.core.domain.model.Province
import com.unseen.app.core.domain.repository.PlaceRepository
import com.unseen.app.core.domain.repository.SavedRepository
import com.unseen.app.core.session.ConnectivityObserver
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
class FeedViewModel @Inject constructor(
    private val placeRepository: PlaceRepository,
    private val savedRepository: SavedRepository,
    private val connectivityObserver: ConnectivityObserver
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    // Applying a new filter re-reads the cache, so the old collection has to be stopped first.
    private var placesJob: Job? = null

    init {
        observeCachedPlaces()
        observeConnection()
        refresh()
    }

    // When the connection comes back the feed pulls fresh places on its own, so the member
    // does not have to pull to refresh after browsing offline.
    private fun observeConnection() {
        viewModelScope.launch {
            var wasOffline = !connectivityObserver.isOnline()
            connectivityObserver.online
                .catch { error -> println("[feed] could not watch the connection: $error") }
                .collect { online ->
                    if (online && wasOffline) {
                        println("[feed] connection returned, reloading the feed")
                        refresh()
                    }
                    wasOffline = !online
                }
        }
    }

    // Picking the same province again removes it; the fourth one is refused with a message,
    // because the spec allows three of each at most.
    fun onProvinceSelected(province: Province) {
        val current = _uiState.value.selectedProvinces
        when {
            current.contains(province) ->
                _uiState.update { it.copy(selectedProvinces = current - province) }

            current.size >= MAX_PICKS -> {
                println("[feed] province limit reached, ignoring $province")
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
                println("[feed] category limit reached, ignoring $category")
                _uiState.update { it.copy(message = R.string.filter_limit_reached) }
            }

            else -> _uiState.update { it.copy(selectedCategories = current + category) }
        }
    }

    fun onRemoveProvince(province: Province) {
        _uiState.update {
            it.copy(
                selectedProvinces = it.selectedProvinces - province,
                appliedProvinces = it.appliedProvinces - province
            )
        }
        observeCachedPlaces()
    }

    fun onRemoveCategory(category: PlaceCategory) {
        _uiState.update {
            it.copy(
                selectedCategories = it.selectedCategories - category,
                appliedCategories = it.appliedCategories - category
            )
        }
        observeCachedPlaces()
    }

    fun onApplyFilters() {
        val state = _uiState.value
        println(
            "[feed] applying provinces=${state.selectedProvinces.size} " +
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

    fun onClearFilters() {
        println("[feed] filters cleared")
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

    // Room first: whatever was cached appears straight away, with no wait for the network.
    private fun observeCachedPlaces() {
        placesJob?.cancel()
        placesJob = viewModelScope.launch {
            placeRepository.observePlaces(null, null)
                .catch { error ->
                    println("[feed] could not read the cached places: $error")
                    _uiState.update { it.copy(isLoading = false) }
                }
                .collect { places ->
                    println("[feed] showing ${places.size} cached places")
                    _uiState.update { it.copy(places = matching(places, it)) }
                }
        }
    }

    // The whole cache is read and narrowed here, because the Room query takes only one province
    // and one category and the member may now pick three of each.
    private fun matching(places: List<Place>, state: FeedUiState): List<Place> {
        val provinces = state.appliedProvinces.map { it.apiName }
        val categories = state.appliedCategories.map { it.apiName }

        return places.filter { place ->
            val provinceOk = provinces.isEmpty() || place.province in provinces
            // A place can carry up to three categories, so one match is enough.
            val categoryOk = categories.isEmpty() || place.categories.any { it in categories }
            provinceOk && categoryOk
        }
    }

    // Bookmarking from a card; the repository writes the new flag into Room.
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
                    println("[feed] save failed: ${error.message}")
                    _uiState.update { it.copy(errorMessage = error.message) }
                }
            )
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = placeRepository.refreshPlaces(null, null)
            result.fold(
                onSuccess = { _uiState.update { it.copy(isLoading = false) } },
                onFailure = { error ->
                    println("[feed] refresh failed: ${error.message}")
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.message)
                    }
                }
            )
        }
    }

    private companion object {
        // The spec allows three provinces and three categories in one filter.
        const val MAX_PICKS = 3
    }
}
