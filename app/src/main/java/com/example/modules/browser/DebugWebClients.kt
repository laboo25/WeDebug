package com.example.modules.browser

import android.graphics.Bitmap
import android.net.http.SslError
import android.webkit.ConsoleMessage
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.core.config.AppConfig
import com.example.core.model.LogLevel
import com.example.core.model.NetworkRequestEntry
import com.example.core.model.NetworkRequestType
import com.example.core.model.SelectedElementDetails
import com.example.core.registry.LogLevelRegistry
import com.example.core.util.UrlValidator
import com.example.modules.elements.ElementsDomScript
import com.example.modules.network.NetworkHookScript
import com.example.modules.storage.IndexedDbBridge

/**
 * WebChromeClient that streams every JavaScript console.* event straight into WeDebug and routes
 * tagged fetch/XHR hook and element-picker payloads without any addJavascriptInterface.
 */
class DebugWebChromeClient(
  private val onConsoleLog: (LogLevel, String, String, Int) -> Unit,
  private val onNetworkEvent: (NetworkRequestEntry) -> Unit,
  private val onElementPicked: (SelectedElementDetails) -> Unit,
  private val onIndexedDbResult: (IndexedDbBridge.ParsedResult) -> Unit,
  private val onProgressChanged: (Int) -> Unit,
  private val onTitleChanged: (String) -> Unit,
) : WebChromeClient() {

  override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
    if (consoleMessage == null) return false
    val rawMessage = consoleMessage.message().orEmpty()
    val networkEntry = NetworkHookScript.parseMessage(rawMessage)
    if (networkEntry != null) {
      onNetworkEvent(networkEntry)
      return true
    }
    val pickedElement = ElementsDomScript.parsePickedMessage(rawMessage)
    if (pickedElement != null) {
      onElementPicked(pickedElement)
      return true
    }
    val idbResult = IndexedDbBridge.parseMessage(rawMessage)
    if (idbResult != null) {
      onIndexedDbResult(idbResult)
      return true
    }
    val level = LogLevelRegistry.fromWebViewLevel(consoleMessage.messageLevel())
    val source = consoleMessage.sourceId().orEmpty()
    val line = consoleMessage.lineNumber()
    onConsoleLog(level, rawMessage, source, line)
    return true
  }

  override fun onProgressChanged(view: WebView?, newProgress: Int) {
    onProgressChanged(newProgress)
  }

  override fun onReceivedTitle(view: WebView?, title: String?) {
    if (!title.isNullOrBlank()) {
      onTitleChanged(title)
    }
  }
}

/**
 * WebViewClient reporting navigation state, HTTP errors, resource errors, and SSL errors into
 * Console + Network streams while injecting the idempotent fetch/XHR hook safely.
 */
class DebugWebViewClient(
  private val onPageStarted: (String, Boolean, Boolean) -> Unit,
  private val onPageFinished: (String, Boolean, Boolean) -> Unit,
  private val onPageError: (Int, String, String) -> Unit,
  private val onConsoleLog: (LogLevel, String, String, Int) -> Unit,
  private val onNetworkEvent: (NetworkRequestEntry) -> Unit,
) : WebViewClient() {

  override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
    val uri = request?.url ?: return true
    if (uri.toString().startsWith(AppConfig.SANDBOX_BASE_URL)) return false
    if (uri.toString().startsWith(AppConfig.LOCAL_CODE_BASE_URL)) return false
    if (!UrlValidator.isAllowedNavigationScheme(uri)) {
      onConsoleLog(
        LogLevel.WARN,
        "Blocked unsupported navigation scheme: ${uri.scheme}",
        uri.toString(),
        0,
      )
      return true
    }
    return false
  }

  override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
    injectNetworkHook(view)
    val resolvedUrl = url.orEmpty()
    onPageStarted(
      normalizeInternalUrl(resolvedUrl),
      view?.canGoBack() == true,
      view?.canGoForward() == true,
    )
  }

  override fun onPageFinished(view: WebView?, url: String?) {
    injectNetworkHook(view)
    val resolvedUrl = url.orEmpty()
    onPageFinished(
      normalizeInternalUrl(resolvedUrl),
      view?.canGoBack() == true,
      view?.canGoForward() == true,
    )
  }

  private fun normalizeInternalUrl(resolvedUrl: String): String =
    when {
      resolvedUrl.startsWith(AppConfig.SANDBOX_BASE_URL) -> AppConfig.SANDBOX_URL
      resolvedUrl.startsWith(AppConfig.LOCAL_CODE_BASE_URL) -> AppConfig.LOCAL_CODE_URL
      else -> resolvedUrl
    }

  override fun onReceivedError(
    view: WebView?,
    request: WebResourceRequest?,
    error: WebResourceError?,
  ) {
    val isMainFrame = request?.isForMainFrame == true
    val failingUrl = request?.url?.toString().orEmpty()
    val method = request?.method ?: "GET"
    val code = error?.errorCode ?: -1
    val desc = error?.description?.toString() ?: "Unknown network error"
    onConsoleLog(LogLevel.ERROR, "Load error ($code): $desc", failingUrl, 0)
    if (failingUrl.isNotBlank()) {
      onNetworkEvent(
        NetworkRequestEntry(
          id = 0L,
          url = failingUrl,
          method = method.uppercase(),
          type = NetworkRequestType.RESOURCE,
          statusCode = 0,
          statusText = "",
          durationMs = 0L,
          errorMessage = "$desc (code $code)",
          timestampMillis = System.currentTimeMillis(),
        ),
      )
    }
    if (isMainFrame) {
      onPageError(code, desc, failingUrl)
    }
  }

  override fun onReceivedHttpError(
    view: WebView?,
    request: WebResourceRequest?,
    errorResponse: WebResourceResponse?,
  ) {
    val statusCode = errorResponse?.statusCode ?: return
    val url = request?.url?.toString().orEmpty()
    val method = request?.method ?: "GET"
    val reason = errorResponse.reasonPhrase.orEmpty()
    if (statusCode >= 400) {
      onConsoleLog(LogLevel.WARN, "HTTP $statusCode $reason".trim(), url, 0)
      if (url.isNotBlank()) {
        onNetworkEvent(
          NetworkRequestEntry(
            id = 0L,
            url = url,
            method = method.uppercase(),
            type = NetworkRequestType.RESOURCE,
            statusCode = statusCode,
            statusText = reason,
            durationMs = 0L,
            contentType = errorResponse.mimeType.orEmpty(),
            timestampMillis = System.currentTimeMillis(),
          ),
        )
      }
    }
  }

  override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
    val failingUrl = error?.url.orEmpty()
    val code = error?.primaryError ?: -1
    val message = "SSL certificate error (code $code): connection cancelled for safety."
    onConsoleLog(LogLevel.ERROR, message, failingUrl, 0)
    handler?.cancel()
    onPageError(code, message, failingUrl)
  }

  private fun injectNetworkHook(view: WebView?) {
    if (view == null || !view.settings.javaScriptEnabled) return
    view.evaluateJavascript(NetworkHookScript.script, null)
  }
}
