package com.unseen.app.core.data.repository

import com.unseen.app.core.data.local.dao.PlaceDao
import com.unseen.app.core.data.local.dao.SavedDao
import com.unseen.app.core.data.local.entity.SavedCacheEntity
import com.unseen.app.core.data.remote.UnseenApi
import com.unseen.app.core.data.sync.Outbox
import com.unseen.app.core.data.sync.PendingOperationType
import com.unseen.app.core.domain.model.Place
import com.unseen.app.core.domain.repository.SavedRepository
import com.unseen.app.core.session.ConnectivityObserver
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
    private val outbox: Outbox,
    private val connectivityObserver: ConnectivityObserver,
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

        // Bookmarking works offline too: Room is changed now, the server hears about it later.
        if (!connectivityObserver.isOnline()) {
            return queueSave(placeId, isSaved)
        }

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

    private suspend fun queueSave(placeId: String, isSaved: Boolean): Result<Unit> = try {
        if (isSaved) {
            savedDao.deleteByPlaceId(placeId)
            outbox.add(PendingOperationType.UNSAVE, placeId)
        } else {
            savedDao.upsert(SavedCacheEntity(placeId, savedAtNow()))
            outbox.add(PendingOperationType.SAVE, placeId)
        }
        placeDao.setSaved(placeId, !isSaved)
        placeDao.setPendingChange(placeId, true)
        Result.success(Unit)
    } catch (error: Exception) {
        println("[saved] could not queue the bookmark on $placeId: $error")
        Result.failure(Exception("Could not save your bookmark. Please try again."))
    }

    // Only used to remember when this phone cached the bookmark; the list is ordered by place.
    private fun savedAtNow() = System.currentTimeMillis().toString()
}
