package com.example.ui.theme

import androidx.annotation.StringRes
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.R

/**
 * Single source of truth for all WeDebug color variables.
 * Change any token inside [AppThemes] to update the entire app instantly.
 */
@Immutable
data class ThemeTokens(
  val id: String,
  @StringRes val labelRes: Int,
  val isDark: Boolean,
  val bg: Color,
  val surface: Color,
  val surfaceHigh: Color,
  val surfaceHighest: Color,
  val soft: Color,
  val ink: Color,
  val muted: Color,
  val line: Color,
  val accent: Color,
  val onAccent: Color,
  val ok: Color,
  val warn: Color,
  val err: Color,
  val heroStart: Color,
  val heroEnd: Color,
  val heroGlow: Color = heroEnd,
  val urlBarGlow: Color = Color(0xFF0A1E5A),
)

/** Centralized palette factory eliminating duplicated Material 3 / log / hero definitions. */
fun buildThemePalette(tokens: ThemeTokens): ThemePalette {
  val colorScheme: ColorScheme =
    if (tokens.isDark) {
      darkColorScheme(
        primary = tokens.accent,
        onPrimary = tokens.onAccent,
        primaryContainer = tokens.soft,
        onPrimaryContainer = tokens.accent,
        secondary = tokens.accent,
        onSecondary = tokens.onAccent,
        secondaryContainer = tokens.soft,
        onSecondaryContainer = tokens.ink,
        tertiary = tokens.accent,
        background = tokens.bg,
        onBackground = tokens.ink,
        surface = tokens.surface,
        onSurface = tokens.ink,
        surfaceVariant = tokens.soft,
        onSurfaceVariant = tokens.muted,
        surfaceContainerLowest = tokens.bg,
        surfaceContainerLow = tokens.surface,
        surfaceContainer = tokens.surface,
        surfaceContainerHigh = tokens.surfaceHigh,
        surfaceContainerHighest = tokens.surfaceHighest,
        outline = tokens.muted,
        outlineVariant = tokens.line,
        error = tokens.err,
        onError = tokens.onAccent,
        errorContainer = tokens.err.copy(alpha = 0.14f),
        onErrorContainer = tokens.err,
        scrim = Color.Black,
      )
    } else {
      lightColorScheme(
        primary = tokens.accent,
        onPrimary = tokens.onAccent,
        primaryContainer = tokens.soft,
        onPrimaryContainer = tokens.accent,
        secondary = tokens.accent,
        onSecondary = tokens.onAccent,
        secondaryContainer = tokens.soft,
        onSecondaryContainer = tokens.ink,
        tertiary = tokens.accent,
        background = tokens.bg,
        onBackground = tokens.ink,
        surface = tokens.surface,
        onSurface = tokens.ink,
        surfaceVariant = tokens.soft,
        onSurfaceVariant = tokens.muted,
        surfaceContainerLowest = tokens.bg,
        surfaceContainerLow = tokens.surface,
        surfaceContainer = tokens.surface,
        surfaceContainerHigh = tokens.surfaceHigh,
        surfaceContainerHighest = tokens.surfaceHighest,
        outline = tokens.muted,
        outlineVariant = tokens.line,
        error = tokens.err,
        onError = Color.White,
        errorContainer = tokens.err.copy(alpha = 0.12f),
        onErrorContainer = tokens.err,
        scrim = Color.Black,
      )
    }

  val extraColors =
    ExtraColors(
      warn = tokens.warn,
      logInfo = tokens.accent,
      logDim = tokens.muted,
    )

  val heroColors =
    HeroColors(
      gradStart = tokens.heroStart,
      gradEnd = tokens.heroEnd,
      gradGlow = tokens.heroGlow,
      sandboxStart = tokens.surface,
      sandboxEnd = tokens.surface,
      ambientGlow = tokens.heroGlow,
      ambientGlowSecondary = tokens.heroStart,
      buttonGradStart = tokens.accent,
      buttonGradEnd = tokens.accent,
      urlBarGlow = tokens.urlBarGlow,
    )

  val logColors =
    LogColors(
      logText = tokens.ink,
      logBadge = tokens.muted,
      logRowBg = Color.Transparent,
      debugText = tokens.muted,
      debugBadge = tokens.muted,
      debugRowBg = Color.Transparent,
      infoText = tokens.accent,
      infoBadge = tokens.accent,
      infoRowBg = Color.Transparent,
      warnText = tokens.warn,
      warnBadge = tokens.warn,
      warnRowBg = Color.Transparent,
      errorText = tokens.err,
      errorBadge = tokens.err,
      errorRowBg = Color.Transparent,
      dividerSubtle = tokens.line,
      consoleBackground = tokens.surface,
      securitySecure = tokens.ok,
      securityLocal = tokens.accent,
      securityHttp = tokens.warn,
      statusActiveDot = tokens.ok,
      heroOverlayStart = tokens.heroStart,
      heroOverlayEnd = tokens.heroEnd,
    )

  val outlineLegend =
    OutlineLegendPalette(
      all = tokens.accent,
      layout = tokens.ok,
      actions = tokens.warn,
      media = tokens.err,
      text = tokens.muted,
    )

  return ThemePalette(
    id = tokens.id,
    labelRes = tokens.labelRes,
    isDark = tokens.isDark,
    colorScheme = colorScheme,
    extraColors = extraColors,
    logColors = logColors,
    outlineLegend = outlineLegend,
    heroColors = heroColors,
  )
}

