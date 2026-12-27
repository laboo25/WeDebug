package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.core.model.ConsoleLogEntry
import com.example.core.registry.LogLevelRegistry
import com.example.core.util.LogFormatter
import com.example.ui.theme.AppIcons
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets
import com.example.ui.theme.horizontalSafeWindowInsets
import com.example.ui.theme.LogMonoStyles

/**
 * Reusable bottom sheet displaying complete untruncated console log details and copy actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogDetailSheet(
  entry: ConsoleLogEntry,
  onCopyMessage: (String) -> Unit,
  onCopyFullEntry: (ConsoleLogEntry) -> Unit,
  onDismiss: () -> Unit,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  val meta = LogLevelRegistry.metaFor(entry.level)
  val visuals = LogLevelRegistry.visualsFor(entry.level, logColors)
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    shape = MaterialTheme.shapes.extraLarge,
    containerColor = MaterialTheme.colorScheme.surface,
    contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .windowInsetsPadding(horizontalSafeWindowInsets())
        .windowInsetsPadding(bottomSafeWindowInsets())
        .padding(horizontal = dimens.spaceLG)
        .padding(bottom = dimens.spaceXL),
      verticalArrangement = Arrangement.spacedBy(dimens.spaceMD),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "${stringResource(R.string.detail_title)} #${entry.id}",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        StatusBadge(
          text = meta.displayName.uppercase(),
          accentColor = visuals.badgeColor,
          showDot = true,
        )
      }

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusLG),
        color = logColors.consoleBackground,
        border = BorderStroke(dimens.borderThin, visuals.badgeColor.copy(alpha = 0.35f)),
      ) {
        SelectionContainer {
          Text(
            text = entry.message,
            style = LogMonoStyles.logDetail,
            color = visuals.textColor,
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .padding(dimens.spaceMD),
          )
        }
      }

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusLG),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier.padding(dimens.spaceMD),
          verticalArrangement = Arrangement.spacedBy(dimens.spaceSM),
        ) {
          DetailMetaRow(
            label = stringResource(R.string.detail_timestamp),
            value = LogFormatter.formatTimestamp(entry.timestampMillis),
          )
          DetailMetaRow(
            label = stringResource(R.string.detail_source),
            value = entry.sourceId.ifBlank { stringResource(R.string.detail_unknown_source) },
          )
          if (entry.lineNumber > 0) {
            DetailMetaRow(
              label = stringResource(R.string.detail_line),
              value = entry.lineNumber.toString(),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(dimens.spaceXXS))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceSM),
      ) {
        OutlinedButton(
          onClick = { onCopyMessage(entry.message) },
          modifier = Modifier
            .weight(1f)
            .testTag("detail_copy_message_button"),
        ) {
          Icon(
            imageVector = AppIcons.FileCopy,
            contentDescription = null,
            modifier = Modifier.size(dimens.iconSM),
          )
          Text(
            text = stringResource(R.string.detail_copy_message),
            modifier = Modifier.padding(start = dimens.spaceXS),
            style = MaterialTheme.typography.labelLarge,
          )
        }
        Button(
          onClick = { onCopyFullEntry(entry) },
          modifier = Modifier
            .weight(1f)
            .testTag("detail_copy_full_button"),
        ) {
          Icon(
            imageVector = AppIcons.FileCopy,
            contentDescription = null,
            modifier = Modifier.size(dimens.iconSM),
          )
          Text(
            text = stringResource(R.string.detail_copy_full),
            modifier = Modifier.padding(start = dimens.spaceXS),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun DetailMetaRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Top,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(end = WeDebugStyle.dimens.spaceMD),
    )
    Text(
      text = value,
      style = LogMonoStyles.logMeta,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
  }
}
