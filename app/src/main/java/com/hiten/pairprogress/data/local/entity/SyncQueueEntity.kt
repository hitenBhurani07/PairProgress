package com.hiten.pairprogress.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hiten.pairprogress.domain.model.SyncOperation

@Entity(
    tableName = "sync_queue",
    indices = [Index(value = ["userId", "createdAt"])]
)
data class SyncQueueEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val entityId: String,
    val operation: SyncOperation,
    val payload: String,
    val attempts: Int,
    val lastError: String?,
    val createdAt: Long,
    val updatedAt: Long
)
