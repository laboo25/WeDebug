package com.example.modules.elements

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.SelectedElementDetails
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import kotlin.math.roundToInt

/**
 * Hairline Selected Element Inspector featuring:
 * - Identity header, copyable CSS selector, subtle hidden dot
 * - Clickable ancestor breadcrumb trail (`html › body › main › section`)
 * - Prev / Next sibling navigation & child element jumps
 * - Compact action bar (Highlight, Hide/Show, Edit Text, Selector, HTML, Delete)
 * - Soft inline text editor, Visual Box Model, live CSS editor, overrides, attributes, computed styles
 * - Collapsible Outer HTML preview with 1-tap Copy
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
  val logColors = WeDebugStyle.logColors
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

  var editTextOpen by remember(selected.path) { mutableStateOf(false) }
  var outerHtmlExpanded by remember(selected.path) { mutableStateOf(false) }
  var draftText by remember(selected.path, selected.textContent) { mutableStateOf(selected.textContent) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState()),
  ) {
    // Identity header + selector
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = dimens.spaceMD, end = dimens.spaceMD, top = dimens.spaceSM, bottom = dimens.spaceXS),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = selected.titleSignature,
          style = LogMonoStyles.badge,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        if (selected.isHidden) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Box(
              modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.error),
            )
            Text(
              text = stringResource(R.string.elements_hidden_label),
              style = LogMonoStyles.logMeta,
              color = MaterialTheme.colorScheme.error,
            )
          }
        }
        Text(
          text = "${selected.boxModel.width.roundToInt()}×${selected.boxModel.height.roundToInt()}",
          style = LogMonoStyles.logMeta,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SelectionContainer(modifier = Modifier.weight(1f)) {
          Text(
            text = selected.selector,
            style = LogMonoStyles.logMeta,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
        IconButton(
          onClick = { onCopyText(selected.selector) },
          modifier = Modifier.testTag("element_header_copy_selector"),
        ) {
          Icon(
            imageVector = AppIcons.FileCopy,
            contentDescription = stringResource(R.string.elements_action_copy_selector),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconSM),
          )
        }
      }
    }

    // Ancestor breadcrumb trail
    if (selected.ancestorTrail.isNotEmpty()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = dimens.spaceMD),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        selected.ancestorTrail.forEachIndexed { idx, crumb ->
          val isCurrent = crumb.path == selected.path
          Box(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(8.dp))
              .clickable(enabled = !isCurrent) { onSelectPath(crumb.path) }
              .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = crumb.label,
              style = LogMonoStyles.logMeta,
              color =
                if (isCurrent) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
          if (idx < selected.ancestorTrail.lastIndex) {
            Text(
              text = "›",
              style = LogMonoStyles.logMeta,
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
            )
          }
        }
      }
    }

    HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)

    // Compact action row
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = dimens.spaceMD, vertical = 2.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      HairlineActionChip(
        icon = AppIcons.Crosshair,
        label = stringResource(R.string.elements_action_highlight),
        testTag = "element_action_highlight",
        onClick = { onHighlight(selected.path) },
      )
      HairlineActionChip(
        icon = if (selected.isHidden) AppIcons.Eye else AppIcons.EyeOff,
        label = stringResource(if (selected.isHidden) R.string.elements_action_show else R.string.elements_action_hide),
        testTag = "element_action_hide",
        onClick = { onToggleHide(selected.path) },
      )
      HairlineActionChip(
        icon = AppIcons.Edit,
        label = stringResource(R.string.elements_action_edit_text),
        testTag = "element_action_edit_text",
        active = editTextOpen,
        onClick = { editTextOpen = !editTextOpen },
      )
      HairlineActionChip(
        icon = AppIcons.FileCopy,
        label = stringResource(R.string.elements_action_copy_selector),
        testTag = "element_action_copy_selector",
        onClick = { onCopyText(selected.selector) },
      )
      HairlineActionChip(
        icon = AppIcons.Code,
        label = stringResource(R.string.elements_action_copy_html),
        testTag = "element_action_copy_html",
        onClick = { onCopyText(selected.outerHtml) },
      )
      if (selected.tag != "html" && selected.tag != "body") {
        HairlineActionChip(
          icon = AppIcons.DeleteBin,
          label = stringResource(R.string.elements_action_delete),
          tint = MaterialTheme.colorScheme.error,
          testTag = "element_action_delete",
          onClick = { onRemove(selected.path) },
        )
      }
    }

    // Inline text editor
    AnimatedVisibility(visible = editTextOpen) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = dimens.spaceMD, vertical = dimens.spaceXS),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SoftMonoInput(
          value = draftText,
          onValueChange = { draftText = it },
          placeholder = stringResource(R.string.elements_edit_text_label),
          singleLine = false,
          maxLines = 4,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("element_edit_text_input"),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TextButton(onClick = { editTextOpen = false }) {
            Text(stringResource(R.string.storage_cancel))
          }
          Button(
            onClick = {
              onApplyText(selected.path, draftText)
              editTextOpen = false
            },
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("element_apply_text_button"),
          ) {
            Text(stringResource(R.string.elements_apply))
          }
        }
      }
    }

    // Sibling / Parent / Children jump row
    val hasNav =
      selected.prevSiblingRef != null ||
        selected.nextSiblingRef != null ||
        selected.parentRef != null ||
        selected.childRefs.isNotEmpty()
    if (hasNav) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = dimens.spaceMD, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        selected.prevSiblingRef?.let { prev ->
          HairlineActionChip(
            icon = AppIcons.ArrowLeft,
            label = "${stringResource(R.string.elements_prev_sibling)}: ${prev.label}",
            testTag = "element_jump_prev_sibling",
            onClick = { onSelectPath(prev.path) },
          )
        }
        selected.nextSiblingRef?.let { next ->
          HairlineActionChip(
            icon = AppIcons.ArrowRight,
            label = "${stringResource(R.string.elements_next_sibling)}: ${next.label}",
            testTag = "element_jump_next_sibling",
            onClick = { onSelectPath(next.path) },
          )
        }
        selected.parentRef?.let { parent ->
          HairlineActionChip(
            icon = AppIcons.ArrowUpS,
            label = parent.label,
            testTag = "element_jump_parent",
            onClick = { onSelectPath(parent.path) },
          )
        }
        selected.childRefs.take(10).forEachIndexed { idx, child ->
          HairlineActionChip(
            icon = AppIcons.ArrowDownS,
            label = child.label,
            testTag = "element_jump_child_$idx",
            onClick = { onSelectPath(child.path) },
          )
        }
      }
    }

    HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)

    // Visual Box Model
    BoxModelCard(boxModel = selected.boxModel)

    HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)

    // Quick CSS chips, live CSS editor, inline overrides, attributes, searchable computed styles
    ElementsStyleSection(
      selected = selected,
      onApplyStyle = onApplyStyle,
      onCopyText = onCopyText,
    )

    // Collapsible Outer HTML preview
    if (selected.outerHtml.isNotBlank()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = dimens.minTouchTarget)
          .clickable { outerHtmlExpanded = !outerHtmlExpanded }
          .padding(start = dimens.spaceMD, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = if (outerHtmlExpanded) AppIcons.ArrowDownS else AppIcons.ArrowRightS,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(dimens.iconSM),
        )
        Spacer(modifier = Modifier.size(6.dp))
        Text(
          text = stringResource(R.string.elements_outer_html_title),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f),
        )
        IconButton(
          onClick = { onCopyText(selected.outerHtml) },
          modifier = Modifier.testTag("element_outer_html_copy"),
        ) {
          Icon(
            imageVector = AppIcons.FileCopy,
            contentDescription = stringResource(R.string.elements_action_copy_html),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconSM),
          )
        }
      }
      AnimatedVisibility(visible = outerHtmlExpanded) {
        SelectionContainer {
          Text(
            text = selected.outerHtml,
            style = LogMonoStyles.logMeta,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
              .fillMaxWidth()
              .background(MaterialTheme.colorScheme.surfaceContainerLow)
              .padding(dimens.spaceMD),
          )
        }
      }
    }

    Spacer(modifier = Modifier.size(dimens.spaceXL))
  }
}

@Composable
private fun HairlineActionChip(
  icon: ImageVector,
  label: String,
  testTag: String,
  onClick: () -> Unit,
  active: Boolean = false,
  tint: Color = MaterialTheme.colorScheme.primary,
) {
  Box(
    modifier = Modifier
      .heightIn(min = 48.dp)
      .clickable(onClick = onClick)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier = Modifier
        .clip(RoundedCornerShape(10.dp))
        .background(
          if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
          else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        )
        .padding(horizontal = 10.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (active) MaterialTheme.colorScheme.primary else tint,
        modifier = Modifier.size(15.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color =
          if (active) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}
