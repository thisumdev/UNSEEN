package com.unseen.app.feature.profile

import com.unseen.app.core.domain.model.UserProfile

// What the Profile screen draws: the cached profile, or a loading or error state.
data class ProfileUiState(
    val profile: UserProfile? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
