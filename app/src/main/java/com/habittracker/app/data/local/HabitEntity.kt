package com.habittracker.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.habittracker.app.data.model.Habit

/**
 * Room database entity that mirrors [Habit] for persistence.
 *
 * Kept separate from the domain model so that schema migrations (adding new
 * columns, renaming fields) never bleed into business logic.
 */
@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val id: String,
    val name: String,
    val icon: String,
    val color: String,
    val streak: Int,
    /** "yyyy-MM-dd" or null if the habit has never been completed. */
    val lastCompletedDate: String?,
    /** Epoch millis of when this habit was created — used for stable list ordering. */
    val createdAt: Long = System.currentTimeMillis(),
)

// ── Mapping helpers ─────────────────────────────────────────────────────────

fun HabitEntity.toDomain(): Habit = Habit(
    id               = id,
    name             = name,
    icon             = icon,
    color            = color,
    streak           = streak,
    lastCompletedDate = lastCompletedDate,
)

fun Habit.toEntity(createdAt: Long = System.currentTimeMillis()): HabitEntity = HabitEntity(
    id               = id,
    name             = name,
    icon             = icon,
    color            = color,
    streak           = streak,
    lastCompletedDate = lastCompletedDate,
    createdAt        = createdAt,
)
