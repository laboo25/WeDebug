package com.example.modules.localcode

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.config.AppConfig
import com.example.core.model.CodeTab
import com.example.core.model.LocalCodeBundle
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets
import com.example.ui.theme.horizontalSafeWindowInsets
import com.example.ui.theme.topBarWindowInsets

private val HTML_SNIPPETS = listOf("<div></div>", "<button></button>", "<input />", "<section></section>", "class=\"\"", "id=\"\"")
private val CSS_SNIPPETS = listOf("display: flex;", "gap: 8px;", "padding: 12px;", "margin: 0;", "color: #2f6bff;", "border-radius: 12px;")
private val JS_SNIPPETS = listOf("console.log();", "document.querySelector(\"\")", "addEventListener(\"click\", () => {});", "fetch(\"\")")

/**
 * Full-page hairline Local HTML/CSS/JS editor overlay matching WeDebug's minimal surface style.
 * Supports zero-permission file import (`.html`, `.css`, `.js`) via Android SAF OpenDocument,
 * line numbers, soft wrap toggle, quick-insert snippets, and 1-tap Run & Debug into WebView.
 */
@Composable
fun LocalCodeEditorOverlay(
  bundle: LocalCodeBundle,
  activeTab: CodeTab,
  onSelectTab: (CodeTab) -> Unit,
  onUpdateCode: (CodeTab, String) -> Unit,
  onImportFile: (String, String) -> Unit,
  onImportFailed: () -> Unit,
  onResetTemplate: () -> Unit,
  onRun: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val colorScheme = MaterialTheme.colorScheme
  val context = LocalContext.current
  var softWrap by remember { mutableStateOf(true) }

  val currentCode = bundle.contentFor(activeTab)
  var fieldValue by remember(activeTab) {
    mutableStateOf(TextFieldValue(currentCode, TextRange(currentCode.length)))
  }
  LaunchedEffect(activeTab, currentCode) {
    if (fieldValue.text != currentCode) {
      fieldValue = TextFieldValue(currentCode, TextRange(currentCode.length))
    }
  }

  val scope = rememberCoroutineScope()
  val importLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri == null) return@rememberLauncherForActivityResult
      scope.launch {
        val result = withContext(Dispatchers.IO) { readDocumentSafely(context, uri) }
        if (result == null) {
          onImportFailed()
        } else {
          onImportFile(result.first, result.second)
        }
      }
    }

  BackHandler(onBack = onDismiss)

  Surface(
    modifier = modifier.fillMaxSize(),
    color = colorScheme.background,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(topBarWindowInsets())
        .windowInsetsPadding(horizontalSafeWindowInsets()),
    ) {
      // Header bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 56.dp)
          .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("local_code_close_button"),
        ) {
          Icon(
            imageVector = AppIcons.ArrowLeft,
            contentDescription = stringResource(R.string.cd_close_sheet),
            tint = colorScheme.onBackground,
            modifier = Modifier.size(dimens.iconMD),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.local_code_title),
            style = MaterialTheme.typography.titleMedium,
            color = colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = AppConfig.LOCAL_CODE_DISPLAY,
            style = LogMonoStyles.logMeta,
            color = colorScheme.onSurfaceVariant,
            maxLines = 1,
          )
        }
        IconButton(
          onClick = { importLauncher.launch(arrayOf("text/*", "application/javascript", "*/*")) },
          modifier = Modifier.testTag("local_code_import_button"),
        ) {
          Icon(
            imageVector = AppIcons.Add,
            contentDescription = stringResource(R.string.local_code_import),
            tint = colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconMD),
          )
        }
        IconButton(
          onClick = onResetTemplate,
          modifier = Modifier.testTag("local_code_reset_button"),
        ) {
          Icon(
            imageVector = AppIcons.Restart,
            contentDescription = stringResource(R.string.local_code_reset),
            tint = colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconMD),
          )
        }
        Button(
          onClick = onRun,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = colorScheme.primary,
            contentColor = colorScheme.onPrimary,
          ),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .padding(end = 4.dp)
            .testTag("local_code_run_button"),
        ) {
          Icon(
            imageVector = AppIcons.Play,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.local_code_run),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      // Hairline HTML / CSS / JS tab bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(colorScheme.surface)
          .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        CodeTab.entries.forEach { tab ->
          val selected = tab == activeTab
          val linesCount = remember(bundle.contentFor(tab)) {
            bundle.contentFor(tab).count { it == '\n' } + 1
          }
          Column(
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .clickable(role = Role.Tab) { onSelectTab(tab) }
              .testTag("local_code_tab_${tab.name.lowercase()}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Spacer(modifier = Modifier.height(2.dp))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Text(
                text = tab.label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
              )
              Text(
                text = "$linesCount",
                style = LogMonoStyles.logMeta,
                color = colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
              )
            }
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(if (selected) colorScheme.primary else colorScheme.surface.copy(alpha = 0f)),
            )
          }
        }
        IconButton(
          onClick = { softWrap = !softWrap },
          modifier = Modifier.testTag("local_code_wrap_button"),
        ) {
          Icon(
            imageVector = AppIcons.Code,
            contentDescription = stringResource(R.string.local_code_wrap),
            tint = if (softWrap) colorScheme.primary else colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconSM),
          )
        }
      }
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)

      // Monospace code canvas with line numbers
      val verticalScroll = rememberScrollState()
      val horizontalScroll = rememberScrollState()
      val lineCount = remember(fieldValue.text) {
        (fieldValue.text.count { it == '\n' } + 1).coerceAtLeast(1)
      }
      val lineNumbersText = remember(lineCount) {
        (1..lineCount).joinToString("\n")
      }
      val codeStyle = LogMonoStyles.logMessage.copy(
        color = colorScheme.onSurface,
        lineHeight = 20.sp,
      )

      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .background(colorScheme.surface)
          .verticalScroll(verticalScroll),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        ) {
          Text(
            text = lineNumbersText,
            style = codeStyle.copy(color = colorScheme.onSurfaceVariant.copy(alpha = 0.5f)),
            textAlign = TextAlign.End,
            modifier = Modifier
              .width(42.dp)
              .padding(end = 8.dp),
          )
          Box(
            modifier = Modifier
              .weight(1f)
              .padding(end = 12.dp)
              .then(if (!softWrap) Modifier.horizontalScroll(horizontalScroll) else Modifier),
          ) {
            if (fieldValue.text.isEmpty()) {
              Text(
                text = stringResource(R.string.local_code_placeholder, activeTab.label),
                style = codeStyle.copy(color = colorScheme.onSurfaceVariant.copy(alpha = 0.55f)),
              )
            }
            BasicTextField(
              value = fieldValue,
              onValueChange = { next ->
                val clipped =
                  if (next.text.length > AppConfig.LOCAL_CODE_MAX_CHARS) {
                    next.copy(text = next.text.take(AppConfig.LOCAL_CODE_MAX_CHARS))
                  } else {
                    next
                  }
                fieldValue = clipped
                onUpdateCode(activeTab, clipped.text)
              },
              textStyle = codeStyle,
              cursorBrush = SolidColor(colorScheme.primary),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp)
                .testTag("local_code_editor_input"),
            )
          }
        }
      }

      // Quick-insert helper strip
      val snippets =
        when (activeTab) {
          CodeTab.HTML -> HTML_SNIPPETS
          CodeTab.CSS -> CSS_SNIPPETS
          CodeTab.JS -> JS_SNIPPETS
        }
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(colorScheme.background)
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 12.dp, vertical = 4.dp)
          .windowInsetsPadding(bottomSafeWindowInsets()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        snippets.forEach { snippet ->
          Box(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .clickable {
                val start = fieldValue.selection.min.coerceIn(0, fieldValue.text.length)
                val end = fieldValue.selection.max.coerceIn(0, fieldValue.text.length)
                val nextText = fieldValue.text.replaceRange(start, end, snippet)
                val cursor = (start + snippet.length).coerceAtMost(nextText.length)
                val nextField = TextFieldValue(nextText, TextRange(cursor))
                fieldValue = nextField
                onUpdateCode(activeTab, nextText)
              },
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(colorScheme.surfaceVariant.copy(alpha = 0.7f))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            ) {
              Text(
                text = snippet,
                style = LogMonoStyles.logMeta,
                color = colorScheme.onSurface,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}

private fun readDocumentSafely(context: Context, uri: Uri): Pair<String, String>? =
  runCatching {
    val fileName = resolveDisplayName(context, uri)
    val content =
      context.contentResolver.openInputStream(uri)?.use { stream ->
        stream.bufferedReader(Charsets.UTF_8).readText().take(AppConfig.LOCAL_CODE_MAX_CHARS)
      } ?: return null
    fileName to content
  }.getOrNull()

private fun resolveDisplayName(context: Context, uri: Uri): String {
  val queried =
    runCatching {
      context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) c.getString(0) else null
      }
    }.getOrNull()
  return queried?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment.orEmpty().ifBlank { "file" }
}
