package com.hiten.pairprogress.domain.model

data class HabitDraft(
    val id: String,
    val userId: String,
    val currentStep: HabitCreationStep = HabitCreationStep.TYPE,
    val trackingType: HabitTrackingType? = null,
    val goalType: HabitGoalType? = null,
    val name: String = "",
    val icon: HabitIcon = HabitIcon.FITNESS,
    val colorTheme: HabitColorTheme = HabitColorTheme.GROWTH_GREEN,
    val primaryCategory: HabitCategory = HabitCategory.FITNESS,
    val tags: List<String> = emptyList(),
    val unitType: UnitType? = null,
    val displayUnit: String? = null,
    val targetValue: Float? = null,
    val targetCondition: TargetCondition? = null,
    val dailyNoteEnabled: Boolean = false,
    val skipAllowance: Int = 0,
    val reminders: List<Reminder> = emptyList(),
    val reminderPermissionHandled: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val normalizedName: String
        get() = name.trim()

    val hasMeaningfulInput: Boolean
        get() = trackingType != null ||
            goalType != null ||
            normalizedName.isNotEmpty() ||
            tags.isNotEmpty() ||
            unitType != null ||
            targetValue != null ||
            reminders.isNotEmpty()
}
