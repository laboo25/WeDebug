package com.example.modules.network

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.example.core.model.NetworkRequestEntry
import com.example.core.util.LogFormatter
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets
import com.example.ui.theme.horizontalSafeWindowInsets

/** Modal bottom sheet displaying detailed metadata for a captured network request. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkDetailSheet(
  entry: NetworkRequestEntry,
  onCopyUrl: (String) -> Unit,
  onCopySummary: (NetworkRequestEntry) -> Unit,
  onDismiss: () -> Unit,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  val statusColor =
    when {
      entry.isFailed -> logColors.errorBadge
      entry.isSuccess -> logColors.statusActiveDot
      entry.statusCode != null && entry.statusCode in 300..399 -> logColors.warnBadge
      else -> MaterialTheme.colorScheme.primary
    }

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
          text = stringResource(R.string.network_detail_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        StatusBadge(
          text = "${entry.method} ${entry.displayStatus}",
          accentColor = statusColor,
          showDot = true,
        )
      }

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusLG),
        color = logColors.consoleBackground,
        border = BorderStroke(dimens.borderThin, statusColor.copy(alpha = 0.35f)),
      ) {
        SelectionContainer {
          Text(
            text = entry.url,
            style = LogMonoStyles.logDetail,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .padding(dimens.spaceMD),
          )
        }
      }

      if (entry.errorMessage.isNotBlank()) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(dimens.radiusLG),
          color = logColors.errorRowBg,
          border = BorderStroke(dimens.borderThin, logColors.errorBadge.copy(alpha = 0.45f)),
        ) {
          Column(
            modifier = Modifier.padding(dimens.spaceMD),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceXXS),
          ) {
            Text(
              text = stringResource(R.string.network_detail_error),
              style = MaterialTheme.typography.labelMedium,
              color = logColors.errorBadge,
            )
            Text(
              text = entry.errorMessage,
              style = LogMonoStyles.logMessage,
              color = logColors.errorText,
            )
          }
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
          NetworkMetaRow(stringResource(R.string.network_detail_type), entry.type.badge)
          NetworkMetaRow(stringResource(R.string.network_detail_method), entry.method)
          NetworkMetaRow(
            stringResource(R.string.network_detail_status),
            listOfNotNull(entry.displayStatus, entry.statusText.ifBlank { null }).joinToString(" "),
          )
          NetworkMetaRow(
            stringResource(R.string.network_detail_duration),
            if (entry.durationMs > 0) "${entry.durationMs} ms" else "—",
          )
          NetworkMetaRow(
            stringResource(R.string.detail_timestamp),
            LogFormatter.formatTimestamp(entry.timestampMillis),
          )
          if (entry.contentType.isNotBlank()) {
            NetworkMetaRow(stringResource(R.string.network_detail_content_type), entry.contentType)
          }
          if (entry.sizeBytes != null) {
            NetworkMetaRow(
              stringResource(R.string.network_detail_size),
              NetworkHookScript.formatSize(entry.sizeBytes),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceSM),
      ) {
        OutlinedButton(
          onClick = { onCopyUrl(entry.url) },
          modifier = Modifier
            .weight(1f)
            .testTag("network_copy_url_button"),
        ) {
          Icon(
            imageVector = AppIcons.FileCopy,
            contentDescription = null,
            modifier = Modifier.size(dimens.iconSM),
          )
          Text(
            text = stringResource(R.string.network_copy_url),
            modifier = Modifier.padding(start = dimens.spaceXS),
            style = MaterialTheme.typography.labelLarge,
          )
        }
        Button(
          onClick = { onCopySummary(entry) },
          modifier = Modifier
            .weight(1f)
            .testTag("network_copy_summary_button"),
        ) {
          Icon(
            imageVector = AppIcons.FileCopy,
            contentDescription = null,
            modifier = Modifier.size(dimens.iconSM),
          )
          Text(
            text = stringResource(R.string.network_copy_summary),
            modifier = Modifier.padding(start = dimens.spaceXS),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun NetworkMetaRow(label: String, value: String) {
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
