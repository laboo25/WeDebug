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

// Light — exact neutral ash grey tokens from WeDebug Design Spec §2.1
val BlueLight = Color(0xFF2F6BFF)
val BgLight = Color(0xFFEDEDED)
val SurfaceLight = Color(0xFFF8F8F8)
val SoftLight = Color(0x0D000000)       // rgba(0,0,0,.05)
val InkLight = Color(0xFF1E1E1E)
val MutedLight = Color(0xFF666666)
val LineLight = Color(0x17000000)       // rgba(0,0,0,.09)
val OnAccentLight = Color(0xFFFFFFFF)
val WarnLight = Color(0xFFA86A00)
val ErrorLight = Color(0xFFD64550)
val SecureLight = Color(0xFF1E8E5A)

val LightColors: ColorScheme =
  lightColorScheme(
    primary = BlueLight,
    onPrimary = OnAccentLight,
    primaryContainer = SoftLight,
    onPrimaryContainer = BlueLight,
    secondary = BlueLight,
    onSecondary = OnAccentLight,
    secondaryContainer = SoftLight,
    onSecondaryContainer = InkLight,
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
    surfaceContainerHigh = Color(0xFFE5E5E5),
    surfaceContainerHighest = Color(0xFFDCDCDC),
    outline = MutedLight,
    outlineVariant = LineLight,
    error = ErrorLight,
    onError = Color.White,
    errorContainer = ErrorLight.copy(alpha = 0.12f),
    onErrorContainer = ErrorLight,
    scrim = Color(0xFF000000),
  )

val LightExtra = ExtraColors(warn = WarnLight, logInfo = BlueLight, logDim = MutedLight)

val LightHeroColors =
  HeroColors(
    gradStart = Color(0xFF2F6BFF),
    gradEnd = Color(0xFF5C8DFF),
    gradGlow = Color(0xFF5C8DFF),
    sandboxStart = SurfaceLight,
    sandboxEnd = SurfaceLight,
    ambientGlow = Color(0xFF5C8DFF),
    ambientGlowSecondary = Color(0xFF2F6BFF),
    buttonGradStart = BlueLight,
    buttonGradEnd = BlueLight,
    urlBarGlow = Color(0xFF0A1E5A),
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
    infoRowBg = Color.Transparent,
    warnText = WarnLight,
    warnBadge = WarnLight,
    warnRowBg = Color.Transparent,
    errorText = ErrorLight,
    errorBadge = ErrorLight,
    errorRowBg = Color.Transparent,
    dividerSubtle = LineLight,
    consoleBackground = SurfaceLight,
    securitySecure = SecureLight,
    securityLocal = BlueLight,
    securityHttp = WarnLight,
    statusActiveDot = SecureLight,
    heroOverlayStart = Color(0xFF2F6BFF),
    heroOverlayEnd = Color(0xFF5C8DFF),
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
