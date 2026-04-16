package com.habittracker.app.ui.theme

import androidx.compose.ui.graphics.Color

// ── Brand palette (mirrors the original web app) ─────────────────────────────
val Blue    = Color(0xFF3B82F6)   // primary accent / habit default
val Purple  = Color(0xFF8B5CF6)  // streaks / secondary accent
val Green   = Color(0xFF10B981)  // completion / success
val Amber   = Color(0xFFF59E0B)  // today progress
val Red     = Color(0xFFEF4444)  // delete / danger
val Pink    = Color(0xFFEC4899)
val Teal    = Color(0xFF14B8A6)
val Indigo  = Color(0xFF6366F1)

// ── Light theme tokens ────────────────────────────────────────────────────────
val md_theme_light_primary            = Blue
val md_theme_light_onPrimary          = Color.White
val md_theme_light_primaryContainer   = Color(0xFFD1E4FF)
val md_theme_light_onPrimaryContainer = Color(0xFF001D36)
val md_theme_light_secondary          = Purple
val md_theme_light_onSecondary        = Color.White
val md_theme_light_background         = Color(0xFFF7FBFE)
val md_theme_light_onBackground       = Color(0xFF1A1C1E)
val md_theme_light_surface            = Color(0xFFF7FBFE)
val md_theme_light_onSurface          = Color(0xFF1A1C1E)
val md_theme_light_surfaceVariant     = Color(0xFFF1F5F9)
val md_theme_light_outline            = Color(0xFFE2E8F0)
val md_theme_light_error              = Red
val md_theme_light_onError            = Color.White

// ── Dark theme tokens ─────────────────────────────────────────────────────────
val md_theme_dark_primary             = Color(0xFF93C5FD)
val md_theme_dark_onPrimary           = Color(0xFF003258)
val md_theme_dark_primaryContainer    = Color(0xFF004880)
val md_theme_dark_onPrimaryContainer  = Color(0xFFD1E4FF)
val md_theme_dark_secondary           = Color(0xFFC4B5FD)
val md_theme_dark_onSecondary         = Color(0xFF3B1F87)
val md_theme_dark_background          = Color(0xFF0F172A)
val md_theme_dark_onBackground        = Color(0xFFE2E8F0)
val md_theme_dark_surface             = Color(0xFF1E293B)
val md_theme_dark_onSurface           = Color(0xFFE2E8F0)
val md_theme_dark_surfaceVariant      = Color(0xFF293548)
val md_theme_dark_outline             = Color(0xFF334155)
val md_theme_dark_error               = Color(0xFFFFB4AB)
val md_theme_dark_onError             = Color(0xFF690005)

// ── Preset palette offered to users in the habit color picker ─────────────────
val habitColorOptions: List<Color> = listOf(
    Blue, Purple, Green, Amber, Red, Pink, Teal, Indigo,
    Color(0xFFFF6B6B), Color(0xFFFFD93D), Color(0xFF6BCB77), Color(0xFF4D96FF),
)
