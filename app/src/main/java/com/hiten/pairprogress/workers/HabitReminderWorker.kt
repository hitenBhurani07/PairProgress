package com.hiten.pairprogress.workers

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.hiten.pairprogress.MainActivity
import com.hiten.pairprogress.R
import com.hiten.pairprogress.data.reminder.ReminderPayload
import java.time.Duration
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters
import java.util.concurrent.TimeUnit
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class HabitReminderWorker(
    private val appContext: Context,
    params: WorkerParameters,
    private val notificationManager: NotificationManager,
    private val workManager: WorkManager,
    private val json: Json
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val habitId = inputData.getString(KEY_HABIT_ID).orEmpty()
        val userId = inputData.getString(KEY_USER_ID).orEmpty()
        val habitName = inputData.getString(KEY_HABIT_NAME).orEmpty()
        val reminderId = inputData.getString(KEY_REMINDER_ID).orEmpty()
        val payload = inputData.getString(KEY_REMINDER_PAYLOAD).orEmpty()
        val reminderPayload = runCatching { json.decodeFromString<ReminderPayload>(payload) }.getOrNull()
            ?: return Result.success()

        ensureChannel()
        if (canPostNotifications()) {
            postNotification(habitId, habitName)
        }

        val reminder = reminderPayload.toReminder()
        if (reminder.enabled) {
            val request = OneTimeWorkRequestBuilder<HabitReminderWorker>()
                .addTag(habitId)
                .setInitialDelay(nextDelayMillis(reminderPayload), TimeUnit.MILLISECONDS)
                .setInputData(
                    workDataOf(
                        KEY_HABIT_ID to habitId,
                        KEY_USER_ID to userId,
                        KEY_HABIT_NAME to habitName,
                        KEY_REMINDER_ID to reminderId,
                        KEY_REMINDER_PAYLOAD to json.encodeToString(reminderPayload)
                    )
                )
                .build()
            workManager.enqueueUniqueWork(workName(habitId, reminderId), ExistingWorkPolicy.REPLACE, request)
        }

        return Result.success()
    }

    private fun postNotification(habitId: String, habitName: String) {
        val intent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            appContext,
            habitId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(habitName.ifBlank { "PairProgress habit" })
            .setContentText("A clean rep now keeps the streak alive.")
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        NotificationManagerCompat.from(appContext).notify(habitId.hashCode(), notification)
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Habit reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Local reminders for PairProgress habits"
        }
        notificationManager.createNotificationChannel(channel)
    }

    private fun canPostNotifications(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    private fun nextDelayMillis(payload: ReminderPayload): Long {
        val reminder = payload.toReminder()
        val now = LocalDateTime.now()
        val candidateTimes = reminder.days.map { day ->
            val base = now.with(TemporalAdjusters.next(day))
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

    companion object {
        const val KEY_HABIT_ID = "habit_id"
        const val KEY_USER_ID = "user_id"
        const val KEY_HABIT_NAME = "habit_name"
        const val KEY_REMINDER_ID = "reminder_id"
        const val KEY_REMINDER_PAYLOAD = "reminder_payload"
        private const val CHANNEL_ID = "habit_reminders"
        private const val MIN_DELAY_MS = 1_000L
    }
}
