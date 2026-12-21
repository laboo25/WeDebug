package com.example.modules.console

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.ConsoleLogEntry
import com.example.core.model.LogLevel
import com.example.core.registry.LogLevelRegistry
import com.example.ui.components.ConsoleLogRow
import com.example.ui.components.EmptyStateView
import com.example.ui.components.InspectorPillChip
import com.example.ui.components.InspectorSearchBox
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

/**
 * Clean minimal Console module matching the reference screenshot:
 * ONE single filter row (`All  Log  Info  Warn  Error` + `Trash` + `⋮`), flat single-line-first
 * timestamp + colored monospace logs, and sleek bottom REPL bar.
 */
@Composable
fun ConsoleModule(
  logs: List<ConsoleLogEntry>,
  filteredLogs: List<ConsoleLogEntry>,
  levelCounts: Map<LogLevel, Int>,
  searchQuery: String,
  selectedLevels: Set<LogLevel>,
  isPaused: Boolean,
  bufferedWhilePaused: Int,
  autoScrollEnabled: Boolean,
  preserveLogs: Boolean,
  jsCommandInput: String,
  jsCommandHistory: List<String>,
  javascriptEnabled: Boolean,
  onSearchChange: (String) -> Unit,
  onToggleLevel: (LogLevel) -> Unit,
  onClearLevels: () -> Unit,
  onResetFilters: () -> Unit,
  onTogglePause: () -> Unit,
  onToggleAutoScroll: () -> Unit,
  onCopyAll: () -> Unit,
  onClearLogs: () -> Unit,
  onSelectLog: (ConsoleLogEntry) -> Unit,
  onJsInputChange: (String) -> Unit,
  onRunJs: () -> Unit,
  onSelectJsHistory: (String) -> Unit,
  onClearJsHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  val listState = rememberLazyListState()
  var searchExpanded by rememberSaveable { mutableStateOf(false) }
  var optionsMenuOpen by remember { mutableStateOf(false) }

  LaunchedEffect(filteredLogs.size, autoScrollEnabled, isPaused) {
    if (autoScrollEnabled && !isPaused && filteredLogs.isNotEmpty()) {
      val lastIndex = filteredLogs.lastIndex
      val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
      if (lastIndex - lastVisible > 8) {
        listState.scrollToItem(lastIndex)
      } else {
        listState.animateScrollToItem(lastIndex)
      }
    }
  }

  Surface(
    modifier = modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.surface,
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Single calm row: outlined filter pills on left, Trash & overflow menu on right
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
          InspectorPillChip(
            label = "All",
            selected = selectedLevels.isEmpty(),
            accentColor = MaterialTheme.colorScheme.primary,
            onClick = onClearLevels,
            modifier = Modifier.testTag("filter_chip_all"),
          )
          LogLevelRegistry.orderedLevels.forEach { level ->
            val meta = LogLevelRegistry.metaFor(level)
            val visuals = LogLevelRegistry.visualsFor(level, logColors)
            InspectorPillChip(
              label = meta.displayName,
              selected = level in selectedLevels,
              accentColor = visuals.badgeColor,
              onClick = { onToggleLevel(level) },
              modifier = Modifier.testTag("filter_chip_${level.name.lowercase()}"),
            )
          }
        }

        IconButton(
          onClick = onClearLogs,
          enabled = logs.isNotEmpty(),
          modifier = Modifier.testTag("console_clear_button"),
        ) {
          Icon(
            imageVector = AppIcons.DeleteBin,
            contentDescription = stringResource(R.string.console_clear),
            tint =
              if (logs.isNotEmpty()) MaterialTheme.colorScheme.onSurfaceVariant
              else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
            modifier = Modifier.size(dimens.iconMD),
          )
        }

        Box {
          IconButton(
            onClick = { optionsMenuOpen = true },
            modifier = Modifier.testTag("console_more_button"),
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
              text = { Text(stringResource(R.string.console_search_hint)) },
              leadingIcon = { Icon(AppIcons.Search, null, Modifier.size(dimens.iconSM)) },
              onClick = {
                optionsMenuOpen = false
                searchExpanded = !searchExpanded
              },
              modifier = Modifier.testTag("console_search_toggle"),
            )
            DropdownMenuItem(
              text = {
                Text(stringResource(if (isPaused) R.string.console_resume else R.string.console_pause))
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
              modifier = Modifier.testTag("console_pause_button"),
            )
            DropdownMenuItem(
              text = { Text(stringResource(R.string.console_auto_scroll)) },
              leadingIcon = {
                Icon(
                  AppIcons.SkipDown,
                  null,
                  tint = if (autoScrollEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(dimens.iconSM),
                )
              },
              trailingIcon =
                if (autoScrollEnabled) {
                  { Icon(AppIcons.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(dimens.iconSM)) }
                } else null,
              onClick = {
                optionsMenuOpen = false
                onToggleAutoScroll()
              },
              modifier = Modifier.testTag("console_autoscroll_button"),
            )
            DropdownMenuItem(
              text = { Text(stringResource(R.string.console_copy_all)) },
              leadingIcon = { Icon(AppIcons.FileCopy, null, Modifier.size(dimens.iconSM)) },
              enabled = filteredLogs.isNotEmpty(),
              onClick = {
                optionsMenuOpen = false
                onCopyAll()
              },
              modifier = Modifier.testTag("console_copy_all_button"),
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
          placeholder = stringResource(R.string.console_search_hint),
          onQueryChange = onSearchChange,
          inputTestTag = "console_search_input",
          clearTestTag = "console_search_clear",
          modifier = Modifier.padding(horizontal = dimens.spaceMD, vertical = 4.dp),
        )
      }

      AnimatedVisibility(visible = isPaused) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(logColors.warnRowBg)
            .padding(horizontal = dimens.spaceMD, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceSM),
        ) {
          Text(
            text = stringResource(R.string.console_paused_banner, bufferedWhilePaused),
            style = LogMonoStyles.logMeta,
            color = logColors.warnBadge,
          )
        }
      }

      HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)

      when {
        logs.isEmpty() -> {
          EmptyStateView(
            icon = AppIcons.TerminalBox,
            title = stringResource(R.string.console_empty_title),
            description = stringResource(R.string.console_empty_desc),
            modifier = Modifier.weight(1f),
          )
        }
        filteredLogs.isEmpty() -> {
          EmptyStateView(
            icon = AppIcons.FilterOff,
            title = stringResource(R.string.console_filtered_empty_title),
            description = stringResource(R.string.console_filtered_empty_desc),
            actionLabel = stringResource(R.string.console_clear_filters),
            actionTestTag = "console_reset_filters_button",
            onAction = onResetFilters,
            modifier = Modifier.weight(1f),
          )
        }
        else -> {
          LazyColumn(
            state = listState,
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .testTag("console_log_list"),
          ) {
            items(
              items = filteredLogs,
              key = { it.id },
              contentType = { "console_log" },
            ) { entry ->
              ConsoleLogRow(
                entry = entry,
                onClick = { onSelectLog(entry) },
              )
            }
          }
        }
      }

      ConsoleReplBar(
        input = jsCommandInput,
        history = jsCommandHistory,
        javascriptEnabled = javascriptEnabled,
        onInputChange = onJsInputChange,
        onRunCommand = onRunJs,
        onSelectHistory = onSelectJsHistory,
        onClearHistory = onClearJsHistory,
      )
    }
  }
}
