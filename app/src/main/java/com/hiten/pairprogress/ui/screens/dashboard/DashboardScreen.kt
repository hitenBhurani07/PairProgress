package com.hiten.pairprogress.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hiten.pairprogress.domain.model.HabitIcon
import com.hiten.pairprogress.ui.components.habit.colorFromHex
import com.hiten.pairprogress.ui.components.habit.imageVector
import com.hiten.pairprogress.ui.screens.habit.components.AmoledBlack
import com.hiten.pairprogress.ui.screens.habit.components.DisciplineRed
import com.hiten.pairprogress.ui.screens.habit.components.NeonGreen
import com.hiten.pairprogress.viewmodel.DashboardViewModel

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AmoledBlack)
            .padding(horizontal = 22.dp)
    ) {
        when (val data = state) {
            DashboardState.Loading -> {
                CircularProgressIndicator(
                    color = NeonGreen,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            is DashboardState.Error -> {
                Text(
                    text = data.message,
                    color = DisciplineRed,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            is DashboardState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 18.dp, bottom = 116.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    item {
                        DashboardTopBar(dateLabel = data.currentDateLabel)
                    }
                    item {
                        WeekStrip(days = data.weekDays)
                    }
                    if (data.myHabits.isEmpty()) {
                        item {
                            DashboardEmptyState()
                        }
                    } else {
                        item {
                            Text(
                                text = "Today",
                                color = Color.White,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        items(data.myHabits, key = { it.id }) { habit ->
                            DashboardHabitCard(habit)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardTopBar(dateLabel: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = dateLabel,
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "This week",
                color = Color.White.copy(alpha = 0.52f),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        IconButton(onClick = { }) {
            Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = Color.White.copy(alpha = 0.78f))
        }
    }
}

@Composable
private fun WeekStrip(days: List<WeekDayItem>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.045f), RoundedCornerShape(24.dp))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        days.forEach { day ->
            WeekDayPill(day)
        }
    }
}

@Composable
private fun WeekDayPill(day: WeekDayItem) {
    val color = when (day.status) {
        WeekDayStatus.COMPLETED -> NeonGreen
        WeekDayStatus.MISSED -> DisciplineRed.copy(alpha = 0.55f)
        WeekDayStatus.TODAY -> NeonGreen
        WeekDayStatus.FUTURE -> Color.White.copy(alpha = 0.18f)
    }
    val fill = when (day.status) {
        WeekDayStatus.COMPLETED -> color.copy(alpha = 0.9f)
        WeekDayStatus.MISSED -> color.copy(alpha = 0.14f)
        WeekDayStatus.TODAY -> Color.Transparent
        WeekDayStatus.FUTURE -> Color.White.copy(alpha = 0.04f)
    }
    val border = when (day.status) {
        WeekDayStatus.TODAY -> NeonGreen
        else -> Color.Transparent
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(day.dayLabel, color = Color.White.copy(alpha = 0.48f), style = MaterialTheme.typography.labelSmall)
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(fill)
                .border(1.5.dp, border, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                day.dateLabel,
                color = if (day.status == WeekDayStatus.COMPLETED) Color.Black else Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun DashboardEmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 72.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Start your first habit",
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Track workouts, study sessions, water intake, routines, and more.",
            color = Color.White.copy(alpha = 0.58f),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun DashboardHabitCard(habit: HabitItem) {
    val accent = colorFromHex(habit.colorHex)
    val icon = runCatching { HabitIcon.valueOf(habit.iconId) }.getOrDefault(HabitIcon.FITNESS)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.055f), RoundedCornerShape(24.dp))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(accent.copy(alpha = 0.16f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon.imageVector(), contentDescription = null, tint = accent)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(habit.name, color = Color.White, fontWeight = FontWeight.Bold)
            Text(
                text = "${habit.category} • ${habit.streak} day streak",
                color = Color.White.copy(alpha = 0.55f),
                style = MaterialTheme.typography.bodyMedium
            )
            if (habit.syncPending) {
                Text("Sync pending", color = accent.copy(alpha = 0.82f), style = MaterialTheme.typography.labelMedium)
            }
        }
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(if (habit.isCompletedToday) NeonGreen else Color.White.copy(alpha = 0.12f))
                .border(1.dp, accent.copy(alpha = 0.5f), CircleShape)
        )
    }
}
