package com.example.core.model

import androidx.compose.runtime.Immutable

enum class StorageType(val label: String) {
  LOCAL_STORAGE("localStorage"),
  SESSION_STORAGE("sessionStorage"),
  COOKIES("Cookies"),
  INDEXED_DB("IndexedDB"),
}

@Immutable
data class StorageItem(
  val key: String,
  val value: String,
) {
  val byteSize: Int get() = key.toByteArray(Charsets.UTF_8).size + value.toByteArray(Charsets.UTF_8).size
}

@Immutable
data class IndexedDbRecord(
  val key: String,
  val value: String,
)

@Immutable
data class IndexedDbStoreSnapshot(
  val name: String,
  val keyPath: String,
  val totalCount: Int,
  val records: List<IndexedDbRecord>,
)

@Immutable
data class IndexedDbDatabaseSnapshot(
  val name: String,
  val version: Long,
  val stores: List<IndexedDbStoreSnapshot>,
) {
  val totalRecords: Int get() = stores.sumOf { it.totalCount }
}

@Immutable
data class StorageSnapshot(
  val localStorage: List<StorageItem> = emptyList(),
  val sessionStorage: List<StorageItem> = emptyList(),
  val cookies: List<StorageItem> = emptyList(),
  val indexedDbs: List<IndexedDbDatabaseSnapshot> = emptyList(),
  val indexedDbSupported: Boolean = true,
  val indexedDbError: String? = null,
  val isLoading: Boolean = false,
  val errorMessage: String? = null,
) {
  fun itemsFor(type: StorageType): List<StorageItem> =
    when (type) {
      StorageType.LOCAL_STORAGE -> localStorage
      StorageType.SESSION_STORAGE -> sessionStorage
      StorageType.COOKIES -> cookies
      StorageType.INDEXED_DB -> emptyList()
    }

  fun countFor(type: StorageType): Int =
    when (type) {
      StorageType.INDEXED_DB -> indexedDbs.size
      else -> itemsFor(type).size
    }

  fun byteSizeFor(type: StorageType): Int =
    itemsFor(type).sumOf { it.byteSize }

  val totalCount: Int
    get() = localStorage.size + sessionStorage.size + cookies.size + indexedDbs.size
}

@Immutable
data class StorageEditorState(
  val type: StorageType,
  val originalKey: String?,
  val key: String,
  val value: String,
) {
  val isEditing: Boolean get() = originalKey != null
}
