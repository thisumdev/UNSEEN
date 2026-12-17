package com.unseen.app.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.unseen.app.core.data.local.dao.PendingOperationDao
import com.unseen.app.core.data.local.dao.PlaceDao
import com.unseen.app.core.data.local.dao.ProfileDao
import com.unseen.app.core.data.local.dao.SavedDao
import com.unseen.app.core.data.local.entity.PendingOperationEntity
import com.unseen.app.core.data.local.entity.PlaceCacheEntity
import com.unseen.app.core.data.local.entity.ProfileCacheEntity
import com.unseen.app.core.data.local.entity.SavedCacheEntity

// The phone's copy of the shared data. Supabase stays the real database; this is a cache plus an outbox.
@Database(
    entities = [
        PlaceCacheEntity::class,
        SavedCacheEntity::class,
        ProfileCacheEntity::class,
        PendingOperationEntity::class
    ],
    // Version 3 added the email, photo, description and join date on the cached profile.
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class UnseenDatabase : RoomDatabase() {
    abstract fun placeDao(): PlaceDao
    abstract fun savedDao(): SavedDao
    abstract fun profileDao(): ProfileDao
    abstract fun pendingOperationDao(): PendingOperationDao
}
