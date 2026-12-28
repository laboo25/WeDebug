package com.example.core.config

import com.example.BuildConfig

/**
 * Single centralized configuration source for WeDebug.
 * Version values are automatically synced from app/build.gradle.kts via BuildConfig.
 */
object AppConfig {
  // App Identity & Version (single source of truth: app/build.gradle.kts)
  const val APP_NAME = "WeDebug"
  val APP_VERSION: String = BuildConfig.VERSION_NAME
  val APP_VERSION_CODE: Int = BuildConfig.VERSION_CODE
  const val APP_RELEASE_CHANNEL = "Alpha"
  val APP_TAG: String = "v$APP_VERSION"

  // Persistence Keys
  const val PREFS_NAME = "wedebug_preferences"
  const val KEY_RECENT_URLS = "recent_urls"
  const val KEY_THEME_MODE = "theme_mode"
  const val KEY_THEME_ID = "theme_id"
  const val KEY_JS_ENABLED = "js_enabled"
  const val KEY_DOM_STORAGE = "dom_storage"
  const val KEY_DESKTOP_UA = "desktop_ua"
  const val KEY_ZOOM_CONTROLS = "zoom_controls"
  const val KEY_REMOTE_DEBUG = "remote_debug"
  const val KEY_DISABLE_CACHE = "disable_cache"
  const val KEY_PRESERVE_LOGS = "preserve_logs"
  const val KEY_AUTO_SCROLL = "auto_scroll"
  const val KEY_MAX_LOGS = "max_logs"
  const val KEY_SPLIT_RATIO = "split_ratio"
  const val KEY_INSPECTOR_DISPLAY_MODE = "inspector_display_mode"
  const val KEY_JS_HISTORY = "js_command_history"

  // Console Capture Limits & Defaults
  const val DEFAULT_MAX_LOGS = 500
  const val DEFAULT_MAX_NETWORK_ENTRIES = 300
  const val NETWORK_LOG_PREFIX = "__WEDEBUG_NET__:"
  val MAX_LOG_BUFFER_OPTIONS = listOf(200, 500, 1000, 2000)
  const val DEFAULT_AUTO_SCROLL = true
  const val DEFAULT_PRESERVE_LOGS = false
  const val MAX_RECENT_URLS = 12
  const val MAX_JS_HISTORY = 30
  const val MAX_HTML_SNAPSHOT_CHARS = 60_000
  const val ELEMENTS_OUTLINE_STYLE_ID = "__wedebug_outline_style__"
  const val ELEMENTS_LOG_PREFIX = "__WEDEBUG_EL__:"
  const val ELEMENTS_HIGHLIGHT_ID = "__wedebug_el_highlight__"
  const val ELEMENTS_TOOLTIP_ID = "__wedebug_el_tooltip__"
  const val ELEMENTS_PICKER_FLAG = "__wedebug_picker_active__"
  const val MAX_DOM_TREE_NODES = 220
  const val MAX_QUERY_RESULTS = 60
  const val INDEXED_DB_LOG_PREFIX = "__WEDEBUG_IDB__:"
  const val MAX_IDB_RECORDS_PER_STORE = 50
  const val TIMESTAMP_PATTERN = "HH:mm:ss.SSS"

  // WebView Defaults
  const val DEFAULT_JS_ENABLED = true
  const val DEFAULT_DOM_STORAGE_ENABLED = true
  const val DEFAULT_DESKTOP_UA = false
  const val DEFAULT_ZOOM_CONTROLS = true
  const val DEFAULT_REMOTE_DEBUG = false
  const val DEFAULT_DISABLE_CACHE = false
  const val DEFAULT_WEBVIEW_FORCE_DARK = false
  const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"

  // Layout Defaults
  const val DEFAULT_SPLIT_RATIO = 0.50f
  const val MIN_SPLIT_RATIO = 0.22f
  const val MAX_SPLIT_RATIO = 0.78f
  const val DEFAULT_FLOAT_HEIGHT_FRACTION = 0.48f
  const val MIN_FLOAT_HEIGHT_FRACTION = 0.28f
  const val MAX_FLOAT_HEIGHT_FRACTION = 0.80f
  const val EXPANDED_BREAKPOINT_DP = 600

  // Special Internal URLs & Schemes
  const val SANDBOX_URL = "wedebug://sandbox"
  const val SANDBOX_BASE_URL = "https://sandbox.wedebug.local/"
  const val LOCAL_CODE_URL = "wedebug://local-code"
  const val LOCAL_CODE_BASE_URL = "https://local.wedebug.local/"
  const val LOCAL_CODE_DISPLAY = "local://playground"
  const val LOCAL_CODE_MAX_CHARS = 500_000
  val ALLOWED_SCHEMES = setOf("http", "https", "about")
  val LOCAL_HOSTS = setOf("localhost", "127.0.0.1", "10.0.2.2", "10.0.3.2", "0.0.0.0")
  const val DEFAULT_LOCAL_SCHEME = "http://"
  const val DEFAULT_WEB_SCHEME = "https://"

  // Export & Formatting
  const val EXPORT_SEPARATOR = "\n"
  const val PREVIEW_MAX_CHARS = 320

  // Optional public Privacy Policy URL (when set, shown as a link in Privacy & Data sheet)
  const val PRIVACY_POLICY_URL = ""
}
