package com.example.modules.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.SelectedElementDetails
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import kotlin.math.roundToInt

/**
 * Selected element inspector showing Visual Box Model, unique CSS selector, parent/children jump
 * navigation, live inline CSS editor, text editor, attributes, computed styles with color swatches,
 * and quick actions (highlight, hide/show, copy, remove).
 */
@Composable
fun ElementsSelectedTab(
  selected: SelectedElementDetails?,
  isPickerActive: Boolean,
  onTogglePicker: () -> Unit,
  onSelectPath: (String) -> Unit,
  onHighlight: (String) -> Unit,
  onToggleHide: (String) -> Unit,
  onRemove: (String) -> Unit,
  onApplyStyle: (String, String, String) -> Unit,
  onApplyText: (String, String) -> Unit,
  onCopyText: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  if (selected == null) {
    EmptyStateView(
      icon = AppIcons.Crosshair,
      title = stringResource(R.string.elements_inspect_empty_title),
      description = stringResource(R.string.elements_inspect_empty_desc),
      actionLabel =
        stringResource(
          if (isPickerActive) R.string.elements_picker_stop else R.string.elements_picker_start,
        ),
      actionTestTag = "elements_inspect_start_picker",
      onAction = onTogglePicker,
      modifier = modifier,
    )
    return
  }

  var styleProp by remember(selected.path) { mutableStateOf("") }
  var styleVal by remember(selected.path) { mutableStateOf("") }
  var editTextOpen by remember(selected.path) { mutableStateOf(false) }
  var draftText by remember(selected.path, selected.textContent) { mutableStateOf(selected.textContent) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(dimens.spaceMD),
    verticalArrangement = Arrangement.spacedBy(dimens.spaceMD),
  ) {
    // Identity & quick actions card
    Surface(
      shape = RoundedCornerShape(dimens.radiusLG),
      color = MaterialTheme.colorScheme.surfaceContainer,
      border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(dimens.spaceMD),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceSM),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
        ) {
          Text(
            text = selected.titleSignature,
            style = LogMonoStyles.badge,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          StatusBadge(
            text = "${selected.boxModel.width.roundToInt()}×${selected.boxModel.height.roundToInt()}",
            accentColor = MaterialTheme.colorScheme.primary,
          )
          if (selected.isHidden) {
            StatusBadge(text = "HIDDEN", accentColor = MaterialTheme.colorScheme.error)
          }
        }

        SelectionContainer {
          Text(
            text = selected.selector,
            style = LogMonoStyles.logMeta,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        // Quick action chips row
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
        ) {
          QuickActionChip(
            icon = AppIcons.Crosshair,
            label = stringResource(R.string.elements_action_highlight),
            testTag = "element_action_highlight",
            onClick = { onHighlight(selected.path) },
          )
          QuickActionChip(
            icon = if (selected.isHidden) AppIcons.Eye else AppIcons.EyeOff,
            label = stringResource(if (selected.isHidden) R.string.elements_action_show else R.string.elements_action_hide),
            testTag = "element_action_hide",
            onClick = { onToggleHide(selected.path) },
          )
          QuickActionChip(
            icon = AppIcons.Edit,
            label = stringResource(R.string.elements_action_edit_text),
            testTag = "element_action_edit_text",
            onClick = { editTextOpen = !editTextOpen },
          )
          QuickActionChip(
            icon = AppIcons.FileCopy,
            label = stringResource(R.string.elements_action_copy_selector),
            testTag = "element_action_copy_selector",
            onClick = { onCopyText(selected.selector) },
          )
          QuickActionChip(
            icon = AppIcons.Code,
            label = stringResource(R.string.elements_action_copy_html),
            testTag = "element_action_copy_html",
            onClick = { onCopyText(selected.outerHtml) },
          )
          if (selected.tag != "html" && selected.tag != "body") {
            QuickActionChip(
              icon = AppIcons.DeleteBin,
              label = stringResource(R.string.elements_action_delete),
              tint = MaterialTheme.colorScheme.error,
              testTag = "element_action_delete",
              onClick = { onRemove(selected.path) },
            )
          }
        }

        if (editTextOpen) {
          OutlinedTextField(
            value = draftText,
            onValueChange = { draftText = it },
            label = { Text(stringResource(R.string.elements_edit_text_label)) },
            modifier = Modifier.fillMaxWidth().testTag("element_edit_text_input"),
            maxLines = 4,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS)) {
            Button(
              onClick = {
                onApplyText(selected.path, draftText)
                editTextOpen = false
              },
              modifier = Modifier.testTag("element_apply_text_button"),
            ) {
              Text(stringResource(R.string.elements_apply))
            }
            OutlinedButton(onClick = { editTextOpen = false }) {
              Text(stringResource(R.string.storage_cancel))
            }
          }
        }

        // Parent / Children jump chips
        if (selected.parentRef != null || selected.childRefs.isNotEmpty()) {
          HorizontalDivider(
            thickness = dimens.borderThin,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
          ) {
            selected.parentRef?.let { parent ->
              QuickActionChip(
                icon = AppIcons.ArrowUpS,
                label = parent.label,
                testTag = "element_jump_parent",
                onClick = { onSelectPath(parent.path) },
              )
            }
            selected.childRefs.take(8).forEachIndexed { idx, child ->
              QuickActionChip(
                icon = AppIcons.ArrowDownS,
                label = child.label,
                testTag = "element_jump_child_$idx",
                onClick = { onSelectPath(child.path) },
              )
            }
          }
        }
      }
    }

    // Visual Box Model card
    BoxModelCard(boxModel = selected.boxModel)

    // Live Inline CSS Editor
    Surface(
      shape = RoundedCornerShape(dimens.radiusLG),
      color = MaterialTheme.colorScheme.surfaceContainer,
      border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(dimens.spaceMD),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceSM),
      ) {
        Text(
          text = stringResource(R.string.elements_live_css_title),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
        ) {
          OutlinedTextField(
            value = styleProp,
            onValueChange = { styleProp = it },
            placeholder = { Text("color", style = LogMonoStyles.logMeta) },
            singleLine = true,
            textStyle = LogMonoStyles.logMeta,
            modifier = Modifier.weight(1f).testTag("element_css_prop_input"),
          )
          OutlinedTextField(
            value = styleVal,
            onValueChange = { styleVal = it },
            placeholder = { Text("#2f6bff", style = LogMonoStyles.logMeta) },
            singleLine = true,
            textStyle = LogMonoStyles.logMeta,
            modifier = Modifier.weight(1f).testTag("element_css_val_input"),
          )
        }
        Button(
          onClick = {
            if (styleProp.isNotBlank()) {
              onApplyStyle(selected.path, styleProp, styleVal)
            }
          },
          enabled = styleProp.isNotBlank(),
          modifier = Modifier.testTag("element_css_apply_button"),
        ) {
          Text(stringResource(R.string.elements_apply_css))
        }
      }
    }

    // Attributes card
    if (selected.attributes.isNotEmpty()) {
      Surface(
        shape = RoundedCornerShape(dimens.radiusLG),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(dimens.spaceMD),
          verticalArrangement = Arrangement.spacedBy(dimens.spaceXS),
        ) {
          Text(
            text = "${stringResource(R.string.elements_attributes_title)} (${selected.attributes.size})",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          selected.attributes.forEach { attr ->
            KeyValueSwatchRow(
              name = attr.name,
              value = attr.value.ifBlank { "(boolean)" },
              swatchColor = null,
              onClick = { onCopyText("${attr.name}=\"${attr.value}\"") },
            )
          }
        }
      }
    }

    // Computed Styles card
    Surface(
      shape = RoundedCornerShape(dimens.radiusLG),
      color = MaterialTheme.colorScheme.surfaceContainer,
      border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(dimens.spaceMD),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceXS),
      ) {
        Text(
          text = "${stringResource(R.string.elements_computed_title)} (${selected.computedStyles.size})",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        selected.computedStyles.forEach { css ->
          KeyValueSwatchRow(
            name = css.name,
            value = css.value,
            swatchColor = remember(css.value) { parseCssColorOrNull(css.value) },
            onClick = {
              styleProp = css.name
              styleVal = css.value
            },
          )
        }
      }
    }
  }
}

@Composable
private fun QuickActionChip(
  icon: ImageVector,
  label: String,
  testTag: String,
  onClick: () -> Unit,
  tint: Color = MaterialTheme.colorScheme.primary,
) {
  val dimens = WeDebugStyle.dimens
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(dimens.radiusSM),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.testTag(testTag),
  ) {
    Row(
      modifier = Modifier
        .padding(horizontal = dimens.spaceSM, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(dimens.spaceXXS),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = tint,
        modifier = Modifier.size(dimens.iconSM),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}
