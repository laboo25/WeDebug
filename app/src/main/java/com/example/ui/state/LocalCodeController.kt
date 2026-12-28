package com.example.ui.state

import android.content.Context
import com.example.core.config.AppConfig
import com.example.core.model.CodeTab
import com.example.core.model.DebuggerUiState
import com.example.core.model.LocalCodeBundle
import com.example.core.util.LocalCodeDefaults
import com.example.data.LocalCodeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Focused controller managing Local HTML/CSS/JS playground state and app-private file persistence.
 * Runs all disk I/O off the main thread on [Dispatchers.IO] with serialized writes.
 */
class LocalCodeController(
  context: Context,
  private val scope: CoroutineScope,
  private val uiState: MutableStateFlow<DebuggerUiState>,
  private val onRunLocalUrl: (String) -> Unit,
) {
  private val repository = LocalCodeRepository(context)
  private val ioMutex = Mutex()
  @Volatile private var hasUserEdited = false

  fun loadInitialAsync() {
    scope.launch(Dispatchers.IO) {
      val loaded = ioMutex.withLock { repository.load() }
      withContext(Dispatchers.Main) {
        if (!hasUserEdited) {
          uiState.update { it.copy(localCodeBundle = loaded) }
        }
      }
    }
  }

  private fun persistAsync(bundle: LocalCodeBundle) {
    scope.launch(Dispatchers.IO) {
      ioMutex.withLock { repository.save(bundle) }
    }
  }

  fun openEditor() {
    uiState.update { it.copy(isLocalCodeEditorOpen = true) }
  }

  fun closeEditor() {
    persistAsync(uiState.value.localCodeBundle)
    uiState.update { it.copy(isLocalCodeEditorOpen = false) }
  }

  fun selectTab(tab: CodeTab) {
    uiState.update { it.copy(activeCodeTab = tab) }
  }

  fun updateCode(tab: CodeTab, content: String) {
    hasUserEdited = true
    uiState.update { current ->
      current.copy(localCodeBundle = current.localCodeBundle.updateTab(tab, content))
    }
  }

  fun importFile(fileName: String, content: String, importedMessage: String) {
    hasUserEdited = true
    val ext = fileName.substringAfterLast('.', "").lowercase()
    val targetTab =
      when (ext) {
        "html", "htm" -> CodeTab.HTML
        "css" -> CodeTab.CSS
        "js", "mjs", "cjs" -> CodeTab.JS
        else -> uiState.value.activeCodeTab
      }
    val updated = uiState.value.localCodeBundle.updateTab(targetTab, content)
    persistAsync(updated)
    uiState.update {
      it.copy(
        localCodeBundle = updated,
        activeCodeTab = targetTab,
        statusMessage = importedMessage,
      )
    }
  }

  fun resetTemplate(message: String) {
    hasUserEdited = true
    val starter = LocalCodeDefaults.defaultBundle()
    persistAsync(starter)
    uiState.update { it.copy(localCodeBundle = starter, statusMessage = message) }
  }

  fun run() {
    persistAsync(uiState.value.localCodeBundle)
    uiState.update { it.copy(isLocalCodeEditorOpen = false) }
    onRunLocalUrl(AppConfig.LOCAL_CODE_URL)
  }
}
