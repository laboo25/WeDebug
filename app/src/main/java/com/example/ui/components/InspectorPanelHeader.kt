package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.InspectorDisplayMode
import com.example.core.model.SplitLayoutMode
import com.example.ui.theme.AppIcons
import com.example.ui.theme.WeDebugStyle

/**
 * Shared rounded-top panel header matching the reference screenshot:
 * `[ Layout toggle icon ]    ——— grab handle ———    [ ^ / v chevron ]`.
 */
@Composable
fun InspectorPanelHeader(
  inspectorDisplayMode: InspectorDisplayMode,
  layoutMode: SplitLayoutMode,
  isExpanded: Boolean,
  isSheetMode: Boolean,
  onSelectPanelLayout: (InspectorDisplayMode, SplitLayoutMode) -> Unit,
  onChevronClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  var layoutMenuOpen by remember { mutableStateOf(false) }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box {
      IconButton(
        onClick = { layoutMenuOpen = true },
        modifier = Modifier.testTag("toolbar_layout_dropdown"),
      ) {
        Icon(
          imageVector =
            if (inspectorDisplayMode == InspectorDisplayMode.FLOAT) AppIcons.PictureInPicture
            else AppIcons.SplitCells,
          contentDescription = stringResource(R.string.cd_layout_mode),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(dimens.iconMD),
        )
      }
      DropdownMenu(
        expanded = layoutMenuOpen,
        onDismissRequest = { layoutMenuOpen = false },
      ) {
        PanelLayoutMenuItem(
          label = stringResource(R.string.layout_split_screen),
          icon = AppIcons.SplitCells,
          selected =
            inspectorDisplayMode == InspectorDisplayMode.SPLIT &&
              (isExpanded || layoutMode == SplitLayoutMode.SPLIT),
          testTag = "layout_option_split",
          onClick = {
            layoutMenuOpen = false
            onSelectPanelLayout(InspectorDisplayMode.SPLIT, SplitLayoutMode.SPLIT)
          },
        )
        PanelLayoutMenuItem(
          label = stringResource(R.string.layout_float),
          icon = AppIcons.PictureInPicture,
          selected = inspectorDisplayMode == InspectorDisplayMode.FLOAT,
          testTag = "layout_option_float",
          onClick = {
            layoutMenuOpen = false
            onSelectPanelLayout(InspectorDisplayMode.FLOAT, layoutMode)
          },
        )
        if (!isExpanded) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          PanelLayoutMenuItem(
            label = stringResource(R.string.layout_web_only),
            icon = AppIcons.LayoutTop,
            selected =
              inspectorDisplayMode == InspectorDisplayMode.SPLIT &&
                layoutMode == SplitLayoutMode.WEB_ONLY,
            testTag = "layout_option_web",
            onClick = {
              layoutMenuOpen = false
              onSelectPanelLayout(InspectorDisplayMode.SPLIT, SplitLayoutMode.WEB_ONLY)
            },
          )
          PanelLayoutMenuItem(
            label = stringResource(R.string.layout_debug_only),
            icon = AppIcons.TerminalBox,
            selected =
              inspectorDisplayMode == InspectorDisplayMode.SPLIT &&
                layoutMode == SplitLayoutMode.CONSOLE_ONLY,
            testTag = "layout_option_debug",
            onClick = {
              layoutMenuOpen = false
              onSelectPanelLayout(InspectorDisplayMode.SPLIT, SplitLayoutMode.CONSOLE_ONLY)
            },
          )
        }
      }
    }

    Spacer(modifier = Modifier.weight(1f))

    // Center grab handle pill
    Box(
      modifier = Modifier
        .width(38.dp)
        .height(4.dp)
        .background(
          color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
          shape = RoundedCornerShape(dimens.radiusPill),
        ),
    )

    Spacer(modifier = Modifier.weight(1f))

    IconButton(
      onClick = onChevronClick,
      modifier = Modifier.testTag(
        if (isSheetMode) "floating_panel_minimize_button" else "panel_expand_chevron",
      ),
    ) {
      Icon(
        imageVector =
          if (isSheetMode) AppIcons.ArrowDownS
          else if (layoutMode == SplitLayoutMode.CONSOLE_ONLY) AppIcons.ArrowDownS
          else AppIcons.ArrowUpS,
        contentDescription = stringResource(
          if (isSheetMode) R.string.cd_float_minimize else R.string.cd_layout_mode,
        ),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(dimens.iconMD),
      )
    }
  }
}

@Composable
private fun PanelLayoutMenuItem(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  val dimens = WeDebugStyle.dimens
  DropdownMenuItem(
    text = {
      Text(
        text = label,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
      )
    },
    leadingIcon = {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(dimens.iconSM),
      )
    },
    trailingIcon =
      if (selected) {
        {
          Icon(
            imageVector = AppIcons.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(dimens.iconSM),
          )
        }
      } else null,
    onClick = onClick,
    modifier = Modifier.testTag(testTag),
  )
}
