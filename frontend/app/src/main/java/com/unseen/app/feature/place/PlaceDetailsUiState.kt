package com.unseen.app.feature.place

import androidx.annotation.StringRes
import com.unseen.app.core.domain.model.Place

// Place Details and the Photo Gallery both read one cached place, so they share this state.
data class PlaceDetailsUiState(
    val place: Place? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    // The snackbar text after saving or unsaving, cleared once it has been shown.
    @param:StringRes val message: Int? = null
)
