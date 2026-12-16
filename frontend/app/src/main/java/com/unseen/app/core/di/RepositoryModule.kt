package com.unseen.app.core.di

import com.unseen.app.core.data.repository.AdminRepositoryImpl
import com.unseen.app.core.data.repository.AuthRepositoryImpl
import com.unseen.app.core.data.repository.EngagementRepositoryImpl
import com.unseen.app.core.data.repository.PlaceRepositoryImpl
import com.unseen.app.core.data.repository.ProfileRepositoryImpl
import com.unseen.app.core.data.repository.ReportRepositoryImpl
import com.unseen.app.core.data.repository.SavedRepositoryImpl
import com.unseen.app.core.data.repository.SyncRepositoryImpl
import com.unseen.app.core.domain.repository.AdminRepository
import com.unseen.app.core.domain.repository.AuthRepository
import com.unseen.app.core.domain.repository.EngagementRepository
import com.unseen.app.core.domain.repository.PlaceRepository
import com.unseen.app.core.domain.repository.ProfileRepository
import com.unseen.app.core.domain.repository.ReportRepository
import com.unseen.app.core.domain.repository.SavedRepository
import com.unseen.app.core.domain.repository.SyncRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// Connects each repository interface to its real implementation, so ViewModels only ever see the interface.
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindPlaceRepository(impl: PlaceRepositoryImpl): PlaceRepository

    @Binds
    @Singleton
    abstract fun bindEngagementRepository(impl: EngagementRepositoryImpl): EngagementRepository

    @Binds
    @Singleton
    abstract fun bindSavedRepository(impl: SavedRepositoryImpl): SavedRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(impl: ProfileRepositoryImpl): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindReportRepository(impl: ReportRepositoryImpl): ReportRepository

    @Binds
    @Singleton
    abstract fun bindSyncRepository(impl: SyncRepositoryImpl): SyncRepository

    @Binds
    @Singleton
    abstract fun bindAdminRepository(impl: AdminRepositoryImpl): AdminRepository
}
