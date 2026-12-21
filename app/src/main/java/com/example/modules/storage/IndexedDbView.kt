package com.example.modules.storage

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.example.R
import com.example.core.model.IndexedDbDatabaseSnapshot
import com.example.core.model.IndexedDbRecord
import com.example.core.model.IndexedDbStoreSnapshot
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

/**
 * Interactive IndexedDB browser rendered inside the Storage module.
 * Lists databases, expandable object stores, capped record previews, copy, clear store, and delete DB.
 */
@Composable
fun IndexedDbView(
  databases: List<IndexedDbDatabaseSnapshot>,
  supported: Boolean,
  errorMessage: String?,
  searchQuery: String,
  onClearStore: (dbName: String, storeName: String) -> Unit,
  onDeleteDatabase: (dbName: String) -> Unit,
  onCopyText: (String) -> Unit,
  onRefresh: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val trimmed = searchQuery.trim().lowercase()
  var pendingDeleteDb by remember { mutableStateOf<String?>(null) }
  var pendingClearStore by remember { mutableStateOf<Pair<String, String>?>(null) }

  val filteredDbs =
    remember(databases, trimmed) {
      if (trimmed.isEmpty()) databases
      else databases.mapNotNull { db ->
        val dbMatches = db.name.lowercase().contains(trimmed)
        val matchedStores =
          if (dbMatches) db.stores
          else db.stores.mapNotNull { store ->
            val storeMatches = store.name.lowercase().contains(trimmed)
            val matchedRecords =
              if (storeMatches) store.records
              else store.records.filter {
                it.key.lowercase().contains(trimmed) || it.value.lowercase().contains(trimmed)
              }
            if (storeMatches || matchedRecords.isNotEmpty()) {
              store.copy(records = matchedRecords)
            } else {
              null
            }
          }
        if (dbMatches || matchedStores.isNotEmpty()) db.copy(stores = matchedStores) else null
      }
    }

  when {
    !supported || (errorMessage != null && databases.isEmpty()) -> {
      EmptyStateView(
        icon = AppIcons.Database,
        title = stringResource(R.string.idb_unavailable_title),
        description = errorMessage ?: stringResource(R.string.idb_empty_desc),
        actionLabel = stringResource(R.string.storage_refresh),
        actionTestTag = "idb_retry_button",
        onAction = onRefresh,
        modifier = modifier,
      )
    }
    databases.isEmpty() -> {
      EmptyStateView(
        icon = AppIcons.Database,
        title = stringResource(R.string.idb_empty_title),
        description = stringResource(R.string.idb_empty_desc),
        actionLabel = stringResource(R.string.storage_refresh),
        actionTestTag = "idb_refresh_empty_button",
        onAction = onRefresh,
        modifier = modifier,
      )
    }
    filteredDbs.isEmpty() -> {
      EmptyStateView(
        icon = AppIcons.Search,
        title = stringResource(R.string.storage_filtered_empty_title),
        description = stringResource(R.string.storage_filtered_empty_desc),
        modifier = modifier,
      )
    }
    else -> {
      LazyColumn(
        modifier = modifier
          .fillMaxWidth()
          .testTag("idb_database_list"),
        contentPadding = PaddingValues(dimens.spaceSM),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceSM),
      ) {
        items(items = filteredDbs, key = { it.name }) { db ->
          IndexedDbCard(
            database = db,
            onRequestClearStore = { storeName -> pendingClearStore = db.name to storeName },
            onRequestDeleteDb = { pendingDeleteDb = db.name },
            onCopyText = onCopyText,
          )
        }
      }
    }
  }

  pendingDeleteDb?.let { dbName ->
    AlertDialog(
      onDismissRequest = { pendingDeleteDb = null },
      title = { Text(text = stringResource(R.string.idb_delete_db_title, dbName)) },
      text = { Text(text = stringResource(R.string.idb_delete_db_body)) },
      confirmButton = {
        TextButton(
          onClick = {
            pendingDeleteDb = null
            onDeleteDatabase(dbName)
          },
          modifier = Modifier.testTag("idb_confirm_delete_db"),
        ) {
          Text(
            text = stringResource(R.string.storage_delete),
            color = MaterialTheme.colorScheme.error,
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDeleteDb = null }) {
          Text(text = stringResource(R.string.storage_cancel))
        }
      },
    )
  }

  pendingClearStore?.let { (dbName, storeName) ->
    AlertDialog(
      onDismissRequest = { pendingClearStore = null },
      title = { Text(text = stringResource(R.string.idb_clear_store_title, storeName)) },
      text = { Text(text = stringResource(R.string.idb_clear_store_body, dbName)) },
      confirmButton = {
        TextButton(
          onClick = {
            pendingClearStore = null
            onClearStore(dbName, storeName)
          },
          modifier = Modifier.testTag("idb_confirm_clear_store"),
        ) {
          Text(
            text = stringResource(R.string.storage_confirm_clear),
            color = MaterialTheme.colorScheme.error,
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingClearStore = null }) {
          Text(text = stringResource(R.string.storage_cancel))
        }
      },
    )
  }
}