/**
 * Centralized theme variable definitions.
 * Edit any color here or append a new entry to [all] to update the entire app and Settings UI.
 */
object AppThemes {
  private val sharedOkDark = Color(0xFF4CC38A)
  private val sharedWarnDark = Color(0xFFE5B454)
  private val sharedErrDark = Color(0xFFFF7A85)

  val Light: ThemePalette =
    buildThemePalette(
      ThemeTokens(
        id = "light",
        labelRes = R.string.settings_theme_light,
        isDark = false,
        bg = Color(0xFFEDEDED),
        surface = Color(0xFFF8F8F8),
        surfaceHigh = Color(0xFFE5E5E5),
        surfaceHighest = Color(0xFFDCDCDC),
        soft = Color(0x0D000000),
        ink = Color(0xFF1E1E1E),
        muted = Color(0xFF666666),
        line = Color(0x17000000),
        accent = Color(0xFF2F6BFF),
        onAccent = Color(0xFFFFFFFF),
        ok = Color(0xFF1E8E5A),
        warn = Color(0xFFA86A00),
        err = Color(0xFFD64550),
        heroStart = Color(0xFF2F6BFF),
        heroEnd = Color(0xFF5C8DFF),
      ),
    )

  val Dark: ThemePalette =
    buildThemePalette(
      ThemeTokens(
        id = "dark",
        labelRes = R.string.settings_theme_dark,
        isDark = true,
        bg = Color(0xFF1C1C1C),
        surface = Color(0xFF252525),
        surfaceHigh = Color(0xFF303030),
        surfaceHighest = Color(0xFF3A3A3A),
        soft = Color(0x0FFFFFFF),
        ink = Color(0xFFEDEDED),
        muted = Color(0xFF9A9A9A),
        line = Color(0x17FFFFFF),
        accent = Color(0xFF6C98FF),
        onAccent = Color(0xFF141414),
        ok = sharedOkDark,
        warn = sharedWarnDark,
        err = sharedErrDark,
        heroStart = Color(0xFF1B3796),
        heroEnd = Color(0xFF2A55CF),
      ),
    )

  val Purple: ThemePalette =
    buildThemePalette(
      ThemeTokens(
        id = "purple",
        labelRes = R.string.settings_theme_purple,
        isDark = true,
        bg = Color(0xFF161326),
        surface = Color(0xFF201B38),
        surfaceHigh = Color(0xFF2A2447),
        surfaceHighest = Color(0xFF352E56),
        soft = Color(0x14FFFFFF),
        ink = Color(0xFFEFEAFF),
        muted = Color(0xFFA69CC4),
        line = Color(0x1FFFFFFF),
        accent = Color(0xFFA78BFA),
        onAccent = Color(0xFF140E26),
        ok = sharedOkDark,
        warn = sharedWarnDark,
        err = sharedErrDark,
        heroStart = Color(0xFF4C1D95),
        heroEnd = Color(0xFF7C3AED),
        urlBarGlow = Color(0xFF2E1065),
      ),
    )

  val Black: ThemePalette =
    buildThemePalette(
      ThemeTokens(
        id = "black",
        labelRes = R.string.settings_theme_black,
        isDark = true,
        bg = Color(0xFF000000),
        surface = Color(0xFF0E0E0E),
        surfaceHigh = Color(0xFF1A1A1A),
        surfaceHighest = Color(0xFF262626),
        soft = Color(0x12FFFFFF),
        ink = Color(0xFFF2F2F2),
        muted = Color(0xFF969696),
        line = Color(0x1AFFFFFF),
        accent = Color(0xFF6C98FF),
        onAccent = Color(0xFF0A0A0A),
        ok = sharedOkDark,
        warn = sharedWarnDark,
        err = sharedErrDark,
        heroStart = Color(0xFF0F172A),
        heroEnd = Color(0xFF1E3A8A),
        urlBarGlow = Color(0xFF0A1438),
      ),
    )

  val defaultDark: ThemePalette = Dark
  val defaultLight: ThemePalette = Light

  val all: List<ThemePalette> = listOf(Dark, Light, Purple, Black)
}
