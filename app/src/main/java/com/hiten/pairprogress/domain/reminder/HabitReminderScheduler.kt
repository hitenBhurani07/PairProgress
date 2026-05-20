package com.hiten.pairprogress.domain.reminder

import com.hiten.pairprogress.domain.model.Habit

interface HabitReminderScheduler {
    fun scheduleHabitReminders(habit: Habit)
    fun cancelHabitReminders(habitId: String)
}
