package com.habittracker.app.di

import android.content.Context
import androidx.room.Room
import com.habittracker.app.data.local.HabitDao
import com.habittracker.app.data.local.HabitDatabase
import com.habittracker.app.data.repository.HabitRepository
import com.habittracker.app.data.repository.LocalHabitRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt DI module — wires the data layer together.
 *
 * BACKEND READINESS: To switch from local storage to a remote backend, replace
 * the [provideHabitRepository] binding with a [RemoteHabitRepository] (or a
 * caching repository that uses both). Every ViewModel and Screen that depends
 * on [HabitRepository] will automatically receive the new implementation
 * without any other code changes.
 *
 * Example when adding a user profile / auth layer later:
 *   1. Add a UserRepository interface and RemoteUserRepository implementation.
 *   2. Provide them here in a new @Provides function.
 *   3. Inject into a ProfileViewModel — no plumbing anywhere else.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideHabitDatabase(
        @ApplicationContext context: Context,
    ): HabitDatabase = Room.databaseBuilder(
        context,
        HabitDatabase::class.java,
        HabitDatabase.DATABASE_NAME,
    ).build()

    @Provides
    @Singleton
    fun provideHabitDao(database: HabitDatabase): HabitDao = database.habitDao()

    /**
     * Binds [LocalHabitRepository] as the concrete implementation of [HabitRepository].
     * Swap this to [RemoteHabitRepository] (or a caching wrapper) when adding cloud sync.
     */
    @Provides
    @Singleton
    fun provideHabitRepository(dao: HabitDao): HabitRepository = LocalHabitRepository(dao)
}
