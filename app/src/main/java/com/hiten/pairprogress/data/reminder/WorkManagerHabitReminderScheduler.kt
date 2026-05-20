package com.hiten.pairprogress.data.reminder

import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.hiten.pairprogress.domain.model.Habit
import com.hiten.pairprogress.domain.model.Reminder
import com.hiten.pairprogress.domain.reminder.HabitReminderScheduler
import com.hiten.pairprogress.workers.HabitReminderWorker
import java.time.Duration
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class WorkManagerHabitReminderScheduler @Inject constructor(
    private val workManager: WorkManager,
    private val json: Json
) : HabitReminderScheduler {

    override fun scheduleHabitReminders(habit: Habit) {
        habit.reminders
            .filter { it.enabled }
            .forEach { reminder ->
                val request = OneTimeWorkRequestBuilder<HabitReminderWorker>()
                    .addTag(habit.id)
                    .setInitialDelay(nextDelayMillis(reminder), TimeUnit.MILLISECONDS)
                    .setInputData(
                        workDataOf(
                            HabitReminderWorker.KEY_HABIT_ID to habit.id,
                            HabitReminderWorker.KEY_USER_ID to habit.userId,
                            HabitReminderWorker.KEY_HABIT_NAME to habit.name,
                            HabitReminderWorker.KEY_REMINDER_ID to reminder.stableId,
                            HabitReminderWorker.KEY_REMINDER_PAYLOAD to json.encodeToString(reminder.toPayload())
                        )
                    )
                    .build()

                workManager.enqueueUniqueWork(
                    workName(habit.id, reminder.stableId),
                    ExistingWorkPolicy.REPLACE,
                    request
                )
            }
    }

    override fun cancelHabitReminders(habitId: String) {
        workManager.cancelAllWorkByTag(habitId)
    }

    private fun nextDelayMillis(reminder: Reminder): Long {
        val now = LocalDateTime.now()
        val candidateTimes = reminder.days.map { day ->
            val base = now.with(TemporalAdjusters.nextOrSame(day))
                .withHour(reminder.hour)
                .withMinute(reminder.minute)
                .withSecond(0)
                .withNano(0)

            if (base.isAfter(now)) base else base.plusWeeks(1)
        }
        val next = candidateTimes.minOrNull() ?: now.plusDays(1)
        return Duration.between(now, next).toMillis().coerceAtLeast(MIN_DELAY_MS)
    }

    private fun workName(habitId: String, reminderId: String) =
        "habit_reminder_${habitId}_$reminderId"

    private companion object {
        const val MIN_DELAY_MS = 1_000L
    }
}
