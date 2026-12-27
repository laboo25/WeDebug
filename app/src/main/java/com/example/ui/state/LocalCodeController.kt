package com.example.ui.state

import android.content.Context
import com.example.core.config.AppConfig
import com.example.core.model.CodeTab
import com.example.core.model.DebuggerUiState
import com.example.core.model.LocalCodeBundle
import com.example.core.util.LocalCodeDefaults
import com.example.data.LocalCodeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * Focused controller managing Local HTML/CSS/JS playground state and app-private file persistence.
 * Keeps DebuggerViewModel concise and modular.
 */
class LocalCodeController(
  context: Context,
  private val uiState: MutableStateFlow<DebuggerUiState>,
  private val onRunLocalUrl: (String) -> Unit,
) {
  private val repository = LocalCodeRepository(context)

  fun loadInitial(): LocalCodeBundle = repository.load()

  fun openEditor() {
    uiState.update { it.copy(isLocalCodeEditorOpen = true) }
  }

  fun closeEditor() {
    repository.save(uiState.value.localCodeBundle)
    uiState.update { it.copy(isLocalCodeEditorOpen = false) }
  }

  fun selectTab(tab: CodeTab) {
    uiState.update { it.copy(activeCodeTab = tab) }
  }

  fun updateCode(tab: CodeTab, content: String) {
    uiState.update { current ->
      current.copy(localCodeBundle = current.localCodeBundle.updateTab(tab, content))
    }
  }

  fun importFile(fileName: String, content: String, importedMessage: String) {
    val ext = fileName.substringAfterLast('.', "").lowercase()
    val targetTab =
      when (ext) {
        "html", "htm" -> CodeTab.HTML
        "css" -> CodeTab.CSS
        "js", "mjs", "cjs" -> CodeTab.JS
        else -> uiState.value.activeCodeTab
      }
    val updated = uiState.value.localCodeBundle.updateTab(targetTab, content)
    repository.save(updated)
    uiState.update {
      it.copy(
        localCodeBundle = updated,
        activeCodeTab = targetTab,
        statusMessage = importedMessage,
      )
    }
  }

  fun resetTemplate(message: String) {
    val starter = LocalCodeDefaults.defaultBundle()
    repository.save(starter)
    uiState.update { it.copy(localCodeBundle = starter, statusMessage = message) }
  }

  fun run() {
    repository.save(uiState.value.localCodeBundle)
    uiState.update { it.copy(isLocalCodeEditorOpen = false) }
    onRunLocalUrl(AppConfig.LOCAL_CODE_URL)
  }
}
