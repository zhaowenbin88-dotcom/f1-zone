package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Obsidian Pitwall Palette
val ObsidianBg = Color(0xFF0C0C0E)
val SurfaceCarbon = Color(0xFF15151A)
val SurfaceElevated = Color(0xFF1E1E26)
val SurfaceHigh = Color(0xFF272732)
val BorderHairline = Color(0xFF2E2E3A)

// Brand & Signature Accents
val RacingRed = Color(0xFFE10600)
val RacingRedSoft = Color(0xFF3A1212)
val TextPrimary = Color(0xFFF6F6F9)
val TextSecondary = Color(0xFF9EA0B0)
val TextTertiary = Color(0xFF6B6E80)

// Telemetry & Status Semantics
val SectorPurple = Color(0xFFBC4EFF)
val SectorGreen = Color(0xFF00D26A)
val SectorYellow = Color(0xFFFFD000)
val StatusLiveRed = Color(0xFFFF281E)
val StatusSafetyCar = Color(0xFFFFB800)
val StatusDrsCyan = Color(0xFF00C2FF)
val ChampionshipGold = Color(0xFFFFC857)
val PodiumSilver = Color(0xFFD0D4DC)
val PodiumBronze = Color(0xFFC98B5A)

// Pirelli Tire Compounds
val TireSoft = Color(0xFFE82626)
val TireMedium = Color(0xFFFFC800)
val TireHard = Color(0xFFE8EAF0)
val TireInter = Color(0xFF1EB84A)
val TireWet = Color(0xFF2B7EFF)

/**
 * Resolves official-inspired team accent colors from constructor IDs or team names.
 */
fun resolveTeamColor(identifier: String?): Color {
    val key = identifier?.lowercase().orEmpty()
    return when {
        key.contains("ferrari") -> Color(0xFFE8002D)
        key.contains("red_bull") || key.contains("red bull") -> Color(0xFF3671C6)
        key.contains("mercedes") -> Color(0xFF27F4D2)
        key.contains("mclaren") -> Color(0xFFFF8000)
        key.contains("aston") -> Color(0xFF229971)
        key.contains("alpine") -> Color(0xFF0093CC)
        key.contains("williams") -> Color(0xFF64C4FF)
        key.contains("rb") || key.contains("racing_bulls") || key.contains("alphatauri") -> Color(0xFF6692FF)
        key.contains("sauber") || key.contains("kick") || key.contains("audi") || key.contains("alfa") -> Color(0xFF52E252)
        key.contains("haas") -> Color(0xFFB6BABD)
        key.contains("cadillac") -> Color(0xFFCFB53B)
        else -> RacingRed
    }
}
