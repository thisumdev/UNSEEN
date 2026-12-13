package com.unseen.app.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Which places the signed-in user has bookmarked. The place itself lives in places_cache.
@Entity(tableName = "saved_cache")
data class SavedCacheEntity(
    @PrimaryKey val placeId: String,
    val savedAt: String
)
