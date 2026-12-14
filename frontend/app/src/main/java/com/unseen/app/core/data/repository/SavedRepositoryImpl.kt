package com.unseen.app.core.data.repository

import com.unseen.app.core.data.local.dao.PlaceDao
import com.unseen.app.core.data.local.dao.SavedDao
import com.unseen.app.core.data.local.entity.SavedCacheEntity
import com.unseen.app.core.data.remote.UnseenApi
import com.unseen.app.core.domain.model.Place
import com.unseen.app.core.domain.repository.SavedRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SavedRepositoryImpl @Inject constructor(
    private val api: UnseenApi,
    private val savedDao: SavedDao,
    private val placeDao: PlaceDao,
    private val json: Json
) : SavedRepository {

    override fun observeSaved(): Flow<List<Place>> =
        savedDao.observeSavedPlaces().map { rows -> rows.map { it.toPlace() } }

    override suspend fun refreshSaved(): Result<Unit> {
        println("[saved] refreshing the bookmarks")
        return try {
            val places = api.getSaved()
            // The places themselves go in the normal cache; saved_cache only keeps the ids.
            placeDao.upsertAll(places.map { it.toEntity() })
            savedDao.replaceAll(places.map { SavedCacheEntity(it.id, savedAtNow()) })
            println("[saved] cached ${places.size} bookmarks")
            Result.success(Unit)
        } catch (error: Exception) {
            println("[saved] refresh failed: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error, json)))
        }
    }

    override suspend fun toggleSave(placeId: String, isSaved: Boolean): Result<Unit> {
        println("[saved] ${if (isSaved) "removing" else "adding"} the bookmark on $placeId")
        return try {
            if (isSaved) {
                api.unsavePlace(placeId)
                savedDao.deleteByPlaceId(placeId)
            } else {
                api.savePlace(placeId)
                savedDao.upsert(SavedCacheEntity(placeId, savedAtNow()))
            }
            placeDao.setSaved(placeId, !isSaved)
            Result.success(Unit)
        } catch (error: Exception) {
            println("[saved] could not change the bookmark on $placeId: ${error.javaClass.simpleName}")
            Result.failure(Exception(readableMessage(error, json)))
        }
    }

    // Only used to remember when this phone cached the bookmark; the list is ordered by place.
    private fun savedAtNow() = System.currentTimeMillis().toString()
}
