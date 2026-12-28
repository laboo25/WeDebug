package com.example.ui.screen

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.model.BrowserSettings
import com.example.core.model.CodeTab
import com.example.core.model.ConsoleLogEntry
import com.example.core.model.LocalCodeBundle
import com.example.core.model.NetworkRequestEntry
import com.example.core.model.StorageEditorState
import com.example.core.model.StorageItem
import com.example.core.util.LogFormatter
import com.example.modules.localcode.LocalCodeEditorOverlay
import com.example.modules.network.NetworkDetailSheet
import com.example.modules.network.NetworkHookScript
import com.example.modules.presets.PresetsHomeScreen
import com.example.modules.settings.SettingsSheet
import com.example.modules.storage.StorageItemSheet
import com.example.ui.components.LogDetailSheet
import com.example.ui.state.DebuggerViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Immutable
private data class HomeSlice(
  val addressInput: String,
  val urlInputError: Boolean,
  val desktopMode: Boolean,
  val isSettingsOpen: Boolean,
  val isHomeVisible: Boolean,
  val recentUrls: List<String>,
)

@Immutable
private data class SettingsSlice(
  val isOpen: Boolean,
  val settings: BrowserSettings,
)

@Immutable
private data class LocalCodeSlice(
  val isOpen: Boolean,
  val bundle: LocalCodeBundle,
  val activeTab: CodeTab,
)

@Immutable
private data class DetailSheetsSlice(
  val selectedLog: ConsoleLogEntry?,
  val selectedNetwork: NetworkRequestEntry?,
  val storageEditor: StorageEditorState?,
)

/** Isolated Home layer subscribing only to Home-relevant state slices. */
@Composable
internal fun HomeLayerHost(
  viewModel: DebuggerViewModel,
  modifier: Modifier = Modifier,
) {
  val historyClearedLabel = stringResource(R.string.settings_history_cleared)
  val cacheClearedLabel = stringResource(R.string.settings_cache_cleared)
  val nothingToReloadLabel = stringResource(R.string.toast_nothing_to_reload)
  val sliceFlow = remember(viewModel) {
    viewModel.uiState
      .map {
        HomeSlice(
          addressInput = it.addressInput,
          urlInputError = it.urlInputError,
          desktopMode = it.settings.desktopMode,
          isSettingsOpen = it.isSettingsOpen,
          isHomeVisible = it.isOnHomeScreen && !it.isSettingsOpen && !it.isLocalCodeEditorOpen,
          recentUrls = it.recentUrls,
        )
      }
      .distinctUntilChanged()
  }
  val slice by sliceFlow.collectAsStateWithLifecycle(
    initialValue = viewModel.uiState.value.let {
      HomeSlice(
        addressInput = it.addressInput,
        urlInputError = it.urlInputError,
        desktopMode = it.settings.desktopMode,
        isSettingsOpen = it.isSettingsOpen,
        isHomeVisible = it.isOnHomeScreen && !it.isSettingsOpen && !it.isLocalCodeEditorOpen,
        recentUrls = it.recentUrls,
      )
    },
  )

  PresetsHomeScreen(
    addressInput = slice.addressInput,
    urlInputError = slice.urlInputError,
    desktopMode = slice.desktopMode,
    isSettingsOpen = slice.isSettingsOpen,
    isHomeVisible = slice.isHomeVisible,
    recentUrls = slice.recentUrls,
    onAddressChange = viewModel::onAddressInputChanged,
    onAddressSubmit = viewModel::submitAddressInput,
    onToggleDesktop = viewModel::toggleDesktopMode,
    onOpenSettings = { viewModel.setSettingsOpen(true) },
    onOpenUrl = viewModel::openUrl,
    onOpenLocalCodeEditor = viewModel.localCode::openEditor,
    onRemoveRecent = viewModel::removeRecentUrl,
    onClearRecent = { viewModel.clearRecentUrls(historyClearedLabel) },
    onNothingToReload = { viewModel.showStatusMessage(nothingToReloadLabel) },
    onClearCacheHome = { viewModel.clearWebViewCache(cacheClearedLabel) },
    modifier = modifier,
  )
}

