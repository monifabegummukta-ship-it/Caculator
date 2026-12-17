package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class AppThemeMode(
  val displayName: String,
  val subtitle: String,
) {
  COSMIC_NEON("CW Cosmic Neon", "Electric cyan, cobalt blue & neon magenta"),
  TOMFF_FIRE_ICE("@tomff-9x Fire & Ice", "Electric cyan & crimson flame"),
  EMERALD_CYBER("Emerald Matrix", "Cyber green & deep obsidian"),
  SOLAR_GOLD("Crown Gold", "Royal gold & midnight navy"),
  LIGHT("Clean Light", "High-contrast daylight surface"),
}

data class NeonThemeExtras(
  val isDark: Boolean = true,
  val keyTopBg: Color = CosmicButtonLight,
  val keyBottomBg: Color = CosmicButtonDark,
  val keyBorderStart: Color = ElectricCyan,
  val keyBorderEnd: Color = NeonRoyalBlue,
  val accentKeyTop: Color = NeonMagenta,
  val accentKeyBottom: Color = NeonMagentaDeep,
  val accentBorder: Color = NeonMagenta,
  val displayBorderColors: List<Color> = listOf(ElectricCyan, NeonRoyalBlue, NeonMagenta),
  val atomGlowPrimary: Color = ElectricCyan,
  val atomGlowSecondary: Color = NeonMagenta,
)

val LocalNeonExtras = staticCompositionLocalOf { NeonThemeExtras() }

