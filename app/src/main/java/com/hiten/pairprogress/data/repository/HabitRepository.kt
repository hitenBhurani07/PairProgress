package com.hiten.pairprogress.data.repository

import com.hiten.pairprogress.domain.model.Habit
import com.hiten.pairprogress.domain.model.HabitDraft
import kotlinx.coroutines.flow.Flow

interface HabitRepository {
    fun observeHabits(userId: String): Flow<List<Habit>>
    fun observeDraft(draftId: String): Flow<HabitDraft?>
    suspend fun createEmptyDraft(userId: String, draftId: String): HabitDraft
    suspend fun getDraft(draftId: String): HabitDraft?
    suspend fun getLatestDraft(userId: String): HabitDraft?
    suspend fun updateDraft(draft: HabitDraft)
    suspend fun discardDraft(draftId: String)
    suspend fun createHabitFromDraft(draft: HabitDraft): Result<Habit>
    suspend fun hasDuplicateName(userId: String, name: String, excludeHabitId: String = ""): Boolean
    suspend fun refreshHabits(userId: String): Result<Unit>
    suspend fun syncPendingChanges(): Result<Unit>
}
