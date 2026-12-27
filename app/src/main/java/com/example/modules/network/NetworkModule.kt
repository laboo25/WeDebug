package com.example.modules.network

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.NetworkFilter
import com.example.core.model.NetworkRequestEntry
import com.example.ui.components.EmptyStateView
import com.example.ui.components.InspectorPillChip
import com.example.ui.components.InspectorSearchBox
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets

/**
 * Network Inspector matching WeDebug Design Spec §6.5 & §9:
 * Header (request count green + N ERR red · pause · clear),
 * Search "Filter requests" + filter chips, and status-bordered rows with status pill, method, type, duration, path & host.
 */
@Composable
fun NetworkModule(
  requests: List<NetworkRequestEntry>,
  filteredRequests: List<NetworkRequestEntry>,
  errorCount: Int,
  activeFilter: NetworkFilter,
  searchQuery: String,
  isPaused: Boolean,
  onSelectFilter: (NetworkFilter) -> Unit,
  onSearchChange: (String) -> Unit,
  onResetFilters: () -> Unit,
  onTogglePause: () -> Unit,
  onClear: () -> Unit,
  onSelectEntry: (NetworkRequestEntry) -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors

  Surface(
    modifier = modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(bottomSafeWindowInsets()),
    ) {
      // Tab header (§6.5)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = dimens.spaceMD, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        val summaryText =
          if (errorCount > 0) "${requests.size} requests · $errorCount failed"
          else "${requests.size} requests"
        Text(
          text = summaryText,
          style = LogMonoStyles.logMeta,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.weight(1f))

        IconButton(
          onClick = onTogglePause,
          modifier = Modifier.testTag("network_pause_button"),
        ) {
          Icon(
            imageVector = if (isPaused) AppIcons.Play else AppIcons.Pause,
            contentDescription = stringResource(
              if (isPaused) R.string.network_resume else R.string.network_pause,
            ),
            tint =
              if (isPaused) logColors.warnBadge
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconMD),
          )
        }
        IconButton(
          onClick = onClear,
          enabled = requests.isNotEmpty(),
          modifier = Modifier.testTag("network_clear_button"),
        ) {
          Icon(
            imageVector = AppIcons.DeleteBin,
            contentDescription = stringResource(R.string.network_clear),
            tint =
              if (requests.isNotEmpty()) MaterialTheme.colorScheme.onSurfaceVariant
              else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
            modifier = Modifier.size(dimens.iconSM + 2.dp),
          )
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = dimens.spaceMD),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        InspectorSearchBox(
          query = searchQuery,
          placeholder = stringResource(R.string.network_search_hint),
          onQueryChange = onSearchChange,
          inputTestTag = "network_search_input",
          clearTestTag = "network_search_clear",
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          NetworkFilter.entries.forEach { filter ->
            val accent =
              when (filter) {
                NetworkFilter.ERRORS -> logColors.errorBadge
                NetworkFilter.OK -> logColors.securitySecure
                else -> MaterialTheme.colorScheme.primary
              }
            InspectorPillChip(
              label = filter.label,
              selected = activeFilter == filter,
              accentColor = accent,
              onClick = { onSelectFilter(filter) },
              modifier = Modifier.testTag("network_chip_${filter.name.lowercase()}"),
            )
          }
        }
      }

      AnimatedVisibility(visible = isPaused) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(logColors.warnRowBg)
            .padding(horizontal = dimens.spaceMD, vertical = 4.dp),
        ) {
          Text(
            text = stringResource(R.string.network_paused_banner),
            style = LogMonoStyles.logMeta,
            color = logColors.warnBadge,
          )
        }
      }

      HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)

      when {
        requests.isEmpty() -> {
          EmptyStateView(
            icon = AppIcons.Swap,
            title = stringResource(R.string.network_empty_title),
            description = stringResource(R.string.network_empty_desc),
            modifier = Modifier.weight(1f),
          )
        }
        filteredRequests.isEmpty() -> {
          EmptyStateView(
            icon = AppIcons.FilterOff,
            title = stringResource(R.string.network_filtered_empty_title),
            description = stringResource(R.string.network_filtered_empty_desc),
            actionLabel = stringResource(R.string.console_clear_filters),
            actionTestTag = "network_reset_filters_button",
            onAction = onResetFilters,
            modifier = Modifier.weight(1f),
          )
        }
        else -> {
          LazyColumn(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .testTag("network_request_list"),
          ) {
            items(
              items = filteredRequests,
              key = { it.id },
              contentType = { "network_request" },
            ) { entry ->
              NetworkRequestRow(
                entry = entry,
                onClick = { onSelectEntry(entry) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun NetworkRequestRow(
  entry: NetworkRequestEntry,
  onClick: () -> Unit,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  val statusColor =
    when {
      entry.isFailed -> logColors.errorText
      entry.isSuccess -> logColors.securitySecure
      entry.statusCode != null && entry.statusCode in 300..399 -> logColors.warnText
      else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

  Column(modifier = Modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 50.dp)
        .background(MaterialTheme.colorScheme.surface)
        .clickable(onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 9.dp)
        .testTag("network_row_${entry.id}"),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = entry.displayStatus,
          style = LogMonoStyles.badge.copy(fontWeight = FontWeight.SemiBold),
          color = statusColor,
          maxLines = 1,
        )
        Text(
          text = entry.method,
          style = LogMonoStyles.badge.copy(fontWeight = FontWeight.Medium),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
        )
        Text(
          text = entry.shortPath,
          style = LogMonoStyles.logMessage,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (entry.hostLabel.isNotBlank()) {
          Text(
            text = entry.hostLabel,
            style = LogMonoStyles.logMeta,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
        }
        Text(
          text = entry.type.badge,
          style = LogMonoStyles.logMeta,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
        if (entry.durationMs > 0) {
          Text(
            text = "${entry.durationMs}ms",
            style = LogMonoStyles.logMeta,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
          )
        }
      }
    }
    HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)
  }
}
