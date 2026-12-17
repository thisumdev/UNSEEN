package com.unseen.app.feature.profile

import androidx.annotation.StringRes
import com.unseen.app.core.domain.model.UserProfile

// What the Profile screen draws: the cached profile, or a loading or error state.
// The edited fields are null and empty until the member opens the edit dialog.
data class ProfileUiState(
    val profile: UserProfile? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    // Non-null only while the edit dialog is open; it holds the name being typed.
    val editedName: String? = null,
    val editedBio: String = "",
    val isSaving: Boolean = false,
    @param:StringRes val editError: Int? = null
)
