package com.example.data

import android.content.Context
import com.example.core.config.AppConfig
import com.example.core.model.BrowserSettings
import com.example.core.model.InspectorDisplayMode
import com.example.core.model.ThemeMode
import org.json.JSONArray

/**
 * Local-only SharedPreferences repository for recent URLs and debugger settings.
 * Zero paid services, zero extra libraries.
 */
class AppPreferencesRepository(context: Context) {
  private val prefs =
    context.applicationContext.getSharedPreferences(AppConfig.PREFS_NAME, Context.MODE_PRIVATE)

  fun loadSettings(): BrowserSettings =
    BrowserSettings(
      themeMode = ThemeMode.fromKey(prefs.getString(AppConfig.KEY_THEME_MODE, ThemeMode.DARK.storageKey)),
      selectedThemeId = prefs.getString(AppConfig.KEY_THEME_ID, "dark") ?: "dark",
      javascriptEnabled = prefs.getBoolean(AppConfig.KEY_JS_ENABLED, AppConfig.DEFAULT_JS_ENABLED),
      domStorageEnabled = prefs.getBoolean(AppConfig.KEY_DOM_STORAGE, AppConfig.DEFAULT_DOM_STORAGE_ENABLED),
      desktopMode = prefs.getBoolean(AppConfig.KEY_DESKTOP_UA, AppConfig.DEFAULT_DESKTOP_UA),
      zoomEnabled = prefs.getBoolean(AppConfig.KEY_ZOOM_CONTROLS, AppConfig.DEFAULT_ZOOM_CONTROLS),
      remoteDebuggingEnabled = prefs.getBoolean(AppConfig.KEY_REMOTE_DEBUG, AppConfig.DEFAULT_REMOTE_DEBUG),
      disableCache = prefs.getBoolean(AppConfig.KEY_DISABLE_CACHE, AppConfig.DEFAULT_DISABLE_CACHE),
      preserveLogsOnReload = prefs.getBoolean(AppConfig.KEY_PRESERVE_LOGS, AppConfig.DEFAULT_PRESERVE_LOGS),
      autoScrollEnabled = prefs.getBoolean(AppConfig.KEY_AUTO_SCROLL, AppConfig.DEFAULT_AUTO_SCROLL),
      maxLogEntries = prefs.getInt(AppConfig.KEY_MAX_LOGS, AppConfig.DEFAULT_MAX_LOGS),
      inspectorDisplayMode =
        InspectorDisplayMode.fromKey(
          prefs.getString(AppConfig.KEY_INSPECTOR_DISPLAY_MODE, InspectorDisplayMode.SPLIT.storageKey),
        ),
    )

  fun saveSettings(settings: BrowserSettings) {
    prefs.edit()
      .putString(AppConfig.KEY_THEME_MODE, settings.themeMode.storageKey)
      .putString(AppConfig.KEY_THEME_ID, settings.selectedThemeId)
      .putBoolean(AppConfig.KEY_JS_ENABLED, settings.javascriptEnabled)
      .putBoolean(AppConfig.KEY_DOM_STORAGE, settings.domStorageEnabled)
      .putBoolean(AppConfig.KEY_DESKTOP_UA, settings.desktopMode)
      .putBoolean(AppConfig.KEY_ZOOM_CONTROLS, settings.zoomEnabled)
      .putBoolean(AppConfig.KEY_REMOTE_DEBUG, settings.remoteDebuggingEnabled)
      .putBoolean(AppConfig.KEY_DISABLE_CACHE, settings.disableCache)
      .putBoolean(AppConfig.KEY_PRESERVE_LOGS, settings.preserveLogsOnReload)
      .putBoolean(AppConfig.KEY_AUTO_SCROLL, settings.autoScrollEnabled)
      .putInt(AppConfig.KEY_MAX_LOGS, settings.maxLogEntries)
      .putString(AppConfig.KEY_INSPECTOR_DISPLAY_MODE, settings.inspectorDisplayMode.storageKey)
      .apply()
  }

  fun loadSplitRatio(): Float =
    prefs
      .getFloat(AppConfig.KEY_SPLIT_RATIO, AppConfig.DEFAULT_SPLIT_RATIO)
      .coerceIn(AppConfig.MIN_SPLIT_RATIO, AppConfig.MAX_SPLIT_RATIO)

  fun saveSplitRatio(ratio: Float) {
    prefs.edit()
      .putFloat(AppConfig.KEY_SPLIT_RATIO, ratio.coerceIn(AppConfig.MIN_SPLIT_RATIO, AppConfig.MAX_SPLIT_RATIO))
      .apply()
  }

  fun loadRecentUrls(): List<String> =
    loadStringList(AppConfig.KEY_RECENT_URLS)
      .distinctBy { it.trim().trimEnd('/').lowercase() }

  fun saveRecentUrls(urls: List<String>) =
    saveStringList(
      AppConfig.KEY_RECENT_URLS,
      urls.distinctBy { it.trim().trimEnd('/').lowercase() },
      AppConfig.MAX_RECENT_URLS,
    )

  fun loadJsHistory(): List<String> = loadStringList(AppConfig.KEY_JS_HISTORY)

  fun saveJsHistory(commands: List<String>) =
    saveStringList(AppConfig.KEY_JS_HISTORY, commands, AppConfig.MAX_JS_HISTORY)

  private fun saveStringList(key: String, items: List<String>, maxCount: Int) {
    val array = JSONArray()
    items.take(maxCount).forEach { array.put(it) }
    prefs.edit().putString(key, array.toString()).apply()
  }

  private fun loadStringList(key: String): List<String> {
    val raw = prefs.getString(key, null) ?: return emptyList()
    return runCatching {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val value = array.optString(i).trim()
          if (value.isNotEmpty()) add(value)
        }
      }
    }.getOrDefault(emptyList())
  }
}
