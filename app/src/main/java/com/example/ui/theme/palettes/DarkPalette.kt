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

// Dark — neutral ash grey surfaces with one crisp blue accent (WeDebug Design Spec)
val BlueDark = Color(0xFF6C98FF)
val BgDark = Color(0xFF1C1C1C)
val SurfaceDark = Color(0xFF262626)
val SoftDark = Color(0xFF303030)
val InkDark = Color(0xFFEDEDED)
val MutedDark = Color(0xFF9E9E9E)
val LineDark = Color(0xFF383838)
val OnAccentDark = Color(0xFF141414)
val WarnDark = Color(0xFFE5B454)
val ErrorDark = Color(0xFFFF7A85)
val SecureDark = Color(0xFF4ADE80)

val DarkColors: ColorScheme =
  darkColorScheme(
    primary = BlueDark,
    onPrimary = OnAccentDark,
    primaryContainer = SoftDark,
    onPrimaryContainer = BlueDark,
    secondary = BlueDark,
    onSecondary = OnAccentDark,
    secondaryContainer = SoftDark,
    onSecondaryContainer = BlueDark,
    tertiary = BlueDark,
    background = BgDark,
    onBackground = InkDark,
    surface = SurfaceDark,
    onSurface = InkDark,
    surfaceVariant = SoftDark,
    onSurfaceVariant = MutedDark,
    surfaceContainerLowest = BgDark,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = SoftDark,
    surfaceContainerHighest = LineDark,
    outline = MutedDark,
    outlineVariant = LineDark,
    error = ErrorDark,
    onError = OnAccentDark,
    errorContainer = ErrorDark.copy(alpha = 0.16f),
    onErrorContainer = ErrorDark,
    scrim = Color(0xFF000000),
  )

val DarkExtra = ExtraColors(warn = WarnDark, logInfo = BlueDark, logDim = MutedDark)

val DarkHeroColors =
  HeroColors(
    gradStart = Color(0xFF1B3796),
    gradEnd = Color(0xFF2A55CF),
    gradGlow = Color(0xFF4A78E6),
    sandboxStart = Color(0xFF1F2A4D),
    sandboxEnd = Color(0xFF262626),
  )

val DarkLogColors =
  LogColors(
    logText = InkDark,
    logBadge = MutedDark,
    logRowBg = Color.Transparent,
    debugText = MutedDark,
    debugBadge = MutedDark,
    debugRowBg = Color.Transparent,
    infoText = BlueDark,
    infoBadge = BlueDark,
    infoRowBg = BlueDark.copy(alpha = 0.10f),
    warnText = WarnDark,
    warnBadge = WarnDark,
    warnRowBg = WarnDark.copy(alpha = 0.12f),
    errorText = ErrorDark,
    errorBadge = ErrorDark,
    errorRowBg = ErrorDark.copy(alpha = 0.14f),
    dividerSubtle = LineDark,
    consoleBackground = SurfaceDark,
    securitySecure = SecureDark,
    securityLocal = BlueDark,
    securityHttp = WarnDark,
    statusActiveDot = SecureDark,
    heroOverlayStart = Color(0xEE1B3796),
    heroOverlayEnd = Color(0x662A55CF),
  )

val DarkOutlineLegend =
  OutlineLegendPalette(
    all = BlueDark,
    layout = SecureDark,
    actions = WarnDark,
    media = ErrorDark,
    text = MutedDark,
  )

val DarkThemePalette =
  ThemePalette(
    id = "dark",
    labelRes = R.string.settings_theme_dark,
    isDark = true,
    colorScheme = DarkColors,
    extraColors = DarkExtra,
    logColors = DarkLogColors,
    outlineLegend = DarkOutlineLegend,
    heroColors = DarkHeroColors,
  )
