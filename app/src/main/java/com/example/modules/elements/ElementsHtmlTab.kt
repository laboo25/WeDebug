package com.example.modules.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.example.R
import com.example.core.config.AppConfig
import com.example.core.model.ElementsSnapshot
import com.example.core.model.HtmlSliceMode
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

/**
 * HTML snapshot viewer supporting Full/Head/Body slices, live text search with match counter,
 * and optional indentation formatting.
 */
@Composable
fun ElementsHtmlTab(
  snapshot: ElementsSnapshot,
  sliceMode: HtmlSliceMode,
  onSelectSlice: (HtmlSliceMode) -> Unit,
  onRefresh: () -> Unit,
  onCopyHtml: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  var prettyPrint by remember { mutableStateOf(false) }
  var htmlSearch by remember { mutableStateOf("") }

  val rawHtml = remember(snapshot, sliceMode) { snapshot.htmlFor(sliceMode) }
  val displayedHtml =
    remember(rawHtml, prettyPrint) {
      if (prettyPrint && rawHtml.length <= 24_000) formatHtmlBasic(rawHtml) else rawHtml
    }
  val matchCount =
    remember(displayedHtml, htmlSearch) {
      val q = htmlSearch.trim()
      if (q.isEmpty()) 0 else countOccurrencesIgnoreCase(displayedHtml, q)
    }

  Column(modifier = modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surface)
        .padding(horizontal = dimens.spaceSM, vertical = dimens.spaceXS),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = Modifier
          .weight(1f)
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
      ) {
        HtmlSliceMode.entries.forEach { mode ->
          FilterChip(
            selected = sliceMode == mode,
            onClick = { onSelectSlice(mode) },
            label = { Text(text = mode.label, style = LogMonoStyles.badge) },
            modifier = Modifier.testTag("elements_html_slice_${mode.name.lowercase()}"),
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
              ),
          )
        }
        FilterChip(
          selected = prettyPrint,
          onClick = { prettyPrint = !prettyPrint },
          label = { Text(text = stringResource(R.string.elements_html_format), style = LogMonoStyles.badge) },
          modifier = Modifier.testTag("elements_html_pretty_chip"),
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        )
      }
      StatusBadge(
        text = stringResource(R.string.elements_html_chars, rawHtml.length),
        accentColor = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      IconButton(
        onClick = { onCopyHtml(displayedHtml) },
        enabled = displayedHtml.isNotEmpty(),
        modifier = Modifier.testTag("elements_html_copy_button"),
      ) {
        Icon(
          imageVector = AppIcons.FileCopy,
          contentDescription = stringResource(R.string.elements_html_copy),
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(dimens.iconSM),
        )
      }
    }

    // Search bar inside HTML
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surface)
        .padding(horizontal = dimens.spaceSM, vertical = dimens.spaceXS),
      shape = RoundedCornerShape(dimens.radiusMD),
      color = MaterialTheme.colorScheme.surfaceContainer,
      border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = dimens.minTouchTarget)
          .padding(start = dimens.spaceMD, end = dimens.spaceSM),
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
          if (htmlSearch.isEmpty()) {
            Text(
              text = stringResource(R.string.elements_html_search_hint),
              style = LogMonoStyles.logMessage,
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          BasicTextField(
            value = htmlSearch,
            onValueChange = { htmlSearch = it },
            singleLine = true,
            textStyle = LogMonoStyles.logMessage.copy(color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("elements_html_search_input"),
          )
        }
        if (htmlSearch.isNotBlank()) {
          StatusBadge(
            text = "$matchCount",
            accentColor =
              if (matchCount > 0) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
          IconButton(onClick = { htmlSearch = "" }) {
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

    if (snapshot.htmlTruncated && sliceMode == HtmlSliceMode.FULL) {
      Text(
        text =
          stringResource(
            R.string.elements_html_truncated,
            AppConfig.MAX_HTML_SNAPSHOT_CHARS,
            snapshot.htmlTotalLength,
          ),
        style = LogMonoStyles.logMeta,
        color = logColors.warnBadge,
        modifier = Modifier
          .fillMaxWidth()
          .background(logColors.warnBadge.copy(alpha = 0.1f))
          .padding(horizontal = dimens.spaceMD, vertical = dimens.spaceXS),
      )
    }

    HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)

    if (displayedHtml.isEmpty()) {
      EmptyStateView(
        icon = AppIcons.Code,
        title = stringResource(R.string.elements_html_empty_title),
        description = stringResource(R.string.elements_html_empty_desc),
        actionLabel = stringResource(R.string.elements_refresh),
        actionTestTag = "elements_html_refresh_empty",
        onAction = onRefresh,
        modifier = Modifier.weight(1f),
      )
    } else {
      val searchTrimmed = htmlSearch.trim()
      val contentText =
        remember(displayedHtml, searchTrimmed) {
          if (searchTrimmed.isEmpty()) {
            displayedHtml
          } else {
            displayedHtml
              .lineSequence()
              .filter { it.contains(searchTrimmed, ignoreCase = true) }
              .take(120)
              .joinToString("\n")
              .ifBlank { displayedHtml }
          }
        }
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .horizontalScroll(rememberScrollState())
          .padding(dimens.spaceMD),
      ) {
        SelectionContainer {
          Text(
            text = contentText,
            style = LogMonoStyles.logDetail,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

private fun formatHtmlBasic(raw: String): String =
  raw
    .replace(Regex("><"), ">\n<")
    .lineSequence()
    .map { it.trim() }
    .joinToString("\n")

private fun countOccurrencesIgnoreCase(text: String, needle: String): Int {
  if (needle.isEmpty()) return 0
  var count = 0
  var index = 0
  while (true) {
    val found = text.indexOf(needle, startIndex = index, ignoreCase = true)
    if (found < 0) break
    count++
    index = found + needle.length
  }
  return count
}
