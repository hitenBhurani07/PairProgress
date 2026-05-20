package com.hiten.pairprogress.data.local.converters

import androidx.room.TypeConverter
import com.hiten.pairprogress.domain.model.HabitCategory
import com.hiten.pairprogress.domain.model.HabitColorTheme
import com.hiten.pairprogress.domain.model.HabitCreationStep
import com.hiten.pairprogress.domain.model.HabitGoalType
import com.hiten.pairprogress.domain.model.HabitIcon
import com.hiten.pairprogress.domain.model.HabitTrackingType
import com.hiten.pairprogress.domain.model.Reminder
import com.hiten.pairprogress.domain.model.ReminderType
import com.hiten.pairprogress.domain.model.SyncOperation
import com.hiten.pairprogress.domain.model.SyncStatus
import com.hiten.pairprogress.domain.model.TargetCondition
import com.hiten.pairprogress.domain.model.UnitType
import java.time.DayOfWeek
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class PairProgressTypeConverters {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @TypeConverter
    fun tagsToJson(value: List<String>): String = json.encodeToString(value)

    @TypeConverter
    fun tagsFromJson(value: String): List<String> =
        runCatching { json.decodeFromString<List<String>>(value) }.getOrDefault(emptyList())

    @TypeConverter
    fun remindersToJson(value: List<Reminder>): String =
        json.encodeToString(value.map { it.toStored() })

    @TypeConverter
    fun remindersFromJson(value: String): List<Reminder> =
        runCatching {
            json.decodeFromString<List<StoredReminder>>(value).map { it.toDomain() }
        }.getOrDefault(emptyList())

    @TypeConverter fun trackingTypeToString(value: HabitTrackingType?): String? = value?.name
    @TypeConverter fun trackingTypeFromString(value: String?): HabitTrackingType? = value?.let(HabitTrackingType::valueOf)

    @TypeConverter fun goalTypeToString(value: HabitGoalType?): String? = value?.name
    @TypeConverter fun goalTypeFromString(value: String?): HabitGoalType? = value?.let(HabitGoalType::valueOf)

    @TypeConverter fun stepToString(value: HabitCreationStep): String = value.name
    @TypeConverter fun stepFromString(value: String): HabitCreationStep = HabitCreationStep.valueOf(value)

    @TypeConverter fun iconToString(value: HabitIcon): String = value.name
    @TypeConverter fun iconFromString(value: String): HabitIcon = HabitIcon.valueOf(value)

    @TypeConverter fun colorThemeToString(value: HabitColorTheme): String = value.name
    @TypeConverter fun colorThemeFromString(value: String): HabitColorTheme = HabitColorTheme.valueOf(value)

    @TypeConverter fun categoryToString(value: HabitCategory): String = value.name
    @TypeConverter fun categoryFromString(value: String): HabitCategory = HabitCategory.valueOf(value)

    @TypeConverter fun unitTypeToString(value: UnitType?): String? = value?.name
    @TypeConverter fun unitTypeFromString(value: String?): UnitType? = value?.let(UnitType::valueOf)

    @TypeConverter fun targetConditionToString(value: TargetCondition?): String? = value?.name
    @TypeConverter fun targetConditionFromString(value: String?): TargetCondition? = value?.let(TargetCondition::valueOf)

    @TypeConverter fun syncStatusToString(value: SyncStatus): String = value.name
    @TypeConverter fun syncStatusFromString(value: String): SyncStatus = SyncStatus.valueOf(value)

    @TypeConverter fun syncOperationToString(value: SyncOperation): String = value.name
    @TypeConverter fun syncOperationFromString(value: String): SyncOperation = SyncOperation.valueOf(value)

    private fun Reminder.toStored() = StoredReminder(
        hour = hour,
        minute = minute,
        days = days.map { it.name },
        enabled = enabled,
        reminderType = reminderType.name,
        snoozeMinutes = snoozeMinutes
    )

    private fun StoredReminder.toDomain() = Reminder(
        hour = hour,
        minute = minute,
        days = days.mapNotNull { runCatching { DayOfWeek.valueOf(it) }.getOrNull() },
        enabled = enabled,
        reminderType = runCatching { ReminderType.valueOf(reminderType) }.getOrDefault(ReminderType.STANDARD),
        snoozeMinutes = snoozeMinutes
    )

    @Serializable
    private data class StoredReminder(
        val hour: Int,
        val minute: Int,
        val days: List<String>,
        val enabled: Boolean,
        val reminderType: String,
        val snoozeMinutes: Int?
    )
}
