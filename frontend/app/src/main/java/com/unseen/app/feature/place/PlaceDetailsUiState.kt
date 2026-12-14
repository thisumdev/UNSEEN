package com.unseen.app.feature.place

import com.unseen.app.core.domain.model.Place

// Place Details and the Photo Gallery both read one cached place, so they share this state.
data class PlaceDetailsUiState(
    val place: Place? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
