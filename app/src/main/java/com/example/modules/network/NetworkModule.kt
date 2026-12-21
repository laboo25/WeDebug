package com.example.modules.network

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.NetworkFilter
import com.example.core.model.NetworkRequestEntry
import com.example.ui.components.EmptyStateView
import com.example.ui.components.InspectorPillChip
import com.example.ui.components.InspectorSearchBox
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets

/**
 * Minimal Network Inspector matching the clean reference layout:
 * ONE calm filter row (`All  Fetch  XHR  Err  OK` + `Trash` + `⋮`) and crisp flat single-line rows.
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
  var searchExpanded by rememberSaveable { mutableStateOf(false) }
  var optionsMenuOpen by remember { mutableStateOf(false) }

  Surface(
    modifier = modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(bottomSafeWindowInsets()),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = dimens.spaceSM, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier
            .weight(1f)
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          NetworkFilter.entries.forEach { filter ->
            val accent =
              when (filter) {
                NetworkFilter.ERRORS -> logColors.errorBadge
                NetworkFilter.OK -> logColors.statusActiveDot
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
            modifier = Modifier.size(dimens.iconMD),
          )
        }

        Box {
          IconButton(
            onClick = { optionsMenuOpen = true },
            modifier = Modifier.testTag("network_more_button"),
          ) {
            Icon(
              imageVector = AppIcons.More2,
              contentDescription = stringResource(R.string.cd_more_options),
              tint =
                if (isPaused || searchQuery.isNotEmpty()) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(dimens.iconMD),
            )
          }
          DropdownMenu(
            expanded = optionsMenuOpen,
            onDismissRequest = { optionsMenuOpen = false },
          ) {
            DropdownMenuItem(
              text = { Text(stringResource(R.string.network_search_hint)) },
              leadingIcon = { Icon(AppIcons.Search, null, Modifier.size(dimens.iconSM)) },
              onClick = {
                optionsMenuOpen = false
                searchExpanded = !searchExpanded
              },
              modifier = Modifier.testTag("network_search_toggle"),
            )
            DropdownMenuItem(
              text = {
                Text(stringResource(if (isPaused) R.string.network_resume else R.string.network_pause))
              },
              leadingIcon = {
                Icon(
                  if (isPaused) AppIcons.Play else AppIcons.Pause,
                  null,
                  tint = if (isPaused) logColors.warnBadge else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(dimens.iconSM),
                )
              },
              onClick = {
                optionsMenuOpen = false
                onTogglePause()
              },
              modifier = Modifier.testTag("network_pause_button"),
            )
          }
        }
      }

      AnimatedVisibility(
        visible = searchExpanded || searchQuery.isNotEmpty(),
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
      ) {
        InspectorSearchBox(
          query = searchQuery,
          placeholder = stringResource(R.string.network_search_hint),
          onQueryChange = onSearchChange,
          inputTestTag = "network_search_input",
          clearTestTag = "network_search_clear",
          modifier = Modifier.padding(horizontal = dimens.spaceMD, vertical = 4.dp),
        )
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
      entry.isSuccess -> MaterialTheme.colorScheme.primary
      entry.statusCode != null && entry.statusCode in 300..399 -> logColors.warnText
      else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 38.dp)
        .clickable(onClick = onClick)
        .padding(horizontal = dimens.spaceMD, vertical = 9.dp)
        .testTag("network_row_${entry.id}"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = entry.displayStatus,
        style = LogMonoStyles.logMessage,
        color = statusColor,
        maxLines = 1,
      )
      Text(
        text = "${entry.method} ${entry.shortPath}",
        style = LogMonoStyles.logMessage,
        color = if (entry.isFailed) logColors.errorText else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      if (entry.durationMs > 0) {
        Text(
          text = "${entry.durationMs}ms",
          style = LogMonoStyles.logMeta,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
          maxLines = 1,
        )
      }
    }
    HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)
  }
}
