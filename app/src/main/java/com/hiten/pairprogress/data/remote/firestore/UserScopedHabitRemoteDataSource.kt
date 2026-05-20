package com.hiten.pairprogress.data.remote.firestore

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.hiten.pairprogress.data.remote.dto.HabitDto
import com.hiten.pairprogress.data.remote.dto.HabitLogDto
import javax.inject.Inject
import kotlinx.coroutines.tasks.await

class UserScopedHabitRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) : HabitRemoteDataSource {

    override suspend fun fetchHabits(userId: String): List<HabitDto> {
        val snapshot = habitsCollection(userId).get().await()
        return snapshot.documents.mapNotNull { HabitDto.fromDocument(it, userId) }
    }

    override suspend fun upsertHabit(userId: String, habit: HabitDto) {
        habitsCollection(userId)
            .document(habit.id)
            .set(habit.toFirestoreMap(), SetOptions.merge())
            .await()
    }

    override suspend fun deleteHabit(userId: String, habitId: String) {
        habitsCollection(userId).document(habitId).delete().await()
    }

    override suspend fun upsertHabitLog(userId: String, log: HabitLogDto) {
        logsCollection(userId)
            .document(log.id)
            .set(log.toFirestoreMap(), SetOptions.merge())
            .await()
    }

    private fun habitsCollection(userId: String) =
        firestore.collection(USERS).document(userId).collection(HABITS)

    private fun logsCollection(userId: String) =
        firestore.collection(USERS).document(userId).collection(HABIT_LOGS)

    private companion object {
        const val USERS = "users"
        const val HABITS = "habits"
        const val HABIT_LOGS = "habit_logs"
    }
}
