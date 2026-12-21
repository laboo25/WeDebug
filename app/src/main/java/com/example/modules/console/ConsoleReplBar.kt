package com.example.modules.console

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import com.example.R
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets

/**
 * Reusable bottom REPL bar for running JavaScript expressions directly in the active WebView
 * with a persisted command history dropdown.
 */
@Composable
fun ConsoleReplBar(
  input: String,
  history: List<String>,
  javascriptEnabled: Boolean,
  onInputChange: (String) -> Unit,
  onRunCommand: () -> Unit,
  onSelectHistory: (String) -> Unit,
  onClearHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  var historyExpanded by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(MaterialTheme.colorScheme.surface)
      .windowInsetsPadding(bottomSafeWindowInsets()),
  ) {
    HorizontalDivider(thickness = dimens.borderThin, color = MaterialTheme.colorScheme.outlineVariant)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = dimens.spaceSM, vertical = dimens.spaceXS),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (history.isNotEmpty()) {
        Box {
          IconButton(
            onClick = { historyExpanded = true },
            modifier = Modifier.testTag("repl_history_button"),
          ) {
            Icon(
              imageVector = AppIcons.History,
              contentDescription = stringResource(R.string.repl_history),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(dimens.iconMD),
            )
          }
          DropdownMenu(
            expanded = historyExpanded,
            onDismissRequest = { historyExpanded = false },
          ) {
            history.forEachIndexed { index, command ->
              DropdownMenuItem(
                text = {
                  Text(
                    text = command,
                    style = LogMonoStyles.logMessage,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                onClick = {
                  historyExpanded = false
                  onSelectHistory(command)
                },
                modifier = Modifier.testTag("repl_history_item_$index"),
              )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            DropdownMenuItem(
              text = {
                Text(
                  text = stringResource(R.string.repl_clear_history),
                  color = MaterialTheme.colorScheme.error,
                )
              },
              leadingIcon = {
                Icon(
                  imageVector = AppIcons.DeleteBin,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.error,
                  modifier = Modifier.size(dimens.iconSM),
                )
              },
              onClick = {
                historyExpanded = false
                onClearHistory()
              },
              modifier = Modifier.testTag("repl_clear_history_item"),
            )
          }
        }
      }

      Surface(
        modifier = Modifier.weight(1f),
        shape = RoundedCornerShape(dimens.radiusMD),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = dimens.minTouchTarget)
            .padding(start = dimens.spaceSM, end = dimens.spaceXS),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = AppIcons.ArrowRightS,
            contentDescription = null,
            tint =
              if (javascriptEnabled) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconSM),
          )
          Box(
            modifier = Modifier
              .weight(1f)
              .padding(horizontal = dimens.spaceXS),
            contentAlignment = Alignment.CenterStart,
          ) {
            if (input.isEmpty()) {
              Text(
                text =
                  stringResource(
                    if (javascriptEnabled) R.string.repl_placeholder
                    else R.string.repl_js_disabled,
                  ),
                style = LogMonoStyles.logMessage,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            BasicTextField(
              value = input,
              onValueChange = onInputChange,
              enabled = javascriptEnabled,
              singleLine = true,
              textStyle = LogMonoStyles.urlInput.copy(color = MaterialTheme.colorScheme.onSurface),
              cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
              keyboardOptions =
                KeyboardOptions(
                  imeAction = ImeAction.Send,
                  autoCorrectEnabled = false,
                ),
              keyboardActions = KeyboardActions(onSend = { if (input.isNotBlank()) onRunCommand() }),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("repl_input"),
            )
          }
        }
      }

      IconButton(
        onClick = onRunCommand,
        enabled = javascriptEnabled && input.isNotBlank(),
        modifier = Modifier.testTag("repl_run_button"),
      ) {
        Icon(
          imageVector = AppIcons.Send,
          contentDescription = stringResource(R.string.repl_run),
          tint =
            if (javascriptEnabled && input.isNotBlank()) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
          modifier = Modifier.size(dimens.iconMD),
        )
      }
    }
  }
}
