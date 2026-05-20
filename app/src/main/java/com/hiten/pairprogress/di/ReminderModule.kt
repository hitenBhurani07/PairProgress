package com.hiten.pairprogress.di

import android.app.NotificationManager
import android.content.Context
import com.hiten.pairprogress.data.reminder.WorkManagerHabitReminderScheduler
import com.hiten.pairprogress.domain.reminder.HabitReminderScheduler
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ReminderBindingModule {
    @Binds
    @Singleton
    abstract fun bindHabitReminderScheduler(impl: WorkManagerHabitReminderScheduler): HabitReminderScheduler
}

@Module
@InstallIn(SingletonComponent::class)
object ReminderProviderModule {
    @Provides
    @Singleton
    fun provideNotificationManager(@ApplicationContext context: Context): NotificationManager =
        context.getSystemService(NotificationManager::class.java)
}
