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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.example.R
import com.example.core.model.NetworkFilter
import com.example.core.model.NetworkRequestEntry
import com.example.core.model.NetworkRequestType
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets

/**
 * Registered Network Inspector module displaying live fetch, XHR, and WebView resource requests
 * with method, HTTP status code, duration, error state, search, and filters.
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
  val filterCounts =
    remember(requests, errorCount) {
      var fetchCount = 0
      var xhrCount = 0
      var okCount = 0
      for (req in requests) {
        if (req.type == NetworkRequestType.FETCH) fetchCount++
        else if (req.type == NetworkRequestType.XHR) xhrCount++
        if (req.isSuccess) okCount++
      }
      mapOf(
        NetworkFilter.ALL to requests.size,
        NetworkFilter.FETCH to fetchCount,
        NetworkFilter.XHR to xhrCount,
        NetworkFilter.ERRORS to errorCount,
        NetworkFilter.OK to okCount,
      )
    }

  Surface(
    modifier = modifier.fillMaxSize(),
    color = logColors.consoleBackground,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(bottomSafeWindowInsets()),
    ) {
      // Header bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surface)
          .padding(start = dimens.spaceMD, end = dimens.spaceXS),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = AppIcons.Swap,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(dimens.iconSM),
        )
        Text(
          text = stringResource(R.string.network_title),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(start = dimens.spaceSM, end = dimens.spaceSM),
        )
        StatusBadge(
          text = requests.size.toString(),
          accentColor = if (isPaused) logColors.warnBadge else logColors.statusActiveDot,
          showDot = !isPaused,
        )
        if (errorCount > 0) {
          StatusBadge(
            text = "$errorCount ERR",
            accentColor = logColors.errorBadge,
            modifier = Modifier.padding(start = dimens.spaceXS),
          )
        }
        Spacer(modifier = Modifier.weight(1f))

        IconButton(
          onClick = onTogglePause,
          modifier = Modifier.testTag("network_pause_button"),
        ) {
          Icon(
            imageVector = if (isPaused) AppIcons.Play else AppIcons.Pause,
            contentDescription =
              stringResource(if (isPaused) R.string.network_resume else R.string.network_pause),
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
            modifier = Modifier.size(dimens.iconMD),
          )
        }
      }

      AnimatedVisibility(visible = isPaused) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(logColors.warnRowBg)
            .padding(horizontal = dimens.spaceMD, vertical = dimens.spaceXS),
        ) {
          Text(
            text = stringResource(R.string.network_paused_banner),
            style = LogMonoStyles.logMeta,
            color = logColors.warnBadge,
          )
        }
      }

      // Search & Filter chips
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surface)
          .padding(horizontal = dimens.spaceSM, vertical = dimens.spaceXS),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceXS),
      ) {
        Surface(
          shape = RoundedCornerShape(dimens.radiusMD),
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = dimens.minTouchTarget)
              .padding(
                start = dimens.spaceMD,
                end = if (searchQuery.isNotEmpty()) dimens.spaceXXS else dimens.spaceMD,
              ),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = AppIcons.Search,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(dimens.iconSM),
            )
            Box(
              modifier = Modifier
                .weight(1f)
                .padding(horizontal = dimens.spaceSM),
              contentAlignment = Alignment.CenterStart,
            ) {
              if (searchQuery.isEmpty()) {
                Text(
                  text = stringResource(R.string.network_search_hint),
                  style = LogMonoStyles.logMessage,
                  color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              BasicTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                singleLine = true,
                textStyle = LogMonoStyles.logMessage.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("network_search_input"),
              )
            }
            if (searchQuery.isNotEmpty()) {
              IconButton(
                onClick = { onSearchChange("") },
                modifier = Modifier.testTag("network_search_clear"),
              ) {
                Icon(
                  imageVector = AppIcons.Close,
                  contentDescription = stringResource(R.string.cd_clear_search),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(dimens.iconSM),
                )
              }
            }
          }
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
        ) {
          NetworkFilter.entries.forEach { filter ->
            val count = filterCounts[filter] ?: 0
            FilterChip(
              selected = activeFilter == filter,
              onClick = { onSelectFilter(filter) },
              label = {
                Text(
                  text = "${filter.label} ($count)",
                  style = LogMonoStyles.badge,
                )
              },
              modifier = Modifier.testTag("network_chip_${filter.name.lowercase()}"),
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
          }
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
      entry.isFailed -> logColors.errorBadge
      entry.isSuccess -> logColors.statusActiveDot
      entry.statusCode != null && entry.statusCode in 300..399 -> logColors.warnBadge
      else -> MaterialTheme.colorScheme.primary
    }
  val rowBg = if (entry.isFailed) logColors.errorRowBg else MaterialTheme.colorScheme.surface.copy(alpha = 0f)

  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(IntrinsicSize.Min)
        .heightIn(min = dimens.minTouchTarget)
        .background(rowBg)
        .clickable(onClick = onClick)
        .testTag("network_row_${entry.id}"),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .width(dimens.logAccentBarWidth)
          .fillMaxHeight()
          .background(statusColor),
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
          StatusBadge(text = entry.displayStatus, accentColor = statusColor)
          Text(
            text = entry.method,
            style = LogMonoStyles.badge,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = entry.type.badge,
            style = LogMonoStyles.logMeta,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.weight(1f))
          if (entry.durationMs > 0) {
            Text(
              text = "${entry.durationMs}ms",
              style = LogMonoStyles.logMeta,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          if (entry.sizeBytes != null) {
            Text(
              text = NetworkHookScript.formatSize(entry.sizeBytes),
              style = LogMonoStyles.logMeta,
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
            )
          }
        }

        Text(
          text = entry.shortPath,
          style = LogMonoStyles.logMessage,
          color = if (entry.isFailed) logColors.errorText else MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        val secondaryText = entry.errorMessage.ifBlank { entry.hostLabel }
        if (secondaryText.isNotBlank()) {
          Text(
            text = secondaryText,
            style = LogMonoStyles.logMeta,
            color =
              if (entry.errorMessage.isNotBlank()) logColors.errorBadge
              else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
    HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)
  }
}
