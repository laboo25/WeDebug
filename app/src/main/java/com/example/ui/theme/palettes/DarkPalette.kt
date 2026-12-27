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

// Dark — exact neutral ash grey tokens from WeDebug Design Spec §2.1
val BlueDark = Color(0xFF6C98FF)
val BgDark = Color(0xFF1C1C1C)
val SurfaceDark = Color(0xFF252525)
val SoftDark = Color(0x0FFFFFFF)        // rgba(255,255,255,.06)
val InkDark = Color(0xFFEDEDED)
val MutedDark = Color(0xFF9A9A9A)
val LineDark = Color(0x17FFFFFF)        // rgba(255,255,255,.09)
val OnAccentDark = Color(0xFF141414)
val WarnDark = Color(0xFFE5B454)
val ErrorDark = Color(0xFFFF7A85)
val SecureDark = Color(0xFF4CC38A)

val DarkColors: ColorScheme =
  darkColorScheme(
    primary = BlueDark,
    onPrimary = OnAccentDark,
    primaryContainer = SoftDark,
    onPrimaryContainer = BlueDark,
    secondary = BlueDark,
    onSecondary = OnAccentDark,
    secondaryContainer = SoftDark,
    onSecondaryContainer = InkDark,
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
    surfaceContainerHigh = Color(0xFF303030),
    surfaceContainerHighest = Color(0xFF3A3A3A),
    outline = MutedDark,
    outlineVariant = LineDark,
    error = ErrorDark,
    onError = OnAccentDark,
    errorContainer = ErrorDark.copy(alpha = 0.14f),
    onErrorContainer = ErrorDark,
    scrim = Color(0xFF000000),
  )

val DarkExtra = ExtraColors(warn = WarnDark, logInfo = BlueDark, logDim = MutedDark)

val DarkHeroColors =
  HeroColors(
    gradStart = Color(0xFF1B3796),
    gradEnd = Color(0xFF2A55CF),
    gradGlow = Color(0xFF2A55CF),
    sandboxStart = SurfaceDark,
    sandboxEnd = SurfaceDark,
    ambientGlow = Color(0xFF2A55CF),
    ambientGlowSecondary = Color(0xFF1B3796),
    buttonGradStart = BlueDark,
    buttonGradEnd = BlueDark,
    urlBarGlow = Color(0xFF0A1E5A),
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
    infoRowBg = Color.Transparent,
    warnText = WarnDark,
    warnBadge = WarnDark,
    warnRowBg = Color.Transparent,
    errorText = ErrorDark,
    errorBadge = ErrorDark,
    errorRowBg = Color.Transparent,
    dividerSubtle = LineDark,
    consoleBackground = SurfaceDark,
    securitySecure = SecureDark,
    securityLocal = BlueDark,
    securityHttp = WarnDark,
    statusActiveDot = SecureDark,
    heroOverlayStart = Color(0xFF1B3796),
    heroOverlayEnd = Color(0xFF2A55CF),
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
