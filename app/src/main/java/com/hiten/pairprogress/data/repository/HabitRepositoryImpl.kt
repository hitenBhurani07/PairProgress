package com.hiten.pairprogress.data.repository

import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.hiten.pairprogress.data.local.HabitDao
import com.hiten.pairprogress.data.local.dao.HabitDraftDao
import com.hiten.pairprogress.data.local.dao.SyncQueueDao
import com.hiten.pairprogress.data.local.entity.SyncQueueEntity
import com.hiten.pairprogress.data.mapper.toDomain
import com.hiten.pairprogress.data.mapper.toDto
import com.hiten.pairprogress.data.mapper.toEntity
import com.hiten.pairprogress.data.remote.dto.HabitDto
import com.hiten.pairprogress.data.remote.dto.HabitLogDto
import com.hiten.pairprogress.data.remote.firestore.HabitRemoteDataSource
import com.hiten.pairprogress.di.IoDispatcher
import com.hiten.pairprogress.domain.model.Habit
import com.hiten.pairprogress.domain.model.HabitDraft
import com.hiten.pairprogress.domain.model.HabitGoalType
import com.hiten.pairprogress.domain.model.HabitTrackingType
import com.hiten.pairprogress.domain.model.SyncOperation
import com.hiten.pairprogress.domain.model.SyncStatus
import com.hiten.pairprogress.workers.SyncWorker
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class HabitRepositoryImpl @Inject constructor(
    private val habitDao: HabitDao,
    private val habitDraftDao: HabitDraftDao,
    private val syncQueueDao: SyncQueueDao,
    private val remoteDataSource: HabitRemoteDataSource,
    private val workManager: WorkManager,
    private val json: Json,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : HabitRepository {

    override fun observeHabits(userId: String): Flow<List<Habit>> =
        habitDao.observeActiveHabits(userId).map { habits -> habits.map { it.toDomain() } }

    override fun observeDraft(draftId: String): Flow<HabitDraft?> =
        habitDraftDao.observeDraft(draftId).map { it?.toDomain() }

    override suspend fun createEmptyDraft(userId: String, draftId: String): HabitDraft = withContext(ioDispatcher) {
        val draft = HabitDraft(id = draftId, userId = userId)
        habitDraftDao.upsert(draft.toEntity())
        draft
    }

    override suspend fun getDraft(draftId: String): HabitDraft? = withContext(ioDispatcher) {
        habitDraftDao.getDraft(draftId)?.toDomain()
    }

    override suspend fun getLatestDraft(userId: String): HabitDraft? = withContext(ioDispatcher) {
        habitDraftDao.getLatestDraft(userId)?.toDomain()
    }

    override suspend fun updateDraft(draft: HabitDraft) = withContext(ioDispatcher) {
        habitDraftDao.upsert(draft.copy(updatedAt = System.currentTimeMillis()).toEntity())
    }

    override suspend fun discardDraft(draftId: String) = withContext(ioDispatcher) {
        habitDraftDao.deleteDraft(draftId)
    }

    override suspend fun createHabitFromDraft(draft: HabitDraft): Result<Habit> = withContext(ioDispatcher) {
        runCatching {
            val now = System.currentTimeMillis()
            val habit = Habit(
                id = UUID.randomUUID().toString(),
                userId = draft.userId,
                name = draft.normalizedName,
                trackingType = requireNotNull(draft.trackingType),
                goalType = if (draft.trackingType == HabitTrackingType.BINARY) {
                    draft.goalType ?: HabitGoalType.BUILD
                } else {
                    draft.goalType
                },
                icon = draft.icon,
                colorTheme = draft.colorTheme,
                primaryCategory = draft.primaryCategory,
                tags = draft.tags,
                targetValue = draft.targetValue,
                targetCondition = draft.targetCondition,
                unitType = draft.unitType,
                displayUnit = draft.displayUnit,
                reminders = draft.reminders,
                streakCount = 0,
                longestStreak = 0,
                archived = false,
                pairedHabitId = null,
                sharedGroupId = null,
                createdAt = now,
                updatedAt = now,
                syncStatus = SyncStatus.PENDING
            )

            habitDao.upsert(habit.toEntity())
            enqueueSync(habit)
            habitDraftDao.deleteDraft(draft.id)
            enqueueSyncWorker()
            habit
        }
    }

    override suspend fun hasDuplicateName(
        userId: String,
        name: String,
        excludeHabitId: String
    ): Boolean = withContext(ioDispatcher) {
        val normalized = name.trim().lowercase()
        normalized.isNotEmpty() && habitDao.countByLowerName(userId, normalized, excludeHabitId) > 0
    }

    override suspend fun refreshHabits(userId: String): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            val remoteHabits = remoteDataSource.fetchHabits(userId)
            habitDao.upsertAll(remoteHabits.map { it.toEntity(SyncStatus.SYNCED) })
        }
    }

    override suspend fun syncPendingChanges(): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            syncQueueDao.getPending().forEach { item ->
                runCatching {
                    when (item.operation) {
                        SyncOperation.UPSERT_HABIT -> {
                            val dto = json.decodeFromString<HabitDto>(item.payload)
                            remoteDataSource.upsertHabit(item.userId, dto)
                            habitDao.markSyncStatus(item.userId, item.entityId, SyncStatus.SYNCED, System.currentTimeMillis())
                        }
                        SyncOperation.DELETE_HABIT -> {
                            remoteDataSource.deleteHabit(item.userId, item.entityId)
                        }
                        SyncOperation.UPSERT_LOG -> {
                            val dto = json.decodeFromString<HabitLogDto>(item.payload)
                            remoteDataSource.upsertHabitLog(item.userId, dto)
                        }
                    }
                    syncQueueDao.delete(item.id)
                }.onFailure { error ->
                    syncQueueDao.markFailed(
                        id = item.id,
                        error = error.message ?: "Sync failed",
                        updatedAt = System.currentTimeMillis()
                    )
                }
            }
        }
    }

    private suspend fun enqueueSync(habit: Habit) {
        val dto = habit.toDto()
        val now = System.currentTimeMillis()
        syncQueueDao.upsert(
            SyncQueueEntity(
                id = UUID.randomUUID().toString(),
                userId = habit.userId,
                entityId = habit.id,
                operation = SyncOperation.UPSERT_HABIT,
                payload = json.encodeToString(dto),
                attempts = 0,
                lastError = null,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    private fun enqueueSyncWorker() {
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        workManager.enqueueUniqueWork(
            UNIQUE_SYNC_WORK,
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            request
        )
    }

    private companion object {
        const val UNIQUE_SYNC_WORK = "habit_sync_queue"
    }
}
