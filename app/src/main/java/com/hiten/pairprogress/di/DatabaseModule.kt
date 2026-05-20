package com.hiten.pairprogress.di

import android.content.Context
import androidx.room.Room
import com.hiten.pairprogress.data.local.AppDatabase
import com.hiten.pairprogress.data.local.HabitDao
import com.hiten.pairprogress.data.local.dao.HabitDraftDao
import com.hiten.pairprogress.data.local.dao.HabitLogDao
import com.hiten.pairprogress.data.local.dao.SyncQueueDao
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
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "pair_progress.db"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideHabitDao(database: AppDatabase): HabitDao = database.habitDao()

    @Provides
    fun provideHabitDraftDao(database: AppDatabase): HabitDraftDao = database.habitDraftDao()

    @Provides
    fun provideHabitLogDao(database: AppDatabase): HabitLogDao = database.habitLogDao()

    @Provides
    fun provideSyncQueueDao(database: AppDatabase): SyncQueueDao = database.syncQueueDao()
}
