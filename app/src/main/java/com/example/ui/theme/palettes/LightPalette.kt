package com.example.ui.theme.palettes

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.ExtraColors
import com.example.ui.theme.LogColors
import com.example.ui.theme.OutlineLegendPalette
import com.example.ui.theme.ThemePalette

// Light — WeDebug minimalist blue design tokens
val BlueLight = Color(0xFF2F6BFF)
val BlueSoftLight = Color(0xFFEAF0FF)
val BgLight = Color(0xFFF7F9FC)
val SurfaceLight = Color(0xFFFFFFFF)
val InkLight = Color(0xFF0F172A)
val MutedLight = Color(0xFF64748B)
val LineLight = Color(0xFFE6EBF3)
val WarnLight = Color(0xFFB7791F)
val ErrorLight = Color(0xFFD64550)
val SecureLight = Color(0xFF16A34A)

val LightColors: ColorScheme =
  lightColorScheme(
    primary = BlueLight,
    onPrimary = Color.White,
    primaryContainer = BlueSoftLight,
    onPrimaryContainer = BlueLight,
    secondary = BlueLight,
    onSecondary = Color.White,
    secondaryContainer = BlueSoftLight,
    onSecondaryContainer = BlueLight,
    tertiary = BlueLight,
    background = BgLight,
    onBackground = InkLight,
    surface = SurfaceLight,
    onSurface = InkLight,
    surfaceVariant = BlueSoftLight,
    onSurfaceVariant = MutedLight,
    surfaceContainerLowest = SurfaceLight,
    surfaceContainerLow = BgLight,
    surfaceContainer = SurfaceLight,
    surfaceContainerHigh = BlueSoftLight,
    outline = MutedLight,
    outlineVariant = LineLight,
    error = ErrorLight,
    onError = Color.White,
    errorContainer = ErrorLight.copy(alpha = 0.12f),
    onErrorContainer = ErrorLight,
    scrim = InkLight,
  )

val LightExtra = ExtraColors(warn = WarnLight, logInfo = BlueLight, logDim = MutedLight)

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
    infoRowBg = BlueSoftLight,
    warnText = WarnLight,
    warnBadge = WarnLight,
    warnRowBg = WarnLight.copy(alpha = 0.10f),
    errorText = ErrorLight,
    errorBadge = ErrorLight,
    errorRowBg = ErrorLight.copy(alpha = 0.10f),
    dividerSubtle = LineLight,
    consoleBackground = BgLight,
    securitySecure = SecureLight,
    securityLocal = BlueLight,
    securityHttp = WarnLight,
    statusActiveDot = SecureLight,
    heroOverlayStart = Color(0xEE0F172A),
    heroOverlayEnd = Color(0x551E293B),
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
  )
