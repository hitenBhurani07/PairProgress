package com.hiten.pairprogress.domain.model

data class HabitLog(
    val id: String,
    val habitId: String,
    val userId: String,
    val date: String,
    val completed: Boolean,
    val value: Float?,
    val note: String?,
    val createdAt: Long,
    val syncStatus: SyncStatus
)
