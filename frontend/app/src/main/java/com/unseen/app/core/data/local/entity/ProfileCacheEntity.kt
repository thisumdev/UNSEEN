package com.unseen.app.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// The signed-in user's own profile, so the Profile screen opens offline.
@Entity(tableName = "profile_cache")
data class ProfileCacheEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val role: String,
    val themePreference: String,
    val uploadCount: Int,
    val savedCount: Int
)
