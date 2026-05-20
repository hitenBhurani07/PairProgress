package com.hiten.pairprogress.ui.screens.dashboard

data class HabitItem(
    val id: String,
    val name: String,
    val iconId: String,
    val colorHex: String,
    val category: String,
    val streak: Int,
    val isCompletedToday: Boolean,
    val syncPending: Boolean
)

data class WeekDayItem(
    val dayLabel: String,
    val dateLabel: String,
    val status: WeekDayStatus
)

enum class WeekDayStatus {
    COMPLETED,
    MISSED,
    TODAY,
    FUTURE
}

sealed class DashboardState {
    data object Loading : DashboardState()
    data class Success(
        val myHabits: List<HabitItem>,
        val partnerHabits: List<HabitItem>,
        val weekDays: List<WeekDayItem>,
        val currentDateLabel: String
    ) : DashboardState()
    data class Error(val message: String) : DashboardState()
}
