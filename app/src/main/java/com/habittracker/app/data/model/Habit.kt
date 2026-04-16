package com.habittracker.app.data.model

import com.habittracker.app.util.todayString

/**
 * Domain model for a single habit.
 *
 * Pure data class with no Android framework dependencies — safe to unit-test
 * without Robolectric or an instrumented runner. The ViewModel and Repository
 * both operate on this type; the Room layer maps to/from [HabitEntity] via
 * extension functions.
 *
 * BACKEND READINESS: Serialization-friendly — add @Serializable (kotlinx) or
 * let Gson/Moshi map it from JSON without touching any business logic.
 */
data class Habit(
    val id: String,
    val name: String,
    /** Emoji character used as the habit's visual icon. */
    val icon: String,
    /** Hex color string (e.g. "#3b82f6") used to tint the card. */
    val color: String,
    /** Current consecutive-day streak count. */
    val streak: Int,
    /**
     * The last date this habit was marked complete, stored as "yyyy-MM-dd"
     * using [Locale.ROOT] so the value is locale-invariant.
     * Null if the habit has never been completed.
     */
    val lastCompletedDate: String?,
) {
    /**
     * True when [lastCompletedDate] equals today's date string.
     *
     * Delegates to [todayString] so the date format and locale are defined in
     * exactly one place. The computed property is intentionally lightweight —
     * it only does a string equality check; the date string itself is produced
     * by the shared utility.
     */
    val completedToday: Boolean
        get() = lastCompletedDate == todayString()
}
