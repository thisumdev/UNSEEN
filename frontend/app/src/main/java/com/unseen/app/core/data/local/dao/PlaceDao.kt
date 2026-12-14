package com.unseen.app.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.unseen.app.core.data.local.entity.PlaceCacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaceDao {

    @Query("SELECT * FROM places_cache ORDER BY createdAt DESC")
    fun observePlaces(): Flow<List<PlaceCacheEntity>>

    // Filtered Places uses the same cache: a null filter means "do not narrow by this field".
    @Query(
        """
        SELECT * FROM places_cache
        WHERE (:province IS NULL OR province = :province)
          AND (:category IS NULL OR category = :category)
        ORDER BY createdAt DESC
        """
    )
    fun observeFiltered(province: String?, category: String?): Flow<List<PlaceCacheEntity>>

    @Query("SELECT * FROM places_cache WHERE id = :placeId")
    fun observePlace(placeId: String): Flow<PlaceCacheEntity?>

    // One transaction, so the feed never flashes an empty list while it is being replaced.
    @Transaction
    suspend fun replaceAll(places: List<PlaceCacheEntity>) {
        clear()
        upsertAll(places)
    }

    @Upsert
    suspend fun upsertAll(places: List<PlaceCacheEntity>)

    @Query("DELETE FROM places_cache WHERE id = :placeId")
    suspend fun deleteById(placeId: String)

    @Query("DELETE FROM places_cache")
    suspend fun clear()
}
