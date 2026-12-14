package com.yazilim.grindly.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Midnight Obsidian RPG Palette (Eye-friendly dark slate, low glare)
val ObsidianBackground = Color(0xFF12151C)
val ObsidianSurface = Color(0xFF1B202B)
val ObsidianElevated = Color(0xFF242B38)
val ObsidianPrimary = Color(0xFF7C6FF6)
val ObsidianPrimaryContainer = Color(0xFF2B274D)
val ObsidianOnPrimary = Color(0xFFF8FAFC)

val ObsidianGold = Color(0xFFEAB308)
val ObsidianGoldSoft = Color(0xFFD4A338)
val ObsidianGoldContainer = Color(0xFF332B18)

val ObsidianXp = Color(0xFF34D399)
val ObsidianXpTrack = Color(0xFF1A312C)

val ObsidianHp = Color(0xFFF87171)
val ObsidianHpTrack = Color(0xFF351E24)

val ObsidianTextPrimary = Color(0xFFF1F5F9)
val ObsidianTextSecondary = Color(0xFF94A3B8)
val ObsidianTextMuted = Color(0xFF64748B)
val ObsidianBorder = Color(0xFF2E3748)

// Soft, low-glare RPG Stat Accents harmonized with Midnight Obsidian
val StatStrColor = Color(0xFFE58A6E)
val StatStrContainer = Color(0xFF33221F)

val StatIntColor = Color(0xFF60A5FA)
val StatIntContainer = Color(0xFF1C2A3D)

val StatDisColor = Color(0xFFA78BFA)
val StatDisContainer = Color(0xFF28223D)

val StatFocColor = Color(0xFF34D399)
val StatFocContainer = Color(0xFF19302B)

// Difficulty Accents
val DifficultyEasyColor = Color(0xFF34D399)
val DifficultyEasyContainer = Color(0xFF182F29)

val DifficultyMediumColor = Color(0xFFD4A338)
val DifficultyMediumContainer = Color(0xFF302918)

val DifficultyHardColor = Color(0xFFF87171)
val DifficultyHardContainer = Color(0xFF341E23)

@Immutable
data class GrindlyExtendedColors(
    val background: Color = ObsidianBackground,
    val surfaceCard: Color = ObsidianSurface,
    val surfaceElevated: Color = ObsidianElevated,
    val primaryAccent: Color = ObsidianPrimary,
    val primaryContainer: Color = ObsidianPrimaryContainer,
    val goldAccent: Color = ObsidianGold,
    val goldText: Color = ObsidianGoldSoft,
    val goldContainer: Color = ObsidianGoldContainer,
    val xpBar: Color = ObsidianXp,
    val xpTrack: Color = ObsidianXpTrack,
    val hpBar: Color = ObsidianHp,
    val hpTrack: Color = ObsidianHpTrack,
    val textPrimary: Color = ObsidianTextPrimary,
    val textSecondary: Color = ObsidianTextSecondary,
    val textMuted: Color = ObsidianTextMuted,
    val borderSubtle: Color = ObsidianBorder,
    val statStr: Color = StatStrColor,
    val statStrContainer: Color = StatStrContainer,
    val statInt: Color = StatIntColor,
    val statIntContainer: Color = StatIntContainer,
    val statDis: Color = StatDisColor,
    val statDisContainer: Color = StatDisContainer,
    val statFoc: Color = StatFocColor,
    val statFocContainer: Color = StatFocContainer,
    val difficultyEasy: Color = DifficultyEasyColor,
    val difficultyEasyContainer: Color = DifficultyEasyContainer,
    val difficultyMedium: Color = DifficultyMediumColor,
    val difficultyMediumContainer: Color = DifficultyMediumContainer,
    val difficultyHard: Color = DifficultyHardColor,
    val difficultyHardContainer: Color = DifficultyHardContainer
)

val LocalGrindlyColors = staticCompositionLocalOf { GrindlyExtendedColors() }
