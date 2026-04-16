package com.habittracker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.habittracker.app.ui.screens.HabitsScreen
import com.habittracker.app.ui.theme.HabitTrackerTheme
import com.habittracker.app.ui.viewmodel.HabitsViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single-activity entry point.
 *
 * Responsibilities (intentionally minimal — "thin glue layer"):
 *   1. Enable edge-to-edge rendering.
 *   2. Apply the [HabitTrackerTheme].
 *   3. Set the root composable content.
 *   4. Keep the splash screen visible until the first data load completes.
 *
 * The ViewModel is obtained here only to drive the splash condition. Inside
 * [HabitsScreen], hiltViewModel() returns the same Activity-scoped instance,
 * so there is no double initialisation.
 *
 * BACKEND READINESS: When adding navigation (profile, settings, auth), replace
 * `HabitsScreen()` with a NavHost here. Activity stays thin.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Obtained here (rather than inside HabitsScreen) solely to power the
    // splash screen condition. hiltViewModel() inside HabitsScreen returns
    // the same Activity-scoped instance.
    private val viewModel: HabitsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // installSplashScreen() must be called before super.onCreate().
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Keep the splash on screen until the repository has emitted its first
        // result and isLoading flips to false. This ties dismissal to actual
        // data readiness rather than an arbitrary timer.
        splashScreen.setKeepOnScreenCondition { viewModel.uiState.value.isLoading }

        enableEdgeToEdge()
        setContent {
            HabitTrackerTheme {
                HabitsScreen()
            }
        }
    }
}
