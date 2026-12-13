package com.unseen.app.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.unseen.app.core.data.local.entity.ProfileCacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {

    @Query("SELECT * FROM profile_cache LIMIT 1")
    fun observeProfile(): Flow<ProfileCacheEntity?>

    @Upsert
    suspend fun upsert(profile: ProfileCacheEntity)

    @Query("DELETE FROM profile_cache")
    suspend fun clear()
}
