package com.example.modules.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.PageColorEntry
import com.example.ui.components.EmptyStateView
import com.example.ui.components.InspectorPillChip
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

private enum class ColorRoleFilter(val key: String?, val labelRes: Int) {
  ALL(null, R.string.elements_colors_filter_all),
  TEXT("text", R.string.elements_colors_filter_text),
  BG("bg", R.string.elements_colors_filter_bg),
  BORDER("border", R.string.elements_colors_filter_border),
}

/**
 * Dedicated Color Palette tab showing every color actually rendered on the page,
 * filterable by role (All / Text / Bg / Border), with a quick swatch strip and 1-tap HEX copy.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ElementsColorsTab(
  colors: List<PageColorEntry>,
  onRefresh: () -> Unit,
  onCopyText: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  var activeRole by remember { mutableStateOf(ColorRoleFilter.ALL) }

  if (colors.isEmpty()) {
    EmptyStateView(
      icon = AppIcons.Shape,
      title = stringResource(R.string.elements_colors_empty_title),
      description = stringResource(R.string.elements_colors_empty_desc),
      actionLabel = stringResource(R.string.elements_refresh),
      actionTestTag = "elements_colors_refresh_empty",
      onAction = onRefresh,
      modifier = modifier,
    )
    return
  }

  val filtered =
    remember(colors, activeRole) {
      val roleKey = activeRole.key
      if (roleKey == null) colors
      else colors.filter { roleKey in it.roles }
    }

  Column(modifier = modifier.fillMaxSize()) {
    // Role filter chips: All / Text / Bg / Border
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = dimens.spaceMD, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      ColorRoleFilter.entries.forEach { role ->
        val count = remember(colors, role) {
          if (role.key == null) colors.size else colors.count { role.key in it.roles }
        }
        InspectorPillChip(
          label = stringResource(role.labelRes),
          count = count,
          selected = activeRole == role,
          accentColor = MaterialTheme.colorScheme.primary,
          onClick = { activeRole = role },
          modifier = Modifier.testTag("elements_colors_filter_${role.name.lowercase()}"),
        )
      }
    }

    HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)

    LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
      // Visual swatch strip overview (tap any swatch to copy HEX)
      if (filtered.isNotEmpty()) {
        item(key = "palette_swatch_grid") {
          FlowRow(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = dimens.spaceMD, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            filtered.take(24).forEachIndexed { idx, entry ->
              val composeColor = remember(entry.hex) {
                parseCssColorOrNull(entry.hex) ?: Color.Transparent
              }
              Box(
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .clickable { onCopyText(entry.hex) }
                  .testTag("elements_palette_swatch_$idx"),
                contentAlignment = Alignment.Center,
              ) {
                Surface(
                  modifier = Modifier.size(32.dp),
                  shape = RoundedCornerShape(8.dp),
                  color = composeColor,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  content = {},
                )
              }
            }
          }
          HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)
        }
      }

      // Detailed color list
      itemsIndexed(items = filtered, key = { idx, c -> "color_${idx}_${c.hex}" }) { idx, entry ->
        val composeColor = remember(entry.hex) {
          parseCssColorOrNull(entry.hex) ?: Color.Transparent
        }
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 52.dp)
              .clickable { onCopyText(entry.hex) }
              .padding(horizontal = dimens.spaceMD, vertical = 8.dp)
              .testTag("elements_color_row_$idx"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Surface(
              modifier = Modifier.size(26.dp),
              shape = CircleShape,
              color = composeColor,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              content = {},
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = entry.hex,
                  style = LogMonoStyles.badge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "${entry.count}×",
                  style = LogMonoStyles.logMeta,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Text(
                text = "${entry.rgba} · ${entry.roles.sorted().joinToString(" · ")}",
                style = LogMonoStyles.logMeta,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Icon(
              imageVector = AppIcons.FileCopy,
              contentDescription = stringResource(R.string.elements_copy),
              tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
              modifier = Modifier.size(15.dp),
            )
          }
          HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)
        }
      }
    }
  }
}
