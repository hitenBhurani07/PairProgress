package com.hiten.pairprogress.domain.validation

sealed class ValidationState {
    data object Idle : ValidationState()
    data object Valid : ValidationState()
    data class Invalid(val issues: List<ValidationIssue>) : ValidationState()
}

data class ValidationIssue(
    val field: ValidationField,
    val message: String
)

enum class ValidationField {
    TYPE,
    GOAL_TYPE,
    NAME,
    DUPLICATE_NAME,
    ICON,
    COLOR,
    CATEGORY,
    UNIT,
    TARGET,
    REMINDERS,
    PERMISSION
}
