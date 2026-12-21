package com.example.modules.browser

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Build
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.core.config.AppConfig
import com.example.core.model.BrowserSettings
import com.example.core.model.ElementsSnapshot
import com.example.core.model.LogLevel
import com.example.core.model.NetworkRequestEntry
import com.example.core.model.PageLoadState
import com.example.core.model.SelectedElementDetails
import com.example.core.model.SelectorQueryState
import com.example.core.model.StorageSnapshot
import com.example.core.model.StorageType
import com.example.core.model.ViewportPreset
import com.example.core.util.SandboxHtml
import com.example.modules.console.JsReplHelper
import com.example.modules.elements.ElementsDomScript
import com.example.modules.elements.ElementsInspectorScript
import com.example.modules.storage.IndexedDbBridge
import com.example.modules.storage.StorageBridge
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import kotlinx.coroutines.flow.SharedFlow

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserPane(
  activeUrl: String,
  settings: BrowserSettings,
  viewportPreset: ViewportPreset,
  elementOutlinesEnabled: Boolean,
  loadState: PageLoadState,
  commands: SharedFlow<WebViewCommand>,
  onConsoleLog: (LogLevel, String, String, Int) -> Unit,
  onNetworkEvent: (NetworkRequestEntry) -> Unit,
  onPageStarted: (String, Boolean, Boolean) -> Unit,
  onPageFinished: (String, Boolean, Boolean) -> Unit,
  onPageError: (Int, String, String) -> Unit,
  onProgressChanged: (Int) -> Unit,
  onTitleChanged: (String) -> Unit,
  onStorageSnapshot: (StorageSnapshot) -> Unit,
  onIndexedDbResult: (IndexedDbBridge.ParsedResult) -> Unit,
  onElementsSnapshot: (ElementsSnapshot) -> Unit,
  onElementPicked: (SelectedElementDetails) -> Unit,
  onElementUpdated: (SelectedElementDetails?) -> Unit,
  onElementRemoved: (Boolean) -> Unit,
  onSelectorQueryResult: (SelectorQueryState) -> Unit,
  onRetry: () -> Unit,
  onBackToPresets: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val latestActiveUrl by rememberUpdatedState(activeUrl)
  val latestSettings by rememberUpdatedState(settings)
  val latestOutlinesEnabled by rememberUpdatedState(elementOutlinesEnabled)
  val latestOnConsoleLog by rememberUpdatedState(onConsoleLog)
  val latestOnNetworkEvent by rememberUpdatedState(onNetworkEvent)
  val latestOnPageStarted by rememberUpdatedState(onPageStarted)
  val latestOnPageFinished by rememberUpdatedState(onPageFinished)
  val latestOnPageError by rememberUpdatedState(onPageError)
  val latestOnProgress by rememberUpdatedState(onProgressChanged)
  val latestOnTitle by rememberUpdatedState(onTitleChanged)
  val latestOnStorageSnapshot by rememberUpdatedState(onStorageSnapshot)
  val latestOnIndexedDbResult by rememberUpdatedState(onIndexedDbResult)
  val latestOnElementsSnapshot by rememberUpdatedState(onElementsSnapshot)
  val latestOnElementPicked by rememberUpdatedState(onElementPicked)
  val latestOnElementUpdated by rememberUpdatedState(onElementUpdated)
  val latestOnElementRemoved by rememberUpdatedState(onElementRemoved)
  val latestOnSelectorQuery by rememberUpdatedState(onSelectorQueryResult)

  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var lastLoadedUrl by remember { mutableStateOf<String?>(null) }
  var lastAppliedSettings by remember { mutableStateOf<BrowserSettings?>(null) }
  var lastAppliedViewport by remember { mutableStateOf<ViewportPreset?>(null) }
  var defaultUserAgent by remember { mutableStateOf("") }
  var pendingHardReloadRestore by remember { mutableStateOf(false) }

  LaunchedEffect(settings.remoteDebuggingEnabled) {
    WebView.setWebContentsDebuggingEnabled(settings.remoteDebuggingEnabled)
  }

  LaunchedEffect(webViewRef, commands) {
    commands.collect { command ->
      val view = webViewRef ?: return@collect
      val currentUrl = latestActiveUrl
      val currentSettings = latestSettings
      when (command) {
        is WebViewCommand.Load -> {
          loadTarget(view, command.url)
          lastLoadedUrl = command.url
        }
        WebViewCommand.Reload -> {
          if (currentUrl == AppConfig.SANDBOX_URL) {
            loadTarget(view, AppConfig.SANDBOX_URL)
          } else {
            view.reload()
          }
        }
        WebViewCommand.HardReload -> {
          view.clearCache(true)
          if (currentUrl == AppConfig.SANDBOX_URL) {
            loadTarget(view, AppConfig.SANDBOX_URL)
          } else {
            pendingHardReloadRestore = true
            view.settings.cacheMode = WebSettings.LOAD_NO_CACHE
            val noCacheHeaders =
              mapOf("Cache-Control" to "no-cache, no-store, must-revalidate", "Pragma" to "no-cache")
            view.loadUrl(view.url ?: currentUrl, noCacheHeaders)
          }
        }
        WebViewCommand.Stop -> {
          pendingHardReloadRestore = false
          view.settings.cacheMode =
            if (currentSettings.disableCache) WebSettings.LOAD_NO_CACHE else WebSettings.LOAD_DEFAULT
          view.stopLoading()
        }
        WebViewCommand.GoBack -> if (view.canGoBack()) view.goBack()
        WebViewCommand.GoForward -> if (view.canGoForward()) view.goForward()
        WebViewCommand.ClearCache -> view.clearCache(true)
        WebViewCommand.RefreshStorage -> {
          StorageBridge.readSnapshot(view, currentUrl, currentSettings.javascriptEnabled) { snapshot ->
            latestOnStorageSnapshot(snapshot)
          }
        }
        is WebViewCommand.SetStorageItem -> {
          StorageBridge.setItem(
            webView = view,
            activeUrl = currentUrl,
            type = command.type,
            originalKey = command.originalKey,
            key = command.key,
            value = command.value,
          ) {
            StorageBridge.readSnapshot(view, currentUrl, latestSettings.javascriptEnabled) { snapshot ->
              latestOnStorageSnapshot(snapshot)
            }
          }
        }
        is WebViewCommand.RemoveStorageItem -> {
          StorageBridge.removeItem(view, currentUrl, command.type, command.key) {
            StorageBridge.readSnapshot(view, currentUrl, latestSettings.javascriptEnabled) { snapshot ->
              latestOnStorageSnapshot(snapshot)
            }
          }
        }
        is WebViewCommand.ClearStorage -> {
          StorageBridge.clearType(view, currentUrl, command.type) {
            StorageBridge.readSnapshot(view, currentUrl, latestSettings.javascriptEnabled) { snapshot ->
              latestOnStorageSnapshot(snapshot)
            }
          }
        }
        is WebViewCommand.ClearIndexedDbStore -> {
          IndexedDbBridge.clearStore(view, command.dbName, command.storeName) {
            IndexedDbBridge.readAll(view, latestSettings.javascriptEnabled)
          }
        }
        is WebViewCommand.DeleteIndexedDb -> {
          IndexedDbBridge.deleteDatabase(view, command.dbName) {
            IndexedDbBridge.readAll(view, latestSettings.javascriptEnabled)
          }
        }
        is WebViewCommand.EvaluateJs -> {
          if (!currentSettings.javascriptEnabled) {
            latestOnConsoleLog(
              LogLevel.ERROR,
              "← JavaScript is disabled in Settings",
              "repl",
              0,
            )
          } else {
            JsReplHelper.evaluate(view, command.code) { isError, output ->
              latestOnConsoleLog(
                if (isError) LogLevel.ERROR else LogLevel.LOG,
                "← $output",
                "repl",
                0,
              )
            }
          }
        }
        WebViewCommand.RefreshElements -> {
          ElementsInspectorScript.inspect(view, currentSettings.javascriptEnabled) { snapshot ->
            latestOnElementsSnapshot(snapshot)
          }
        }
        is WebViewCommand.SetElementOutlines -> {
          if (currentSettings.javascriptEnabled) ElementsInspectorScript.applyOutlines(view, command.enabled)
        }
        is WebViewCommand.SetElementPicker -> {
          if (currentSettings.javascriptEnabled) ElementsDomScript.setPickerEnabled(view, command.enabled)
        }
        is WebViewCommand.InspectElementPath -> {
          if (currentSettings.javascriptEnabled) {
            ElementsDomScript.inspectByPath(view, command.path, command.scrollIntoView) { latestOnElementUpdated(it) }
          }
        }
        is WebViewCommand.QueryCssSelector -> {
          if (currentSettings.javascriptEnabled) {
            ElementsDomScript.querySelector(view, command.selector) { latestOnSelectorQuery(it) }
          }
        }
        is WebViewCommand.SetElementStyle -> {
          if (currentSettings.javascriptEnabled) {
            ElementsDomScript.setInlineStyle(view, command.path, command.property, command.value) { latestOnElementUpdated(it) }
          }
        }
        is WebViewCommand.SetElementText -> {
          if (currentSettings.javascriptEnabled) {
            ElementsDomScript.setElementText(view, command.path, command.text) { latestOnElementUpdated(it) }
          }
        }
        is WebViewCommand.ToggleHideElement -> {
          if (currentSettings.javascriptEnabled) {
            ElementsDomScript.toggleHideElement(view, command.path) { latestOnElementUpdated(it) }
          }
        }
        is WebViewCommand.RemoveElement -> {
          if (currentSettings.javascriptEnabled) {
            ElementsDomScript.removeElement(view, command.path) { latestOnElementRemoved(it) }
          }
        }
      }
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      pendingHardReloadRestore = false
      webViewRef?.apply {
        stopLoading()
        destroy()
      }
      webViewRef = null
    }
  }

  val latestViewportPreset by rememberUpdatedState(viewportPreset)
  val webViewNode = remember {
    movableContentOf { viewMod: Modifier ->
      AndroidView(
        factory = { context ->
          WebView(context).apply {
            layoutParams =
              ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
              )
            setBackgroundColor(Color.WHITE)
            defaultUserAgent = this.settings.userAgentString
            applyWebSettings(this, latestSettings, latestViewportPreset, defaultUserAgent)
            lastAppliedSettings = latestSettings
            lastAppliedViewport = latestViewportPreset
            webChromeClient =
              DebugWebChromeClient(
                onConsoleLog = { level, msg, src, line -> latestOnConsoleLog(level, msg, src, line) },
                onNetworkEvent = { entry -> latestOnNetworkEvent(entry) },
                onElementPicked = { el -> latestOnElementPicked(el) },
                onIndexedDbResult = { result -> latestOnIndexedDbResult(result) },
                onProgressChanged = { progress -> latestOnProgress(progress) },
                onTitleChanged = { title -> latestOnTitle(title) },
              )
            webViewClient =
              DebugWebViewClient(
                onPageStarted = { url, back, fwd -> latestOnPageStarted(url, back, fwd) },
                onPageFinished = { url, back, fwd ->
                  if (pendingHardReloadRestore) {
                    pendingHardReloadRestore = false
                    this.settings.cacheMode =
                      if (latestSettings.disableCache) WebSettings.LOAD_NO_CACHE
                      else WebSettings.LOAD_DEFAULT
                  }
                  if (latestOutlinesEnabled && latestSettings.javascriptEnabled) {
                    ElementsInspectorScript.applyOutlines(this, true)
                  }
                  latestOnPageFinished(url, back, fwd)
                },
                onPageError = { code, desc, url ->
                  pendingHardReloadRestore = false
                  latestOnPageError(code, desc, url)
                },
                onConsoleLog = { level, msg, src, line -> latestOnConsoleLog(level, msg, src, line) },
                onNetworkEvent = { entry -> latestOnNetworkEvent(entry) },
              )
            webViewRef = this
            loadTarget(this, latestActiveUrl)
            lastLoadedUrl = latestActiveUrl
          }
        },
        update = { view ->
          val currentSettings = latestSettings
          val currentViewport = latestViewportPreset
          if (lastAppliedSettings != currentSettings || lastAppliedViewport != currentViewport) {
            applyWebSettings(view, currentSettings, currentViewport, defaultUserAgent)
            lastAppliedSettings = currentSettings
            lastAppliedViewport = currentViewport
          }
          if (lastLoadedUrl != latestActiveUrl) {
            loadTarget(view, latestActiveUrl)
            lastLoadedUrl = latestActiveUrl
          }
        },
        modifier = viewMod.testTag("debug_webview"),
      )
    }
  }

  val dimens = WeDebugStyle.dimens
  Box(modifier = modifier.fillMaxSize()) {
    val fixedWidthDp = viewportPreset.widthDp
    if (fixedWidthDp == null) {
      webViewNode(Modifier.fillMaxSize())
    } else {
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.surfaceContainerLowest),
      ) {
        val targetWidth = fixedWidthDp.dp
        val needsScroll = targetWidth > maxWidth
        Box(
          modifier = Modifier
            .fillMaxSize()
            .then(
              if (needsScroll) Modifier.horizontalScroll(rememberScrollState())
              else Modifier,
            ),
          contentAlignment = if (needsScroll) Alignment.CenterStart else Alignment.Center,
        ) {
          Surface(
            modifier = Modifier
              .padding(dimens.spaceSM)
              .width(targetWidth)
              .fillMaxHeight()
              .clip(RoundedCornerShape(dimens.radiusMD)),
            shape = RoundedCornerShape(dimens.radiusMD),
            border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outline),
            shadowElevation = 2.dp,
          ) {
            webViewNode(Modifier.fillMaxSize())
          }
        }
      }
    }

    if (loadState is PageLoadState.Error) {
      WebErrorOverlay(
        error = loadState,
        onRetry = onRetry,
        onBackToPresets = onBackToPresets,
      )
    }
  }
}

