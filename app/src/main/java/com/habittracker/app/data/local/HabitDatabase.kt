package com.habittracker.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Single Room database for the app.
 *
 * When the schema changes (new columns, tables), increment [version] and
 * provide a [androidx.room.migration.Migration] in [AppModule] so existing
 * user data is preserved instead of wiped.
 *
 * exportSchema = false keeps generated schema JSON files out of the repo.
 * Flip it to true and commit the schemas folder if you want schema history
 * for migration testing.
 */
@Database(
    entities  = [HabitEntity::class],
    version   = 1,
    exportSchema = false,
)
abstract class HabitDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao

    companion object {
        const val DATABASE_NAME = "habit_tracker_db"
    }
}
