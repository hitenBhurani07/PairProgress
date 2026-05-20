package com.hiten.pairprogress.domain.validation

import com.hiten.pairprogress.domain.model.HabitCreationStep
import com.hiten.pairprogress.domain.model.HabitDraft
import com.hiten.pairprogress.domain.model.HabitTrackingType
import com.hiten.pairprogress.domain.model.UnitType
import javax.inject.Inject

class HabitCreationValidator @Inject constructor() {

    fun validateStep(
        draft: HabitDraft,
        duplicateName: Boolean,
        step: HabitCreationStep = draft.currentStep
    ): ValidationState {
        val issues = mutableListOf<ValidationIssue>()

        when (step) {
            HabitCreationStep.TYPE -> validateType(draft, issues)
            HabitCreationStep.DETAILS -> validateDetails(draft, duplicateName, issues)
            HabitCreationStep.TRACKING -> validateTracking(draft, issues)
            HabitCreationStep.REMINDERS -> validateReminders(draft, issues)
        }

        return if (issues.isEmpty()) ValidationState.Valid else ValidationState.Invalid(issues)
    }

    fun validateFinal(draft: HabitDraft, duplicateName: Boolean): ValidationState {
        val issues = mutableListOf<ValidationIssue>()
        validateType(draft, issues)
        validateDetails(draft, duplicateName, issues)
        validateTracking(draft, issues)
        validateReminders(draft, issues)
        return if (issues.isEmpty()) ValidationState.Valid else ValidationState.Invalid(issues)
    }

    private fun validateType(draft: HabitDraft, issues: MutableList<ValidationIssue>) {
        if (draft.trackingType == null) {
            issues += ValidationIssue(ValidationField.TYPE, "Choose how this habit is tracked.")
        }
        if (draft.trackingType == HabitTrackingType.BINARY && draft.goalType == null) {
            issues += ValidationIssue(ValidationField.GOAL_TYPE, "Choose whether this habit is for building or quitting.")
        }
    }

    private fun validateDetails(
        draft: HabitDraft,
        duplicateName: Boolean,
        issues: MutableList<ValidationIssue>
    ) {
        val name = draft.normalizedName
        when {
            name.length < MIN_NAME_LENGTH -> {
                issues += ValidationIssue(ValidationField.NAME, "Name must be at least $MIN_NAME_LENGTH characters.")
            }
            name.length > MAX_NAME_LENGTH -> {
                issues += ValidationIssue(ValidationField.NAME, "Name must be $MAX_NAME_LENGTH characters or fewer.")
            }
            name.none { it.isLetterOrDigit() } -> {
                issues += ValidationIssue(ValidationField.NAME, "Use at least one letter or number.")
            }
        }
        if (duplicateName) {
            issues += ValidationIssue(ValidationField.DUPLICATE_NAME, "You already have a habit with this name.")
        }
    }

    private fun validateTracking(draft: HabitDraft, issues: MutableList<ValidationIssue>) {
        if (draft.trackingType == HabitTrackingType.QUANTITATIVE) {
            if (draft.unitType == null) {
                issues += ValidationIssue(ValidationField.UNIT, "Choose a unit type.")
            }
            val unit = draft.displayUnit.orEmpty()
            if (draft.unitType == UnitType.CUSTOM && !unit.matches(CUSTOM_UNIT_REGEX)) {
                issues += ValidationIssue(ValidationField.UNIT, "Custom units must be lowercase, letters or numbers, max 10 characters.")
            }
            if (unit.isBlank()) {
                issues += ValidationIssue(ValidationField.UNIT, "Choose a display unit.")
            }
            if (draft.targetValue == null || draft.targetValue <= 0f || draft.targetCondition == null) {
                issues += ValidationIssue(ValidationField.TARGET, "Set a positive target and condition.")
            }
        }
    }

    private fun validateReminders(draft: HabitDraft, issues: MutableList<ValidationIssue>) {
        draft.reminders.forEach { reminder ->
            if (reminder.hour !in 0..23 || reminder.minute !in 0..59 || reminder.days.isEmpty()) {
                issues += ValidationIssue(ValidationField.REMINDERS, "Every reminder needs a valid time and repeat days.")
            }
            reminder.snoozeMinutes?.let { snooze ->
                if (snooze !in 5..60) {
                    issues += ValidationIssue(ValidationField.REMINDERS, "Snooze must be between 5 and 60 minutes.")
                }
            }
        }
    }

    companion object {
        const val MIN_NAME_LENGTH = 3
        const val MAX_NAME_LENGTH = 40
        private val CUSTOM_UNIT_REGEX = Regex("^[a-z0-9]{1,10}$")
    }
}
