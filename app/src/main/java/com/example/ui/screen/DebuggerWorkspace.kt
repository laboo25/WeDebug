package com.example.ui.screen

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.R
import com.example.core.model.ConsoleLogEntry
import com.example.core.model.DebuggerUiState
import com.example.core.model.InspectorDisplayMode
import com.example.core.model.InspectorModuleId
import com.example.core.model.LogLevel
import com.example.core.model.SplitLayoutMode
import com.example.modules.browser.BrowserPane
import com.example.modules.console.ConsoleModule
import com.example.modules.elements.ElementsModule
import com.example.modules.network.NetworkModule
import com.example.modules.storage.StorageModule
import com.example.ui.components.FloatingInspectorOverlay
import com.example.ui.components.InspectorModuleTabs
import com.example.ui.state.DebuggerViewModel
import com.example.ui.theme.WeDebugStyle

/**
 * Adaptive browser + inspector workspace supporting both Split Screen (vertical/horizontal)
 * and draggable/resizable Float overlay while preserving the live WebView instance across modes.
 */
@Composable
fun DebuggerWorkspace(
  activeUrl: String,
  uiState: DebuggerUiState,
  levelCounts: Map<LogLevel, Int>,
  totalErrorCount: Int,
  totalWarnCount: Int,
  filteredLogs: List<ConsoleLogEntry>,
  isExpanded: Boolean,
  viewModel: DebuggerViewModel,
  onCopyAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val density = LocalDensity.current
  val context = LocalContext.current
  val dragDesc = stringResource(R.string.cd_drag_divider)
  val replHistoryClearedLabel = stringResource(R.string.repl_history_cleared)
  val copiedLabel = stringResource(R.string.console_copied)
  val outlinesOnLabel = stringResource(R.string.elements_outlines_on)
  val outlinesOffLabel = stringResource(R.string.elements_outlines_off)
  val pickerOnLabel = stringResource(R.string.elements_picker_on)
  val pickerOffLabel = stringResource(R.string.elements_picker_off)
  val cssAppliedLabel = stringResource(R.string.elements_css_applied)
  val textAppliedLabel = stringResource(R.string.elements_text_applied)
  val elementRemovedLabel = stringResource(R.string.elements_removed)

  val totalNetworkErrorCount =
    remember(uiState.networkRequests) { uiState.networkRequests.count { it.isFailed } }
  val filteredNetworkRequests =
    remember(uiState.networkRequests, uiState.activeNetworkFilter, uiState.networkSearchQuery) {
      uiState.filteredNetworkRequests
    }

  val latestActiveUrl = rememberUpdatedState(activeUrl)
  val latestUiState = rememberUpdatedState(uiState)

  // Preserve the live WebView node when toggling between Split Screen and Float mode
  val webContent = remember {
    movableContentOf { mod: Modifier ->
      val currentState = latestUiState.value
      BrowserPane(
        activeUrl = latestActiveUrl.value,
        settings = currentState.settings,
        viewportPreset = currentState.viewportPreset,
        elementOutlinesEnabled = currentState.elementOutlinesEnabled,
        loadState = currentState.loadState,
        commands = viewModel.webCommands,
        onConsoleLog = viewModel::onConsoleLog,
        onNetworkEvent = viewModel::onNetworkEvent,
        onPageStarted = viewModel::onPageStarted,
        onPageFinished = viewModel::onPageFinished,
        onPageError = viewModel::onPageError,
        onProgressChanged = viewModel::onProgressChanged,
        onTitleChanged = viewModel::onTitleChanged,
        onStorageSnapshot = viewModel::onStorageSnapshot,
        onIndexedDbResult = viewModel::onIndexedDbResult,
        onElementsSnapshot = viewModel::onElementsSnapshot,
        onElementPicked = viewModel::onElementPicked,
        onElementUpdated = viewModel::onElementUpdated,
        onElementRemoved = { removed -> viewModel.onElementRemoved(removed, elementRemovedLabel) },
        onSelectorQueryResult = viewModel::onSelectorQueryResult,
        onRetry = viewModel::reloadOrStop,
        onBackToPresets = viewModel::navigateHome,
        modifier = mod,
      )
    }
  }

  val consoleContent: @Composable (Modifier) -> Unit = { mod ->
    Column(modifier = mod) {
      InspectorModuleTabs(
        activeModuleId = uiState.activeModuleId,
        consoleCount = uiState.logs.size,
        consoleErrorCount = totalErrorCount,
        networkCount = uiState.networkRequests.size,
        networkErrorCount = totalNetworkErrorCount,
        storageCount = uiState.storageSnapshot.totalCount,
        elementsMetaCount = uiState.elementsSnapshot.metaTags.size,
        outlinesEnabled = uiState.elementOutlinesEnabled,
        onSelectModule = viewModel::selectInspectorModule,
      )
      when (uiState.activeModuleId) {
        InspectorModuleId.CONSOLE -> {
          ConsoleModule(
            logs = uiState.logs,
            filteredLogs = filteredLogs,
            levelCounts = levelCounts,
            searchQuery = uiState.searchQuery,
            selectedLevels = uiState.selectedLevels,
            isPaused = uiState.isConsolePaused,
            bufferedWhilePaused = uiState.bufferedWhilePaused,
            autoScrollEnabled = uiState.settings.autoScrollEnabled,
            preserveLogs = uiState.settings.preserveLogsOnReload,
            jsCommandInput = uiState.jsCommandInput,
            jsCommandHistory = uiState.jsCommandHistory,
            javascriptEnabled = uiState.settings.javascriptEnabled,
            onSearchChange = viewModel::onSearchQueryChanged,
            onToggleLevel = viewModel::toggleLevelFilter,
            onClearLevels = viewModel::clearLevelFilters,
            onResetFilters = viewModel::resetConsoleFilters,
            onTogglePause = viewModel::toggleConsolePause,
            onToggleAutoScroll = viewModel::toggleAutoScroll,
            onCopyAll = onCopyAll,
            onClearLogs = viewModel::clearLogs,
            onSelectLog = viewModel::selectLogEntry,
            onJsInputChange = viewModel::onJsInputChanged,
            onRunJs = viewModel::runJsCommand,
            onSelectJsHistory = viewModel::selectJsHistoryCommand,
            onClearJsHistory = { viewModel.clearJsHistory(replHistoryClearedLabel) },
            modifier = Modifier.weight(1f),
          )
        }
        InspectorModuleId.NETWORK -> {
          NetworkModule(
            requests = uiState.networkRequests,
            filteredRequests = filteredNetworkRequests,
            errorCount = totalNetworkErrorCount,
            activeFilter = uiState.activeNetworkFilter,
            searchQuery = uiState.networkSearchQuery,
            isPaused = uiState.isNetworkPaused,
            onSelectFilter = viewModel::selectNetworkFilter,
            onSearchChange = viewModel::onNetworkSearchChanged,
            onResetFilters = viewModel::resetNetworkFilters,
            onTogglePause = viewModel::toggleNetworkPause,
            onClear = viewModel::clearNetworkRequests,
            onSelectEntry = viewModel::selectNetworkEntry,
            modifier = Modifier.weight(1f),
          )
        }
        InspectorModuleId.STORAGE -> {
          val activeType = uiState.activeStorageType
          StorageModule(
            snapshot = uiState.storageSnapshot,
            activeType = activeType,
            searchQuery = uiState.storageSearchQuery,
            javascriptEnabled = uiState.settings.javascriptEnabled,
            onSelectType = viewModel::selectStorageType,
            onSearchChange = viewModel::onStorageSearchChanged,
            onRefresh = viewModel::refreshStorage,
            onAddItem = viewModel::openAddStorageItem,
            onEditItem = viewModel::openEditStorageItem,
            onDeleteItem = { item ->
              viewModel.deleteStorageItem(
                item = item,
                message = context.getString(R.string.storage_deleted, activeType.label),
              )
            },
            onClearActiveType = {
              viewModel.clearActiveStorage(
                message = context.getString(R.string.storage_cleared, activeType.label),
              )
            },
            onClearIndexedDbStore = { dbName, storeName ->
              viewModel.clearIndexedDbStore(
                dbName = dbName,
                storeName = storeName,
                message = context.getString(R.string.storage_cleared, storeName),
              )
            },
            onDeleteIndexedDb = { dbName ->
              viewModel.deleteIndexedDb(
                dbName = dbName,
                message = context.getString(R.string.idb_db_deleted, dbName),
              )
            },
            onCopyText = { text ->
              val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
              clipboard?.setPrimaryClip(ClipData.newPlainText("WeDebug Storage", text))
              viewModel.showStatusMessage(copiedLabel)
            },
            modifier = Modifier.weight(1f),
          )
        }
        InspectorModuleId.ELEMENTS -> {
          ElementsModule(
            snapshot = uiState.elementsSnapshot,
            activeTab = uiState.activeElementsTab,
            viewportPreset = uiState.viewportPreset,
            elementOutlinesEnabled = uiState.elementOutlinesEnabled,
            isPickerActive = uiState.isElementPickerActive,
            selectedElement = uiState.selectedElement,
            selectorQuery = uiState.selectorQueryInput,
            selectorQueryState = uiState.selectorQueryState,
            searchQuery = uiState.elementsSearchQuery,
            htmlSliceMode = uiState.htmlSliceMode,
            javascriptEnabled = uiState.settings.javascriptEnabled,
            onSelectTab = viewModel::selectElementsTab,
            onSelectViewport = viewModel::selectViewportPreset,
            onToggleOutlines = { viewModel.toggleElementOutlines(outlinesOnLabel, outlinesOffLabel) },
            onTogglePicker = { viewModel.toggleElementPicker(pickerOnLabel, pickerOffLabel) },
            onSelectorQueryChange = viewModel::onSelectorQueryChanged,
            onRunSelectorQuery = viewModel::runSelectorQuery,
            onClearSelectorQuery = viewModel::clearSelectorQuery,
            onInspectPath = viewModel::inspectElementPath,
            onHighlightPath = viewModel::highlightElementPath,
            onToggleHidePath = viewModel::toggleHideElement,
            onRemovePath = viewModel::removeElement,
            onApplyStyle = { path, prop, value -> viewModel.applyElementStyle(path, prop, value, cssAppliedLabel) },
            onApplyText = { path, text -> viewModel.applyElementText(path, text, textAppliedLabel) },
            onSearchChange = viewModel::onElementsSearchChanged,
            onSelectHtmlSlice = viewModel::selectHtmlSlice,
            onRefresh = viewModel::refreshElements,
            onCopyText = { text ->
              val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
              clipboard?.setPrimaryClip(ClipData.newPlainText("WeDebug Elements", text))
              viewModel.showStatusMessage(copiedLabel)
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  if (uiState.settings.inspectorDisplayMode == InspectorDisplayMode.FLOAT) {
    FloatingInspectorOverlay(
      isPanelOpen = uiState.isFloatingPanelOpen,
      errorCount = totalErrorCount,
      warnCount = totalWarnCount,
      onExpand = { viewModel.setFloatingPanelOpen(true) },
      onMinimize = { viewModel.setFloatingPanelOpen(false) },
      onDockToSplit = { viewModel.setInspectorDisplayMode(InspectorDisplayMode.SPLIT) },
      webContent = webContent,
      inspectorContent = consoleContent,
      modifier = modifier,
    )
    return
  }

  if (isExpanded) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
      val totalPx = with(density) { maxWidth.toPx().coerceAtLeast(1f) }
      Row(modifier = Modifier.fillMaxSize()) {
        webContent(Modifier.weight(uiState.splitRatio).fillMaxHeight())
        Box(
          modifier = Modifier
            .width(dimens.dragHandleThickness)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface)
            .semantics { contentDescription = dragDesc }
            .pointerInput(totalPx) {
              detectDragGestures(
                onDragEnd = { viewModel.persistSplitRatio() },
                onDragCancel = { viewModel.persistSplitRatio() },
              ) { change, dragAmount ->
                change.consume()
                viewModel.updateSplitRatio(dragAmount.x / totalPx)
              }
            }
            .testTag("split_drag_handle_horizontal"),
          contentAlignment = Alignment.Center,
        ) {
          VerticalDivider(thickness = dimens.borderThin, color = MaterialTheme.colorScheme.outlineVariant)
          Box(
            modifier = Modifier
              .width(dimens.dragHandlePillHeight)
              .height(dimens.dragHandlePillWidth)
              .background(MaterialTheme.colorScheme.outline, RoundedCornerShape(dimens.radiusPill)),
          )
        }
        consoleContent(Modifier.weight(1f - uiState.splitRatio).fillMaxHeight())
      }
    }
  } else {
    when (uiState.layoutMode) {
      SplitLayoutMode.WEB_ONLY -> webContent(modifier.fillMaxSize())
      SplitLayoutMode.CONSOLE_ONLY -> consoleContent(modifier.fillMaxSize())
      SplitLayoutMode.SPLIT -> {
        BoxWithConstraints(modifier = modifier.fillMaxSize()) {
          val totalPx = with(density) { maxHeight.toPx().coerceAtLeast(1f) }
          Column(modifier = Modifier.fillMaxSize()) {
            webContent(Modifier.weight(uiState.splitRatio).fillMaxWidth())
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(dimens.dragHandleThickness)
                .background(MaterialTheme.colorScheme.surface)
                .semantics { contentDescription = dragDesc }
                .pointerInput(totalPx) {
                  detectDragGestures(
                    onDragEnd = { viewModel.persistSplitRatio() },
                    onDragCancel = { viewModel.persistSplitRatio() },
                  ) { change, dragAmount ->
                    change.consume()
                    viewModel.updateSplitRatio(dragAmount.y / totalPx)
                  }
                }
                .testTag("split_drag_handle_vertical"),
              contentAlignment = Alignment.Center,
            ) {
              HorizontalDivider(
                thickness = dimens.borderThin,
                color = MaterialTheme.colorScheme.outlineVariant,
              )
              Box(
                modifier = Modifier
                  .width(dimens.dragHandlePillWidth)
                  .height(dimens.dragHandlePillHeight)
                  .background(MaterialTheme.colorScheme.outline, RoundedCornerShape(dimens.radiusPill)),
              )
            }
            consoleContent(Modifier.weight(1f - uiState.splitRatio).fillMaxWidth())
          }
        }
      }
    }
  }
}
