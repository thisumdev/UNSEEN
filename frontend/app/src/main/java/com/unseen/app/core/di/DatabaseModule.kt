package com.unseen.app.core.di

import android.content.Context
import androidx.room.Room
import com.unseen.app.core.data.local.UnseenDatabase
import com.unseen.app.core.data.local.dao.PendingOperationDao
import com.unseen.app.core.data.local.dao.PlaceDao
import com.unseen.app.core.data.local.dao.ProfileDao
import com.unseen.app.core.data.local.dao.SavedDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): UnseenDatabase =
        Room.databaseBuilder(context, UnseenDatabase::class.java, "unseen.db")
            // The cache can always be refetched, so a schema change may throw it away instead of migrating.
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun providePlaceDao(database: UnseenDatabase): PlaceDao = database.placeDao()

    @Provides
    fun provideSavedDao(database: UnseenDatabase): SavedDao = database.savedDao()

    @Provides
    fun provideProfileDao(database: UnseenDatabase): ProfileDao = database.profileDao()

    @Provides
    fun providePendingOperationDao(database: UnseenDatabase): PendingOperationDao =
        database.pendingOperationDao()
}
