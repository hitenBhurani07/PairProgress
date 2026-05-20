package com.hiten.pairprogress.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hiten.pairprogress.data.local.entity.HabitEntity
import com.hiten.pairprogress.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    @Query("SELECT * FROM habits WHERE userId = :userId AND archived = 0 ORDER BY createdAt DESC")
    fun observeActiveHabits(userId: String): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE userId = :userId AND archived = 0 ORDER BY createdAt DESC")
    suspend fun getActiveHabits(userId: String): List<HabitEntity>

    @Query("SELECT COUNT(*) FROM habits WHERE userId = :userId AND lowerName = :lowerName AND id != :excludeHabitId")
    suspend fun countByLowerName(userId: String, lowerName: String, excludeHabitId: String = ""): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(habit: HabitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(habits: List<HabitEntity>)

    @Query("UPDATE habits SET archived = 1, updatedAt = :updatedAt WHERE userId = :userId AND id = :habitId")
    suspend fun archiveHabit(userId: String, habitId: String, updatedAt: Long)

    @Query("UPDATE habits SET syncStatus = :syncStatus, updatedAt = :updatedAt WHERE userId = :userId AND id = :habitId")
    suspend fun markSyncStatus(userId: String, habitId: String, syncStatus: SyncStatus, updatedAt: Long)
}