/** Isolated Settings overlay subscribing only to settings open state and BrowserSettings. */
@Composable
internal fun SettingsOverlayHost(
  viewModel: DebuggerViewModel,
  overlayEasing: Easing,
) {
  val historyClearedLabel = stringResource(R.string.settings_history_cleared)
  val cacheClearedLabel = stringResource(R.string.settings_cache_cleared)
  val sliceFlow = remember(viewModel) {
    viewModel.uiState
      .map { SettingsSlice(isOpen = it.isSettingsOpen, settings = it.settings) }
      .distinctUntilChanged()
  }
  val slice by sliceFlow.collectAsStateWithLifecycle(
    initialValue = viewModel.uiState.value.let {
      SettingsSlice(isOpen = it.isSettingsOpen, settings = it.settings)
    },
  )

  AnimatedVisibility(
    visible = slice.isOpen,
    enter = slideInVertically(
      animationSpec = tween(durationMillis = 320, easing = overlayEasing),
    ) { it / 4 } + fadeIn(animationSpec = tween(durationMillis = 220)),
    exit = slideOutVertically(
      animationSpec = tween(durationMillis = 220, easing = overlayEasing),
    ) { it / 4 } + fadeOut(animationSpec = tween(durationMillis = 180)),
  ) {
    SettingsSheet(
      settings = slice.settings,
      onUpdateSettings = viewModel::updateSettings,
      onClearHistory = { viewModel.clearRecentUrls(historyClearedLabel) },
      onClearCache = { viewModel.clearWebViewCache(cacheClearedLabel) },
      onDismiss = { viewModel.setSettingsOpen(false) },
    )
  }
}

/** Isolated Local HTML/CSS/JS editor overlay subscribing only to editor state slices. */
@Composable
internal fun LocalCodeOverlayHost(
  viewModel: DebuggerViewModel,
  overlayEasing: Easing,
) {
  val context = LocalContext.current
  val importFailedLabel = stringResource(R.string.local_code_import_failed)
  val resetDoneLabel = stringResource(R.string.local_code_reset_done)
  val sliceFlow = remember(viewModel) {
    viewModel.uiState
      .map {
        LocalCodeSlice(
          isOpen = it.isLocalCodeEditorOpen,
          bundle = it.localCodeBundle,
          activeTab = it.activeCodeTab,
        )
      }
      .distinctUntilChanged()
  }
  val slice by sliceFlow.collectAsStateWithLifecycle(
    initialValue = viewModel.uiState.value.let {
      LocalCodeSlice(
        isOpen = it.isLocalCodeEditorOpen,
        bundle = it.localCodeBundle,
        activeTab = it.activeCodeTab,
      )
    },
  )

  AnimatedVisibility(
    visible = slice.isOpen,
    enter = slideInVertically(
      animationSpec = tween(durationMillis = 320, easing = overlayEasing),
    ) { it / 4 } + fadeIn(animationSpec = tween(durationMillis = 220)),
    exit = slideOutVertically(
      animationSpec = tween(durationMillis = 220, easing = overlayEasing),
    ) { it / 4 } + fadeOut(animationSpec = tween(durationMillis = 180)),
  ) {
    LocalCodeEditorOverlay(
      bundle = slice.bundle,
      activeTab = slice.activeTab,
      onSelectTab = viewModel.localCode::selectTab,
      onUpdateCode = viewModel.localCode::updateCode,
      onImportFile = { fileName, content ->
        viewModel.localCode.importFile(
          fileName = fileName,
          content = content,
          importedMessage = context.getString(R.string.local_code_imported, fileName),
        )
      },
      onImportFailed = { viewModel.showStatusMessage(importFailedLabel) },
      onResetTemplate = { viewModel.localCode.resetTemplate(resetDoneLabel) },
      onRun = viewModel.localCode::run,
      onDismiss = viewModel.localCode::closeEditor,
    )
  }
}

/** Isolated modal detail sheets host subscribing only to active sheet selection slices. */
@Composable
internal fun DetailSheetsHost(viewModel: DebuggerViewModel) {
  val context = LocalContext.current
  val copiedLabel = stringResource(R.string.console_copied)
  val sliceFlow = remember(viewModel) {
    viewModel.uiState
      .map {
        DetailSheetsSlice(
          selectedLog = it.selectedLogEntry,
          selectedNetwork = it.selectedNetworkEntry,
          storageEditor = it.storageEditorState,
        )
      }
      .distinctUntilChanged()
  }
  val slice by sliceFlow.collectAsStateWithLifecycle(
    initialValue = viewModel.uiState.value.let {
      DetailSheetsSlice(
        selectedLog = it.selectedLogEntry,
        selectedNetwork = it.selectedNetworkEntry,
        storageEditor = it.storageEditorState,
      )
    },
  )

  slice.selectedLog?.let { selectedLog ->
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

  slice.selectedNetwork?.let { selectedNetwork ->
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

  slice.storageEditor?.let { storageEditor ->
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

internal fun copyTextToClipboard(context: Context, label: String, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}
