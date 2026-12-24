package com.unseen.app.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unseen.app.R
import com.unseen.app.core.domain.model.Place
import com.unseen.app.core.domain.repository.PlaceRepository
import com.unseen.app.core.domain.repository.SavedRepository
import com.unseen.app.core.session.ConnectivityObserver
import dagger.hilt.android.lifecycle.HiltViewModel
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

    // Room first: whatever was cached appears straight away, with no wait for the network.
    private fun observeCachedPlaces() {
        viewModelScope.launch {
            placeRepository.observePlaces(null, null)
                .catch { error ->
                    println("[feed] could not read the cached places: $error")
                    _uiState.update { it.copy(isLoading = false) }
                }
                .collect { places ->
                    println("[feed] showing ${places.size} cached places")
                    _uiState.update { it.copy(places = places) }
                }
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
}
