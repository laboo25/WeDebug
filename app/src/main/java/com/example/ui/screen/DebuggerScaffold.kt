package com.example.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.config.AppConfig
import com.example.core.model.LogLevel
import com.example.core.model.ViewportPreset
import com.example.core.util.LogFormatter
import com.example.ui.components.AddressBar
import com.example.ui.components.BrowserStatusStrip
import com.example.ui.components.BrowserToolbar
import com.example.ui.state.DebuggerViewModel
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets
import com.example.ui.theme.horizontalSafeWindowInsets
import com.example.ui.theme.topBarWindowInsets
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Immutable
private data class ScaffoldChromeSlice(
  val activeUrl: String?,
  val canGoBack: Boolean,
  val isBackHandlerEnabled: Boolean,
  val statusMessage: String?,
)

@Composable
fun DebuggerScaffold(
  viewModel: DebuggerViewModel,
  modifier: Modifier = Modifier,
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val overlayEasing = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
  var lastSessionUrl by remember { mutableStateOf<String?>(null) }

  val chromeFlow = remember(viewModel) {
    viewModel.uiState
      .map {
        ScaffoldChromeSlice(
          activeUrl = it.activeUrl,
          canGoBack = it.canGoBack,
          isBackHandlerEnabled = !it.isOnHomeScreen && !it.isSettingsOpen && !it.isLocalCodeEditorOpen,
          statusMessage = it.statusMessage,
        )
      }
      .distinctUntilChanged()
  }
  val chrome by chromeFlow.collectAsStateWithLifecycle(
    initialValue = viewModel.uiState.value.let {
      ScaffoldChromeSlice(
        activeUrl = it.activeUrl,
        canGoBack = it.canGoBack,
        isBackHandlerEnabled = !it.isOnHomeScreen && !it.isSettingsOpen && !it.isLocalCodeEditorOpen,
        statusMessage = it.statusMessage,
      )
    },
  )

  if (chrome.activeUrl != null) {
    lastSessionUrl = chrome.activeUrl
  }

  BackHandler(enabled = chrome.isBackHandlerEnabled) {
    if (chrome.canGoBack) {
      viewModel.goBack()
    } else {
      viewModel.navigateHome()
    }
  }

  LaunchedEffect(chrome.statusMessage) {
    val msg = chrome.statusMessage ?: return@LaunchedEffect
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

      Box(modifier = Modifier.fillMaxSize()) {
        HomeLayerHost(
          viewModel = viewModel,
          modifier = Modifier.fillMaxSize(),
        )

        SessionLayerHost(
          isVisible = chrome.activeUrl != null,
          sessionUrl = lastSessionUrl,
          isExpanded = isExpanded,
          overlayEasing = overlayEasing,
          viewModel = viewModel,
        )

        SettingsOverlayHost(
          viewModel = viewModel,
          overlayEasing = overlayEasing,
        )

        LocalCodeOverlayHost(
          viewModel = viewModel,
          overlayEasing = overlayEasing,
        )
      }
    }
  }

  DetailSheetsHost(viewModel = viewModel)
}

