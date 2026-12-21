package com.unseen.app.feature.feed

import androidx.annotation.StringRes
import com.unseen.app.core.domain.model.Place
import com.unseen.app.core.domain.model.PlaceCategory
import com.unseen.app.core.domain.model.Province

// What the Filtered Places screen draws. The "selected" lists are what the user has picked in the
// sheet but not applied yet, so closing the sheet never changes the list that is already shown.
data class FilterUiState(
    val selectedProvinces: List<Province> = emptyList(),
    val selectedCategories: List<PlaceCategory> = emptyList(),
    val appliedProvinces: List<Province> = emptyList(),
    val appliedCategories: List<PlaceCategory> = emptyList(),
    val places: List<Place> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    // The snackbar text after bookmarking from a card, or after trying to pick a fourth filter.
    @param:StringRes val message: Int? = null
)
