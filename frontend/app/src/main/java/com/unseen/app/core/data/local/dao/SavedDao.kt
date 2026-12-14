package com.unseen.app.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.unseen.app.core.data.local.entity.PlaceCacheEntity
import com.unseen.app.core.data.local.entity.SavedCacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedDao {

    @Query("SELECT * FROM saved_cache ORDER BY savedAt DESC")
    fun observeSaved(): Flow<List<SavedCacheEntity>>

    // The bookmark only stores an id, so the Saved Places screen joins it back to the places.
    @Query(
        """
        SELECT places_cache.* FROM places_cache
        INNER JOIN saved_cache ON saved_cache.placeId = places_cache.id
        ORDER BY places_cache.createdAt DESC
        """
    )
    fun observeSavedPlaces(): Flow<List<PlaceCacheEntity>>

    @Upsert
    suspend fun upsert(saved: SavedCacheEntity)

    @Upsert
    suspend fun upsertAll(saved: List<SavedCacheEntity>)

    @Query("DELETE FROM saved_cache WHERE placeId = :placeId")
    suspend fun deleteByPlaceId(placeId: String)

    @Query("DELETE FROM saved_cache")
    suspend fun clear()

    // One transaction, so the list never blinks while the bookmarks are replaced.
    @Transaction
    suspend fun replaceAll(saved: List<SavedCacheEntity>) {
        clear()
        upsertAll(saved)
    }
}
