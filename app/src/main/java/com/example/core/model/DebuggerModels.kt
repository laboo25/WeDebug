package com.example.core.model

import androidx.compose.runtime.Immutable
import com.example.core.config.AppConfig

enum class LogLevel {
  LOG,
  DEBUG,
  INFO,
  WARN,
  ERROR,
}

enum class ThemeMode(val storageKey: String) {
  SYSTEM("system"),
  DARK("dark"),
  LIGHT("light");

  companion object {
    fun fromKey(key: String?): ThemeMode =
      entries.firstOrNull { it.storageKey == key } ?: DARK
  }
}

enum class SplitLayoutMode {
  SPLIT,
  WEB_ONLY,
  CONSOLE_ONLY,
}

enum class InspectorDisplayMode(val storageKey: String) {
  SPLIT("split"),
  FLOAT("float");

  companion object {
    fun fromKey(key: String?): InspectorDisplayMode =
      entries.firstOrNull { it.storageKey == key } ?: SPLIT
  }
}

enum class InspectorModuleId {
  CONSOLE,
  NETWORK,
  STORAGE,
  ELEMENTS,
}

enum class UrlSecurityType {
  SECURE_HTTPS,
  LOCAL_DEV,
  INSECURE_HTTP,
  SANDBOX,
}

@Immutable
data class ConsoleLogEntry(
  val id: Long,
  val level: LogLevel,
  val message: String,
  val sourceId: String,
  val lineNumber: Int,
  val timestampMillis: Long,
)

@Immutable
data class UrlPreset(
  val id: String,
  val title: String,
  val url: String,
  val subtitle: String,
  val isLocal: Boolean = false,
  val isSandbox: Boolean = false,
)

@Immutable
data class BrowserSettings(
  val themeMode: ThemeMode = ThemeMode.DARK,
  val selectedThemeId: String = "dark",
  val javascriptEnabled: Boolean = AppConfig.DEFAULT_JS_ENABLED,
  val domStorageEnabled: Boolean = AppConfig.DEFAULT_DOM_STORAGE_ENABLED,
  val desktopMode: Boolean = AppConfig.DEFAULT_DESKTOP_UA,
  val zoomEnabled: Boolean = AppConfig.DEFAULT_ZOOM_CONTROLS,
  val remoteDebuggingEnabled: Boolean = AppConfig.DEFAULT_REMOTE_DEBUG,
  val disableCache: Boolean = AppConfig.DEFAULT_DISABLE_CACHE,
  val preserveLogsOnReload: Boolean = AppConfig.DEFAULT_PRESERVE_LOGS,
  val autoScrollEnabled: Boolean = AppConfig.DEFAULT_AUTO_SCROLL,
  val maxLogEntries: Int = AppConfig.DEFAULT_MAX_LOGS,
  val inspectorDisplayMode: InspectorDisplayMode = InspectorDisplayMode.SPLIT,
)

sealed interface PageLoadState {
  data object Idle : PageLoadState
  data class Loading(val progress: Int) : PageLoadState
  data object Loaded : PageLoadState
  data class Error(val errorCode: Int, val description: String, val failingUrl: String) :
    PageLoadState
}

@Immutable
data class DebuggerUiState(
  val activeUrl: String? = null,
  val addressInput: String = "",
  val pageTitle: String = "",
  val loadState: PageLoadState = PageLoadState.Idle,
  val canGoBack: Boolean = false,
  val canGoForward: Boolean = false,
  val urlInputError: Boolean = false,
  val logs: List<ConsoleLogEntry> = emptyList(),
  val bufferedWhilePaused: Int = 0,
  val isConsolePaused: Boolean = false,
  val selectedLevels: Set<LogLevel> = emptySet(),
  val searchQuery: String = "",
  val jsCommandInput: String = "",
  val jsCommandHistory: List<String> = emptyList(),
  val selectedLogEntry: ConsoleLogEntry? = null,
  val activeModuleId: InspectorModuleId = InspectorModuleId.CONSOLE,
  val layoutMode: SplitLayoutMode = SplitLayoutMode.SPLIT,
  val isFloatingPanelOpen: Boolean = true,
  val splitRatio: Float = AppConfig.DEFAULT_SPLIT_RATIO,
  val recentUrls: List<String> = emptyList(),
  val settings: BrowserSettings = BrowserSettings(),
  val storageSnapshot: StorageSnapshot = StorageSnapshot(),
  val activeStorageType: StorageType = StorageType.LOCAL_STORAGE,
  val storageSearchQuery: String = "",
  val storageEditorState: StorageEditorState? = null,
  val networkRequests: List<NetworkRequestEntry> = emptyList(),
  val networkSearchQuery: String = "",
  val activeNetworkFilter: NetworkFilter = NetworkFilter.ALL,
  val selectedNetworkEntry: NetworkRequestEntry? = null,
  val isNetworkPaused: Boolean = false,
  val viewportPreset: ViewportPreset = ViewportPreset.RESPONSIVE,
  val elementOutlinesEnabled: Boolean = false,
  val isElementPickerActive: Boolean = false,
  val selectedElement: SelectedElementDetails? = null,
  val selectorQueryInput: String = "",
  val selectorQueryState: SelectorQueryState = SelectorQueryState(),
  val elementsSnapshot: ElementsSnapshot = ElementsSnapshot(),
  val activeElementsTab: ElementsSubTab = ElementsSubTab.OVERVIEW,
  val elementsSearchQuery: String = "",
  val htmlSliceMode: HtmlSliceMode = HtmlSliceMode.FULL,
  val isSettingsOpen: Boolean = false,
  val localCodeBundle: LocalCodeBundle = LocalCodeBundle(),
  val isLocalCodeEditorOpen: Boolean = false,
  val activeCodeTab: CodeTab = CodeTab.HTML,
  val statusMessage: String? = null,
) {
  val isOnHomeScreen: Boolean get() = activeUrl == null

  val filteredLogs: List<ConsoleLogEntry>
    get() {
      val query = searchQuery.trim().lowercase()
      return logs.filter { entry ->
        val matchesLevel = selectedLevels.isEmpty() || entry.level in selectedLevels
        val matchesQuery =
          query.isEmpty() ||
            entry.message.lowercase().contains(query) ||
            entry.sourceId.lowercase().contains(query)
        matchesLevel && matchesQuery
      }
    }

  val levelCounts: Map<LogLevel, Int>
    get() = logs.groupingBy { it.level }.eachCount()

  val totalErrorCount: Int get() = levelCounts[LogLevel.ERROR] ?: 0
  val totalWarnCount: Int get() = levelCounts[LogLevel.WARN] ?: 0

  val totalNetworkErrorCount: Int get() = networkRequests.count { it.isFailed }

  val filteredNetworkRequests: List<NetworkRequestEntry>
    get() {
      val query = networkSearchQuery.trim().lowercase()
      return networkRequests.filter { req ->
        val matchesFilter =
          when (activeNetworkFilter) {
            NetworkFilter.ALL -> true
            NetworkFilter.FETCH -> req.type == NetworkRequestType.FETCH
            NetworkFilter.XHR -> req.type == NetworkRequestType.XHR
            NetworkFilter.ERRORS -> req.isFailed
            NetworkFilter.OK -> req.isSuccess
          }
        val matchesQuery =
          query.isEmpty() ||
            req.url.lowercase().contains(query) ||
            req.method.lowercase().contains(query) ||
            req.displayStatus.lowercase().contains(query) ||
            req.errorMessage.lowercase().contains(query)
        matchesFilter && matchesQuery
      }
    }
}
