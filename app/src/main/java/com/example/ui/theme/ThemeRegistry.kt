package com.example.ui.theme

import com.example.core.model.ThemeMode

/**
 * Central registry backed directly by [AppThemes].
 * Edit colors or add new themes in `ThemeTokens.kt` — Settings updates automatically.
 */
object ThemeRegistry {
  val defaultDarkTheme: ThemePalette = AppThemes.defaultDark
  val defaultLightTheme: ThemePalette = AppThemes.defaultLight

  val allThemes: List<ThemePalette> = AppThemes.all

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
