package com.hiten.pairprogress.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hiten.pairprogress.data.local.entity.HabitDraftEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDraftDao {

    @Query("SELECT * FROM habit_drafts WHERE id = :draftId LIMIT 1")
    fun observeDraft(draftId: String): Flow<HabitDraftEntity?>

    @Query("SELECT * FROM habit_drafts WHERE id = :draftId LIMIT 1")
    suspend fun getDraft(draftId: String): HabitDraftEntity?

    @Query("SELECT * FROM habit_drafts WHERE userId = :userId ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getLatestDraft(userId: String): HabitDraftEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(draft: HabitDraftEntity)

    @Query("DELETE FROM habit_drafts WHERE id = :draftId")
    suspend fun deleteDraft(draftId: String)

    @Query("DELETE FROM habit_drafts WHERE userId = :userId")
    suspend fun deleteDraftsForUser(userId: String)
}