private fun loadTarget(view: WebView, url: String) {
  if (url == AppConfig.SANDBOX_URL) {
    view.loadDataWithBaseURL(
      AppConfig.SANDBOX_BASE_URL,
      SandboxHtml.build(),
      "text/html",
      "UTF-8",
      null,
    )
  } else {
    view.loadUrl(url)
  }
}

@SuppressLint("SetJavaScriptEnabled")
private fun applyWebSettings(
  view: WebView,
  settings: BrowserSettings,
  viewportPreset: ViewportPreset,
  mobileUa: String,
) {
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
    view.isForceDarkAllowed = AppConfig.DEFAULT_WEBVIEW_FORCE_DARK
  }
  view.settings.apply {
    javaScriptEnabled = settings.javascriptEnabled
    domStorageEnabled = settings.domStorageEnabled
    setSupportZoom(settings.zoomEnabled)
    builtInZoomControls = settings.zoomEnabled
    displayZoomControls = false
    useWideViewPort = settings.desktopMode || viewportPreset == ViewportPreset.DESKTOP
    loadWithOverviewMode = true
    mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
    cacheMode = if (settings.disableCache) WebSettings.LOAD_NO_CACHE else WebSettings.LOAD_DEFAULT
    // Keep websites in their original theme — never push/force dark mode from the app
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      isAlgorithmicDarkeningAllowed = AppConfig.DEFAULT_WEBVIEW_FORCE_DARK
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      @Suppress("DEPRECATION")
      forceDark =
        if (AppConfig.DEFAULT_WEBVIEW_FORCE_DARK) WebSettings.FORCE_DARK_ON
        else WebSettings.FORCE_DARK_OFF
    }
    val desiredUa = if (settings.desktopMode) AppConfig.DESKTOP_USER_AGENT else mobileUa
    if (desiredUa.isNotBlank() && userAgentString != desiredUa) {
      userAgentString = desiredUa
    }
  }
}

