package com.example.modules.browser

import com.example.core.model.StorageType

sealed interface WebViewCommand {
  data class Load(val url: String) : WebViewCommand
  data object Reload : WebViewCommand
  data object HardReload : WebViewCommand
  data object Stop : WebViewCommand
  data object GoBack : WebViewCommand
  data object GoForward : WebViewCommand
  data object ClearCache : WebViewCommand
  data object RefreshStorage : WebViewCommand
  data class SetStorageItem(
    val type: StorageType,
    val originalKey: String?,
    val key: String,
    val value: String,
  ) : WebViewCommand
  data class RemoveStorageItem(val type: StorageType, val key: String) : WebViewCommand
  data class ClearStorage(val type: StorageType) : WebViewCommand
  data class ClearIndexedDbStore(val dbName: String, val storeName: String) : WebViewCommand
  data class DeleteIndexedDb(val dbName: String) : WebViewCommand
  data class EvaluateJs(val code: String) : WebViewCommand
  data object RefreshElements : WebViewCommand
  data class SetElementOutlines(val enabled: Boolean) : WebViewCommand
  data class SetElementPicker(val enabled: Boolean) : WebViewCommand
  data class InspectElementPath(val path: String, val scrollIntoView: Boolean = true) : WebViewCommand
  data class QueryCssSelector(val selector: String) : WebViewCommand
  data class SetElementStyle(val path: String, val property: String, val value: String) : WebViewCommand
  data class SetElementText(val path: String, val text: String) : WebViewCommand
  data class ToggleHideElement(val path: String) : WebViewCommand
  data class RemoveElement(val path: String) : WebViewCommand
}
