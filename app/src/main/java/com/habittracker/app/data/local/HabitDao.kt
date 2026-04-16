package com.habittracker.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Room DAO for habit persistence.
 *
 * [getAllHabits] returns a [Flow] so the UI layer automatically receives updates
 * whenever any habit is inserted, updated, or deleted — no manual refresh needed.
 */
@Dao
interface HabitDao {

    /** Emits a fresh list whenever the habits table changes. Ordered by creation time. */
    @Query("SELECT * FROM habits ORDER BY createdAt ASC")
    fun getAllHabits(): Flow<List<HabitEntity>>

    /** Returns the single habit with the given [id], or null if it does not exist. */
    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getHabitById(id: String): HabitEntity?

    /** Inserts a new habit. REPLACE strategy handles upserts during future sync. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity)

    /**
     * Updates mutable habit fields while explicitly leaving [HabitEntity.createdAt]
     * unchanged. Using a hand-written query instead of @Update prevents Room from
     * overwriting [createdAt] with the value carried by the in-memory entity (which
     * defaults to the current time), which would corrupt the stable list ordering.
     */
    @Query("""
        UPDATE habits
        SET name              = :name,
            icon              = :icon,
            color             = :color,
            streak            = :streak,
            lastCompletedDate = :lastCompletedDate
        WHERE id = :id
    """)
    suspend fun updateHabit(
        id: String,
        name: String,
        icon: String,
        color: String,
        streak: Int,
        lastCompletedDate: String?,
    )

    /** Hard delete by primary key — used when the user removes a habit. */
    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabitById(id: String)
}
