package com.hiten.pairprogress.data.mapper

import com.hiten.pairprogress.data.local.entity.HabitDraftEntity
import com.hiten.pairprogress.data.local.entity.HabitEntity
import com.hiten.pairprogress.data.local.entity.HabitLogEntity
import com.hiten.pairprogress.data.remote.dto.HabitDto
import com.hiten.pairprogress.data.remote.dto.HabitLogDto
import com.hiten.pairprogress.data.remote.dto.asCategory
import com.hiten.pairprogress.data.remote.dto.asColorTheme
import com.hiten.pairprogress.data.remote.dto.asGoalType
import com.hiten.pairprogress.data.remote.dto.asHabitIcon
import com.hiten.pairprogress.data.remote.dto.asTargetCondition
import com.hiten.pairprogress.data.remote.dto.asTrackingType
import com.hiten.pairprogress.data.remote.dto.asUnitType
import com.hiten.pairprogress.data.remote.dto.toDto
import com.hiten.pairprogress.domain.model.Habit
import com.hiten.pairprogress.domain.model.HabitDraft
import com.hiten.pairprogress.domain.model.HabitLog
import com.hiten.pairprogress.domain.model.SyncStatus

fun HabitEntity.toDomain() = Habit(
    id = id,
    userId = userId,
    name = name,
    trackingType = trackingType,
    goalType = goalType,
    icon = icon,
    colorTheme = colorTheme,
    primaryCategory = primaryCategory,
    tags = tags,
    targetValue = targetValue,
    targetCondition = targetCondition,
    unitType = unitType,
    displayUnit = displayUnit,
    reminders = reminders,
    streakCount = streakCount,
    longestStreak = longestStreak,
    archived = archived,
    pairedHabitId = pairedHabitId,
    sharedGroupId = sharedGroupId,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = syncStatus
)

fun Habit.toEntity() = HabitEntity(
    id = id,
    userId = userId,
    name = name.trim(),
    lowerName = name.trim().lowercase(),
    trackingType = trackingType,
    goalType = goalType,
    icon = icon,
    colorTheme = colorTheme,
    primaryCategory = primaryCategory,
    tags = tags,
    targetValue = targetValue,
    targetCondition = targetCondition,
    unitType = unitType,
    displayUnit = displayUnit,
    reminders = reminders,
    streakCount = streakCount,
    longestStreak = longestStreak,
    archived = archived,
    pairedHabitId = pairedHabitId,
    sharedGroupId = sharedGroupId,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = syncStatus
)

fun Habit.toDto() = HabitDto(
    id = id,
    userId = userId,
    name = name,
    trackingType = trackingType.name,
    goalType = goalType?.name,
    iconId = icon.name,
    colorTheme = colorTheme.name,
    colorHex = colorTheme.hex,
    primaryCategory = primaryCategory.name,
    tags = tags,
    targetValue = targetValue,
    targetCondition = targetCondition?.name,
    unitType = unitType?.name,
    displayUnit = displayUnit,
    reminders = reminders.map { it.toDto() },
    streakCount = streakCount,
    longestStreak = longestStreak,
    archived = archived,
    pairedHabitId = pairedHabitId,
    sharedGroupId = sharedGroupId,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun HabitDto.toEntity(syncStatus: SyncStatus = SyncStatus.SYNCED) = HabitEntity(
    id = id,
    userId = userId,
    name = name.trim(),
    lowerName = name.trim().lowercase(),
    trackingType = trackingType.asTrackingType(),
    goalType = goalType.asGoalType(),
    icon = iconId.asHabitIcon(),
    colorTheme = colorTheme.asColorTheme(),
    primaryCategory = primaryCategory.asCategory(),
    tags = tags,
    targetValue = targetValue,
    targetCondition = targetCondition.asTargetCondition(),
    unitType = unitType.asUnitType(),
    displayUnit = displayUnit,
    reminders = reminders.map { it.toDomain() },
    streakCount = streakCount,
    longestStreak = longestStreak,
    archived = archived,
    pairedHabitId = pairedHabitId,
    sharedGroupId = sharedGroupId,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = syncStatus
)

fun HabitDraft.toEntity() = HabitDraftEntity(
    id = id,
    userId = userId,
    currentStep = currentStep,
    trackingType = trackingType,
    goalType = goalType,
    name = name,
    icon = icon,
    colorTheme = colorTheme,
    primaryCategory = primaryCategory,
    tags = tags,
    unitType = unitType,
    displayUnit = displayUnit,
    targetValue = targetValue,
    targetCondition = targetCondition,
    dailyNoteEnabled = dailyNoteEnabled,
    skipAllowance = skipAllowance,
    reminders = reminders,
    reminderPermissionHandled = reminderPermissionHandled,
    updatedAt = updatedAt
)

fun HabitDraftEntity.toDomain() = HabitDraft(
    id = id,
    userId = userId,
    currentStep = currentStep,
    trackingType = trackingType,
    goalType = goalType,
    name = name,
    icon = icon,
    colorTheme = colorTheme,
    primaryCategory = primaryCategory,
    tags = tags,
    unitType = unitType,
    displayUnit = displayUnit,
    targetValue = targetValue,
    targetCondition = targetCondition,
    dailyNoteEnabled = dailyNoteEnabled,
    skipAllowance = skipAllowance,
    reminders = reminders,
    reminderPermissionHandled = reminderPermissionHandled,
    updatedAt = updatedAt
)

fun HabitLogEntity.toDomain() = HabitLog(
    id = id,
    habitId = habitId,
    userId = userId,
    date = date,
    completed = completed,
    value = value,
    note = note,
    createdAt = createdAt,
    syncStatus = syncStatus
)

fun HabitLog.toDto() = HabitLogDto(
    id = id,
    habitId = habitId,
    userId = userId,
    date = date,
    completed = completed,
    value = value,
    note = note,
    createdAt = createdAt
)
