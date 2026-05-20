package com.hiten.pairprogress.ui.components.habit

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.hiten.pairprogress.domain.model.HabitColorTheme
import com.hiten.pairprogress.domain.model.HabitIcon

fun HabitIcon.imageVector(): ImageVector = when (this) {
    HabitIcon.FITNESS -> Icons.Filled.FitnessCenter
    HabitIcon.RUN -> Icons.AutoMirrored.Filled.DirectionsRun
    HabitIcon.STUDY -> Icons.Filled.School
    HabitIcon.DEEP_WORK -> Icons.Filled.Work
    HabitIcon.HEALTH -> Icons.Filled.Favorite
    HabitIcon.MINDFULNESS -> Icons.Filled.Spa
    HabitIcon.SLEEP -> Icons.Filled.Bedtime
    HabitIcon.FINANCE -> Icons.Filled.AccountBalanceWallet
    HabitIcon.NUTRITION -> Icons.Filled.Restaurant
    HabitIcon.CREATIVITY -> Icons.Filled.Palette
    HabitIcon.SOCIAL -> Icons.Filled.Groups
    HabitIcon.WATER -> Icons.Filled.LocalDrink
}

fun trackingTypeIcon(binary: Boolean): ImageVector =
    if (binary) Icons.Filled.CheckCircle else Icons.Filled.BarChart

fun quitHabitIcon(): ImageVector = Icons.Filled.Block

fun HabitColorTheme.composeColor(): Color = Color(hex.removePrefix("#").toLong(16) or 0xFF000000)

fun colorFromHex(hex: String): Color =
    runCatching { Color(hex.removePrefix("#").toLong(16) or 0xFF000000) }.getOrDefault(Color(0xFF00E676))
