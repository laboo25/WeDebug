package com.example.ui.state

import com.example.core.config.AppConfig
import com.example.core.model.DebuggerUiState
import com.example.core.model.ElementsSnapshot
import com.example.core.model.InspectorDisplayMode
import com.example.core.model.InspectorModuleId
import com.example.core.model.LogLevel
import com.example.core.model.PageLoadState
import com.example.core.model.SplitLayoutMode
import com.example.core.model.StorageSnapshot

/**
 * Pure state-transition helpers kept outside DebuggerViewModel to keep files concise and modular.
 */
internal object DebuggerStateOps {
  fun resetForHome(state: DebuggerUiState): DebuggerUiState =
    state.copy(
      activeUrl = null,
      addressInput = "",
      pageTitle = "",
      loadState = PageLoadState.Idle,
      canGoBack = false,
      canGoForward = false,
      urlInputError = false,
      selectedLogEntry = null,
      selectedNetworkEntry = null,
      storageEditorState = null,
      storageSnapshot = StorageSnapshot(),
      elementsSnapshot = ElementsSnapshot(),
      selectedElement = null,
      isElementPickerActive = false,
      selectorQueryInput = "",
      selectorQueryState = com.example.core.model.SelectorQueryState(),
    )

  fun resetForReload(state: DebuggerUiState): DebuggerUiState =
    state.copy(
      logs = emptyList(),
      networkRequests = emptyList(),
      bufferedWhilePaused = 0,
      selectedLogEntry = null,
      selectedNetworkEntry = null,
      selectedElement = null,
      selectorQueryState = com.example.core.model.SelectorQueryState(),
    )

  fun openConsoleForLevel(current: DebuggerUiState, level: LogLevel): DebuggerUiState {
    val isFloat = current.settings.inspectorDisplayMode == InspectorDisplayMode.FLOAT
    val isHidden = if (isFloat) !current.isFloatingPanelOpen else current.layoutMode == SplitLayoutMode.WEB_ONLY
    val nextLayout = if (!isFloat && current.layoutMode == SplitLayoutMode.WEB_ONLY) SplitLayoutMode.SPLIT else current.layoutMode
    val nextFilter = if (current.selectedLevels == setOf(level) && !isHidden) emptySet() else setOf(level)
    return current.copy(
      activeModuleId = InspectorModuleId.CONSOLE,
      layoutMode = nextLayout,
      isFloatingPanelOpen = if (isFloat) true else current.isFloatingPanelOpen,
      selectedLevels = nextFilter,
    )
  }

  fun onElementPicked(state: DebuggerUiState, details: com.example.core.model.SelectedElementDetails?): DebuggerUiState =
    if (details == null) state
    else state.copy(
      selectedElement = details,
      isElementPickerActive = false,
      activeModuleId = InspectorModuleId.ELEMENTS,
      activeElementsTab = com.example.core.model.ElementsSubTab.INSPECT,
    )

  fun mergeStorageSnapshot(current: StorageSnapshot, incoming: StorageSnapshot): StorageSnapshot =
    incoming.copy(
      indexedDbs = current.indexedDbs,
      indexedDbSupported = current.indexedDbSupported,
      indexedDbError = current.indexedDbError,
    )

  fun applyIndexedDbResult(
    current: StorageSnapshot,
    result: com.example.modules.storage.IndexedDbBridge.ParsedResult,
  ): StorageSnapshot =
    current.copy(
      indexedDbs = result.databases,
      indexedDbSupported = result.supported,
      indexedDbError = result.error,
      isLoading = false,
    )

  fun clampedSplitRatio(current: Float, deltaFraction: Float): Float =
    (current + deltaFraction).coerceIn(AppConfig.MIN_SPLIT_RATIO, AppConfig.MAX_SPLIT_RATIO)
}
