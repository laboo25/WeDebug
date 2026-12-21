package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import com.example.core.model.ConsoleLogEntry
import com.example.core.registry.LogLevelRegistry
import com.example.core.util.LogFormatter
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.LogMonoStyles

/**
 * Reusable single console log row rendered with JetBrains Mono, semantic level color bar,
 * timestamp, source file:line reference, and tap-to-inspect ripple feedback.
 */
@Composable
fun ConsoleLogRow(
  entry: ConsoleLogEntry,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  val meta = LogLevelRegistry.metaFor(entry.level)
  val visuals = LogLevelRegistry.visualsFor(entry.level, logColors)
  val timeText = androidx.compose.runtime.remember(entry.id) {
    LogFormatter.formatTimestamp(entry.timestampMillis)
  }
  val sourceText = androidx.compose.runtime.remember(entry.id) {
    LogFormatter.formatSourceWithLine(entry.sourceId, entry.lineNumber)
  }
  val previewText = androidx.compose.runtime.remember(entry.id) {
    LogFormatter.formatPreview(entry.message)
  }

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(IntrinsicSize.Min)
        .heightIn(min = dimens.minTouchTarget)
        .background(visuals.rowBackground)
        .clickable(onClick = onClick)
        .testTag("console_log_row_${entry.id}"),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .width(dimens.logAccentBarWidth)
          .fillMaxHeight()
          .background(visuals.badgeColor),
      )

      Column(
        modifier = Modifier
          .weight(1f)
          .padding(horizontal = dimens.spaceSM, vertical = dimens.spaceSM),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceXXS + dimens.spaceXXS / 2),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
        ) {
          Icon(
            imageVector = meta.icon,
            contentDescription = meta.displayName,
            tint = visuals.badgeColor,
            modifier = Modifier.size(dimens.iconSM - dimens.spaceXXS),
          )
          Text(
            text = meta.shortTag,
            style = LogMonoStyles.badge,
            color = visuals.badgeColor,
          )
          Text(
            text = timeText,
            style = LogMonoStyles.logMeta,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
          )
          if (sourceText.isNotEmpty()) {
            Text(
              text = sourceText,
              style = LogMonoStyles.logMeta,
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier
                .weight(1f)
                .padding(start = dimens.spaceXS),
            )
          }
        }

        Text(
          text = previewText,
          style = LogMonoStyles.logMessage,
          color = visuals.textColor,
          maxLines = 4,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    HorizontalDivider(
      thickness = dimens.borderThin,
      color = logColors.dividerSubtle,
    )
  }
}
