package com.hiten.pairprogress.ui.screens.habit

import com.hiten.pairprogress.domain.model.HabitCategory
import com.hiten.pairprogress.domain.model.HabitColorTheme
import com.hiten.pairprogress.domain.model.HabitCreationStep
import com.hiten.pairprogress.domain.model.HabitDraft
import com.hiten.pairprogress.domain.model.HabitGoalType
import com.hiten.pairprogress.domain.model.HabitIcon
import com.hiten.pairprogress.domain.model.HabitTrackingType
import com.hiten.pairprogress.domain.model.Reminder
import com.hiten.pairprogress.domain.model.TargetCondition
import com.hiten.pairprogress.domain.model.UnitType
import com.hiten.pairprogress.domain.validation.ValidationState
import java.time.DayOfWeek

data class AddHabitUiState(
    val draft: HabitDraft? = null,
    val currentStep: HabitCreationStep = HabitCreationStep.TYPE,
    val previousStep: HabitCreationStep = HabitCreationStep.TYPE,
    val validationState: ValidationState = ValidationState.Idle,
    val isDuplicateName: Boolean = false,
    val isSaving: Boolean = false,
    val isRestoredDraft: Boolean = false,
    val showDiscardDialog: Boolean = false,
    val showCustomUnitSheet: Boolean = false,
    val errorMessage: String? = null
) {
    val canContinue: Boolean
        get() = validationState is ValidationState.Valid
}

sealed interface AddHabitEvent {
    data class SelectTrackingType(val type: HabitTrackingType) : AddHabitEvent
    data class SelectGoalType(val goalType: HabitGoalType) : AddHabitEvent
    data class UpdateName(val name: String) : AddHabitEvent
    data class SelectIcon(val icon: HabitIcon) : AddHabitEvent
    data class SelectColorTheme(val colorTheme: HabitColorTheme) : AddHabitEvent
    data class SelectCategory(val category: HabitCategory) : AddHabitEvent
    data class UpdateTags(val tags: List<String>) : AddHabitEvent
    data class SelectUnitType(val unitType: UnitType) : AddHabitEvent
    data class SelectDisplayUnit(val unit: String) : AddHabitEvent
    data class SaveCustomUnit(val unit: String) : AddHabitEvent
    data class UpdateTargetValue(val value: String) : AddHabitEvent
    data class SelectTargetCondition(val condition: TargetCondition) : AddHabitEvent
    data class ToggleDailyNote(val enabled: Boolean) : AddHabitEvent
    data class UpdateSkipAllowance(val count: Int) : AddHabitEvent
    data class AddReminder(val reminder: Reminder) : AddHabitEvent
    data class RemoveReminder(val reminder: Reminder) : AddHabitEvent
    data class ToggleReminder(val reminder: Reminder, val enabled: Boolean) : AddHabitEvent
    data class RequestSave(val notificationPermissionGranted: Boolean) : AddHabitEvent
    data class NotificationPermissionResult(val granted: Boolean) : AddHabitEvent
    data object Continue : AddHabitEvent
    data object Back : AddHabitEvent
    data object Exit : AddHabitEvent
    data object ConfirmDiscard : AddHabitEvent
    data object DismissDiscard : AddHabitEvent
    data object OpenCustomUnitSheet : AddHabitEvent
    data object DismissCustomUnitSheet : AddHabitEvent
    data object ClearError : AddHabitEvent
}

sealed interface AddHabitEffect {
    data object NavigateBack : AddHabitEffect
    data object RequestNotificationPermission : AddHabitEffect
    data class ShowMessage(val message: String) : AddHabitEffect
}

fun defaultReminderDays(): List<DayOfWeek> = DayOfWeek.values().toList()
