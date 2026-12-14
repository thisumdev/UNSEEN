package com.unseen.app.feature.feed

import com.unseen.app.core.domain.model.Place

// What the Feed draws. The list comes from Room, so it can hold places even while the
// refresh is failing; that combination is what shows the "offline" banner.
data class FeedUiState(
    val places: List<Place> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
