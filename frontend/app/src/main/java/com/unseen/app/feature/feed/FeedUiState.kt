package com.unseen.app.feature.feed

import androidx.annotation.StringRes
import com.unseen.app.core.domain.model.Place

// What the Feed draws. The list comes from Room, so it can hold places even while the
// refresh is failing; that combination is what shows the "offline" banner.
data class FeedUiState(
    val places: List<Place> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    // The snackbar text after bookmarking from a card, cleared once it has been shown.
    @param:StringRes val message: Int? = null,
    // No internet and an empty cache: there is nothing at all to draw, so screen 14 takes over.
    val showNoNetwork: Boolean = false
)
