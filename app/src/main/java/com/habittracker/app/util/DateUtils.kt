package com.habittracker.app.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Returns today's date formatted as "yyyy-MM-dd".
 *
 * Uses [Locale.ROOT] (not [Locale.getDefault]) because this string is persisted
 * to the database and compared programmatically — it must be locale-invariant.
 * Locale-sensitive formatting could produce different strings on different device
 * locales, breaking date equality checks across sessions.
 */
fun todayString(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Calendar.getInstance().time)
