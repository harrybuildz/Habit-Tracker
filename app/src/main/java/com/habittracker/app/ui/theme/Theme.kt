package com.habittracker.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary            = md_theme_light_primary,
    onPrimary          = md_theme_light_onPrimary,
    primaryContainer   = md_theme_light_primaryContainer,
    onPrimaryContainer = md_theme_light_onPrimaryContainer,
    secondary          = md_theme_light_secondary,
    onSecondary        = md_theme_light_onSecondary,
    background         = md_theme_light_background,
    onBackground       = md_theme_light_onBackground,
    surface            = md_theme_light_surface,
    onSurface          = md_theme_light_onSurface,
    surfaceVariant     = md_theme_light_surfaceVariant,
    outline            = md_theme_light_outline,
    error              = md_theme_light_error,
    onError            = md_theme_light_onError,
)

private val DarkColorScheme = darkColorScheme(
    primary            = md_theme_dark_primary,
    onPrimary          = md_theme_dark_onPrimary,
    primaryContainer   = md_theme_dark_primaryContainer,
    onPrimaryContainer = md_theme_dark_onPrimaryContainer,
    secondary          = md_theme_dark_secondary,
    onSecondary        = md_theme_dark_onSecondary,
    background         = md_theme_dark_background,
    onBackground       = md_theme_dark_onBackground,
    surface            = md_theme_dark_surface,
    onSurface          = md_theme_dark_onSurface,
    surfaceVariant     = md_theme_dark_surfaceVariant,
    outline            = md_theme_dark_outline,
    error              = md_theme_dark_error,
    onError            = md_theme_dark_onError,
)

/**
 * Root theme for the Habit Tracker app.
 *
 * Dynamic color (Material You) is used on Android 12+ when available,
 * falling back to the custom blue/purple palette on older devices.
 */
@Composable
fun HabitTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    /** Off by default so app background stays #F7FBFE instead of Material You dynamic tints. */
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else      -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = AppTypography,
        content     = content,
    )
}
