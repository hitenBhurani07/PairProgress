package com.hiten.pairprogress.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.hiten.pairprogress.data.repository.HabitRepository

class SyncWorker(
    appContext: Context,
    params: WorkerParameters,
    private val habitRepository: HabitRepository
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val result = habitRepository.syncPendingChanges()
        return if (result.isSuccess) {
            Result.success()
        } else {
            Result.retry()
        }
    }
}
