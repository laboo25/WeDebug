package com.example.ui.theme.palettes

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.ExtraColors
import com.example.ui.theme.LogColors
import com.example.ui.theme.OutlineLegendPalette
import com.example.ui.theme.ThemePalette

// Dark — neutral charcoal family anchored on #202020 and #222421
val BlueDark = Color(0xFF6C98FF)
val BlueSoftDark = Color(0xFF28303D)
val BgDark = Color(0xFF202020)
val SurfaceDark = Color(0xFF222421)
val SurfaceHighDark = Color(0xFF2B2E29)
val SurfaceHighestDark = Color(0xFF333631)
val InkDark = Color(0xFFEDEDEB)
val MutedDark = Color(0xFF9CA19A)
val LineDark = Color(0xFF343732)
val WarnDark = Color(0xFFE5B454)
val ErrorDark = Color(0xFFFF7A85)
val SecureDark = Color(0xFF4ADE80)

val DarkColors: ColorScheme =
  darkColorScheme(
    primary = BlueDark,
    onPrimary = BgDark,
    primaryContainer = BlueSoftDark,
    onPrimaryContainer = BlueDark,
    secondary = BlueDark,
    onSecondary = BgDark,
    secondaryContainer = BlueSoftDark,
    onSecondaryContainer = BlueDark,
    tertiary = BlueDark,
    background = BgDark,
    onBackground = InkDark,
    surface = SurfaceDark,
    onSurface = InkDark,
    surfaceVariant = SurfaceHighDark,
    onSurfaceVariant = MutedDark,
    surfaceContainerLowest = BgDark,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = SurfaceHighDark,
    surfaceContainerHighest = SurfaceHighestDark,
    outline = MutedDark,
    outlineVariant = LineDark,
    error = ErrorDark,
    onError = BgDark,
    errorContainer = ErrorDark.copy(alpha = 0.16f),
    onErrorContainer = ErrorDark,
    scrim = Color(0xFF000000),
  )

val DarkExtra = ExtraColors(warn = WarnDark, logInfo = BlueDark, logDim = MutedDark)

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
    infoRowBg = BlueDark.copy(alpha = 0.12f),
    warnText = WarnDark,
    warnBadge = WarnDark,
    warnRowBg = WarnDark.copy(alpha = 0.12f),
    errorText = ErrorDark,
    errorBadge = ErrorDark,
    errorRowBg = ErrorDark.copy(alpha = 0.14f),
    dividerSubtle = LineDark,
    consoleBackground = BgDark,
    securitySecure = SecureDark,
    securityLocal = BlueDark,
    securityHttp = WarnDark,
    statusActiveDot = SecureDark,
    heroOverlayStart = Color(0xEE202020),
    heroOverlayEnd = Color(0x66222421),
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
  )
