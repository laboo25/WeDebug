package com.example.modules.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.PageFontEntry
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

/**
 * Dedicated Fonts tab displaying every font family detected on the page via `document.fonts`
 * and computed styles — with load status dot, usage count, weights, sizes, and 1-tap copy.
 */
@Composable
fun ElementsFontsTab(
  fonts: List<PageFontEntry>,
  onRefresh: () -> Unit,
  onCopyText: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors

  if (fonts.isEmpty()) {
    EmptyStateView(
      icon = AppIcons.Edit,
      title = stringResource(R.string.elements_fonts_empty_title),
      description = stringResource(R.string.elements_fonts_empty_desc),
      actionLabel = stringResource(R.string.elements_refresh),
      actionTestTag = "elements_fonts_refresh_empty",
      onAction = onRefresh,
      modifier = modifier,
    )
    return
  }

  val loadedCount = remember(fonts) { fonts.count { it.status.equals("loaded", ignoreCase = true) } }

  Column(modifier = modifier.fillMaxSize()) {
    Text(
      text = stringResource(R.string.elements_fonts_summary, fonts.size, loadedCount),
      style = LogMonoStyles.logMeta,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = dimens.spaceMD, vertical = 10.dp),
    )
    HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)

    LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
      itemsIndexed(items = fonts, key = { idx, f -> "font_${idx}_${f.family}" }) { idx, font ->
        val isLoaded = font.status.equals("loaded", ignoreCase = true)
        val dotColor =
          when {
            isLoaded -> logColors.securitySecure
            font.status.equals("loading", ignoreCase = true) -> logColors.warnBadge
            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
          }

        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 56.dp)
              .clickable { onCopyText("font-family: \"${font.family}\";") }
              .padding(horizontal = dimens.spaceMD, vertical = 10.dp)
              .testTag("elements_font_row_$idx"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor),
            )
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = font.family,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f, fill = false),
                )
                Text(
                  text = "${font.count}×",
                  style = LogMonoStyles.logMeta,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              val details = buildList {
                add(font.status)
                if (font.weights.isNotEmpty()) add("w: ${font.weights.joinToString(", ")}")
                if (font.sizes.isNotEmpty()) add("sz: ${font.sizes.joinToString(", ")}")
              }.joinToString(" · ")
              Text(
                text = details,
                style = LogMonoStyles.logMeta,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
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
