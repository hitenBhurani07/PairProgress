package com.hiten.pairprogress.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hiten.pairprogress.data.repository.AuthRepository
import com.hiten.pairprogress.data.repository.HabitRepository
import com.hiten.pairprogress.domain.model.Habit
import com.hiten.pairprogress.domain.model.SyncStatus
import com.hiten.pairprogress.ui.screens.dashboard.DashboardState
import com.hiten.pairprogress.ui.screens.dashboard.HabitItem
import com.hiten.pairprogress.ui.screens.dashboard.WeekDayItem
import com.hiten.pairprogress.ui.screens.dashboard.WeekDayStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val habitRepository: HabitRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DashboardState>(DashboardState.Loading)
    val uiState: StateFlow<DashboardState> = _uiState.asStateFlow()

    val myUid: String = authRepository.currentUserId.orEmpty()

    init {
        observeDashboard()
    }

    fun pairWithPartner(partnerId: String) {
        if (partnerId.isBlank()) return
        viewModelScope.launch {
            authRepository.pairWithPartner(partnerId)
                .onFailure { _uiState.value = DashboardState.Error(it.message ?: "Could not pair account.") }
        }
    }

    fun refresh() {
        val userId = authRepository.currentUserId ?: return
        viewModelScope.launch { habitRepository.refreshHabits(userId) }
    }

    private fun observeDashboard() {
        val userId = authRepository.currentUserId
        if (userId == null) {
            _uiState.value = DashboardState.Error("User not logged in")
            return
        }

        viewModelScope.launch {
            habitRepository.refreshHabits(userId)
            habitRepository.observeHabits(userId).collect { habits ->
                _uiState.value = DashboardState.Success(
                    myHabits = habits.map { it.toHabitItem() },
                    partnerHabits = emptyList(),
                    weekDays = buildWeekStrip(hasCompletedToday = habits.isNotEmpty()),
                    currentDateLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
                )
            }
        }
    }

    private fun Habit.toHabitItem() = HabitItem(
        id = id,
        name = name,
        iconId = icon.name,
        colorHex = colorTheme.hex,
        category = primaryCategory.displayName,
        streak = streakCount,
        isCompletedToday = false,
        syncPending = syncStatus != SyncStatus.SYNCED
    )

    private fun buildWeekStrip(hasCompletedToday: Boolean): List<WeekDayItem> {
        val today = LocalDate.now()
        val start = today.minusDays(3)
        return (0..6).map { offset ->
            val date = start.plusDays(offset.toLong())
            val status = when {
                date.isEqual(today) -> if (hasCompletedToday) WeekDayStatus.TODAY else WeekDayStatus.TODAY
                date.isAfter(today) -> WeekDayStatus.FUTURE
                offset % 2 == 0 -> WeekDayStatus.COMPLETED
                else -> WeekDayStatus.MISSED
            }
            WeekDayItem(
                dayLabel = date.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.titlecase(Locale.getDefault()) },
                dateLabel = date.dayOfMonth.toString(),
                status = status
            )
        }
    }
}
