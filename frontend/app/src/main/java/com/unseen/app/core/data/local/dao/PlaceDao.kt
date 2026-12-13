package com.unseen.app.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.unseen.app.core.data.local.entity.PlaceCacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaceDao {

    @Query("SELECT * FROM places_cache ORDER BY createdAt DESC")
    fun observePlaces(): Flow<List<PlaceCacheEntity>>

    @Query("SELECT * FROM places_cache WHERE id = :placeId")
    fun observePlace(placeId: String): Flow<PlaceCacheEntity?>

    @Upsert
    suspend fun upsertAll(places: List<PlaceCacheEntity>)

    @Query("DELETE FROM places_cache WHERE id = :placeId")
    suspend fun deleteById(placeId: String)

    @Query("DELETE FROM places_cache")
    suspend fun clear()
}
