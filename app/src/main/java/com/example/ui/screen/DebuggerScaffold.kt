package com.example.ui.screen

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.config.AppConfig
import com.example.core.model.ConsoleLogEntry
import com.example.core.model.LogLevel
import com.example.core.model.StorageItem
import com.example.core.model.ViewportPreset
import com.example.core.util.LogFormatter
import com.example.modules.network.NetworkDetailSheet
import com.example.modules.network.NetworkHookScript
import com.example.modules.presets.PresetsHomeScreen
import com.example.modules.settings.SettingsSheet
import com.example.modules.storage.StorageItemSheet
import com.example.ui.components.AddressBar
import com.example.ui.components.BrowserStatusStrip
import com.example.ui.components.BrowserToolbar
import com.example.ui.components.LogDetailSheet
import com.example.ui.state.DebuggerViewModel
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets
import com.example.ui.theme.horizontalSafeWindowInsets
import com.example.ui.theme.topBarWindowInsets

@Composable
fun DebuggerScaffold(
  viewModel: DebuggerViewModel,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val dimens = WeDebugStyle.dimens
  val copiedLabel = stringResource(R.string.console_copied)
  val historyClearedLabel = stringResource(R.string.settings_history_cleared)
  val cacheClearedLabel = stringResource(R.string.settings_cache_cleared)
  val hardReloadDoneLabel = stringResource(R.string.hard_reload_done)
  val nothingToReloadLabel = stringResource(R.string.toast_nothing_to_reload)
  val outlinesOnLabel = stringResource(R.string.elements_outlines_on)
  val outlinesOffLabel = stringResource(R.string.elements_outlines_off)
  val levelCounts = remember(uiState.logs) { uiState.logs.groupingBy { it.level }.eachCount() }
  val totalErrorCount = levelCounts[LogLevel.ERROR] ?: 0
  val totalWarnCount = levelCounts[LogLevel.WARN] ?: 0
  val filteredLogs =
    remember(uiState.logs, uiState.selectedLevels, uiState.searchQuery) {
      uiState.filteredLogs
    }

  BackHandler(enabled = !uiState.isOnHomeScreen && !uiState.isSettingsOpen) {
    if (uiState.canGoBack) {
      viewModel.goBack()
    } else {
      viewModel.navigateHome()
    }
  }

  LaunchedEffect(uiState.statusMessage) {
    val msg = uiState.statusMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    viewModel.consumeStatusMessage()
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.windowInsetsPadding(bottomSafeWindowInsets()),
      )
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      val isExpanded = maxWidth >= AppConfig.EXPANDED_BREAKPOINT_DP.dp
      val activeUrl = uiState.activeUrl

      Box(modifier = Modifier.fillMaxSize()) {
        // Home layer
        PresetsHomeScreen(
          addressInput = uiState.addressInput,
          urlInputError = uiState.urlInputError,
          desktopMode = uiState.settings.desktopMode,
          isSettingsOpen = uiState.isSettingsOpen,
          isHomeVisible = activeUrl == null && !uiState.isSettingsOpen,
          recentUrls = uiState.recentUrls,
          onAddressChange = viewModel::onAddressInputChanged,
          onAddressSubmit = viewModel::submitAddressInput,
          onToggleDesktop = viewModel::toggleDesktopMode,
          onOpenSettings = { viewModel.setSettingsOpen(true) },
          onOpenUrl = viewModel::openUrl,
          onRemoveRecent = viewModel::removeRecentUrl,
          onClearRecent = { viewModel.clearRecentUrls(historyClearedLabel) },
          onNothingToReload = { viewModel.showStatusMessage(nothingToReloadLabel) },
          onClearCacheHome = { viewModel.clearWebViewCache(cacheClearedLabel) },
          modifier = Modifier.fillMaxSize(),
        )

        // Session overlay slides up in 250ms ease per Design Spec §1 & §4
        AnimatedVisibility(
          visible = activeUrl != null,
          enter = slideInVertically(animationSpec = tween(250)) { it },
          exit = slideOutVertically(animationSpec = tween(250)) { it },
        ) {
          val sessionUrl = activeUrl ?: return@AnimatedVisibility
          Column(modifier = Modifier.fillMaxSize()) {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              color = MaterialTheme.colorScheme.surface,
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .windowInsetsPadding(topBarWindowInsets()),
              ) {
                AddressBar(
                  value = uiState.addressInput,
                  activeUrl = sessionUrl,
                  loadState = uiState.loadState,
                  isError = uiState.urlInputError,
                  onValueChange = viewModel::onAddressInputChanged,
                  onSubmit = viewModel::submitAddressInput,
                  modifier = Modifier.padding(horizontal = dimens.spaceMD, vertical = 6.dp),
                )
                BrowserToolbar(
                  canGoBack = uiState.canGoBack,
                  canGoForward = uiState.canGoForward,
                  loadState = uiState.loadState,
                  desktopMode = uiState.settings.desktopMode,
                  disableCache = uiState.settings.disableCache,
                  inspectorDisplayMode = uiState.settings.inspectorDisplayMode,
                  layoutMode = uiState.layoutMode,
                  isExpanded = isExpanded,
                  onBack = viewModel::goBack,
                  onForward = viewModel::goForward,
                  onReloadOrStop = viewModel::reloadOrStop,
                  onHardReload = { viewModel.hardReload(hardReloadDoneLabel) },
                  onHome = viewModel::navigateHome,
                  onToggleDesktop = viewModel::toggleDesktopMode,
                  onToggleDisableCache = viewModel::toggleDisableCache,
                  onSelectPanelLayout = viewModel::selectPanelLayout,
                  onOpenSettings = { viewModel.setSettingsOpen(true) },
                  onCopyUrl = {
                    copyTextToClipboard(context, "Page URL", sessionUrl)
                    viewModel.showStatusMessage(copiedLabel)
                  },
                )
                BrowserStatusStrip(
                  errorCount = totalErrorCount,
                  warnCount = totalWarnCount,
                  disableCache = uiState.settings.disableCache,
                  viewportPreset = uiState.viewportPreset,
                  elementOutlinesEnabled = uiState.elementOutlinesEnabled,
                  onBadgeClick = viewModel::openConsoleForLevel,
                  onToggleCache = viewModel::toggleDisableCache,
                  onResetViewport = { viewModel.selectViewportPreset(ViewportPreset.RESPONSIVE) },
                  onToggleOutlines = { viewModel.toggleElementOutlines(outlinesOnLabel, outlinesOffLabel) },
                )
                HorizontalDivider(
                  thickness = dimens.borderThin,
                  color = MaterialTheme.colorScheme.outlineVariant,
                )
              }
            }

            val copyAllHandler = {
              copyTextToClipboard(context, "WeDebug Logs", LogFormatter.formatBatch(filteredLogs))
              viewModel.showStatusMessage(
                context.getString(R.string.console_copied_count, filteredLogs.size),
              )
            }

            DebuggerWorkspace(
              activeUrl = sessionUrl,
              uiState = uiState,
              levelCounts = levelCounts,
              totalErrorCount = totalErrorCount,
              totalWarnCount = totalWarnCount,
              filteredLogs = filteredLogs,
              isExpanded = isExpanded,
              viewModel = viewModel,
              onCopyAll = copyAllHandler,
              modifier = Modifier
                .weight(1f)
                .windowInsetsPadding(horizontalSafeWindowInsets()),
            )
          }
        }

        // Full-page Settings overlay slides up over everything (250ms per §1 & §7)
        AnimatedVisibility(
          visible = uiState.isSettingsOpen,
          enter = slideInVertically(animationSpec = tween(250)) { it },
          exit = slideOutVertically(animationSpec = tween(250)) { it },
        ) {
          SettingsSheet(
            settings = uiState.settings,
            onUpdateSettings = viewModel::updateSettings,
            onClearHistory = { viewModel.clearRecentUrls(historyClearedLabel) },
            onClearCache = { viewModel.clearWebViewCache(cacheClearedLabel) },
            onDismiss = { viewModel.setSettingsOpen(false) },
          )
        }
      }
    }
  }

  val selectedLog = uiState.selectedLogEntry
  if (selectedLog != null) {
    LogDetailSheet(
      entry = selectedLog,
      onCopyMessage = { msg ->
        copyTextToClipboard(context, "Log Message", msg)
        viewModel.showStatusMessage(copiedLabel)
      },
      onCopyFullEntry = { entry: ConsoleLogEntry ->
        copyTextToClipboard(context, "Log Entry", LogFormatter.formatFullEntry(entry))
        viewModel.showStatusMessage(copiedLabel)
      },
      onDismiss = { viewModel.selectLogEntry(null) },
    )
  }

  val selectedNetwork = uiState.selectedNetworkEntry
  if (selectedNetwork != null) {
    NetworkDetailSheet(
      entry = selectedNetwork,
      onCopyUrl = { url ->
        copyTextToClipboard(context, "Request URL", url)
        viewModel.showStatusMessage(copiedLabel)
      },
      onCopySummary = { entry ->
        copyTextToClipboard(context, "Request Summary", NetworkHookScript.formatSummary(entry))
        viewModel.showStatusMessage(copiedLabel)
      },
      onDismiss = { viewModel.selectNetworkEntry(null) },
    )
  }

  val storageEditor = uiState.storageEditorState
  if (storageEditor != null) {
    StorageItemSheet(
      editor = storageEditor,
      onSave = { key, value ->
        viewModel.saveStorageItem(
          key = key,
          value = value,
          message = context.getString(R.string.storage_saved, storageEditor.type.label),
        )
      },
      onDelete = {
        val original = storageEditor.originalKey ?: return@StorageItemSheet
        viewModel.deleteStorageItem(
          item = StorageItem(key = original, value = storageEditor.value),
          message = context.getString(R.string.storage_deleted, storageEditor.type.label),
        )
      },
      onCopyValue = { value ->
        copyTextToClipboard(context, "Storage Value", value)
        viewModel.showStatusMessage(copiedLabel)
      },
      onDismiss = viewModel::dismissStorageEditor,
    )
  }
}

private fun copyTextToClipboard(context: Context, label: String, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}
