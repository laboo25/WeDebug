package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.core.model.ThemeMode
import com.example.ui.theme.palettes.DarkThemePalette

private val LocalActivePalette = staticCompositionLocalOf<ThemePalette> { DarkThemePalette }
private val LocalExtraColors = staticCompositionLocalOf { DarkThemePalette.extraColors }
private val LocalHeroColors = staticCompositionLocalOf { DarkThemePalette.heroColors }
private val LocalMono = staticCompositionLocalOf { AppMono }
val LocalLogColors = staticCompositionLocalOf { DarkThemePalette.logColors }
val LocalOutlineLegend = staticCompositionLocalOf { DarkThemePalette.outlineLegend }
val LocalAppDimens = staticCompositionLocalOf { DefaultAppDimens }

/** Access theme extras: WeDebugTheme.palette, WeDebugTheme.hero, WeDebugTheme.extra.warn, WeDebugTheme.mono.log */
object WeDebugTheme {
  val palette: ThemePalette
    @Composable @ReadOnlyComposable get() = LocalActivePalette.current

  val hero: HeroColors
    @Composable @ReadOnlyComposable get() = LocalHeroColors.current

  val extra: ExtraColors
    @Composable @ReadOnlyComposable get() = LocalExtraColors.current

  val mono: MonoStyles
    @Composable @ReadOnlyComposable get() = LocalMono.current
}

/** Centralized styling handle used across debugger modules. */
object WeDebugStyle {
  val logColors: LogColors
    @Composable @ReadOnlyComposable get() = LocalLogColors.current

  val heroColors: HeroColors
    @Composable @ReadOnlyComposable get() = LocalHeroColors.current

  val outlineLegend: OutlineLegendPalette
    @Composable @ReadOnlyComposable get() = LocalOutlineLegend.current

  val dimens: AppDimens
    @Composable @ReadOnlyComposable get() = LocalAppDimens.current
}

@Composable
fun WeDebugTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  selectedThemeId: String? = null,
  content: @Composable () -> Unit,
) {
  val palette =
    ThemeRegistry.resolveBySelection(
      themeMode = themeMode,
      selectedThemeId = selectedThemeId,
      systemInDarkTheme = isSystemInDarkTheme(),
    )
  WeDebugTheme(palette = palette, content = content)
}

@Composable
fun WeDebugTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val palette = if (darkTheme) ThemeRegistry.defaultDarkTheme else ThemeRegistry.defaultLightTheme
  WeDebugTheme(palette = palette, content = content)
}

@Composable
fun WeDebugTheme(
  palette: ThemePalette,
  content: @Composable () -> Unit,
) {
  // Dynamic color is intentionally disabled so each registered palette stays consistent.
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          window.isNavigationBarContrastEnforced = false
          if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            @Suppress("DEPRECATION")
            window.isStatusBarContrastEnforced = false
          }
        }
        WindowCompat.getInsetsController(window, view).apply {
          isAppearanceLightStatusBars = !palette.isDark
          isAppearanceLightNavigationBars = !palette.isDark
        }
      }
    }
  }

  CompositionLocalProvider(
    LocalActivePalette provides palette,
    LocalHeroColors provides palette.heroColors,
    LocalExtraColors provides palette.extraColors,
    LocalMono provides AppMono,
    LocalLogColors provides palette.logColors,
    LocalOutlineLegend provides palette.outlineLegend,
    LocalAppDimens provides DefaultAppDimens,
  ) {
    MaterialTheme(
      colorScheme = palette.colorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}

/** Top header safe insets covering status bar and side display cutouts. */
@Composable
fun topBarWindowInsets(): WindowInsets =
  WindowInsets.statusBars
    .union(WindowInsets.displayCutout)
    .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)

/** Bottom safe insets covering the system gesture bar and soft keyboard without double padding. */
@Composable
fun bottomSafeWindowInsets(): WindowInsets =
  WindowInsets.navigationBars
    .union(WindowInsets.ime)
    .only(WindowInsetsSides.Bottom)

/** Horizontal safe insets covering display cutouts and landscape navigation bar edges. */
@Composable
fun horizontalSafeWindowInsets(): WindowInsets =
  WindowInsets.navigationBars
    .union(WindowInsets.displayCutout)
    .only(WindowInsetsSides.Horizontal)
