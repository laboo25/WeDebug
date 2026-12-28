package com.example.modules.browser

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.MotionEvent
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.core.config.AppConfig
import com.example.core.model.BrowserSettings
import com.example.core.model.ElementsSnapshot
import com.example.core.model.LocalCodeBundle
import com.example.core.model.LogLevel
import com.example.core.model.NetworkRequestEntry
import com.example.core.model.PageLoadState
import com.example.core.model.SelectedElementDetails
import com.example.core.model.SelectorQueryState
import com.example.core.model.StorageSnapshot
import com.example.core.model.StorageType
import com.example.core.model.ViewportPreset
import com.example.modules.console.JsReplHelper
import com.example.modules.elements.ElementsDomScript
import com.example.modules.elements.ElementsInspectorScript
import com.example.modules.storage.IndexedDbBridge
import com.example.modules.storage.StorageBridge
import com.example.ui.theme.WeDebugStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharedFlow

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserPane(
  activeUrl: String,
  localCodeBundle: LocalCodeBundle,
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
  onDismissUrlFocus: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val latestActiveUrl by rememberUpdatedState(activeUrl)
  val latestLocalCode by rememberUpdatedState(localCodeBundle)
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
  val latestOnDismissUrlFocus by rememberUpdatedState(onDismissUrlFocus)

  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var lastLoadedUrl by remember { mutableStateOf<String?>(null) }
  var lastAppliedSettings by remember { mutableStateOf<BrowserSettings?>(null) }
  var lastAppliedViewport by remember { mutableStateOf<ViewportPreset?>(null) }
  var defaultUserAgent by remember { mutableStateOf("") }
  var pendingHardReloadRestore by remember { mutableStateOf(false) }
  // Defer heavy WebView inflation briefly so the session/sandbox slide-in stays 60fps smooth.
  var isWebViewReady by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    delay(180)
    isWebViewReady = true
  }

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
          loadTarget(view, command.url, latestLocalCode)
          lastLoadedUrl = command.url
        }
        WebViewCommand.Reload -> {
          if (currentUrl == AppConfig.SANDBOX_URL || currentUrl == AppConfig.LOCAL_CODE_URL) {
            loadTarget(view, currentUrl, latestLocalCode)
          } else {
            view.reload()
          }
        }
        WebViewCommand.HardReload -> {
          view.clearCache(true)
          if (currentUrl == AppConfig.SANDBOX_URL || currentUrl == AppConfig.LOCAL_CODE_URL) {
            loadTarget(view, currentUrl, latestLocalCode)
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

  val lifecycleOwner = LocalLifecycleOwner.current
  DisposableEffect(lifecycleOwner, webViewRef) {
    val view = webViewRef
    if (view == null) return@DisposableEffect onDispose {}
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_PAUSE -> {
          view.onPause()
          view.pauseTimers()
        }
        Lifecycle.Event.ON_RESUME -> {
          view.onResume()
          view.resumeTimers()
        }
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      view.resumeTimers()
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      pendingHardReloadRestore = false
      webViewRef?.apply {
        setOnTouchListener(null)
        resumeTimers()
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
            setOnTouchListener { _, event ->
              if (event.action == MotionEvent.ACTION_DOWN) {
                latestOnDismissUrlFocus()
              }
              false
            }
            webViewRef = this
            loadTarget(this, latestActiveUrl, latestLocalCode)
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
            loadTarget(view, latestActiveUrl, latestLocalCode)
            lastLoadedUrl = latestActiveUrl
          }
        },
        modifier = viewMod.testTag("debug_webview"),
      )
    }
  }

  val dimens = WeDebugStyle.dimens
  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.surface),
  ) {
    if (!isWebViewReady) {
      Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator(
          modifier = Modifier.size(22.dp),
          strokeWidth = 2.dp,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }
    AnimatedVisibility(
      visible = isWebViewReady,
      enter = fadeIn(animationSpec = tween(durationMillis = 220)),
      modifier = Modifier.fillMaxSize(),
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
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

