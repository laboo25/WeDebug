package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.LogLevel
import com.example.core.model.ViewportPreset
import com.example.ui.theme.WeDebugStyle

/**
 * Session issues strip matching WeDebug Design Spec §6.1 & §3:
 * Hidden when completely clean; displays plain 7dp status dots + colored text (no boxed badges).
 */
@Composable
fun BrowserStatusStrip(
  errorCount: Int,
  warnCount: Int,
  disableCache: Boolean,
  viewportPreset: ViewportPreset,
  elementOutlinesEnabled: Boolean,
  onBadgeClick: (LogLevel) -> Unit,
  onToggleCache: () -> Unit,
  onResetViewport: () -> Unit,
  onToggleOutlines: () -> Unit,
  isLocalCodeSession: Boolean = false,
  onEditLocalCode: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val logColors = WeDebugStyle.logColors
  val isFixedViewport = viewportPreset != ViewportPreset.RESPONSIVE
  val hasAnyItem =
    isLocalCodeSession || errorCount > 0 || warnCount > 0 || disableCache || isFixedViewport || elementOutlinesEnabled

  if (!hasAnyItem) return

  Row(
    modifier = modifier
      .fillMaxWidth()
      .background(MaterialTheme.colorScheme.surface)
      .horizontalScroll(rememberScrollState())
      .padding(horizontal = 12.dp, vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (isLocalCodeSession) {
      StatusDotItem(
        dotColor = MaterialTheme.colorScheme.primary,
        text = stringResource(R.string.local_code_edit),
        textColor = MaterialTheme.colorScheme.primary,
        testTag = "toolbar_edit_local_code_badge",
        onClick = onEditLocalCode,
      )
    }
    if (errorCount > 0) {
      val label =
        if (errorCount == 1) stringResource(R.string.badge_errors_format, errorCount)
        else stringResource(R.string.badge_errors_plural_format, errorCount)
      StatusDotItem(
        dotColor = logColors.errorBadge,
        text = label,
        textColor = logColors.errorText,
        testTag = "toolbar_error_badge",
        onClick = { onBadgeClick(LogLevel.ERROR) },
      )
    }
    if (warnCount > 0) {
      val label =
        if (warnCount == 1) stringResource(R.string.badge_warns_format, warnCount)
        else stringResource(R.string.badge_warns_plural_format, warnCount)
      StatusDotItem(
        dotColor = logColors.warnBadge,
        text = label,
        textColor = logColors.warnText,
        testTag = "toolbar_warn_badge",
        onClick = { onBadgeClick(LogLevel.WARN) },
      )
    }
    if (disableCache) {
      StatusDotItem(
        dotColor = MaterialTheme.colorScheme.primary,
        text = "No cache",
        textColor = MaterialTheme.colorScheme.primary,
        testTag = "toolbar_no_cache_badge",
        onClick = onToggleCache,
      )
    }
    if (isFixedViewport) {
      StatusDotItem(
        dotColor = MaterialTheme.colorScheme.primary,
        text = viewportPreset.shortLabel,
        textColor = MaterialTheme.colorScheme.primary,
        testTag = "toolbar_viewport_badge",
        onClick = onResetViewport,
      )
    }
    if (elementOutlinesEnabled) {
      StatusDotItem(
        dotColor = MaterialTheme.colorScheme.primary,
        text = "Outlines",
        textColor = MaterialTheme.colorScheme.primary,
        testTag = "toolbar_outlines_badge",
        onClick = onToggleOutlines,
      )
    }
  }
}

@Composable
private fun StatusDotItem(
  dotColor: Color,
  text: String,
  textColor: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  val dimens = WeDebugStyle.dimens
  Row(
    modifier = Modifier
      .clip(RoundedCornerShape(8.dp))
      .clickable(onClick = onClick)
      .heightIn(min = 48.dp)
      .padding(horizontal = 4.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Box(
      modifier = Modifier
        .size(dimens.statusDotSize)
        .background(dotColor, CircleShape),
    )
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      color = textColor,
      maxLines = 1,
    )
  }
}
