package com.habittracker.app.data.repository

import com.habittracker.app.data.model.Habit
import kotlinx.coroutines.flow.Flow

/**
 * Repository contract for habit data.
 *
 * BACKEND READINESS: This interface is the seam between the ViewModel and the
 * data source. To add cloud sync, create a [RemoteHabitRepository] that calls
 * your API and update the Hilt binding in AppModule — zero ViewModel changes.
 *
 * Possible future implementations:
 *   • LocalHabitRepository    — Room only (current)
 *   • RemoteHabitRepository   — REST API only
 *   • CachingHabitRepository  — Room as cache, API as source-of-truth (offline-first)
 */
interface HabitRepository {

    /** Returns a cold [Flow] that emits the full habit list whenever it changes. */
    fun getHabits(): Flow<List<Habit>>

    /** Returns the single habit with [id], or null if it does not exist. */
    suspend fun getHabit(id: String): Habit?

    suspend fun addHabit(habit: Habit)

    suspend fun updateHabit(habit: Habit)

    /** Permanently removes a habit by its [habitId]. */
    suspend fun deleteHabit(habitId: String)
}
