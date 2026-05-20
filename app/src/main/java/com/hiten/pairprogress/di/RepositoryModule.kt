package com.hiten.pairprogress.di

import com.hiten.pairprogress.data.remote.firestore.HabitRemoteDataSource
import com.hiten.pairprogress.data.remote.firestore.UserScopedHabitRemoteDataSource
import com.hiten.pairprogress.data.repository.AuthRepository
import com.hiten.pairprogress.data.repository.AuthRepositoryImpl
import com.hiten.pairprogress.data.repository.HabitRepository
import com.hiten.pairprogress.data.repository.HabitRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindHabitRepository(impl: HabitRepositoryImpl): HabitRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindHabitRemoteDataSource(impl: UserScopedHabitRemoteDataSource): HabitRemoteDataSource
}
