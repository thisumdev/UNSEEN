package com.unseen.app.feature.feed

import androidx.annotation.StringRes
import com.unseen.app.core.domain.model.Place
import com.unseen.app.core.domain.model.PlaceCategory
import com.unseen.app.core.domain.model.Province

// What the Feed draws. The list comes from Room, so it can hold places even while the
// refresh is failing; that combination is what shows the "offline" banner.
// The "selected" lists are what the member has ticked in the filter sheet but not applied yet,
// so closing the sheet never changes the list already on screen.
data class FeedUiState(
    val selectedProvinces: List<Province> = emptyList(),
    val selectedCategories: List<PlaceCategory> = emptyList(),
    val appliedProvinces: List<Province> = emptyList(),
    val appliedCategories: List<PlaceCategory> = emptyList(),
    val places: List<Place> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    // The snackbar text after bookmarking from a card, cleared once it has been shown.
    @param:StringRes val message: Int? = null
)
