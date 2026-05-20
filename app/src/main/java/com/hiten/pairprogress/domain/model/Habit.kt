package com.hiten.pairprogress.domain.model

data class Habit(
    val id: String,
    val userId: String,
    val name: String,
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
