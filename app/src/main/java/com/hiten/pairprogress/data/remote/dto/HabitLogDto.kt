package com.hiten.pairprogress.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class HabitLogDto(
    val id: String,
    val habitId: String,
    val userId: String,
    val date: String,
    val completed: Boolean,
    val value: Float?,
    val note: String?,
    val createdAt: Long
) {
    fun toFirestoreMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "habitId" to habitId,
        "userId" to userId,
        "date" to date,
        "completed" to completed,
        "value" to value,
        "note" to note,
        "createdAt" to createdAt
    )
}
