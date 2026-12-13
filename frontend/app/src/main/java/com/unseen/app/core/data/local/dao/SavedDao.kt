package com.unseen.app.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.unseen.app.core.data.local.entity.SavedCacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedDao {

    @Query("SELECT * FROM saved_cache ORDER BY savedAt DESC")
    fun observeSaved(): Flow<List<SavedCacheEntity>>

    @Upsert
    suspend fun upsert(saved: SavedCacheEntity)

    @Query("DELETE FROM saved_cache WHERE placeId = :placeId")
    suspend fun deleteByPlaceId(placeId: String)

    @Query("DELETE FROM saved_cache")
    suspend fun clear()
}