@Composable
private fun WebErrorOverlay(
  error: PageLoadState.Error,
  onRetry: () -> Unit,
  onBackToPresets: () -> Unit,
) {
  val dimens = WeDebugStyle.dimens
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
      .padding(dimens.spaceLG),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(dimens.radiusXL),
      color = MaterialTheme.colorScheme.surfaceContainer,
      border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(dimens.spaceXL),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimens.spaceMD),
      ) {
        Icon(
          imageVector = AppIcons.WifiOff,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
          modifier = Modifier.size(dimens.iconLG + dimens.spaceSM),
        )
        Text(
          text = stringResource(R.string.web_error_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = error.description,
          style = LogMonoStyles.logMessage,
          color = MaterialTheme.colorScheme.error,
          textAlign = TextAlign.Center,
        )
        if (error.failingUrl.isNotBlank()) {
          Text(
            text = error.failingUrl,
            style = LogMonoStyles.logMeta,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceSM)) {
          OutlinedButton(
            onClick = onBackToPresets,
            modifier = Modifier.testTag("error_home_button"),
          ) {
            Text(text = stringResource(R.string.web_error_open_home))
          }
          Button(
            onClick = onRetry,
            modifier = Modifier.testTag("error_retry_button"),
          ) {
            Text(text = stringResource(R.string.web_error_retry))
          }
        }
      }
    }
  }
}
