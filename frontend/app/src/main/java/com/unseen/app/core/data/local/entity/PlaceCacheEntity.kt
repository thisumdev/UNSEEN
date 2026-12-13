package com.unseen.app.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// The phone's copy of a place, mirroring PlaceResponse from the backend so the feed and the
// details screen can be drawn with no network at all.
@Entity(tableName = "places_cache")
data class PlaceCacheEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorName: String,
    val title: String,
    val province: String,
    val exactLocation: String,
    val category: String,
    val description: String,
    val photoUrls: List<String>,
    val likeCount: Int,
    val commentCount: Int,
    val isLiked: Boolean,
    val isSaved: Boolean,
    // Kept as the ISO text the API sends; the app only sorts and displays them.
    val createdAt: String,
    val updatedAt: String
)
