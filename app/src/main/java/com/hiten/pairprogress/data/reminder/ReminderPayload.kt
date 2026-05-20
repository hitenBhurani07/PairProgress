package com.hiten.pairprogress.data.reminder

import com.hiten.pairprogress.domain.model.Reminder
import com.hiten.pairprogress.domain.model.ReminderType
import java.time.DayOfWeek
import kotlinx.serialization.Serializable

@Serializable
data class ReminderPayload(
    val hour: Int,
    val minute: Int,
    val days: List<String>,
    val enabled: Boolean,
    val reminderType: String,
    val snoozeMinutes: Int?
) {
    fun toReminder() = Reminder(
        hour = hour,
        minute = minute,
        days = days.mapNotNull { runCatching { DayOfWeek.valueOf(it) }.getOrNull() },
        enabled = enabled,
        reminderType = runCatching { ReminderType.valueOf(reminderType) }.getOrDefault(ReminderType.STANDARD),
        snoozeMinutes = snoozeMinutes
    )
}

fun Reminder.toPayload() = ReminderPayload(
    hour = hour,
    minute = minute,
    days = days.map { it.name },
    enabled = enabled,
    reminderType = reminderType.name,
    snoozeMinutes = snoozeMinutes
)
