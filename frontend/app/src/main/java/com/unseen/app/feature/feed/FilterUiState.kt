package com.unseen.app.feature.feed

import androidx.annotation.StringRes
import com.unseen.app.core.domain.model.Place
import com.unseen.app.core.domain.model.PlaceCategory
import com.unseen.app.core.domain.model.Province

// What the Filtered Places screen draws. The two "selected" values are what the user has picked
// but not applied yet, so Cancel-by-leaving never changes the list that is already shown.
data class FilterUiState(
    val selectedProvince: Province? = null,
    val selectedCategory: PlaceCategory? = null,
    val places: List<Place> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    // The snackbar text after bookmarking from a card.
    @param:StringRes val message: Int? = null
)
