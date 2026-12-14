package com.unseen.app.feature.uploads

import androidx.annotation.StringRes
import com.unseen.app.core.domain.model.Place

// What My Uploads draws. pendingDelete holds the post waiting for the D4 confirmation,
// because the dialog has to name the post it is about to remove.
data class UploadsUiState(
    val places: List<Place> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val pendingDelete: Place? = null,
    @param:StringRes val message: Int? = null
)
