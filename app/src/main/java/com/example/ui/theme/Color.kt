package com.example.ui.theme

import androidx.annotation.StringRes
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Self-contained theme contract used by [ThemeRegistry].
 * To add a new theme later:
 * 1. Create a file under `ui/theme/palettes/` defining a [ThemePalette].
 * 2. Register it in `ThemeRegistry.allThemes`.
 */
@Immutable
data class ThemePalette(
  val id: String,
  @StringRes val labelRes: Int,
  val isDark: Boolean,
  val colorScheme: ColorScheme,
  val extraColors: ExtraColors,
  val logColors: LogColors,
  val outlineLegend: OutlineLegendPalette,
  val heroColors: HeroColors,
) {
  val previewBackground: Color get() = colorScheme.background
  val previewSurface: Color get() = colorScheme.surface
  val previewAccent: Color get() = colorScheme.primary
}

/** Gradient and hero surface tokens matching the WeDebug Design Spec. */
@Immutable
data class HeroColors(
  val gradStart: Color,
  val gradEnd: Color,
  val gradGlow: Color,
  val sandboxStart: Color,
  val sandboxEnd: Color,
  val onHero: Color = Color.White,
  val heroChipBg: Color = Color.White.copy(alpha = 0.22f),
  val heroRingStroke: Color = Color.White.copy(alpha = 0.24f),
  val ambientGlow: Color = gradGlow,
  val ambientGlowSecondary: Color = gradStart,
  val buttonGradStart: Color = gradStart,
  val buttonGradEnd: Color = gradEnd,
  val urlBarGlow: Color = gradGlow,
  val brandWordmarkTint: Color = Color(0xFFD6F0FF),
  val brandBeacon: Color = Color(0xFF5CF2A5),
)

/** Colors Material 3 has no slot for: console log levels. */
@Immutable
data class ExtraColors(
  val warn: Color,
  val logInfo: Color,
  val logDim: Color,
)

/** Semantic color tokens for console log levels and developer indicators. */
@Immutable
data class LogColors(
  val logText: Color,
  val logBadge: Color,
  val logRowBg: Color,
  val debugText: Color,
  val debugBadge: Color,
  val debugRowBg: Color,
  val infoText: Color,
  val infoBadge: Color,
  val infoRowBg: Color,
  val warnText: Color,
  val warnBadge: Color,
  val warnRowBg: Color,
  val errorText: Color,
  val errorBadge: Color,
  val errorRowBg: Color,
  val dividerSubtle: Color,
  val consoleBackground: Color,
  val securitySecure: Color,
  val securityLocal: Color,
  val securityHttp: Color,
  val statusActiveDot: Color,
  val heroOverlayStart: Color,
  val heroOverlayEnd: Color,
)

/** Legend colors for the Elements outline overlay, synced per theme palette. */
@Immutable
data class OutlineLegendPalette(
  val all: Color,
  val layout: Color,
  val actions: Color,
  val media: Color,
  val text: Color,
)
