package com.hiten.pairprogress.data.remote.firestore

import com.hiten.pairprogress.data.remote.dto.HabitDto
import com.hiten.pairprogress.data.remote.dto.HabitLogDto

interface HabitRemoteDataSource {
    suspend fun fetchHabits(userId: String): List<HabitDto>
    suspend fun upsertHabit(userId: String, habit: HabitDto)
    suspend fun deleteHabit(userId: String, habitId: String)
    suspend fun upsertHabitLog(userId: String, log: HabitLogDto)
}
