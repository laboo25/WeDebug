package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.example.R
import com.example.core.model.LogLevel
import com.example.core.registry.LogLevelRegistry
import com.example.ui.theme.AppIcons
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.LogMonoStyles

/**
 * Reusable filter bar combining a compact search input and multi-select log level chips with live
 * entry counts.
 */
@Composable
fun ConsoleFilterBar(
  searchQuery: String,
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
          .padding(start = dimens.spaceMD, end = if (searchQuery.isNotEmpty()) dimens.spaceXXS else dimens.spaceMD),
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
              text = stringResource(R.string.console_search_hint),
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
              .testTag("console_search_input"),
          )
        }
        if (searchQuery.isNotEmpty()) {
          IconButton(
            onClick = { onSearchChange("") },
            modifier = Modifier.testTag("console_search_clear"),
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
      verticalAlignment = Alignment.CenterVertically,
    ) {
      FilterChip(
        selected = selectedLevels.isEmpty(),
        onClick = onClearLevels,
        label = {
          Text(
            text = "All ($totalCount)",
            style = LogMonoStyles.badge,
          )
        },
        modifier = Modifier.testTag("filter_chip_all"),
        colors =
          FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
          ),
      )

      LogLevelRegistry.orderedLevels.forEach { level ->
        val meta = LogLevelRegistry.metaFor(level)
        val visuals = LogLevelRegistry.visualsFor(level, logColors)
        val count = levelCounts[level] ?: 0
        val selected = level in selectedLevels
        FilterChip(
          selected = selected,
          onClick = { onToggleLevel(level) },
          label = {
            Text(
              text = "${meta.displayName} ($count)",
              style = LogMonoStyles.badge,
            )
          },
          modifier = Modifier.testTag("filter_chip_${level.name.lowercase()}"),
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = visuals.badgeColor.copy(alpha = 0.22f),
              selectedLabelColor = visuals.badgeColor,
              labelColor = if (count > 0) visuals.textColor else MaterialTheme.colorScheme.onSurfaceVariant,
            ),
          border =
            FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = selected,
              selectedBorderColor = visuals.badgeColor.copy(alpha = 0.65f),
            ),
        )
      }
    }
  }
}
