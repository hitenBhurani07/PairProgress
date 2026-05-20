package com.hiten.pairprogress.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hiten.pairprogress.domain.model.SyncStatus

@Entity(
    tableName = "habit_logs",
    indices = [
        Index(value = ["userId", "habitId"]),
        Index(value = ["habitId", "date"], unique = true)
    ]
)
data class HabitLogEntity(
    @PrimaryKey val id: String,
    val habitId: String,
    val userId: String,
    val date: String,
    val completed: Boolean,
    val value: Float?,
    val note: String?,
    val createdAt: Long,
    val syncStatus: SyncStatus
)
