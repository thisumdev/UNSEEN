package com.unseen.app.core.domain.repository

import com.unseen.app.core.domain.model.Place
import com.unseen.app.core.domain.model.PlaceForm
import kotlinx.coroutines.flow.Flow

// Reading is offline-first: the screens observe Room and the refresh calls only top Room up.
// Creating and editing need internet; offline drafts come with the sync step.
interface PlaceRepository {

    fun observePlaces(province: String?, category: String?): Flow<List<Place>>

    fun observePlace(placeId: String): Flow<Place?>

    // My Uploads reads the same cache, narrowed to the signed-in member's own posts.
    fun observeMyPlaces(authorId: String): Flow<List<Place>>

    suspend fun refreshPlaces(province: String?, category: String?): Result<Unit>

    suspend fun refreshPlace(placeId: String): Result<Unit>

    // Both return the id of the saved place so the screen can open its details.
    suspend fun createPlace(form: PlaceForm, photoUris: List<String>): Result<String>

    suspend fun updatePlace(
        placeId: String,
        form: PlaceForm,
        newPhotoUris: List<String>,
        removedPhotoUrls: List<String>
    ): Result<String>

    suspend fun deletePlace(placeId: String): Result<Unit>
}
