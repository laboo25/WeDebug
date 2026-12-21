package com.example.modules.elements

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import com.example.core.model.MetaFilterKind
import com.example.core.model.MetaTagEntry
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

/**
 * Searchable & filterable Meta, OpenGraph/Social, and Link tags viewer extracted from ElementsModule.
 */
@Composable
fun ElementsMetaTab(
  metaTags: List<MetaTagEntry>,
  searchQuery: String,
  onSearchChange: (String) -> Unit,
  onRefresh: () -> Unit,
  onCopyMeta: (MetaTagEntry) -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  var filterKind by remember { mutableStateOf(MetaFilterKind.ALL) }
  val query = searchQuery.trim().lowercase()

  val filtered =
    remember(metaTags, query, filterKind) {
      metaTags.filter { entry ->
        val matchesKind =
          when (filterKind) {
            MetaFilterKind.ALL -> true
            MetaFilterKind.META -> entry.kind == "name" || entry.kind == "charset" || entry.kind == "http-equiv" || entry.kind == "meta"
            MetaFilterKind.SOCIAL -> entry.kind == "property" || entry.key.lowercase().startsWith("og:") || entry.key.lowercase().startsWith("twitter:")
            MetaFilterKind.LINKS -> entry.kind == "link"
          }
        val matchesQuery =
          query.isEmpty() ||
            entry.key.lowercase().contains(query) ||
            entry.value.lowercase().contains(query) ||
            entry.kind.lowercase().contains(query)
        matchesKind && matchesQuery
      }
    }

  Column(modifier = modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surface)
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = dimens.spaceSM, vertical = dimens.spaceXS),
      horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
    ) {
      MetaFilterKind.entries.forEach { kind ->
        FilterChip(
          selected = filterKind == kind,
          onClick = { filterKind = kind },
          label = { Text(text = kind.label, style = LogMonoStyles.badge) },
          modifier = Modifier.testTag("elements_meta_filter_${kind.name.lowercase()}"),
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        )
      }
    }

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
          .padding(
            start = dimens.spaceMD,
            end = if (searchQuery.isNotEmpty()) dimens.spaceXXS else dimens.spaceMD,
          ),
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
              text = stringResource(R.string.elements_meta_search_hint),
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
              .testTag("elements_meta_search_input"),
          )
        }
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { onSearchChange("") }) {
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

    HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)

    when {
      metaTags.isEmpty() -> {
        EmptyStateView(
          icon = AppIcons.Stack,
          title = stringResource(R.string.elements_meta_empty_title),
          description = stringResource(R.string.elements_meta_empty_desc),
          actionLabel = stringResource(R.string.elements_refresh),
          actionTestTag = "elements_meta_refresh_empty",
          onAction = onRefresh,
          modifier = Modifier.weight(1f),
        )
      }
      filtered.isEmpty() -> {
        EmptyStateView(
          icon = AppIcons.Search,
          title = stringResource(R.string.elements_meta_filtered_empty),
          description = stringResource(R.string.storage_filtered_empty_desc),
          modifier = Modifier.weight(1f),
        )
      }
      else -> {
        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
          itemsIndexed(
            filtered,
            key = { index, item -> "${item.kind}_${item.key}_$index" },
            contentType = { _, _ -> "meta_tag" },
          ) { _, entry ->
            Column(modifier = Modifier.fillMaxWidth()) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = dimens.minTouchTarget)
                  .clickable { onCopyMeta(entry) }
                  .padding(start = dimens.spaceMD, top = dimens.spaceXS, bottom = dimens.spaceXS),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimens.spaceSM),
              ) {
                Column(
                  modifier = Modifier
                    .weight(1f)
                    .padding(vertical = dimens.spaceXS),
                  verticalArrangement = Arrangement.spacedBy(dimens.spaceXXS),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
                  ) {
                    StatusBadge(
                      text = entry.kind.uppercase(),
                      accentColor = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                      text = entry.key,
                      style = LogMonoStyles.badge,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Text(
                    text = entry.value.ifBlank { "(empty)" },
                    style = LogMonoStyles.logMessage,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                IconButton(onClick = { onCopyMeta(entry) }) {
                  Icon(
                    imageVector = AppIcons.FileCopy,
                    contentDescription = stringResource(R.string.detail_copy_message),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(dimens.iconSM),
                  )
                }
              }
              HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)
            }
          }
        }
      }
    }
  }
}
