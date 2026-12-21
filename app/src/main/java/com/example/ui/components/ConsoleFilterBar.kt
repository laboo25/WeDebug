package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.LogLevel
import com.example.core.registry.LogLevelRegistry
import com.example.ui.theme.WeDebugStyle

/**
 * Compact console filter bar using shared [InspectorSearchBox] (collapsible) and full-width
 * semantic [InspectorPillChip] level filters with live counts.
 */
@Composable
fun ConsoleFilterBar(
  searchQuery: String,
  searchExpanded: Boolean,
  selectedLevels: Set<LogLevel>,
  levelCounts: Map<LogLevel, Int>,
  totalCount: Int,
  onSearchChange: (String) -> Unit,
  onToggleLevel: (LogLevel) -> Unit,
  onClearLevels: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = dimens.spaceSM),
  ) {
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
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
      )
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      InspectorPillChip(
        label = "All",
        count = totalCount,
        selected = selectedLevels.isEmpty(),
        accentColor = MaterialTheme.colorScheme.primary,
        onClick = onClearLevels,
        modifier = Modifier.testTag("filter_chip_all"),
      )

      LogLevelRegistry.orderedLevels.forEach { level ->
        val meta = LogLevelRegistry.metaFor(level)
        val visuals = LogLevelRegistry.visualsFor(level, logColors)
        val count = levelCounts[level] ?: 0
        InspectorPillChip(
          label = meta.displayName,
          count = count,
          selected = level in selectedLevels,
          accentColor = visuals.badgeColor,
          showDot = true,
          dimWhenZero = true,
          onClick = { onToggleLevel(level) },
          modifier = Modifier.testTag("filter_chip_${level.name.lowercase()}"),
        )
      }
    }
  }
}
