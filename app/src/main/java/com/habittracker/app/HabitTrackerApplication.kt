package com.habittracker.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class — required by Hilt to generate its dependency graph.
 *
 * Must be declared in AndroidManifest.xml via:
 *   android:name=".HabitTrackerApplication"
 *
 * No other logic lives here. If you need app-level initialisation (analytics,
 * crash reporting, etc.) add it here as the project grows.
 */
@HiltAndroidApp
class HabitTrackerApplication : Application()
