package com.example.modules.console

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.example.ui.components.ConsoleFilterBar
import com.example.ui.components.ConsoleLogRow
import com.example.ui.components.EmptyStateView
import com.example.ui.components.InspectorSearchToggleButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

/**
 * Registered Console Inspector module with a single compact action strip (no redundant header),
 * collapsible search, semantic level pills, live/paused buffering, and quick-snippet JS REPL.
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
    color = logColors.consoleBackground,
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Compact action strip replacing the redundant duplicate module title row
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surface)
          .padding(start = dimens.spaceSM, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        StatusBadge(
          text = if (isPaused) "PAUSED" else "LIVE",
          accentColor = if (isPaused) logColors.warnBadge else logColors.statusActiveDot,
          showDot = true,
        )
        if (preserveLogs) {
          StatusBadge(
            text = "KEEP",
            accentColor = MaterialTheme.colorScheme.primary,
            outlined = true,
            modifier = Modifier.padding(start = 6.dp),
          )
        }

        Spacer(modifier = Modifier.weight(1f))

        InspectorSearchToggleButton(
          expanded = searchExpanded,
          hasActiveQuery = searchQuery.isNotEmpty(),
          onClick = {
            if (searchExpanded && searchQuery.isNotEmpty()) {
              onSearchChange("")
              searchExpanded = false
            } else {
              searchExpanded = !searchExpanded
            }
          },
          modifier = Modifier.testTag("console_search_toggle"),
        )
        IconButton(
          onClick = onToggleAutoScroll,
          modifier = Modifier.testTag("console_autoscroll_button"),
        ) {
          Icon(
            imageVector = AppIcons.SkipDown,
            contentDescription = stringResource(R.string.console_auto_scroll),
            tint =
              if (autoScrollEnabled) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconSM + 2.dp),
          )
        }
        IconButton(
          onClick = onTogglePause,
          modifier = Modifier.testTag("console_pause_button"),
        ) {
          Icon(
            imageVector = if (isPaused) AppIcons.Play else AppIcons.Pause,
            contentDescription =
              stringResource(if (isPaused) R.string.console_resume else R.string.console_pause),
            tint =
              if (isPaused) logColors.warnBadge
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconMD),
          )
        }
        IconButton(
          onClick = onCopyAll,
          enabled = filteredLogs.isNotEmpty(),
          modifier = Modifier.testTag("console_copy_all_button"),
        ) {
          Icon(
            imageVector = AppIcons.FileCopy,
            contentDescription = stringResource(R.string.console_copy_all),
            modifier = Modifier.size(dimens.iconSM + 1.dp),
          )
        }
        IconButton(
          onClick = onClearLogs,
          enabled = logs.isNotEmpty(),
          modifier = Modifier.testTag("console_clear_button"),
        ) {
          Icon(
            imageVector = AppIcons.DeleteBin,
            contentDescription = stringResource(R.string.console_clear),
            modifier = Modifier.size(dimens.iconSM + 2.dp),
          )
        }
      }

      AnimatedVisibility(visible = isPaused) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(logColors.warnRowBg)
            .padding(horizontal = dimens.spaceMD, vertical = 5.dp),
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

      ConsoleFilterBar(
        searchQuery = searchQuery,
        searchExpanded = searchExpanded,
        selectedLevels = selectedLevels,
        levelCounts = levelCounts,
        totalCount = logs.size,
        onSearchChange = onSearchChange,
        onToggleLevel = onToggleLevel,
        onClearLevels = onClearLevels,
        modifier = Modifier.background(MaterialTheme.colorScheme.surface),
      )

      HorizontalDivider(thickness = dimens.borderThin, color = MaterialTheme.colorScheme.outlineVariant)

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
