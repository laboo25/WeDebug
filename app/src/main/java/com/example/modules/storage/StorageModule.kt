package com.example.modules.storage

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.core.model.StorageItem
import com.example.core.model.StorageSnapshot
import com.example.core.model.StorageType
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets

/**
 * Registered Storage & Cookies Inspector module for viewing, adding, editing, and clearing
 * localStorage, sessionStorage, Cookies, and IndexedDB on the active site.
 */
@Composable
fun StorageModule(
  snapshot: StorageSnapshot,
  activeType: StorageType,
  searchQuery: String,
  javascriptEnabled: Boolean,
  onSelectType: (StorageType) -> Unit,
  onSearchChange: (String) -> Unit,
  onRefresh: () -> Unit,
  onAddItem: () -> Unit,
  onEditItem: (StorageItem) -> Unit,
  onDeleteItem: (StorageItem) -> Unit,
  onClearActiveType: () -> Unit,
  onClearIndexedDbStore: (dbName: String, storeName: String) -> Unit,
  onDeleteIndexedDb: (dbName: String) -> Unit,
  onCopyText: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  var confirmClearOpen by remember { mutableStateOf(false) }

  val activeItems = snapshot.itemsFor(activeType)
  val trimmedQuery = searchQuery.trim().lowercase()
  val filteredItems =
    remember(activeItems, trimmedQuery) {
      if (trimmedQuery.isEmpty()) activeItems
      else activeItems.filter {
        it.key.lowercase().contains(trimmedQuery) || it.value.lowercase().contains(trimmedQuery)
      }
    }

  Surface(
    modifier = modifier.fillMaxSize(),
    color = logColors.consoleBackground,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(bottomSafeWindowInsets()),
    ) {
      // Module header actions
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surface)
          .padding(start = dimens.spaceMD, end = dimens.spaceXS),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = activeType.label,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        StatusBadge(
          text = snapshot.countFor(activeType).toString(),
          accentColor = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(start = dimens.spaceSM),
        )
        if (activeType != StorageType.INDEXED_DB && activeItems.isNotEmpty()) {
          StatusBadge(
            text = IndexedDbBridge.formatBytes(snapshot.byteSizeFor(activeType)),
            accentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = dimens.spaceXS),
          )
        }
        Spacer(modifier = Modifier.weight(1f))

        IconButton(
          onClick = { onCopyText(StorageBridge.exportAsJson(activeType, snapshot)) },
          enabled = snapshot.countFor(activeType) > 0,
          modifier = Modifier.testTag("storage_copy_all_button"),
        ) {
          Icon(
            imageVector = AppIcons.FileCopy,
            contentDescription = stringResource(R.string.storage_copy_json),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconMD),
          )
        }
        IconButton(
          onClick = onRefresh,
          modifier = Modifier.testTag("storage_refresh_button"),
        ) {
          Icon(
            imageVector = AppIcons.Refresh,
            contentDescription = stringResource(R.string.storage_refresh),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconMD),
          )
        }
        if (activeType != StorageType.INDEXED_DB) {
          IconButton(
            onClick = onAddItem,
            enabled = activeType == StorageType.COOKIES || javascriptEnabled,
            modifier = Modifier.testTag("storage_add_button"),
          ) {
            Icon(
              imageVector = AppIcons.Add,
              contentDescription = stringResource(R.string.storage_add),
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(dimens.iconMD),
            )
          }
          IconButton(
            onClick = { confirmClearOpen = true },
            enabled = activeItems.isNotEmpty(),
            modifier = Modifier.testTag("storage_clear_button"),
          ) {
            Icon(
              imageVector = AppIcons.DeleteBin,
              contentDescription = stringResource(R.string.storage_clear, activeType.label),
              modifier = Modifier.size(dimens.iconMD),
            )
          }
        }
      }

      if (snapshot.isLoading) {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
      }

      // Sub-type chips + search box
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surface)
          .padding(horizontal = dimens.spaceSM, vertical = dimens.spaceXS),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceXS),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
        ) {
          StorageType.entries.forEach { type ->
            val count = snapshot.countFor(type)
            FilterChip(
              selected = activeType == type,
              onClick = { onSelectType(type) },
              label = {
                Text(
                  text = "${type.label} ($count)",
                  style = LogMonoStyles.badge,
                )
              },
              modifier = Modifier.testTag("storage_chip_${type.name.lowercase()}"),
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
          }
        }

        Surface(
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
                  text = stringResource(R.string.storage_search_hint),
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
                  .testTag("storage_search_input"),
              )
            }
            if (searchQuery.isNotEmpty()) {
              IconButton(
                onClick = { onSearchChange("") },
                modifier = Modifier.testTag("storage_search_clear"),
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
      }

      HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)

      when {
        activeType != StorageType.COOKIES && !javascriptEnabled -> {
          EmptyStateView(
            icon = AppIcons.Database,
            title = activeType.label,
            description = stringResource(R.string.storage_js_disabled),
            modifier = Modifier.weight(1f),
          )
        }
        activeType == StorageType.INDEXED_DB -> {
          IndexedDbView(
            databases = snapshot.indexedDbs,
            supported = snapshot.indexedDbSupported,
            errorMessage = snapshot.indexedDbError,
            searchQuery = searchQuery,
            onClearStore = onClearIndexedDbStore,
            onDeleteDatabase = onDeleteIndexedDb,
            onCopyText = onCopyText,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f),
          )
        }
        activeItems.isEmpty() -> {
          EmptyStateView(
            icon = AppIcons.Database,
            title = stringResource(R.string.storage_empty_title, activeType.label),
            description = stringResource(R.string.storage_empty_desc, activeType.label),
            actionLabel = stringResource(R.string.storage_add),
            actionTestTag = "storage_empty_add_button",
            onAction = onAddItem,
            modifier = Modifier.weight(1f),
          )
        }
        filteredItems.isEmpty() -> {
          EmptyStateView(
            icon = AppIcons.Search,
            title = stringResource(R.string.storage_filtered_empty_title),
            description = stringResource(R.string.storage_filtered_empty_desc),
            modifier = Modifier.weight(1f),
          )
        }
        else -> {
          LazyColumn(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .testTag("storage_item_list"),
          ) {
            items(
              items = filteredItems,
              key = { "${activeType.name}:${it.key}" },
              contentType = { "storage_item" },
            ) { item ->
              StorageEntryRow(
                item = item,
                onClick = { onEditItem(item) },
                onDelete = { onDeleteItem(item) },
              )
            }
          }
        }
      }
    }
  }

  if (confirmClearOpen) {
    AlertDialog(
      onDismissRequest = { confirmClearOpen = false },
      title = {
        Text(text = stringResource(R.string.storage_clear_confirm_title, activeType.label))
      },
      text = {
        Text(text = stringResource(R.string.storage_clear_confirm_body, activeType.label))
      },
      confirmButton = {
        TextButton(
          onClick = {
            confirmClearOpen = false
            onClearActiveType()
          },
          modifier = Modifier.testTag("storage_clear_confirm_button"),
        ) {
          Text(
            text = stringResource(R.string.storage_confirm_clear),
            color = MaterialTheme.colorScheme.error,
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmClearOpen = false }) {
          Text(text = stringResource(R.string.storage_cancel))
        }
      },
    )
  }
}

@Composable
private fun StorageEntryRow(
  item: StorageItem,
  onClick: () -> Unit,
  onDelete: () -> Unit,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors

  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = dimens.minTouchTarget)
        .clickable(onClick = onClick)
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
          Text(
            text = item.key,
            style = LogMonoStyles.badge,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          Text(
            text = IndexedDbBridge.formatBytes(item.byteSize),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Text(
          text = item.value.ifEmpty { "(empty)" },
          style = LogMonoStyles.logMessage,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
      IconButton(
        onClick = onDelete,
        modifier = Modifier.testTag("storage_delete_${item.key}"),
      ) {
        Icon(
          imageVector = AppIcons.DeleteBin,
          contentDescription = stringResource(R.string.cd_delete_item),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(dimens.iconSM),
        )
      }
    }
    HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)
  }
}
