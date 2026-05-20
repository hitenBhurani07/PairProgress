package com.hiten.pairprogress.domain.model

enum class HabitCreationStep {
    TYPE,
    DETAILS,
    TRACKING,
    REMINDERS;

    fun next(): HabitCreationStep = when (this) {
        TYPE -> DETAILS
        DETAILS -> TRACKING
        TRACKING -> REMINDERS
        REMINDERS -> REMINDERS
    }

    fun previous(): HabitCreationStep = when (this) {
        TYPE -> TYPE
        DETAILS -> TYPE
        TRACKING -> DETAILS
        REMINDERS -> TRACKING
    }

    fun isAfter(other: HabitCreationStep): Boolean = when (this) {
        TYPE -> false
        DETAILS -> other == TYPE
        TRACKING -> other == TYPE || other == DETAILS
        REMINDERS -> other != REMINDERS
    }
}

enum class HabitTrackingType {
    BINARY,
    QUANTITATIVE
}

enum class HabitGoalType {
    BUILD,
    QUIT
}

enum class HabitIcon(val displayName: String, val group: HabitCategory) {
    FITNESS("Training", HabitCategory.FITNESS),
    RUN("Run", HabitCategory.FITNESS),
    STUDY("Study", HabitCategory.STUDY),
    DEEP_WORK("Deep Work", HabitCategory.PRODUCTIVITY),
    HEALTH("Health", HabitCategory.HEALTH),
    MINDFULNESS("Mindfulness", HabitCategory.MINDFULNESS),
    SLEEP("Sleep", HabitCategory.SLEEP),
    FINANCE("Finance", HabitCategory.FINANCE),
    NUTRITION("Nutrition", HabitCategory.NUTRITION),
    CREATIVITY("Create", HabitCategory.CREATIVITY),
    SOCIAL("Social", HabitCategory.SOCIAL),
    WATER("Water", HabitCategory.NUTRITION)
}

enum class HabitColorTheme(val displayName: String, val hex: String) {
    GROWTH_GREEN("Growth Green", "#00E676"),
    FOCUS_BLUE("Focus Blue", "#35A7FF"),
    DISCIPLINE_RED("Discipline Red", "#FF4D6D"),
    CREATIVITY_PURPLE("Creativity Purple", "#A78BFA"),
    ENERGY_AMBER("Energy Amber", "#FFB020"),
    CALM_CYAN("Calm Cyan", "#22D3EE")
}

enum class HabitCategory(val displayName: String) {
    FITNESS("Fitness"),
    HEALTH("Health"),
    STUDY("Study"),
    PRODUCTIVITY("Productivity"),
    FINANCE("Finance"),
    NUTRITION("Nutrition"),
    SLEEP("Sleep"),
    SOCIAL("Social"),
    CREATIVITY("Creativity"),
    MINDFULNESS("Mindfulness")
}

enum class UnitType {
    TIME,
    DISTANCE,
    COUNT,
    VOLUME,
    CALORIES,
    MONEY,
    CUSTOM
}

enum class TargetCondition {
    AT_LEAST,
    AT_MOST,
    EXACTLY
}

enum class ReminderType {
    STANDARD,
    SILENT,
    MOTIVATIONAL,
    SMART
}

enum class SyncStatus {
    PENDING,
    SYNCED,
    FAILED
}

enum class SyncOperation {
    UPSERT_HABIT,
    DELETE_HABIT,
    UPSERT_LOG
}
