package com.hiten.pairprogress.data.remote.dto

import com.hiten.pairprogress.domain.model.Reminder
import com.hiten.pairprogress.domain.model.ReminderType
import java.time.DayOfWeek
import kotlinx.serialization.Serializable

@Serializable
data class ReminderDto(
    val hour: Int = 0,
    val minute: Int = 0,
    val days: List<String> = emptyList(),
    val enabled: Boolean = true,
    val reminderType: String = ReminderType.STANDARD.name,
    val snoozeMinutes: Int? = null
) {
    fun toDomain() = Reminder(
        hour = hour,
        minute = minute,
        days = days.mapNotNull { runCatching { DayOfWeek.valueOf(it) }.getOrNull() },
        enabled = enabled,
        reminderType = runCatching { ReminderType.valueOf(reminderType) }.getOrDefault(ReminderType.STANDARD),
        snoozeMinutes = snoozeMinutes
    )

    fun toFirestoreMap(): Map<String, Any?> = mapOf(
        "hour" to hour,
        "minute" to minute,
        "days" to days,
        "enabled" to enabled,
        "reminderType" to reminderType,
        "snoozeMinutes" to snoozeMinutes
    )
}

fun Reminder.toDto() = ReminderDto(
    hour = hour,
    minute = minute,
    days = days.map { it.name },
    enabled = enabled,
    reminderType = reminderType.name,
    snoozeMinutes = snoozeMinutes
)
