package com.unseen.app.feature.saved

import androidx.annotation.StringRes
import com.unseen.app.core.domain.model.Place

// What the Saved Places screen draws. The list comes from Room, so it opens with no internet.
data class SavedUiState(
    val places: List<Place> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    @param:StringRes val message: Int? = null
)
