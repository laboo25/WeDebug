package com.example.ui.theme

import com.example.core.model.ThemeMode
import com.example.ui.theme.palettes.DarkThemePalette
import com.example.ui.theme.palettes.LightThemePalette
import com.example.ui.theme.palettes.PurpleThemePalette

/**
 * Central registry for all WeDebug themes.
 * Adding future themes only requires appending a [ThemePalette] to [allThemes].
 */
object ThemeRegistry {
  val defaultDarkTheme: ThemePalette = DarkThemePalette
  val defaultLightTheme: ThemePalette = LightThemePalette

  val allThemes: List<ThemePalette> =
    listOf(
      DarkThemePalette,
      PurpleThemePalette,
      LightThemePalette,
    )

  fun findById(id: String?): ThemePalette? =
    if (id.isNullOrBlank()) null else allThemes.firstOrNull { it.id == id }

  fun resolve(
    themeMode: ThemeMode,
    systemInDarkTheme: Boolean,
    selectedThemeId: String? = null,
  ): ThemePalette =
    when (themeMode) {
      ThemeMode.SYSTEM -> if (systemInDarkTheme) defaultDarkTheme else defaultLightTheme
      ThemeMode.DARK -> {
        val chosen = findById(selectedThemeId)
        if (chosen != null && chosen.isDark) chosen else defaultDarkTheme
      }
      ThemeMode.LIGHT -> {
        val chosen = findById(selectedThemeId)
        if (chosen != null && !chosen.isDark) chosen else defaultLightTheme
      }
    }

  fun resolveBySelection(
    themeMode: ThemeMode,
    selectedThemeId: String?,
    systemInDarkTheme: Boolean,
  ): ThemePalette {
    val explicit = findById(selectedThemeId)
    if (themeMode != ThemeMode.SYSTEM && explicit != null) {
      return explicit
    }
    return resolve(themeMode = themeMode, systemInDarkTheme = systemInDarkTheme)
  }

  fun darkThemes(): List<ThemePalette> = allThemes.filter { it.isDark }

  fun lightThemes(): List<ThemePalette> = allThemes.filter { !it.isDark }
}
