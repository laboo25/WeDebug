package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.model.ConsoleLogEntry
import com.example.core.model.LogLevel
import com.example.core.registry.LogLevelRegistry
import com.example.core.util.LogFormatter
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

/**
 * Console log entry matching WeDebug Design Spec §6.4 & §3:
 * 7dp level dot (info blue, warn amber, error red, log neutral), tinted message for warn/error,
 * and millisecond timestamp + source below. No tinted row backgrounds.
 */
@Composable
fun ConsoleLogRow(
  entry: ConsoleLogEntry,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  val colorScheme = MaterialTheme.colorScheme
  val visuals = LogLevelRegistry.visualsFor(entry.level, logColors)
  val timeText = remember(entry.id) { LogFormatter.formatTimestamp(entry.timestampMillis) }
  val sourceText = remember(entry.id) {
    LogFormatter.formatSourceWithLine(entry.sourceId, entry.lineNumber)
  }
  val previewText = remember(entry.id) { LogFormatter.formatPreview(entry.message) }
  val messageColor =
    when (entry.level) {
      LogLevel.ERROR -> logColors.errorText
      LogLevel.WARN -> logColors.warnText
      LogLevel.DEBUG -> colorScheme.onSurfaceVariant
      else -> colorScheme.onSurface
    }

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .background(colorScheme.surface)
        .clickable(onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 9.dp)
        .testTag("console_log_row_${entry.id}"),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier
          .padding(top = 5.dp)
          .size(dimens.statusDotSize)
          .background(visuals.badgeColor, CircleShape),
      )
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Text(
          text = previewText,
          style = LogMonoStyles.logMessage,
          color = messageColor,
          maxLines = 4,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = timeText,
            style = LogMonoStyles.logMeta,
            color = colorScheme.onSurfaceVariant,
            maxLines = 1,
          )
          if (sourceText.isNotBlank()) {
            Text(
              text = sourceText,
              style = LogMonoStyles.logMeta,
              color = colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    HorizontalDivider(
      thickness = dimens.borderThin,
      color = logColors.dividerSubtle,
    )
  }
}
