package com.hiten.pairprogress.workers

import android.app.NotificationManager
import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkManager
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.hiten.pairprogress.data.repository.HabitRepository
import javax.inject.Inject
import javax.inject.Provider
import kotlinx.serialization.json.Json

class PairProgressWorkerFactory @Inject constructor(
    private val habitRepository: Provider<HabitRepository>,
    private val notificationManager: Provider<NotificationManager>,
    private val workManager: Provider<WorkManager>,
    private val json: Provider<Json>
) : WorkerFactory() {

    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters
    ): ListenableWorker? = when (workerClassName) {
        SyncWorker::class.java.name -> SyncWorker(
            appContext = appContext,
            params = workerParameters,
            habitRepository = habitRepository.get()
        )
        HabitReminderWorker::class.java.name -> HabitReminderWorker(
            appContext = appContext,
            params = workerParameters,
            notificationManager = notificationManager.get(),
            workManager = workManager.get(),
            json = json.get()
        )
        else -> null
    }
}
