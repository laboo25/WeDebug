package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import com.example.core.registry.LogLevelRegistry
import com.example.core.util.LogFormatter
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

/**
 * Clean flat single-line-first console log row:
 * `HH:mm:ss  message` colored semantically by level with a subtle hairline divider.
 * Tapping opens the full [LogDetailSheet].
 */
@Composable
fun ConsoleLogRow(
  entry: ConsoleLogEntry,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  val visuals = LogLevelRegistry.visualsFor(entry.level, logColors)
  val timeText = remember(entry.id) {
    LogFormatter.formatTimestamp(entry.timestampMillis)
  }
  val previewText = remember(entry.id) {
    LogFormatter.formatPreview(entry.message)
  }

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 38.dp)
        .clickable(onClick = onClick)
        .padding(horizontal = dimens.spaceMD, vertical = 9.dp)
        .testTag("console_log_row_${entry.id}"),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = timeText,
        style = LogMonoStyles.logMessage,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
        maxLines = 1,
      )
      Text(
        text = previewText,
        style = LogMonoStyles.logMessage,
        color = visuals.textColor,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
    }

    HorizontalDivider(
      thickness = dimens.borderThin,
      color = logColors.dividerSubtle,
    )
  }
}
