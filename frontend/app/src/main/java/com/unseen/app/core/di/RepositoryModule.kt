package com.unseen.app.core.di

import com.unseen.app.core.data.repository.AuthRepositoryImpl
import com.unseen.app.core.domain.repository.AuthRepository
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
}