@Composable
private fun IndexedDbCard(
  database: IndexedDbDatabaseSnapshot,
  onRequestClearStore: (String) -> Unit,
  onRequestDeleteDb: () -> Unit,
  onCopyText: (String) -> Unit,
) {
  val dimens = WeDebugStyle.dimens
  var expanded by remember(database.name) { mutableStateOf(true) }

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(dimens.radiusLG),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = dimens.minTouchTarget)
          .clickable { expanded = !expanded }
          .padding(start = dimens.spaceMD, end = dimens.spaceXXS),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
      ) {
        Icon(
          imageVector = if (expanded) AppIcons.ArrowDownS else AppIcons.ArrowRightS,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(dimens.iconSM),
        )
        Text(
          text = database.name,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        StatusBadge(
          text = "v${database.version}",
          accentColor = MaterialTheme.colorScheme.primary,
        )
        StatusBadge(
          text = "${database.stores.size}",
          accentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        IconButton(
          onClick = onRequestDeleteDb,
          modifier = Modifier.testTag("idb_delete_db_${database.name}"),
        ) {
          Icon(
            imageVector = AppIcons.DeleteBin,
            contentDescription = stringResource(R.string.idb_delete_db_title, database.name),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconSM),
          )
        }
      }

      AnimatedVisibility(
        visible = expanded,
        enter = expandVertically(),
        exit = shrinkVertically(),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          if (database.stores.isEmpty()) {
            HorizontalDivider(thickness = dimens.borderThin, color = MaterialTheme.colorScheme.outlineVariant)
            Text(
              text = stringResource(R.string.idb_no_stores),
              style = LogMonoStyles.logMessage,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(dimens.spaceMD),
            )
          } else {
            database.stores.forEach { store ->
              IndexedDbStoreSection(
                store = store,
                onClearStore = { onRequestClearStore(store.name) },
                onCopyText = onCopyText,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun IndexedDbStoreSection(
  store: IndexedDbStoreSnapshot,
  onClearStore: () -> Unit,
  onCopyText: (String) -> Unit,
) {
  val dimens = WeDebugStyle.dimens
  var expanded by remember(store.name) { mutableStateOf(true) }

  Column(modifier = Modifier.fillMaxWidth()) {
    HorizontalDivider(thickness = dimens.borderThin, color = MaterialTheme.colorScheme.outlineVariant)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = dimens.minTouchTarget)
        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.45f))
        .clickable { expanded = !expanded }
        .padding(start = dimens.spaceLG, end = dimens.spaceXXS),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
    ) {
      Icon(
        imageVector = if (expanded) AppIcons.ArrowDownS else AppIcons.ArrowRightS,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(dimens.iconSM),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = store.name,
          style = LogMonoStyles.badge,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (store.keyPath.isNotBlank()) {
          Text(
            text = "keyPath: ${store.keyPath}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      StatusBadge(
        text = "${store.totalCount}",
        accentColor = MaterialTheme.colorScheme.primary,
      )
      IconButton(
        onClick = onClearStore,
        enabled = store.totalCount > 0,
        modifier = Modifier.testTag("idb_clear_store_${store.name}"),
      ) {
        Icon(
          imageVector = AppIcons.DeleteBin,
          contentDescription = stringResource(R.string.idb_clear_store_title, store.name),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(dimens.iconSM),
        )
      }
    }

    if (expanded) {
      if (store.records.isEmpty()) {
        Text(
          text = stringResource(R.string.idb_empty_store),
          style = LogMonoStyles.logMessage,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(start = dimens.spaceXL, top = dimens.spaceSM, bottom = dimens.spaceSM),
        )
      } else {
        store.records.forEach { record ->
          IndexedDbRecordRow(
            record = record,
            onCopy = { onCopyText(IndexedDbBridge.tryPrettyJson(record.value) ?: record.value) },
          )
        }
        if (store.totalCount > store.records.size) {
          Text(
            text = stringResource(R.string.idb_showing_subset, store.records.size, store.totalCount),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
              horizontal = dimens.spaceLG,
              vertical = dimens.spaceXS,
            ),
          )
        }
      }
    }
  }
}

@Composable
private fun IndexedDbRecordRow(
  record: IndexedDbRecord,
  onCopy: () -> Unit,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors

  Column(modifier = Modifier.fillMaxWidth()) {
    HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = dimens.minTouchTarget)
        .clickable(onClick = onCopy)
        .padding(start = dimens.spaceXL, end = dimens.spaceXXS, top = dimens.spaceXS, bottom = dimens.spaceXS),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(dimens.spaceSM),
    ) {
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceXXS),
      ) {
        Text(
          text = record.key,
          style = LogMonoStyles.badge,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = record.value,
          style = LogMonoStyles.logMessage,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.size(dimens.spaceXXS))
      IconButton(onClick = onCopy) {
        Icon(
          imageVector = AppIcons.FileCopy,
          contentDescription = stringResource(R.string.console_copied),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(dimens.iconSM),
        )
      }
    }
  }
}
