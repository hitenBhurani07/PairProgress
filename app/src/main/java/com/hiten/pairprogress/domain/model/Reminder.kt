package com.hiten.pairprogress.domain.model

import java.time.DayOfWeek

data class Reminder(
    val hour: Int,
    val minute: Int,
    val days: List<DayOfWeek>,
    val enabled: Boolean,
    val reminderType: ReminderType,
    val snoozeMinutes: Int?
) {
    val stableId: String
        get() = buildString {
            append(hour.toString().padStart(2, '0'))
            append(minute.toString().padStart(2, '0'))
            append(days.joinToString(separator = "") { it.value.toString() })
            append(reminderType.name)
        }
}