/** Isolated active browser + inspector session layer so bursts never recompose sibling overlays. */
@Composable
private fun SessionLayerHost(
  isVisible: Boolean,
  sessionUrl: String?,
  isExpanded: Boolean,
  overlayEasing: Easing,
  viewModel: DebuggerViewModel,
) {
  AnimatedVisibility(
    visible = isVisible,
    enter = slideInVertically(
      animationSpec = tween(durationMillis = 340, easing = overlayEasing),
    ) { it / 4 } + fadeIn(animationSpec = tween(durationMillis = 240)),
    exit = slideOutVertically(
      animationSpec = tween(durationMillis = 240, easing = overlayEasing),
    ) { it / 4 } + fadeOut(animationSpec = tween(durationMillis = 190)),
  ) {
    val activeSessionUrl = sessionUrl ?: return@AnimatedVisibility
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val dimens = WeDebugStyle.dimens
    val chromeDismissInteraction = remember { MutableInteractionSource() }
    val copiedLabel = stringResource(R.string.console_copied)
    val hardReloadDoneLabel = stringResource(R.string.hard_reload_done)
    val outlinesOnLabel = stringResource(R.string.elements_outlines_on)
    val outlinesOffLabel = stringResource(R.string.elements_outlines_off)

    val levelCounts = remember(uiState.logs) { uiState.logs.groupingBy { it.level }.eachCount() }
    val totalErrorCount = levelCounts[LogLevel.ERROR] ?: 0
    val totalWarnCount = levelCounts[LogLevel.WARN] ?: 0
    val filteredLogs =
      remember(uiState.logs, uiState.selectedLevels, uiState.searchQuery) {
        uiState.filteredLogs
      }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .clickable(
          interactionSource = chromeDismissInteraction,
          indication = null,
        ) { focusManager.clearFocus() },
    ) {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(topBarWindowInsets())
            .windowInsetsPadding(horizontalSafeWindowInsets()),
        ) {
          AddressBar(
            value = uiState.addressInput,
            activeUrl = activeSessionUrl,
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
            onBack = {
              focusManager.clearFocus()
              viewModel.goBack()
            },
            onForward = {
              focusManager.clearFocus()
              viewModel.goForward()
            },
            onReloadOrStop = {
              focusManager.clearFocus()
              viewModel.reloadOrStop()
            },
            onHardReload = {
              focusManager.clearFocus()
              viewModel.hardReload(hardReloadDoneLabel)
            },
            onHome = {
              focusManager.clearFocus()
              viewModel.navigateHome()
            },
            onToggleDesktop = {
              focusManager.clearFocus()
              viewModel.toggleDesktopMode()
            },
            onToggleDisableCache = {
              focusManager.clearFocus()
              viewModel.toggleDisableCache()
            },
            onSelectPanelLayout = { displayMode, layoutMode ->
              focusManager.clearFocus()
              viewModel.selectPanelLayout(displayMode, layoutMode)
            },
            onOpenSettings = {
              focusManager.clearFocus()
              viewModel.setSettingsOpen(true)
            },
            onCopyUrl = {
              focusManager.clearFocus()
              copyTextToClipboard(context, "Page URL", activeSessionUrl)
              viewModel.showStatusMessage(copiedLabel)
            },
          )
          BrowserStatusStrip(
            errorCount = totalErrorCount,
            warnCount = totalWarnCount,
            disableCache = uiState.settings.disableCache,
            viewportPreset = uiState.viewportPreset,
            elementOutlinesEnabled = uiState.elementOutlinesEnabled,
            onBadgeClick = {
              focusManager.clearFocus()
              viewModel.openConsoleForLevel(it)
            },
            onToggleCache = {
              focusManager.clearFocus()
              viewModel.toggleDisableCache()
            },
            onResetViewport = {
              focusManager.clearFocus()
              viewModel.selectViewportPreset(ViewportPreset.RESPONSIVE)
            },
            onToggleOutlines = {
              focusManager.clearFocus()
              viewModel.toggleElementOutlines(outlinesOnLabel, outlinesOffLabel)
            },
            isLocalCodeSession = activeSessionUrl == AppConfig.LOCAL_CODE_URL,
            onEditLocalCode = {
              focusManager.clearFocus()
              viewModel.localCode.openEditor()
            },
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
        activeUrl = activeSessionUrl,
        uiState = uiState,
        levelCounts = levelCounts,
        totalErrorCount = totalErrorCount,
        totalWarnCount = totalWarnCount,
        filteredLogs = filteredLogs,
        isExpanded = isExpanded,
        viewModel = viewModel,
        onCopyAll = copyAllHandler,
        onDismissUrlFocus = { focusManager.clearFocus() },
        modifier = Modifier
          .weight(1f)
          .windowInsetsPadding(horizontalSafeWindowInsets()),
      )
    }
  }
}
