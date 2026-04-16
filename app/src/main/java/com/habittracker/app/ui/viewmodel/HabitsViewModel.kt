package com.habittracker.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habittracker.app.data.model.Habit
import com.habittracker.app.data.repository.HabitRepository
import com.habittracker.app.util.todayString
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

// ── UI State ─────────────────────────────────────────────────────────────────

/**
 * Immutable snapshot of everything [HabitsScreen] needs to render.
 *
 * All derived stats are stored as plain fields computed once by the ViewModel
 * when the repository emits — not as `get()` properties recomputed on every
 * read. This means recompositions never call the system clock.
 */
data class HabitsUiState(
    val habits: List<Habit> = emptyList(),
    val isLoading: Boolean = true,
    val completedCount: Int = 0,
    val completionRate: Int = 0,
    val totalStreak: Int = 0,
    val allDone: Boolean = false,
)

// ── ViewModel ────────────────────────────────────────────────────────────────

/**
 * MVVM ViewModel for the habits screen.
 *
 * Responsibilities:
 *   1. Observe the [HabitRepository] Flow and expose [uiState] to the UI.
 *   2. Handle user intents: add, toggle, edit, delete.
 *   3. Encapsulate all date/streak logic so Composables stay stateless.
 *
 * The ViewModel never imports Compose types — it communicates through
 * [StateFlow] and one-shot functions, making it trivially unit-testable.
 */
@HiltViewModel
class HabitsViewModel @Inject constructor(
    private val repository: HabitRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HabitsUiState())
    val uiState: StateFlow<HabitsUiState> = _uiState.asStateFlow()

    init {
        observeHabits()
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private fun observeHabits() {
        viewModelScope.launch {
            repository.getHabits().collect { habits ->
                // Compute today once per emission so every derived value uses
                // the same timestamp and we never touch the clock at read time.
                val today          = todayString()
                val completedCount = habits.count { it.lastCompletedDate == today }
                _uiState.update {
                    HabitsUiState(
                        habits         = habits,
                        isLoading      = false,
                        completedCount = completedCount,
                        completionRate = if (habits.isEmpty()) 0
                                        else ((completedCount.toFloat() / habits.size) * 100).toInt(),
                        totalStreak    = habits.sumOf { it.streak },
                        allDone        = habits.isNotEmpty() && completedCount == habits.size,
                    )
                }
            }
        }
    }

    // ── Public intents (called by UI) ─────────────────────────────────────

    /**
     * Creates and persists a new habit with a zero streak.
     *
     * @param name   Display name (e.g. "Morning Run")
     * @param icon   Emoji character (e.g. "🏃")
     * @param color  Hex color string (e.g. "#3b82f6")
     */
    fun addHabit(name: String, icon: String, color: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addHabit(
                Habit(
                    id                = UUID.randomUUID().toString(),
                    name              = name.trim(),
                    icon              = icon,
                    color             = color,
                    streak            = 0,
                    lastCompletedDate = null,
                )
            )
        }
    }

    /**
     * Toggles a habit's completion state for today.
     *
     * Reads the habit from the repository (source of truth) rather than from
     * the cached [uiState] so the operation is always based on the latest
     * persisted data, not a potentially stale in-memory snapshot.
     *
     * Rules:
     *   - Not completed → completed: streak + 1, lastCompletedDate = today.
     *   - Completed → un-completed: streak − 1 (min 0), lastCompletedDate = null.
     */
    fun toggleHabit(habitId: String) {
        viewModelScope.launch {
            val habit = repository.getHabit(habitId) ?: return@launch
            val today = todayString()
            val updated = if (habit.lastCompletedDate == today) {
                habit.copy(
                    streak            = maxOf(0, habit.streak - 1),
                    lastCompletedDate = null,
                )
            } else {
                habit.copy(
                    streak            = habit.streak + 1,
                    lastCompletedDate = today,
                )
            }
            repository.updateHabit(updated)
        }
    }

    /**
     * Updates a habit's display properties (name, icon, color) while
     * preserving its streak and completion history.
     */
    fun editHabit(habitId: String, name: String, icon: String, color: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val habit = repository.getHabit(habitId) ?: return@launch
            repository.updateHabit(
                habit.copy(
                    name  = name.trim(),
                    icon  = icon,
                    color = color,
                )
            )
        }
    }

    /**
     * Permanently removes a habit. Irreversible (no soft delete yet).
     *
     * FUTURE: Add an undo / soft-delete mechanism using a deleted_at timestamp
     * so the remote backend can sync deletes properly.
     */
    fun deleteHabit(habitId: String) {
        viewModelScope.launch {
            repository.deleteHabit(habitId)
        }
    }
}
