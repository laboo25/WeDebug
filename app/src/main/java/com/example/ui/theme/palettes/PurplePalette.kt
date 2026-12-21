package com.example.ui.theme.palettes

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.ExtraColors
import com.example.ui.theme.HeroColors
import com.example.ui.theme.LogColors
import com.example.ui.theme.OutlineLegendPalette
import com.example.ui.theme.ThemePalette

// Purple — Obsidian-inspired deep violet-charcoal canvas with vivid violet accents & icons
val AccentPurple = Color(0xFF9C7CFA)
val PurpleHighlight = Color(0xFFB79EFF)
val PurpleSoft = Color(0xFF352A54)
val BgPurple = Color(0xFF1E1C26)
val SurfacePurple = Color(0xFF25222E)
val SurfaceHighPurple = Color(0xFF2E2A3A)
val SurfaceHighestPurple = Color(0xFF383247)
val InkPurple = Color(0xFFECE9F6)
val MutedPurple = Color(0xFFA89EC2)
val LinePurple = Color(0xFF3C354C)
val WarnPurple = Color(0xFFE5B567)
val ErrorPurple = Color(0xFFF87171)
val SecurePurple = Color(0xFF4ADE80)

val PurpleColors: ColorScheme =
  darkColorScheme(
    primary = AccentPurple,
    onPrimary = Color(0xFF16131F),
    primaryContainer = PurpleSoft,
    onPrimaryContainer = PurpleHighlight,
    secondary = PurpleHighlight,
    onSecondary = Color(0xFF16131F),
    secondaryContainer = PurpleSoft,
    onSecondaryContainer = PurpleHighlight,
    tertiary = PurpleHighlight,
    onTertiary = Color(0xFF16131F),
    background = BgPurple,
    onBackground = InkPurple,
    surface = SurfacePurple,
    onSurface = InkPurple,
    surfaceVariant = SurfaceHighPurple,
    onSurfaceVariant = MutedPurple,
    surfaceContainerLowest = BgPurple,
    surfaceContainerLow = SurfacePurple,
    surfaceContainer = SurfacePurple,
    surfaceContainerHigh = SurfaceHighPurple,
    surfaceContainerHighest = SurfaceHighestPurple,
    outline = MutedPurple,
    outlineVariant = LinePurple,
    error = ErrorPurple,
    onError = Color(0xFF16131F),
    errorContainer = ErrorPurple.copy(alpha = 0.16f),
    onErrorContainer = ErrorPurple,
    scrim = Color(0xFF000000),
  )

val PurpleExtra = ExtraColors(warn = WarnPurple, logInfo = PurpleHighlight, logDim = MutedPurple)

val PurpleLogColors =
  LogColors(
    logText = InkPurple,
    logBadge = MutedPurple,
    logRowBg = Color.Transparent,
    debugText = MutedPurple,
    debugBadge = MutedPurple,
    debugRowBg = Color.Transparent,
    infoText = PurpleHighlight,
    infoBadge = AccentPurple,
    infoRowBg = AccentPurple.copy(alpha = 0.14f),
    warnText = WarnPurple,
    warnBadge = WarnPurple,
    warnRowBg = WarnPurple.copy(alpha = 0.12f),
    errorText = ErrorPurple,
    errorBadge = ErrorPurple,
    errorRowBg = ErrorPurple.copy(alpha = 0.14f),
    dividerSubtle = LinePurple,
    consoleBackground = BgPurple,
    securitySecure = SecurePurple,
    securityLocal = PurpleHighlight,
    securityHttp = WarnPurple,
    statusActiveDot = SecurePurple,
    heroOverlayStart = Color(0xEE1E1C26),
    heroOverlayEnd = Color(0x6625222E),
  )

val PurpleHeroColors =
  HeroColors(
    gradStart = Color(0xFF332063),
    gradEnd = Color(0xFF5A3DA6),
    gradGlow = Color(0xFF9C7CFA),
    sandboxStart = Color(0xFF2E2348),
    sandboxEnd = Color(0xFF25222E),
  )

val PurpleOutlineLegend =
  OutlineLegendPalette(
    all = AccentPurple,
    layout = SecurePurple,
    actions = WarnPurple,
    media = ErrorPurple,
    text = MutedPurple,
  )

val PurpleThemePalette =
  ThemePalette(
    id = "purple",
    labelRes = R.string.settings_theme_purple,
    isDark = true,
    colorScheme = PurpleColors,
    extraColors = PurpleExtra,
    logColors = PurpleLogColors,
    outlineLegend = PurpleOutlineLegend,
    heroColors = PurpleHeroColors,
  )
