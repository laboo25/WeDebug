package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screen.DebuggerScaffold
import com.example.ui.state.DebuggerViewModel
import com.example.ui.theme.WeDebugTheme

class MainActivity : ComponentActivity() {
  private val debuggerViewModel: DebuggerViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
    )
    setContent {
      val uiState by debuggerViewModel.uiState.collectAsStateWithLifecycle()
      WeDebugTheme(
        themeMode = uiState.settings.themeMode,
        selectedThemeId = uiState.settings.selectedThemeId,
      ) {
        DebuggerScaffold(viewModel = debuggerViewModel)
      }
    }
  }
}
