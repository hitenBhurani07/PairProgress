package com.hiten.pairprogress.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hiten.pairprogress.domain.model.HabitCategory
import com.hiten.pairprogress.domain.model.HabitColorTheme
import com.hiten.pairprogress.domain.model.HabitGoalType
import com.hiten.pairprogress.domain.model.HabitIcon
import com.hiten.pairprogress.domain.model.HabitTrackingType
import com.hiten.pairprogress.domain.model.Reminder
import com.hiten.pairprogress.domain.model.SyncStatus
import com.hiten.pairprogress.domain.model.TargetCondition
import com.hiten.pairprogress.domain.model.UnitType

@Entity(
    tableName = "habits",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["userId", "lowerName"], unique = true)
    ]
)
data class HabitEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val lowerName: String,
    val trackingType: HabitTrackingType,
    val goalType: HabitGoalType?,
    val icon: HabitIcon,
    val colorTheme: HabitColorTheme,
    val primaryCategory: HabitCategory,
    val tags: List<String>,
    val targetValue: Float?,
    val targetCondition: TargetCondition?,
    val unitType: UnitType?,
    val displayUnit: String?,
    val reminders: List<Reminder>,
    val streakCount: Int,
    val longestStreak: Int,
    val archived: Boolean,
    val pairedHabitId: String?,
    val sharedGroupId: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val syncStatus: SyncStatus
)
