package com.habittracker.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/**
 * Parses a hex color string (e.g. "#3b82f6") into a Compose [Color].
 * Falls back to the theme primary on any parse failure so callers never
 * need to handle an invalid hex gracefully at the call site.
 */
@Composable
fun parseHabitColor(hex: String): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: IllegalArgumentException) {
    MaterialTheme.colorScheme.primary
}

/**
 * Converts a Compose [Color] to a lowercase 6-digit hex string like "#3b82f6".
 * Alpha is ignored — only RGB components are written.
 */
fun colorToHex(color: Color): String {
    val argb = color.toArgb()
    return String.format(
        "#%02x%02x%02x",
        (argb shr 16) and 0xFF,
        (argb shr 8)  and 0xFF,
         argb         and 0xFF,
    )
}
