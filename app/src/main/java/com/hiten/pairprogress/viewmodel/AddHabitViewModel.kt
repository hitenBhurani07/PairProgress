package com.hiten.pairprogress.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hiten.pairprogress.data.repository.AuthRepository
import com.hiten.pairprogress.data.repository.HabitRepository
import com.hiten.pairprogress.domain.model.HabitDraft
import com.hiten.pairprogress.domain.model.HabitTrackingType
import com.hiten.pairprogress.domain.model.Reminder
import com.hiten.pairprogress.domain.model.UnitCatalog
import com.hiten.pairprogress.domain.model.UnitType
import com.hiten.pairprogress.domain.reminder.HabitReminderScheduler
import com.hiten.pairprogress.domain.validation.HabitCreationValidator
import com.hiten.pairprogress.domain.validation.ValidationState
import com.hiten.pairprogress.ui.screens.habit.AddHabitEffect
import com.hiten.pairprogress.ui.screens.habit.AddHabitEvent
import com.hiten.pairprogress.ui.screens.habit.AddHabitUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@HiltViewModel
class AddHabitViewModel @Inject constructor(
    private val habitRepository: HabitRepository,
    private val authRepository: AuthRepository,
    private val validator: HabitCreationValidator,
    private val reminderScheduler: HabitReminderScheduler,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddHabitUiState())
    val uiState: StateFlow<AddHabitUiState> = _uiState.asStateFlow()

    private val _effects = Channel<AddHabitEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private var pendingPermissionSave = false

    init {
        restoreOrCreateDraft()
    }

    fun onEvent(event: AddHabitEvent) {
        when (event) {
            is AddHabitEvent.SelectTrackingType -> updateDraft {
                it.copy(
                    trackingType = event.type,
                    goalType = if (event.type == HabitTrackingType.QUANTITATIVE) null else it.goalType
                )
            }
            is AddHabitEvent.SelectGoalType -> updateDraft { it.copy(goalType = event.goalType) }
            is AddHabitEvent.UpdateName -> updateDraft { it.copy(name = event.name.take(MAX_NAME_INPUT)) }
            is AddHabitEvent.SelectIcon -> updateDraft { it.copy(icon = event.icon) }
            is AddHabitEvent.SelectColorTheme -> updateDraft { it.copy(colorTheme = event.colorTheme) }
            is AddHabitEvent.SelectCategory -> updateDraft { it.copy(primaryCategory = event.category) }
            is AddHabitEvent.UpdateTags -> updateDraft {
                it.copy(tags = event.tags.map(String::trim).filter(String::isNotBlank).distinct().take(MAX_TAGS))
            }
            is AddHabitEvent.SelectUnitType -> updateDraft {
                val firstUnit = UnitCatalog.unitsFor(event.unitType).firstOrNull()
                it.copy(unitType = event.unitType, displayUnit = firstUnit.takeUnless { event.unitType == UnitType.CUSTOM })
            }
            is AddHabitEvent.SelectDisplayUnit -> updateDraft { it.copy(displayUnit = event.unit) }
            is AddHabitEvent.SaveCustomUnit -> {
                val normalized = event.unit.trim().lowercase()
                updateDraft { it.copy(unitType = UnitType.CUSTOM, displayUnit = normalized) }
                _uiState.value = _uiState.value.copy(showCustomUnitSheet = false)
            }
            is AddHabitEvent.UpdateTargetValue -> updateDraft {
                it.copy(targetValue = event.value.toFloatOrNull())
            }
            is AddHabitEvent.SelectTargetCondition -> updateDraft { it.copy(targetCondition = event.condition) }
            is AddHabitEvent.ToggleDailyNote -> updateDraft { it.copy(dailyNoteEnabled = event.enabled) }
            is AddHabitEvent.UpdateSkipAllowance -> updateDraft {
                it.copy(skipAllowance = event.count.coerceIn(0, MAX_SKIP_ALLOWANCE))
            }
            is AddHabitEvent.AddReminder -> updateDraft {
                it.copy(reminders = (it.reminders + event.reminder).distinctBy(Reminder::stableId))
            }
            is AddHabitEvent.RemoveReminder -> updateDraft {
                it.copy(reminders = it.reminders.filterNot { reminder -> reminder.stableId == event.reminder.stableId })
            }
            is AddHabitEvent.ToggleReminder -> updateDraft {
                it.copy(
                    reminders = it.reminders.map { reminder ->
                        if (reminder.stableId == event.reminder.stableId) reminder.copy(enabled = event.enabled) else reminder
                    }
                )
            }
            is AddHabitEvent.RequestSave -> requestSave(event.notificationPermissionGranted)
            is AddHabitEvent.NotificationPermissionResult -> saveHabit(notificationPermissionGranted = event.granted)
            AddHabitEvent.Continue -> continueToNextStep()
            AddHabitEvent.Back -> moveBack()
            AddHabitEvent.Exit -> requestExit()
            AddHabitEvent.ConfirmDiscard -> discardDraft()
            AddHabitEvent.DismissDiscard -> _uiState.value = _uiState.value.copy(showDiscardDialog = false)
            AddHabitEvent.OpenCustomUnitSheet -> _uiState.value = _uiState.value.copy(showCustomUnitSheet = true)
            AddHabitEvent.DismissCustomUnitSheet -> _uiState.value = _uiState.value.copy(showCustomUnitSheet = false)
            AddHabitEvent.ClearError -> _uiState.value = _uiState.value.copy(errorMessage = null)
        }
    }

    private fun restoreOrCreateDraft() {
        viewModelScope.launch {
            val userId = authRepository.currentUserId
            if (userId == null) {
                _uiState.value = _uiState.value.copy(errorMessage = "Sign in before creating habits.")
                _effects.send(AddHabitEffect.NavigateBack)
                return@launch
            }

            val savedDraftId = savedStateHandle.get<String>(DRAFT_ID_KEY)
            val draft = when {
                savedDraftId != null -> habitRepository.getDraft(savedDraftId)
                else -> habitRepository.getLatestDraft(userId)?.takeIf { it.hasMeaningfulInput }
            } ?: habitRepository.createEmptyDraft(userId, defaultDraftId(userId))

            savedStateHandle[DRAFT_ID_KEY] = draft.id
            val duplicate = habitRepository.hasDuplicateName(draft.userId, draft.name)
            _uiState.value = AddHabitUiState(
                draft = draft,
                currentStep = draft.currentStep,
                previousStep = draft.currentStep,
                validationState = validator.validateStep(draft, duplicate),
                isDuplicateName = duplicate,
                isRestoredDraft = draft.hasMeaningfulInput
            )
        }
    }

    private fun updateDraft(transform: (HabitDraft) -> HabitDraft) {
        val draft = _uiState.value.draft ?: return
        viewModelScope.launch {
            val updated = transform(draft)
            val duplicate = habitRepository.hasDuplicateName(updated.userId, updated.name)
            habitRepository.updateDraft(updated)
            _uiState.value = _uiState.value.copy(
                draft = updated,
                currentStep = updated.currentStep,
                validationState = validator.validateStep(updated, duplicate),
                isDuplicateName = duplicate,
                errorMessage = null
            )
        }
    }

    private fun continueToNextStep() {
        val draft = _uiState.value.draft ?: return
        viewModelScope.launch {
            val duplicate = habitRepository.hasDuplicateName(draft.userId, draft.name)
            val validation = validator.validateStep(draft, duplicate)
            if (validation !is ValidationState.Valid) {
                _uiState.value = _uiState.value.copy(validationState = validation)
                return@launch
            }
            val next = draft.currentStep.next()
            val updated = draft.copy(currentStep = next)
            habitRepository.updateDraft(updated)
            _uiState.value = _uiState.value.copy(
                draft = updated,
                previousStep = draft.currentStep,
                currentStep = next,
                validationState = validator.validateStep(updated, duplicate)
            )
        }
    }

    private fun moveBack() {
        val draft = _uiState.value.draft ?: return
        if (draft.currentStep == draft.currentStep.previous()) {
            requestExit()
            return
        }
        val previous = draft.currentStep.previous()
        val updated = draft.copy(currentStep = previous)
        viewModelScope.launch {
            habitRepository.updateDraft(updated)
            _uiState.value = _uiState.value.copy(
                draft = updated,
                previousStep = draft.currentStep,
                currentStep = previous,
                validationState = validator.validateStep(updated, _uiState.value.isDuplicateName)
            )
        }
    }

    private fun requestExit() {
        val draft = _uiState.value.draft
        if (draft?.hasMeaningfulInput == true) {
            _uiState.value = _uiState.value.copy(showDiscardDialog = true)
        } else {
            viewModelScope.launch { _effects.send(AddHabitEffect.NavigateBack) }
        }
    }

    private fun requestSave(notificationPermissionGranted: Boolean) {
        val draft = _uiState.value.draft ?: return
        if (draft.reminders.any { it.enabled } && !notificationPermissionGranted && !draft.reminderPermissionHandled) {
            pendingPermissionSave = true
            updateDraft { it.copy(reminderPermissionHandled = true) }
            viewModelScope.launch { _effects.send(AddHabitEffect.RequestNotificationPermission) }
            return
        }
        saveHabit(notificationPermissionGranted)
    }

    private fun saveHabit(notificationPermissionGranted: Boolean) {
        val draft = _uiState.value.draft ?: return
        viewModelScope.launch {
            val duplicate = habitRepository.hasDuplicateName(draft.userId, draft.name)
            val validation = validator.validateFinal(draft, duplicate)
            if (validation !is ValidationState.Valid) {
                _uiState.value = _uiState.value.copy(validationState = validation)
                return@launch
            }

            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
            habitRepository.createHabitFromDraft(draft)
                .onSuccess { habit ->
                    if (notificationPermissionGranted) {
                        reminderScheduler.scheduleHabitReminders(habit)
                    } else if (habit.reminders.any { it.enabled }) {
                        _effects.send(AddHabitEffect.ShowMessage("Habit saved. Enable notifications later to receive reminders."))
                    }
                    _effects.send(AddHabitEffect.NavigateBack)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Could not save habit."
                    )
                }
            pendingPermissionSave = false
        }
    }

    private fun discardDraft() {
        val draftId = _uiState.value.draft?.id ?: return
        viewModelScope.launch {
            habitRepository.discardDraft(draftId)
            _effects.send(AddHabitEffect.NavigateBack)
        }
    }

    private fun defaultDraftId(userId: String): String = "active_habit_creation_$userId"

    private companion object {
        const val DRAFT_ID_KEY = "draftId"
        const val MAX_NAME_INPUT = 40
        const val MAX_TAGS = 8
        const val MAX_SKIP_ALLOWANCE = 7
    }
}
