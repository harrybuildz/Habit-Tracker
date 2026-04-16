package com.habittracker.app.data.repository

import com.habittracker.app.data.local.HabitDao
import com.habittracker.app.data.local.toDomain
import com.habittracker.app.data.local.toEntity
import com.habittracker.app.data.model.Habit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Room-backed implementation of [HabitRepository].
 *
 * All suspend calls run on Room's IO dispatcher by default, so callers don't
 * need to switch dispatchers manually.
 */
class LocalHabitRepository @Inject constructor(
    private val dao: HabitDao,
) : HabitRepository {

    override fun getHabits(): Flow<List<Habit>> =
        dao.getAllHabits().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getHabit(id: String): Habit? =
        dao.getHabitById(id)?.toDomain()

    override suspend fun addHabit(habit: Habit) {
        dao.insertHabit(habit.toEntity())
    }

    override suspend fun updateHabit(habit: Habit) {
        // Delegate to the explicit-column query so createdAt is never touched.
        dao.updateHabit(
            id                = habit.id,
            name              = habit.name,
            icon              = habit.icon,
            color             = habit.color,
            streak            = habit.streak,
            lastCompletedDate = habit.lastCompletedDate,
        )
    }

    override suspend fun deleteHabit(habitId: String) {
        dao.deleteHabitById(habitId)
    }
}
