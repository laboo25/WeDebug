package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.config.AppConfig
import com.example.core.model.BrowserSettings
import com.example.core.model.ConsoleLogEntry
import com.example.core.model.DebuggerUiState
import com.example.core.model.ElementsSnapshot
import com.example.core.model.ElementsSubTab
import com.example.core.model.HtmlSliceMode
import com.example.core.model.InspectorDisplayMode
import com.example.core.model.InspectorModuleId
import com.example.core.model.LogLevel
import com.example.core.model.NetworkFilter
import com.example.core.model.NetworkRequestEntry
import com.example.core.model.PageLoadState
import com.example.core.model.SelectedElementDetails
import com.example.core.model.SelectorQueryState
import com.example.core.model.SplitLayoutMode
import com.example.core.model.StorageEditorState
import com.example.core.model.StorageItem
import com.example.core.model.StorageSnapshot
import com.example.core.model.StorageType
import com.example.core.model.ViewportPreset
import com.example.core.util.UrlValidator
import com.example.data.AppPreferencesRepository
import com.example.modules.browser.WebViewCommand
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

class DebuggerViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = AppPreferencesRepository(application)
  private val logIdCounter = AtomicLong(1L)
  private val networkIdCounter = AtomicLong(1L)
  private val pausedBuffer = mutableListOf<ConsoleLogEntry>()

  private val _uiState =
    MutableStateFlow(
      DebuggerUiState(
        recentUrls = repository.loadRecentUrls(),
        jsCommandHistory = repository.loadJsHistory(),
        settings = repository.loadSettings(),
        splitRatio = repository.loadSplitRatio(),
      ),
    )
  val uiState: StateFlow<DebuggerUiState> = _uiState.asStateFlow()
  val localCode = LocalCodeController(application, _uiState) { openUrl(it) }

  init {
    _uiState.update { it.copy(localCodeBundle = localCode.loadInitial()) }
  }

  private val _webCommands = MutableSharedFlow<WebViewCommand>(extraBufferCapacity = 16)
  val webCommands: SharedFlow<WebViewCommand> = _webCommands.asSharedFlow()

  fun onAddressInputChanged(value: String) {
    _uiState.update { it.copy(addressInput = value, urlInputError = false) }
  }

  fun submitAddressInput() {
    val normalized = UrlValidator.normalizeOrNull(_uiState.value.addressInput)
    if (normalized == null) {
      _uiState.update { it.copy(urlInputError = true) }
      return
    }
    openUrl(normalized)
  }

  fun openUrl(url: String) {
    val normalized = UrlValidator.normalizeOrNull(url) ?: return
    val current = _uiState.value
    val shouldClearLogs = !current.settings.preserveLogsOnReload
    if (shouldClearLogs) pausedBuffer.clear()

    val canonical = normalized.trim().trimEnd('/').lowercase()
    val updatedRecents =
      if (normalized == AppConfig.SANDBOX_URL || normalized == AppConfig.LOCAL_CODE_URL) current.recentUrls
      else (listOf(normalized) + current.recentUrls.filterNot { it.trim().trimEnd('/').lowercase() == canonical })
        .take(AppConfig.MAX_RECENT_URLS)
    repository.saveRecentUrls(updatedRecents)

    val wasSameUrl = current.activeUrl == normalized
    _uiState.update {
      it.copy(
        activeUrl = normalized,
        addressInput = normalized,
        urlInputError = false,
        loadState = PageLoadState.Loading(0),
        logs = if (shouldClearLogs) emptyList() else it.logs,
        networkRequests = if (shouldClearLogs) emptyList() else it.networkRequests,
        bufferedWhilePaused = if (shouldClearLogs) 0 else it.bufferedWhilePaused,
        selectedLogEntry = null,
        selectedNetworkEntry = null,
        storageEditorState = null,
        elementsSnapshot = ElementsSnapshot(),
        recentUrls = updatedRecents,
      )
    }

    if (wasSameUrl) {
      viewModelScope.launch { _webCommands.emit(WebViewCommand.Load(normalized)) }
    }
  }

  fun navigateHome() {
    pausedBuffer.clear()
    _uiState.update(DebuggerStateOps::resetForHome)
  }

  fun goBack() {
    viewModelScope.launch { _webCommands.emit(WebViewCommand.GoBack) }
  }

  fun goForward() {
    viewModelScope.launch { _webCommands.emit(WebViewCommand.GoForward) }
  }

  fun reloadOrStop() {
    val state = _uiState.value
    viewModelScope.launch {
      if (state.loadState is PageLoadState.Loading) {
        _webCommands.emit(WebViewCommand.Stop)
        _uiState.update { it.copy(loadState = PageLoadState.Loaded) }
      } else {
        if (!state.settings.preserveLogsOnReload) {
          pausedBuffer.clear()
          _uiState.update(DebuggerStateOps::resetForReload)
        }
        _webCommands.emit(WebViewCommand.Reload)
      }
    }
  }

  fun hardReload(confirmationMessage: String) {
    val state = _uiState.value
    if (state.activeUrl == null) return
    viewModelScope.launch {
      if (!state.settings.preserveLogsOnReload) {
        pausedBuffer.clear()
        _uiState.update(DebuggerStateOps::resetForReload)
      }
      _webCommands.emit(WebViewCommand.HardReload)
      _uiState.update { it.copy(statusMessage = confirmationMessage) }
    }
  }

  fun toggleDisableCache() {
    updateSettings(_uiState.value.settings.copy(disableCache = !_uiState.value.settings.disableCache))
  }

  fun openConsoleForLevel(level: LogLevel) {
    _uiState.update { DebuggerStateOps.openConsoleForLevel(it, level) }
  }

  fun onPageStarted(url: String, canGoBack: Boolean, canGoForward: Boolean) {
    _uiState.update { current ->
      current.copy(
        activeUrl = url.ifBlank { current.activeUrl },
        addressInput = url.ifBlank { current.addressInput },
        canGoBack = canGoBack,
        canGoForward = canGoForward,
        loadState = PageLoadState.Loading(5),
      )
    }
  }

  fun onPageFinished(url: String, canGoBack: Boolean, canGoForward: Boolean) {
    _uiState.update { current ->
      val nextLoadState = if (current.loadState is PageLoadState.Error) current.loadState else PageLoadState.Loaded
      current.copy(
        activeUrl = url.ifBlank { current.activeUrl },
        addressInput = url.ifBlank { current.addressInput },
        canGoBack = canGoBack,
        canGoForward = canGoForward,
        loadState = nextLoadState,
      )
    }
    when (_uiState.value.activeModuleId) {
      InspectorModuleId.STORAGE -> refreshStorage()
      InspectorModuleId.ELEMENTS -> refreshElements()
      else -> Unit
    }
  }

  fun onPageError(errorCode: Int, description: String, failingUrl: String) {
    _uiState.update { it.copy(loadState = PageLoadState.Error(errorCode, description, failingUrl)) }
  }

  fun onProgressChanged(progress: Int) {
    _uiState.update { current ->
      if (current.loadState is PageLoadState.Error) return@update current
      current.copy(loadState = if (progress >= 100) PageLoadState.Loaded else PageLoadState.Loading(progress))
    }
  }

  fun onTitleChanged(title: String) {
    _uiState.update { it.copy(pageTitle = title) }
  }

  fun onConsoleLog(level: LogLevel, message: String, sourceId: String, lineNumber: Int) {
    val entry =
      ConsoleLogEntry(
        id = logIdCounter.getAndIncrement(),
        level = level,
        message = message,
        sourceId = sourceId,
        lineNumber = lineNumber,
        timestampMillis = System.currentTimeMillis(),
      )
    val state = _uiState.value
    val maxEntries = state.settings.maxLogEntries
    if (state.isConsolePaused) {
      pausedBuffer.add(entry)
      if (pausedBuffer.size > maxEntries) pausedBuffer.removeAt(0)
      _uiState.update { it.copy(bufferedWhilePaused = pausedBuffer.size) }
      return
    }
    _uiState.update { current ->
      val nextLogs =
        if (current.logs.size >= maxEntries) {
          val dropCount = current.logs.size - maxEntries + 1
          ArrayList<ConsoleLogEntry>(maxEntries).apply {
            addAll(current.logs.subList(dropCount, current.logs.size))
            add(entry)
          }
        } else {
          ArrayList<ConsoleLogEntry>(current.logs.size + 1).apply {
            addAll(current.logs)
            add(entry)
          }
        }
      current.copy(logs = nextLogs)
    }
  }

  fun clearLogs() {
    pausedBuffer.clear()
    _uiState.update { it.copy(logs = emptyList(), bufferedWhilePaused = 0, selectedLogEntry = null) }
  }

  fun toggleConsolePause() {
    _uiState.update { current ->
      if (current.isConsolePaused) {
        val merged = (current.logs + pausedBuffer).takeLast(current.settings.maxLogEntries)
        pausedBuffer.clear()
        current.copy(isConsolePaused = false, logs = merged, bufferedWhilePaused = 0)
      } else {
        current.copy(isConsolePaused = true)
      }
    }
  }

  fun toggleAutoScroll() {
    updateSettings(_uiState.value.settings.copy(autoScrollEnabled = !_uiState.value.settings.autoScrollEnabled))
  }

  fun toggleDesktopMode() {
    updateSettings(_uiState.value.settings.copy(desktopMode = !_uiState.value.settings.desktopMode))
    if (_uiState.value.activeUrl != null) {
      viewModelScope.launch { _webCommands.emit(WebViewCommand.Reload) }
    }
  }

  fun onSearchQueryChanged(query: String) { _uiState.update { it.copy(searchQuery = query) } }

  fun toggleLevelFilter(level: LogLevel) {
    _uiState.update { current ->
      val next = if (level in current.selectedLevels) current.selectedLevels - level else current.selectedLevels + level
      current.copy(selectedLevels = next)
    }
  }

  fun clearLevelFilters() { _uiState.update { it.copy(selectedLevels = emptySet()) } }
  fun resetConsoleFilters() { _uiState.update { it.copy(selectedLevels = emptySet(), searchQuery = "") } }
  fun selectLogEntry(entry: ConsoleLogEntry?) { _uiState.update { it.copy(selectedLogEntry = entry) } }

  fun selectPanelLayout(displayMode: InspectorDisplayMode, layoutMode: SplitLayoutMode) {
    val updatedSettings = _uiState.value.settings.copy(inspectorDisplayMode = displayMode)
    repository.saveSettings(updatedSettings)
    _uiState.update {
      it.copy(
        settings = updatedSettings,
        layoutMode = layoutMode,
        isFloatingPanelOpen = if (displayMode == InspectorDisplayMode.FLOAT) true else it.isFloatingPanelOpen,
      )
    }
  }

  fun commitSplitRatio(ratio: Float) {
    val clamped = ratio.coerceIn(AppConfig.MIN_SPLIT_RATIO, AppConfig.MAX_SPLIT_RATIO)
    repository.saveSplitRatio(clamped)
    if (_uiState.value.splitRatio != clamped) {
      _uiState.update { it.copy(splitRatio = clamped) }
    }
  }

  fun toggleInspectorDisplayMode() {
    val current = _uiState.value.settings.inspectorDisplayMode
    setInspectorDisplayMode(
      if (current == InspectorDisplayMode.SPLIT) InspectorDisplayMode.FLOAT else InspectorDisplayMode.SPLIT,
    )
  }

  fun setInspectorDisplayMode(mode: InspectorDisplayMode) {
    updateSettings(_uiState.value.settings.copy(inspectorDisplayMode = mode))
  }

  fun setFloatingPanelOpen(open: Boolean) { _uiState.update { it.copy(isFloatingPanelOpen = open) } }

  fun setSettingsOpen(open: Boolean) { _uiState.update { it.copy(isSettingsOpen = open) } }

  fun updateSettings(settings: BrowserSettings) {
    repository.saveSettings(settings)
    _uiState.update { current ->
      val modeChanged = current.settings.inspectorDisplayMode != settings.inspectorDisplayMode
      val trimmedLogs =
        if (current.logs.size > settings.maxLogEntries) current.logs.takeLast(settings.maxLogEntries) else current.logs
      current.copy(
        settings = settings,
        logs = trimmedLogs,
        isFloatingPanelOpen = if (modeChanged) true else current.isFloatingPanelOpen,
      )
    }
  }

  fun removeRecentUrl(url: String) {
    val updated = _uiState.value.recentUrls.filterNot { it == url }
    repository.saveRecentUrls(updated)
    _uiState.update { it.copy(recentUrls = updated) }
  }

  fun clearRecentUrls(message: String? = null) {
    repository.saveRecentUrls(emptyList())
    _uiState.update { it.copy(recentUrls = emptyList(), statusMessage = message) }
  }

  fun clearWebViewCache(message: String) {
    viewModelScope.launch { _webCommands.emit(WebViewCommand.ClearCache) }
    _uiState.update { it.copy(statusMessage = message) }
  }

  // --- Inspector Tabs ---

  fun selectInspectorModule(moduleId: InspectorModuleId) {
    _uiState.update { it.copy(activeModuleId = moduleId) }
    if (_uiState.value.activeUrl != null) {
      when (moduleId) {
        InspectorModuleId.STORAGE -> refreshStorage()
        InspectorModuleId.ELEMENTS -> refreshElements()
        else -> Unit
      }
    }
  }

  // --- Storage & Cookies Module ---

  fun selectStorageType(type: StorageType) {
    _uiState.update { it.copy(activeStorageType = type) }
    refreshStorage()
  }

  fun onStorageSearchChanged(query: String) {
    _uiState.update { it.copy(storageSearchQuery = query) }
  }

  fun refreshStorage() {
    if (_uiState.value.activeUrl == null) return
    _uiState.update { it.copy(storageSnapshot = it.storageSnapshot.copy(isLoading = true)) }
    viewModelScope.launch { _webCommands.emit(WebViewCommand.RefreshStorage) }
  }

  fun onStorageSnapshot(snapshot: StorageSnapshot) {
    _uiState.update { it.copy(storageSnapshot = DebuggerStateOps.mergeStorageSnapshot(it.storageSnapshot, snapshot)) }
  }

  fun onIndexedDbResult(result: com.example.modules.storage.IndexedDbBridge.ParsedResult) {
    _uiState.update { it.copy(storageSnapshot = DebuggerStateOps.applyIndexedDbResult(it.storageSnapshot, result)) }
  }

  fun clearIndexedDbStore(dbName: String, storeName: String, message: String) {
    _uiState.update { it.copy(storageSnapshot = it.storageSnapshot.copy(isLoading = true), statusMessage = message) }
    viewModelScope.launch { _webCommands.emit(WebViewCommand.ClearIndexedDbStore(dbName, storeName)) }
  }

  fun deleteIndexedDb(dbName: String, message: String) {
    _uiState.update { it.copy(storageSnapshot = it.storageSnapshot.copy(isLoading = true), statusMessage = message) }
    viewModelScope.launch { _webCommands.emit(WebViewCommand.DeleteIndexedDb(dbName)) }
  }

  fun openAddStorageItem() {
    val type = _uiState.value.activeStorageType
    _uiState.update { it.copy(storageEditorState = StorageEditorState(type = type, originalKey = null, key = "", value = "")) }
  }

  fun openEditStorageItem(item: StorageItem) {
    val type = _uiState.value.activeStorageType
    _uiState.update { it.copy(storageEditorState = StorageEditorState(type = type, originalKey = item.key, key = item.key, value = item.value)) }
  }

  fun dismissStorageEditor() { _uiState.update { it.copy(storageEditorState = null) } }

  fun saveStorageItem(key: String, value: String, message: String) {
    val editor = _uiState.value.storageEditorState ?: return
    _uiState.update { it.copy(storageEditorState = null, storageSnapshot = it.storageSnapshot.copy(isLoading = true), statusMessage = message) }
    viewModelScope.launch { _webCommands.emit(WebViewCommand.SetStorageItem(editor.type, editor.originalKey, key, value)) }
  }

  fun deleteStorageItem(item: StorageItem, message: String) {
    val type = _uiState.value.activeStorageType
    _uiState.update { it.copy(storageEditorState = null, storageSnapshot = it.storageSnapshot.copy(isLoading = true), statusMessage = message) }
    viewModelScope.launch { _webCommands.emit(WebViewCommand.RemoveStorageItem(type, item.key)) }
  }

  fun clearActiveStorage(message: String) {
    val type = _uiState.value.activeStorageType
    _uiState.update { it.copy(storageSnapshot = it.storageSnapshot.copy(isLoading = true), statusMessage = message) }
    viewModelScope.launch { _webCommands.emit(WebViewCommand.ClearStorage(type)) }
  }

  // --- Network Inspector Module ---

  fun onNetworkEvent(entry: NetworkRequestEntry) {
    if (_uiState.value.isNetworkPaused) return
    val identified = entry.copy(id = networkIdCounter.getAndIncrement())
    _uiState.update { current ->
      val limit = AppConfig.DEFAULT_MAX_NETWORK_ENTRIES
      val nextRequests =
        ArrayList<NetworkRequestEntry>(minOf(current.networkRequests.size + 1, limit)).apply {
          add(identified)
          val copyCount = minOf(current.networkRequests.size, limit - 1)
          for (i in 0 until copyCount) add(current.networkRequests[i])
        }
      current.copy(networkRequests = nextRequests)
    }
  }

  fun selectNetworkFilter(filter: NetworkFilter) { _uiState.update { it.copy(activeNetworkFilter = filter) } }
  fun onNetworkSearchChanged(query: String) { _uiState.update { it.copy(networkSearchQuery = query) } }
  fun resetNetworkFilters() { _uiState.update { it.copy(activeNetworkFilter = NetworkFilter.ALL, networkSearchQuery = "") } }
  fun toggleNetworkPause() { _uiState.update { it.copy(isNetworkPaused = !it.isNetworkPaused) } }
  fun clearNetworkRequests() { _uiState.update { it.copy(networkRequests = emptyList(), selectedNetworkEntry = null) } }
  fun selectNetworkEntry(entry: NetworkRequestEntry?) { _uiState.update { it.copy(selectedNetworkEntry = entry) } }

  // --- Elements & Viewport Inspector Module ---

  fun selectElementsTab(tab: ElementsSubTab) { _uiState.update { it.copy(activeElementsTab = tab) } }
  fun onElementsSearchChanged(query: String) { _uiState.update { it.copy(elementsSearchQuery = query) } }
  fun selectHtmlSlice(mode: HtmlSliceMode) { _uiState.update { it.copy(htmlSliceMode = mode) } }

  fun selectViewportPreset(preset: ViewportPreset) {
    _uiState.update { it.copy(viewportPreset = preset) }
    if (_uiState.value.activeUrl != null) {
      viewModelScope.launch {
        // Wait briefly for WebView layout pass so window.innerWidth reflects the new frame
        delay(120L)
        refreshElements()
      }
    }
  }

  fun toggleElementOutlines(enabledMsg: String, disabledMsg: String) {
    val next = !_uiState.value.elementOutlinesEnabled
    _uiState.update { it.copy(elementOutlinesEnabled = next, statusMessage = if (next) enabledMsg else disabledMsg) }
    viewModelScope.launch { _webCommands.emit(WebViewCommand.SetElementOutlines(next)) }
  }

  fun refreshElements() {
    if (_uiState.value.activeUrl == null) return
    _uiState.update { it.copy(elementsSnapshot = it.elementsSnapshot.copy(isLoading = true)) }
    viewModelScope.launch { _webCommands.emit(WebViewCommand.RefreshElements) }
  }

  fun onElementsSnapshot(snapshot: ElementsSnapshot) { _uiState.update { it.copy(elementsSnapshot = snapshot) } }

  fun toggleElementPicker(enabledMsg: String, disabledMsg: String) {
    val next = !_uiState.value.isElementPickerActive
    _uiState.update { it.copy(isElementPickerActive = next, statusMessage = if (next) enabledMsg else disabledMsg) }
    viewModelScope.launch { _webCommands.emit(WebViewCommand.SetElementPicker(next)) }
  }

  fun onElementPicked(details: SelectedElementDetails) {
    _uiState.update { DebuggerStateOps.onElementPicked(it, details) }
    viewModelScope.launch { _webCommands.emit(WebViewCommand.SetElementPicker(false)) }
  }

  fun onElementUpdated(details: SelectedElementDetails?) { if (details != null) _uiState.update { it.copy(selectedElement = details) } }
  fun onElementRemoved(removed: Boolean, msg: String) {
    if (removed) {
      _uiState.update { it.copy(selectedElement = null, statusMessage = msg) }
      refreshElements()
    }
  }
  fun inspectElementPath(path: String) {
    _uiState.update { it.copy(activeModuleId = InspectorModuleId.ELEMENTS, activeElementsTab = ElementsSubTab.INSPECT) }
    viewModelScope.launch { _webCommands.emit(WebViewCommand.InspectElementPath(path, true)) }
  }
  fun highlightElementPath(path: String) { viewModelScope.launch { _webCommands.emit(WebViewCommand.InspectElementPath(path, true)) } }
  fun onSelectorQueryChanged(q: String) { _uiState.update { it.copy(selectorQueryInput = q) } }
  fun clearSelectorQuery() { _uiState.update { it.copy(selectorQueryInput = "", selectorQueryState = SelectorQueryState()) } }
  fun runSelectorQuery() {
    val q = _uiState.value.selectorQueryInput.trim()
    if (q.isEmpty()) return clearSelectorQuery()
    viewModelScope.launch { _webCommands.emit(WebViewCommand.QueryCssSelector(q)) }
  }
  fun onSelectorQueryResult(result: SelectorQueryState) { _uiState.update { it.copy(selectorQueryState = result) } }
  fun applyElementStyle(path: String, prop: String, value: String, msg: String) {
    _uiState.update { it.copy(statusMessage = msg) }
    viewModelScope.launch { _webCommands.emit(WebViewCommand.SetElementStyle(path, prop, value)) }
  }
  fun applyElementText(path: String, text: String, msg: String) {
    _uiState.update { it.copy(statusMessage = msg) }
    viewModelScope.launch { _webCommands.emit(WebViewCommand.SetElementText(path, text)) }
  }
  fun toggleHideElement(path: String) { viewModelScope.launch { _webCommands.emit(WebViewCommand.ToggleHideElement(path)) } }
  fun removeElement(path: String) { viewModelScope.launch { _webCommands.emit(WebViewCommand.RemoveElement(path)) } }

  // --- JS Console REPL ---

  fun onJsInputChanged(input: String) { _uiState.update { it.copy(jsCommandInput = input) } }
  fun selectJsHistoryCommand(command: String) { _uiState.update { it.copy(jsCommandInput = command) } }

  fun runJsCommand() {
    val code = _uiState.value.jsCommandInput.trim()
    if (code.isEmpty() || _uiState.value.activeUrl == null) return
    val updatedHistory =
      (listOf(code) + _uiState.value.jsCommandHistory.filterNot { it == code }).take(AppConfig.MAX_JS_HISTORY)
    repository.saveJsHistory(updatedHistory)
    onConsoleLog(LogLevel.INFO, "> $code", "repl", 0)
    _uiState.update { it.copy(jsCommandInput = "", jsCommandHistory = updatedHistory) }
    viewModelScope.launch { _webCommands.emit(WebViewCommand.EvaluateJs(code)) }
  }

  fun clearJsHistory(message: String) {
    repository.saveJsHistory(emptyList())
    _uiState.update { it.copy(jsCommandHistory = emptyList(), statusMessage = message) }
  }

  fun showStatusMessage(message: String) { _uiState.update { it.copy(statusMessage = message) } }
  fun consumeStatusMessage() { _uiState.update { it.copy(statusMessage = null) } }
}
