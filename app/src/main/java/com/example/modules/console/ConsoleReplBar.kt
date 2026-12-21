package com.example.modules.console

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.InspectorPillChip
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets

private val QuickJsSnippets =
  listOf(
    "title" to "document.title",
    "url" to "location.href",
    "viewport" to "innerWidth + 'x' + innerHeight",
    "storage" to "Object.keys(localStorage)",
    "cookies" to "document.cookie",
    "links" to "document.links.length",
  )

/**
 * Ergonomic bottom JS REPL bar featuring a circular run button, history dropdown,
 * and one-tap quick JS snippets tailored for mobile typing.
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
  var snippetsExpanded by rememberSaveable { mutableStateOf(false) }
  val canRun = javascriptEnabled && input.isNotBlank()

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(MaterialTheme.colorScheme.surface)
      .windowInsetsPadding(bottomSafeWindowInsets()),
  ) {
    HorizontalDivider(thickness = dimens.borderThin, color = MaterialTheme.colorScheme.outlineVariant)

    AnimatedVisibility(
      visible = snippetsExpanded && javascriptEnabled,
      enter = expandVertically() + fadeIn(),
      exit = shrinkVertically() + fadeOut(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = dimens.spaceSM, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        QuickJsSnippets.forEach { (label, code) ->
          InspectorPillChip(
            label = label,
            selected = false,
            accentColor = MaterialTheme.colorScheme.primary,
            onClick = {
              onInputChange(code)
              snippetsExpanded = false
            },
          )
        }
      }
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 2.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = { snippetsExpanded = !snippetsExpanded },
        enabled = javascriptEnabled,
        modifier = Modifier.testTag("repl_snippets_button"),
      ) {
        Icon(
          imageVector = AppIcons.Code,
          contentDescription = stringResource(R.string.repl_snippets_toggle),
          tint =
            if (snippetsExpanded) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(dimens.iconSM + 2.dp),
        )
      }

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
              modifier = Modifier.size(dimens.iconSM + 2.dp),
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
        shape = RoundedCornerShape(dimens.radiusXL),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 36.dp)
            .padding(start = 10.dp, end = 10.dp),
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
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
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
              keyboardActions = KeyboardActions(onSend = { if (canRun) onRunCommand() }),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("repl_input"),
            )
          }
        }
      }

      IconButton(
        onClick = onRunCommand,
        enabled = canRun,
        modifier = Modifier.testTag("repl_run_button"),
      ) {
        Box(
          modifier = Modifier
            .size(30.dp)
            .background(
              color =
                if (canRun) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceContainerHigh,
              shape = CircleShape,
            ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = AppIcons.Send,
            contentDescription = stringResource(R.string.repl_run),
            tint =
              if (canRun) MaterialTheme.colorScheme.onPrimary
              else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.size(14.dp),
          )
        }
      }
    }
  }
}
