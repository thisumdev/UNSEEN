package com.unseen.app.core.domain.repository

import com.unseen.app.core.domain.model.Place
import kotlinx.coroutines.flow.Flow

// Bookmarks. The list is read from Room so Saved Places opens with no internet.
interface SavedRepository {

    fun observeSaved(): Flow<List<Place>>

    suspend fun refreshSaved(): Result<Unit>

    suspend fun toggleSave(placeId: String, isSaved: Boolean): Result<Unit>
}
