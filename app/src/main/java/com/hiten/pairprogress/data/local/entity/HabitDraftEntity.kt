package com.hiten.pairprogress.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hiten.pairprogress.domain.model.HabitCategory
import com.hiten.pairprogress.domain.model.HabitColorTheme
import com.hiten.pairprogress.domain.model.HabitCreationStep
import com.hiten.pairprogress.domain.model.HabitGoalType
import com.hiten.pairprogress.domain.model.HabitIcon
import com.hiten.pairprogress.domain.model.HabitTrackingType
import com.hiten.pairprogress.domain.model.Reminder
import com.hiten.pairprogress.domain.model.TargetCondition
import com.hiten.pairprogress.domain.model.UnitType

@Entity(
    tableName = "habit_drafts",
    indices = [Index(value = ["userId", "updatedAt"])]
)
data class HabitDraftEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val currentStep: HabitCreationStep,
    val trackingType: HabitTrackingType?,
    val goalType: HabitGoalType?,
    val name: String,
    val icon: HabitIcon,
    val colorTheme: HabitColorTheme,
    val primaryCategory: HabitCategory,
    val tags: List<String>,
    val unitType: UnitType?,
    val displayUnit: String?,
    val targetValue: Float?,
    val targetCondition: TargetCondition?,
    val dailyNoteEnabled: Boolean,
    val skipAllowance: Int,
    val reminders: List<Reminder>,
    val reminderPermissionHandled: Boolean,
    val updatedAt: Long
)
