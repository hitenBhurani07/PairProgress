package com.hiten.pairprogress.data.remote.dto

import com.google.firebase.firestore.DocumentSnapshot
import com.hiten.pairprogress.domain.model.HabitCategory
import com.hiten.pairprogress.domain.model.HabitColorTheme
import com.hiten.pairprogress.domain.model.HabitGoalType
import com.hiten.pairprogress.domain.model.HabitIcon
import com.hiten.pairprogress.domain.model.HabitTrackingType
import com.hiten.pairprogress.domain.model.TargetCondition
import com.hiten.pairprogress.domain.model.UnitType
import kotlinx.serialization.Serializable

@Serializable
data class HabitDto(
    val id: String,
    val userId: String,
    val name: String,
    val trackingType: String,
    val goalType: String?,
    val iconId: String,
    val colorTheme: String,
    val colorHex: String,
    val primaryCategory: String,
    val tags: List<String>,
    val targetValue: Float?,
    val targetCondition: String?,
    val unitType: String?,
    val displayUnit: String?,
    val reminders: List<ReminderDto>,
    val streakCount: Int,
    val longestStreak: Int,
    val archived: Boolean,
    val pairedHabitId: String?,
    val sharedGroupId: String?,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toFirestoreMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "userId" to userId,
        "name" to name,
        "trackingType" to trackingType,
        "goalType" to goalType,
        "iconId" to iconId,
        "colorTheme" to colorTheme,
        "colorHex" to colorHex,
        "primaryCategory" to primaryCategory,
        "tags" to tags,
        "targetValue" to targetValue,
        "targetCondition" to targetCondition,
        "unitType" to unitType,
        "displayUnit" to displayUnit,
        "reminders" to reminders.map { it.toFirestoreMap() },
        "streakCount" to streakCount,
        "longestStreak" to longestStreak,
        "archived" to archived,
        "pairedHabitId" to pairedHabitId,
        "sharedGroupId" to sharedGroupId,
        "createdAt" to createdAt,
        "updatedAt" to updatedAt
    )

    companion object {
        fun fromDocument(document: DocumentSnapshot, userId: String): HabitDto? {
            val id = document.getString("id") ?: document.id
            val legacyName = document.getString("title")
            val name = document.getString("name") ?: legacyName ?: return null

            return HabitDto(
                id = id,
                userId = document.getString("userId") ?: userId,
                name = name,
                trackingType = document.getString("trackingType") ?: HabitTrackingType.BINARY.name,
                goalType = document.getString("goalType") ?: HabitGoalType.BUILD.name,
                iconId = document.getString("iconId") ?: HabitIcon.FITNESS.name,
                colorTheme = document.getString("colorTheme") ?: HabitColorTheme.GROWTH_GREEN.name,
                colorHex = document.getString("colorHex") ?: HabitColorTheme.GROWTH_GREEN.hex,
                primaryCategory = document.getString("primaryCategory") ?: HabitCategory.FITNESS.name,
                tags = document.get("tags").asStringList(),
                targetValue = document.getDouble("targetValue")?.toFloat(),
                targetCondition = document.getString("targetCondition"),
                unitType = document.getString("unitType"),
                displayUnit = document.getString("displayUnit"),
                reminders = parseReminders(document.get("reminders")),
                streakCount = document.getLong("streakCount")?.toInt()
                    ?: document.getLong("streak")?.toInt()
                    ?: 0,
                longestStreak = document.getLong("longestStreak")?.toInt()
                    ?: document.getLong("streak")?.toInt()
                    ?: 0,
                archived = document.getBoolean("archived") ?: false,
                pairedHabitId = document.getString("pairedHabitId"),
                sharedGroupId = document.getString("sharedGroupId"),
                createdAt = document.getLong("createdAt") ?: 0L,
                updatedAt = document.getLong("updatedAt") ?: document.getLong("createdAt") ?: 0L
            )
        }

        @Suppress("UNCHECKED_CAST")
        private fun parseReminders(raw: Any?): List<ReminderDto> {
            val reminders = raw as? List<Map<String, Any?>> ?: return emptyList()
            return reminders.map {
                ReminderDto(
                    hour = (it["hour"] as? Long)?.toInt() ?: 0,
                    minute = (it["minute"] as? Long)?.toInt() ?: 0,
                    days = it["days"] as? List<String> ?: emptyList(),
                    enabled = it["enabled"] as? Boolean ?: true,
                    reminderType = it["reminderType"] as? String ?: "STANDARD",
                    snoozeMinutes = (it["snoozeMinutes"] as? Long)?.toInt()
                )
            }
        }

        @Suppress("UNCHECKED_CAST")
        private fun Any?.asStringList(): List<String> =
            (this as? List<*>)?.mapNotNull { it as? String }.orEmpty()
    }
}

internal fun String?.asTrackingType(): HabitTrackingType =
    runCatching { HabitTrackingType.valueOf(this ?: HabitTrackingType.BINARY.name) }.getOrDefault(HabitTrackingType.BINARY)

internal fun String?.asGoalType(): HabitGoalType? =
    this?.let { runCatching { HabitGoalType.valueOf(it) }.getOrNull() }

internal fun String?.asHabitIcon(): HabitIcon =
    runCatching { HabitIcon.valueOf(this ?: HabitIcon.FITNESS.name) }.getOrDefault(HabitIcon.FITNESS)

internal fun String?.asColorTheme(): HabitColorTheme =
    runCatching { HabitColorTheme.valueOf(this ?: HabitColorTheme.GROWTH_GREEN.name) }.getOrDefault(HabitColorTheme.GROWTH_GREEN)

internal fun String?.asCategory(): HabitCategory =
    runCatching { HabitCategory.valueOf(this ?: HabitCategory.FITNESS.name) }.getOrDefault(HabitCategory.FITNESS)

internal fun String?.asTargetCondition(): TargetCondition? =
    this?.let { runCatching { TargetCondition.valueOf(it) }.getOrNull() }

internal fun String?.asUnitType(): UnitType? =
    this?.let { runCatching { UnitType.valueOf(it) }.getOrNull() }
