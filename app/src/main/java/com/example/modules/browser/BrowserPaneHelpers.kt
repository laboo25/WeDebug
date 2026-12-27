package com.example.modules.browser

import android.annotation.SuppressLint
import android.os.Build
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.example.R
import com.example.core.config.AppConfig
import com.example.core.model.BrowserSettings
import com.example.core.model.LocalCodeBundle
import com.example.core.model.PageLoadState
import com.example.core.model.ViewportPreset
import com.example.core.util.LocalCodeDefaults
import com.example.core.util.SandboxHtml
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

internal fun loadTarget(view: WebView, url: String, localCode: LocalCodeBundle) {
  when (url) {
    AppConfig.SANDBOX_URL -> {
      view.loadDataWithBaseURL(
        AppConfig.SANDBOX_BASE_URL,
        SandboxHtml.build(),
        "text/html",
        "UTF-8",
        null,
      )
    }
    AppConfig.LOCAL_CODE_URL -> {
      view.loadDataWithBaseURL(
        AppConfig.LOCAL_CODE_BASE_URL,
        LocalCodeDefaults.buildDocument(localCode),
        "text/html",
        "UTF-8",
        null,
      )
    }
    else -> view.loadUrl(url)
  }
}

@SuppressLint("SetJavaScriptEnabled")
internal fun applyWebSettings(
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
internal fun WebErrorOverlay(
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
