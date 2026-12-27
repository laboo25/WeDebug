package com.example.modules.storage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.core.model.StorageEditorState
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets
import com.example.ui.theme.horizontalSafeWindowInsets

/**
 * Reusable modal bottom sheet for creating or editing a localStorage, sessionStorage, or Cookie
 * key-value entry.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageItemSheet(
  editor: StorageEditorState,
  onSave: (key: String, value: String) -> Unit,
  onDelete: () -> Unit,
  onCopyValue: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val dimens = WeDebugStyle.dimens
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var keyInput by remember(editor) { mutableStateOf(editor.key) }
  var valueInput by remember(editor) { mutableStateOf(editor.value) }
  var showKeyError by remember(editor) { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    shape = MaterialTheme.shapes.extraLarge,
    containerColor = MaterialTheme.colorScheme.surface,
    contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .windowInsetsPadding(horizontalSafeWindowInsets())
        .windowInsetsPadding(bottomSafeWindowInsets())
        .padding(horizontal = dimens.spaceLG)
        .padding(bottom = dimens.spaceXL),
      verticalArrangement = Arrangement.spacedBy(dimens.spaceMD),
    ) {
      val byteSize = remember(keyInput, valueInput) {
        keyInput.toByteArray(Charsets.UTF_8).size + valueInput.toByteArray(Charsets.UTF_8).size
      }
      val prettyJson = remember(valueInput) { IndexedDbBridge.tryPrettyJson(valueInput) }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text =
            stringResource(
              if (editor.isEditing) R.string.storage_editor_edit_title
              else R.string.storage_editor_add_title,
              editor.type.label,
            ),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS)) {
          StatusBadge(
            text = IndexedDbBridge.formatBytes(byteSize),
            accentColor = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          StatusBadge(
            text = editor.type.label,
            accentColor = MaterialTheme.colorScheme.primary,
          )
        }
      }

      if (prettyJson != null && prettyJson != valueInput) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(
            onClick = { valueInput = prettyJson },
            modifier = Modifier.testTag("storage_format_json_button"),
          ) {
            Text(text = stringResource(R.string.storage_format_json))
          }
        }
      }

      OutlinedTextField(
        value = keyInput,
        onValueChange = {
          keyInput = it
          showKeyError = false
        },
        label = { Text(text = stringResource(R.string.storage_key_label)) },
        isError = showKeyError,
        supportingText =
          if (showKeyError) {
            { Text(text = stringResource(R.string.storage_empty_key_error)) }
          } else {
            null
          },
        singleLine = true,
        textStyle = LogMonoStyles.urlInput,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("storage_editor_key_input"),
      )

      OutlinedTextField(
        value = valueInput,
        onValueChange = { valueInput = it },
        label = { Text(text = stringResource(R.string.storage_value_label)) },
        minLines = 3,
        maxLines = 8,
        textStyle = LogMonoStyles.logDetail,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("storage_editor_value_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceSM),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (editor.isEditing) {
          TextButton(
            onClick = onDelete,
            modifier = Modifier.testTag("storage_editor_delete_button"),
          ) {
            Icon(
              imageVector = AppIcons.DeleteBin,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(dimens.iconSM),
            )
            Text(
              text = stringResource(R.string.storage_delete),
              color = MaterialTheme.colorScheme.error,
              modifier = Modifier.padding(start = dimens.spaceXS),
            )
          }
          OutlinedButton(
            onClick = { onCopyValue(valueInput) },
            modifier = Modifier.testTag("storage_editor_copy_button"),
          ) {
            Icon(
              imageVector = AppIcons.FileCopy,
              contentDescription = null,
              modifier = Modifier.size(dimens.iconSM),
            )
          }
        }
        Button(
          onClick = {
            val trimmedKey = keyInput.trim()
            if (trimmedKey.isEmpty()) {
              showKeyError = true
            } else {
              onSave(trimmedKey, valueInput)
            }
          },
          modifier = Modifier
            .weight(1f)
            .testTag("storage_editor_save_button"),
        ) {
          Icon(
            imageVector = AppIcons.Save,
            contentDescription = null,
            modifier = Modifier.size(dimens.iconSM),
          )
          Text(
            text = stringResource(R.string.storage_save),
            modifier = Modifier.padding(start = dimens.spaceXS),
          )
        }
      }
    }
  }
}
