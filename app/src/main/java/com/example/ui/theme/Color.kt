package com.example.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Design system v1 palette. Mirrors the Figma "Primitives" collection one-to-one.
 * Screens should not use these directly: use MaterialTheme.colorScheme (see Theme.kt), which
 * maps the Figma "Theme" collection roles onto Material 3.
 */
object VitalPalette {
    val White = Color(0xFFFFFFFF)

    val Slate50 = Color(0xFFF8FAFC)
    val Slate100 = Color(0xFFF1F5F9)
    val Slate200 = Color(0xFFE2E8F0)
    val Slate300 = Color(0xFFCBD5E1)
    val Slate400 = Color(0xFF8B9CB0)
    val Slate500 = Color(0xFF64748B)
    val Slate600 = Color(0xFF475569)
    val Slate700 = Color(0xFF334155)
    val Slate800 = Color(0xFF1E293B)
    val Slate900 = Color(0xFF0F172A)

    val Carbon750 = Color(0xFF222C3A)
    val Carbon800 = Color(0xFF1F2937)
    val Carbon850 = Color(0xFF18202C)
    val Carbon900 = Color(0xFF11161F)
    val Carbon950 = Color(0xFF090C10)

    val Teal100 = Color(0xFFCCFBF1)
    val Teal200 = Color(0xFF99F6E4)
    val Teal400 = Color(0xFF2DD4BF)
    val Teal700 = Color(0xFF0F766E)
    val Teal800 = Color(0xFF115E59)
    val Teal900 = Color(0xFF134E4A)
    val Teal950 = Color(0xFF042F2E)

    val Amber100 = Color(0xFFFEF3C7)
    val Amber200 = Color(0xFFFFE0B2)
    val Amber400 = Color(0xFFFBBF24)
    val Amber500 = Color(0xFFFF9500)
    val Amber600 = Color(0xFFD97706)
    val Amber900 = Color(0xFF78350F)
    val Amber950 = Color(0xFF2E1900)
    val Amber990 = Color(0xFF1A0E00)

    val Red100 = Color(0xFFFFDAD6)
    val Red400 = Color(0xFFFF5449)
    val Red700 = Color(0xFFBA1A1A)
    val Red900 = Color(0xFF93000A)
    val Red990 = Color(0xFF410002)

    val Green100 = Color(0xFFD1FAE5)
    val Green400 = Color(0xFF34D399)
    val Green500 = Color(0xFF10B981)
    val Green700 = Color(0xFF047857)
    val Green900 = Color(0xFF064E3B)
}

// Accent names still used by charts and celebration effects. Amber is the "win" colour:
// personal records and the running rest timer only, never ordinary actions.
val BoneDensityGold = VitalPalette.Amber500
val PostureTeal = VitalPalette.Teal700
val EmeraldTertiaryLight = VitalPalette.Green500
