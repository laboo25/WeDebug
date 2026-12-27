package com.example.modules.elements

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.CssPropertyEntry
import com.example.core.model.CssSheetEntry
import com.example.ui.components.EmptyStateView
import com.example.ui.components.InspectorPillChip
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

private enum class CssFilterMode(val label: String) {
  ALL("All"),
  SHEETS("Sheets"),
  VARIABLES("Variables"),
}

/**
 * Dedicated CSS Inspector tab showing loaded stylesheets (inline `<style>` and external `<link>`),
 * rule counts, expandable rule previews, and searchable `:root` CSS custom properties with swatches.
 */
@Composable
fun ElementsCssTab(
  sheets: List<CssSheetEntry>,
  variables: List<CssPropertyEntry>,
  onRefresh: () -> Unit,
  onCopyText: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  var filterMode by remember { mutableStateOf(CssFilterMode.ALL) }
  var varQuery by remember { mutableStateOf("") }
  var expandedSheetKeys by remember { mutableStateOf(emptySet<Int>()) }

  if (sheets.isEmpty() && variables.isEmpty()) {
    EmptyStateView(
      icon = AppIcons.Code,
      title = stringResource(R.string.elements_css_empty_title),
      description = stringResource(R.string.elements_css_empty_desc),
      actionLabel = stringResource(R.string.elements_refresh),
      actionTestTag = "elements_css_refresh_empty",
      onAction = onRefresh,
      modifier = modifier,
    )
    return
  }

  val filteredVars =
    remember(variables, varQuery) {
      val q = varQuery.trim().lowercase()
      if (q.isEmpty()) variables
      else variables.filter { it.name.lowercase().contains(q) || it.value.lowercase().contains(q) }
    }

  Column(modifier = modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = dimens.spaceMD, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      CssFilterMode.entries.forEach { mode ->
        val count =
          when (mode) {
            CssFilterMode.ALL -> sheets.size + variables.size
            CssFilterMode.SHEETS -> sheets.size
            CssFilterMode.VARIABLES -> variables.size
          }
        InspectorPillChip(
          label = mode.label,
          count = count,
          selected = filterMode == mode,
          accentColor = MaterialTheme.colorScheme.primary,
          onClick = { filterMode = mode },
          modifier = Modifier.testTag("elements_css_filter_${mode.name.lowercase()}"),
        )
      }
    }

    if (filterMode != CssFilterMode.SHEETS && variables.isNotEmpty()) {
      Box(modifier = Modifier.padding(horizontal = dimens.spaceMD, vertical = 4.dp)) {
        SoftMonoInput(
          value = varQuery,
          onValueChange = { varQuery = it },
          placeholder = stringResource(R.string.elements_css_search_hint),
          leading = {
            Icon(
              imageVector = AppIcons.Search,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(15.dp),
            )
          },
          trailing = if (varQuery.isNotEmpty()) {
            {
              IconButton(onClick = { varQuery = "" }) {
                Icon(
                  imageVector = AppIcons.Close,
                  contentDescription = stringResource(R.string.cd_clear_search),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(15.dp),
                )
              }
            }
          } else null,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("elements_css_var_search_input"),
        )
      }
    }

    HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)

    LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
      if (filterMode != CssFilterMode.VARIABLES && sheets.isNotEmpty()) {
        item(key = "css_sheets_header") {
          Text(
            text = "${stringResource(R.string.elements_css_sheets_title)} (${sheets.size})",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = dimens.spaceMD, vertical = 10.dp),
          )
        }
        itemsIndexed(items = sheets, key = { idx, sh -> "sheet_${idx}_${sh.source}" }) { idx, sheet ->
          val expanded = idx in expandedSheetKeys
          val canExpand = sheet.previewRules.isNotEmpty()
          val shortSource =
            if (sheet.isInline) sheet.source
            else sheet.source.substringAfterLast('/').substringBefore('?').ifBlank { sheet.source }

          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = dimens.minTouchTarget)
                .clickable(enabled = canExpand) {
                  expandedSheetKeys = if (expanded) expandedSheetKeys - idx else expandedSheetKeys + idx
                }
                .padding(start = dimens.spaceMD, end = 4.dp, top = 6.dp, bottom = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              if (canExpand) {
                Icon(
                  imageVector = if (expanded) AppIcons.ArrowDownS else AppIcons.ArrowRightS,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(dimens.iconSM),
                )
              } else {
                Spacer(modifier = Modifier.size(dimens.iconSM))
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = shortSource,
                  style = LogMonoStyles.badge,
                  color =
                    if (sheet.isInline) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text =
                    if (sheet.isCrossOrigin) stringResource(R.string.elements_css_cross_origin)
                    else stringResource(R.string.elements_css_rules_count, sheet.ruleCount),
                  style = LogMonoStyles.logMeta,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                )
              }
              IconButton(
                onClick = { onCopyText(sheet.source) },
                modifier = Modifier.testTag("elements_css_sheet_copy_$idx"),
              ) {
                Icon(
                  imageVector = AppIcons.FileCopy,
                  contentDescription = stringResource(R.string.elements_copy),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(dimens.iconSM),
                )
              }
            }
            AnimatedVisibility(visible = expanded) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(MaterialTheme.colorScheme.surfaceContainerLow)
                  .padding(horizontal = dimens.spaceMD, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                sheet.previewRules.forEach { rule ->
                  Text(
                    text = rule,
                    style = LogMonoStyles.logMeta,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                      .fillMaxWidth()
                      .clickable { onCopyText(rule) }
                      .padding(vertical = 2.dp),
                  )
                }
              }
            }
            HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)
          }
        }
      }

      if (filterMode != CssFilterMode.SHEETS && filteredVars.isNotEmpty()) {
        item(key = "css_vars_header") {
          Text(
            text = "${stringResource(R.string.elements_css_vars_title)} (${filteredVars.size})",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = dimens.spaceMD, vertical = 10.dp),
          )
        }
        itemsIndexed(items = filteredVars, key = { idx, v -> "var_${idx}_${v.name}" }) { _, cssVar ->
          KeyValueSwatchRow(
            name = cssVar.name,
            value = cssVar.value,
            swatchColor = remember(cssVar.value) { parseCssColorOrNull(cssVar.value) },
            onClick = { onCopyText("${cssVar.name}: ${cssVar.value};") },
            trailing = {
              Icon(
                imageVector = AppIcons.FileCopy,
                contentDescription = stringResource(R.string.elements_copy),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.size(14.dp),
              )
            },
          )
        }
      }
    }
  }
}
