package com.example.ui.theme.palettes

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.ExtraColors
import com.example.ui.theme.HeroColors
import com.example.ui.theme.LogColors
import com.example.ui.theme.OutlineLegendPalette
import com.example.ui.theme.ThemePalette

// Light — neutral ash grey surfaces with one crisp blue accent (WeDebug Design Spec)
val BlueLight = Color(0xFF2F6BFF)
val BgLight = Color(0xFFEDEDED)
val SurfaceLight = Color(0xFFF8F8F8)
val SoftLight = Color(0xFFE2E2E2)
val InkLight = Color(0xFF1E1E1E)
val MutedLight = Color(0xFF666666)
val LineLight = Color(0xFFDADADA)
val WarnLight = Color(0xFFA86A00)
val ErrorLight = Color(0xFFD64550)
val SecureLight = Color(0xFF16A34A)

val LightColors: ColorScheme =
  lightColorScheme(
    primary = BlueLight,
    onPrimary = Color.White,
    primaryContainer = SoftLight,
    onPrimaryContainer = BlueLight,
    secondary = BlueLight,
    onSecondary = Color.White,
    secondaryContainer = SoftLight,
    onSecondaryContainer = BlueLight,
    tertiary = BlueLight,
    background = BgLight,
    onBackground = InkLight,
    surface = SurfaceLight,
    onSurface = InkLight,
    surfaceVariant = SoftLight,
    onSurfaceVariant = MutedLight,
    surfaceContainerLowest = BgLight,
    surfaceContainerLow = SurfaceLight,
    surfaceContainer = SurfaceLight,
    surfaceContainerHigh = SoftLight,
    surfaceContainerHighest = LineLight,
    outline = MutedLight,
    outlineVariant = LineLight,
    error = ErrorLight,
    onError = Color.White,
    errorContainer = ErrorLight.copy(alpha = 0.14f),
    onErrorContainer = ErrorLight,
    scrim = InkLight,
  )

val LightExtra = ExtraColors(warn = WarnLight, logInfo = BlueLight, logDim = MutedLight)

val LightHeroColors =
  HeroColors(
    gradStart = Color(0xFF2F6BFF),
    gradEnd = Color(0xFF5C8DFF),
    gradGlow = Color(0xFF9DBBFF),
    sandboxStart = Color(0xFFDCE6FF),
    sandboxEnd = Color(0xFFEDEDED),
  )

val LightLogColors =
  LogColors(
    logText = InkLight,
    logBadge = MutedLight,
    logRowBg = Color.Transparent,
    debugText = MutedLight,
    debugBadge = MutedLight,
    debugRowBg = Color.Transparent,
    infoText = BlueLight,
    infoBadge = BlueLight,
    infoRowBg = BlueLight.copy(alpha = 0.08f),
    warnText = WarnLight,
    warnBadge = WarnLight,
    warnRowBg = WarnLight.copy(alpha = 0.10f),
    errorText = ErrorLight,
    errorBadge = ErrorLight,
    errorRowBg = ErrorLight.copy(alpha = 0.10f),
    dividerSubtle = LineLight,
    consoleBackground = SurfaceLight,
    securitySecure = SecureLight,
    securityLocal = BlueLight,
    securityHttp = WarnLight,
    statusActiveDot = SecureLight,
    heroOverlayStart = Color(0xEE2F6BFF),
    heroOverlayEnd = Color(0x555C8DFF),
  )

val LightOutlineLegend =
  OutlineLegendPalette(
    all = BlueLight,
    layout = SecureLight,
    actions = WarnLight,
    media = ErrorLight,
    text = MutedLight,
  )

val LightThemePalette =
  ThemePalette(
    id = "light",
    labelRes = R.string.settings_theme_light,
    isDark = false,
    colorScheme = LightColors,
    extraColors = LightExtra,
    logColors = LightLogColors,
    outlineLegend = LightOutlineLegend,
    heroColors = LightHeroColors,
  )