@Composable
fun SciCalcTheme(
  themeMode: AppThemeMode = AppThemeMode.COSMIC_NEON,
  content: @Composable () -> Unit,
) {
  val (colorScheme, extras) = when (themeMode) {
    AppThemeMode.COSMIC_NEON -> {
      darkColorScheme(
        primary = ElectricCyan,
        onPrimary = CosmicBgDeep,
        primaryContainer = Color(0xFF0A2A66),
        onPrimaryContainer = TextPrimaryDark,
        secondary = NeonMagenta,
        onSecondary = Color.White,
        secondaryContainer = NeonMagentaDeep,
        onSecondaryContainer = TextPrimaryDark,
        tertiary = CrownGold,
        onTertiary = CosmicBgDeep,
        tertiaryContainer = Color(0xFF423100),
        onTertiaryContainer = CrownGold,
        background = CosmicBg,
        onBackground = TextPrimaryDark,
        surface = CosmicSurface,
        onSurface = TextPrimaryDark,
        surfaceVariant = CosmicSurfaceHigh,
        onSurfaceVariant = TextSecondaryDark,
        surfaceContainer = CosmicSurface,
        surfaceContainerHigh = CosmicSurfaceHigh,
        surfaceContainerHighest = Color(0xFF15296B),
        outline = OutlineCosmic,
      ) to NeonThemeExtras()
    }

    AppThemeMode.TOMFF_FIRE_ICE -> {
      darkColorScheme(
        primary = ElectricCyan,
        onPrimary = CosmicBgDeep,
        primaryContainer = Color(0xFF06324A),
        onPrimaryContainer = TextPrimaryDark,
        secondary = CrimsonFlame,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF6B0B1C),
        onSecondaryContainer = TextPrimaryDark,
        tertiary = CrownGold,
        onTertiary = CosmicBgDeep,
        tertiaryContainer = Color(0xFF423100),
        onTertiaryContainer = CrownGold,
        background = Color(0xFF060810),
        onBackground = TextPrimaryDark,
        surface = Color(0xFF0D1322),
        onSurface = TextPrimaryDark,
        surfaceVariant = Color(0xFF151E33),
        onSurfaceVariant = TextSecondaryDark,
        surfaceContainer = Color(0xFF101729),
        surfaceContainerHigh = Color(0xFF18223B),
        surfaceContainerHighest = Color(0xFF202E4F),
        outline = Color(0xFF2B416B),
      ) to NeonThemeExtras(
        keyTopBg = Color(0xFF11264D),
        keyBottomBg = Color(0xFF091229),
        keyBorderStart = ElectricCyan,
        keyBorderEnd = CrimsonFlame,
        accentKeyTop = CrimsonFlame,
        accentKeyBottom = Color(0xFF8C0E24),
        accentBorder = CrimsonFlame,
        displayBorderColors = listOf(ElectricCyan, CrownGold, CrimsonFlame),
        atomGlowPrimary = ElectricCyan,
        atomGlowSecondary = CrimsonFlame,
      )
    }

    AppThemeMode.EMERALD_CYBER -> {
      darkColorScheme(
        primary = EmeraldNeon,
        onPrimary = Color(0xFF021A10),
        primaryContainer = EmeraldDim,
        onPrimaryContainer = TextPrimaryDark,
        secondary = ElectricCyan,
        onSecondary = CosmicBgDeep,
        secondaryContainer = Color(0xFF00485C),
        onSecondaryContainer = TextPrimaryDark,
        tertiary = CrownGold,
        onTertiary = CosmicBgDeep,
        background = Color(0xFF040D0A),
        onBackground = TextPrimaryDark,
        surface = Color(0xFF0A1914),
        onSurface = TextPrimaryDark,
        surfaceVariant = Color(0xFF102820),
        onSurfaceVariant = Color(0xFF9CD4BE),
        surfaceContainer = Color(0xFF0D211A),
        surfaceContainerHigh = Color(0xFF143127),
        surfaceContainerHighest = Color(0xFF1B4033),
        outline = Color(0xFF1F5E48),
      ) to NeonThemeExtras(
        keyTopBg = Color(0xFF0D3327),
        keyBottomBg = Color(0xFF061913),
        keyBorderStart = EmeraldNeon,
        keyBorderEnd = ElectricCyan,
        accentKeyTop = Color(0xFF00C885),
        accentKeyBottom = Color(0xFF005C3D),
        accentBorder = EmeraldNeon,
        displayBorderColors = listOf(EmeraldNeon, ElectricCyan, EmeraldNeon),
        atomGlowPrimary = EmeraldNeon,
        atomGlowSecondary = ElectricCyan,
      )
    }

    AppThemeMode.SOLAR_GOLD -> {
      darkColorScheme(
        primary = CrownGold,
        onPrimary = Color(0xFF1A1200),
        primaryContainer = Color(0xFF4D3900),
        onPrimaryContainer = TextPrimaryDark,
        secondary = CrimsonFlame,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF6B0B1C),
        onSecondaryContainer = TextPrimaryDark,
        tertiary = ElectricCyan,
        onTertiary = CosmicBgDeep,
        background = Color(0xFF080A14),
        onBackground = TextPrimaryDark,
        surface = Color(0xFF121626),
        onSurface = TextPrimaryDark,
        surfaceVariant = Color(0xFF1B2036),
        onSurfaceVariant = Color(0xFFD6C9A5),
        surfaceContainer = Color(0xFF161A2E),
        surfaceContainerHigh = Color(0xFF212640),
        surfaceContainerHighest = Color(0xFF2A3152),
        outline = Color(0xFF634D18),
      ) to NeonThemeExtras(
        keyTopBg = Color(0xFF242945),
        keyBottomBg = Color(0xFF111426),
        keyBorderStart = CrownGold,
        keyBorderEnd = Color(0xFFFF8F00),
        accentKeyTop = Color(0xFFFFB300),
        accentKeyBottom = Color(0xFF8C5800),
        accentBorder = CrownGold,
        displayBorderColors = listOf(CrownGold, Color(0xFFFF7043), CrownGold),
        atomGlowPrimary = CrownGold,
        atomGlowSecondary = CrimsonFlame,
      )
    }

    AppThemeMode.LIGHT -> {
      lightColorScheme(
        primary = LightCyan,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD4E7FF),
        onPrimaryContainer = Color(0xFF00204A),
        secondary = LightMagenta,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF3D8FA),
        onSecondaryContainer = Color(0xFF3E0052),
        tertiary = LightGold,
        onTertiary = Color.White,
        background = LightBg,
        onBackground = TextPrimaryLight,
        surface = LightSurface,
        onSurface = TextPrimaryLight,
        surfaceVariant = LightSurfaceVariant,
        onSurfaceVariant = TextSecondaryLight,
        surfaceContainer = LightSurface,
        surfaceContainerHigh = LightSurfaceVariant,
        surfaceContainerHighest = Color(0xFFD1DDF2),
        outline = OutlineLight,
      ) to NeonThemeExtras(
        isDark = false,
        keyTopBg = Color(0xFFFFFFFF),
        keyBottomBg = Color(0xFFE7EFFC),
        keyBorderStart = LightCyan,
        keyBorderEnd = LightMagenta,
        accentKeyTop = LightMagenta,
        accentKeyBottom = Color(0xFF6A1B9A),
        accentBorder = LightMagenta,
        displayBorderColors = listOf(LightCyan, Color(0xFF3B82F6), LightMagenta),
        atomGlowPrimary = LightCyan,
        atomGlowSecondary = LightMagenta,
      )
    }
  }

  CompositionLocalProvider(LocalNeonExtras provides extras) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      content = content,
    )
  }
}
