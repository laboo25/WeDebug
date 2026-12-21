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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.core.model.ConsoleLogEntry
import com.example.core.model.InspectorModuleId
import com.example.core.model.LogLevel
import com.example.core.registry.InspectorRegistry
import com.example.ui.components.ConsoleFilterBar
import com.example.ui.components.ConsoleLogRow
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AppIcons
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.LogMonoStyles

/**
 * Registered Console Inspector module displaying live Android WebView console.* messages with
 * filtering, search, pause/resume buffering, auto-scroll, copy-all, and clear controls.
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
  val descriptor = InspectorRegistry.findById(InspectorModuleId.CONSOLE)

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
      // Module header bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surface)
          .padding(start = dimens.spaceMD, end = dimens.spaceXS),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = descriptor.icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(dimens.iconSM),
        )
        Text(
          text = descriptor.label,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(start = dimens.spaceSM, end = dimens.spaceSM),
        )
        StatusBadge(
          text = logs.size.toString(),
          accentColor = if (isPaused) logColors.warnBadge else logColors.statusActiveDot,
          showDot = !isPaused,
        )
        if (preserveLogs) {
          StatusBadge(
            text = "KEEP",
            accentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = dimens.spaceXS),
          )
        }

        Spacer(modifier = Modifier.weight(1f))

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
            modifier = Modifier.size(dimens.iconSM),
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
            modifier = Modifier.size(dimens.iconSM),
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
            modifier = Modifier.size(dimens.iconMD),
          )
        }
      }

      HorizontalDivider(thickness = dimens.borderThin, color = MaterialTheme.colorScheme.outlineVariant)

      AnimatedVisibility(visible = isPaused) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(logColors.warnRowBg)
            .padding(horizontal = dimens.spaceMD, vertical = dimens.spaceXS),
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
        selectedLevels = selectedLevels,
        levelCounts = levelCounts,
        totalCount = logs.size,
        onSearchChange = onSearchChange,
        onToggleLevel = onToggleLevel,
        onClearLevels = onClearLevels,
        modifier = Modifier.background(MaterialTheme.colorScheme.surface),
      )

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
