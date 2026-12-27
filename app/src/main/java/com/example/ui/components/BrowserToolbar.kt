package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.core.model.InspectorDisplayMode
import com.example.core.model.PageLoadState
import com.example.core.model.SplitLayoutMode
import com.example.ui.theme.AppIcons
import com.example.ui.theme.WeDebugStyle

/**
 * Minimal browser control toolbar keeping primary navigation and a 1-tap Debug Panel layout
 * dropdown directly accessible while tucking secondary options into a 3-dot overflow menu.
 */
@Composable
fun BrowserToolbar(
  canGoBack: Boolean,
  canGoForward: Boolean,
  loadState: PageLoadState,
  desktopMode: Boolean,
  disableCache: Boolean,
  inspectorDisplayMode: InspectorDisplayMode,
  layoutMode: SplitLayoutMode,
  isExpanded: Boolean,
  onBack: () -> Unit,
  onForward: () -> Unit,
  onReloadOrStop: () -> Unit,
  onHardReload: () -> Unit,
  onHome: () -> Unit,
  onToggleDesktop: () -> Unit,
  onToggleDisableCache: () -> Unit,
  onSelectPanelLayout: (InspectorDisplayMode, SplitLayoutMode) -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
  onCopyUrl: (() -> Unit)? = null,
) {
  val dimens = WeDebugStyle.dimens
  val isLoading = loadState is PageLoadState.Loading
  var layoutMenuExpanded by remember { mutableStateOf(false) }
  var overflowMenuExpanded by remember { mutableStateOf(false) }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = dimens.spaceXS),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    IconButton(
      onClick = onBack,
      enabled = canGoBack,
      modifier = Modifier.testTag("toolbar_back_button"),
    ) {
      Icon(
        imageVector = AppIcons.ArrowLeft,
        contentDescription = stringResource(R.string.cd_back),
        tint =
          if (canGoBack) MaterialTheme.colorScheme.onSurfaceVariant
          else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
        modifier = Modifier.size(dimens.iconMD),
      )
    }
    IconButton(
      onClick = onForward,
      enabled = canGoForward,
      modifier = Modifier.testTag("toolbar_forward_button"),
    ) {
      Icon(
        imageVector = AppIcons.ArrowRight,
        contentDescription = stringResource(R.string.cd_forward),
        tint =
          if (canGoForward) MaterialTheme.colorScheme.onSurfaceVariant
          else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
        modifier = Modifier.size(dimens.iconMD),
      )
    }
    IconButton(
      onClick = onReloadOrStop,
      modifier = Modifier.testTag("toolbar_reload_button"),
    ) {
      Icon(
        imageVector = if (isLoading) AppIcons.Close else AppIcons.Refresh,
        contentDescription = stringResource(if (isLoading) R.string.cd_stop else R.string.cd_reload),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(dimens.iconMD),
      )
    }
    IconButton(
      onClick = onHome,
      modifier = Modifier.testTag("toolbar_home_button"),
    ) {
      Icon(
        imageVector = AppIcons.Home,
        contentDescription = stringResource(R.string.cd_home),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(dimens.iconMD),
      )
    }

    Spacer(modifier = Modifier.weight(1f))

    Box {
        val currentLabel =
          when {
            inspectorDisplayMode == InspectorDisplayMode.FLOAT -> stringResource(R.string.layout_float)
            isExpanded -> stringResource(R.string.layout_split)
            layoutMode == SplitLayoutMode.WEB_ONLY -> stringResource(R.string.layout_web)
            layoutMode == SplitLayoutMode.CONSOLE_ONLY -> stringResource(R.string.layout_console)
            else -> stringResource(R.string.layout_split)
          }

        Row(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable { layoutMenuExpanded = true }
            .padding(horizontal = dimens.spaceSM, vertical = dimens.spaceXS)
            .testTag("toolbar_layout_dropdown"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceXXS),
        ) {
          Text(
            text = currentLabel,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Icon(
            imageVector = AppIcons.ArrowDownS,
            contentDescription = stringResource(R.string.cd_layout_mode),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconSM),
          )
        }

        DropdownMenu(
          expanded = layoutMenuExpanded,
          onDismissRequest = { layoutMenuExpanded = false },
        ) {
          LayoutDropdownItem(
            label = stringResource(R.string.layout_split_screen),
            icon = AppIcons.SplitCells,
            selected =
              inspectorDisplayMode == InspectorDisplayMode.SPLIT &&
                (isExpanded || layoutMode == SplitLayoutMode.SPLIT),
            testTag = "layout_option_split",
            onClick = {
              layoutMenuExpanded = false
              onSelectPanelLayout(InspectorDisplayMode.SPLIT, SplitLayoutMode.SPLIT)
            },
          )
          LayoutDropdownItem(
            label = stringResource(R.string.layout_sheet_full),
            icon = AppIcons.PictureInPicture,
            selected = inspectorDisplayMode == InspectorDisplayMode.FLOAT,
            testTag = "layout_option_float",
            onClick = {
              layoutMenuExpanded = false
              onSelectPanelLayout(InspectorDisplayMode.FLOAT, layoutMode)
            },
          )
          if (!isExpanded) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            LayoutDropdownItem(
              label = stringResource(R.string.layout_web_only),
              icon = AppIcons.LayoutTop,
              selected =
                inspectorDisplayMode == InspectorDisplayMode.SPLIT &&
                  layoutMode == SplitLayoutMode.WEB_ONLY,
              testTag = "layout_option_web",
              onClick = {
                layoutMenuExpanded = false
                onSelectPanelLayout(InspectorDisplayMode.SPLIT, SplitLayoutMode.WEB_ONLY)
              },
            )
            LayoutDropdownItem(
              label = stringResource(R.string.layout_debug_only),
              icon = AppIcons.TerminalBox,
              selected =
                inspectorDisplayMode == InspectorDisplayMode.SPLIT &&
                  layoutMode == SplitLayoutMode.CONSOLE_ONLY,
              testTag = "layout_option_debug",
              onClick = {
                layoutMenuExpanded = false
                onSelectPanelLayout(InspectorDisplayMode.SPLIT, SplitLayoutMode.CONSOLE_ONLY)
              },
            )
          }
        }
      }

      Box {
        IconButton(
          onClick = { overflowMenuExpanded = true },
          modifier = Modifier.testTag("toolbar_more_button"),
        ) {
          Icon(
            imageVector = AppIcons.More2,
            contentDescription = stringResource(R.string.cd_more_options),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconMD),
          )
        }

        DropdownMenu(
          expanded = overflowMenuExpanded,
          onDismissRequest = { overflowMenuExpanded = false },
        ) {
          if (onCopyUrl != null) {
            DropdownMenuItem(
              text = { Text(text = stringResource(R.string.menu_copy_url)) },
              leadingIcon = {
                Icon(
                  imageVector = AppIcons.FileCopy,
                  contentDescription = null,
                  modifier = Modifier.size(dimens.iconSM),
                )
              },
              onClick = {
                overflowMenuExpanded = false
                onCopyUrl()
              },
              modifier = Modifier.testTag("menu_copy_url_item"),
            )
          }
          DropdownMenuItem(
            text = { Text(text = stringResource(R.string.menu_hard_reload)) },
            leadingIcon = {
              Icon(
                imageVector = AppIcons.Restart,
                contentDescription = null,
                modifier = Modifier.size(dimens.iconSM),
              )
            },
            onClick = {
              overflowMenuExpanded = false
              onHardReload()
            },
            modifier = Modifier.testTag("menu_hard_reload_item"),
          )
          DropdownMenuItem(
            text = { Text(text = stringResource(R.string.menu_desktop_site)) },
            leadingIcon = {
              Icon(
                imageVector = if (desktopMode) AppIcons.Computer else AppIcons.Smartphone,
                contentDescription = null,
                tint =
                  if (desktopMode) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(dimens.iconSM),
              )
            },
            trailingIcon =
              if (desktopMode) {
                {
                  Icon(
                    imageVector = AppIcons.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(dimens.iconSM),
                  )
                }
              } else {
                null
              },
            onClick = {
              overflowMenuExpanded = false
              onToggleDesktop()
            },
            modifier = Modifier.testTag("menu_desktop_site_item"),
          )
          DropdownMenuItem(
            text = { Text(text = stringResource(R.string.menu_disable_cache)) },
            leadingIcon = {
              Icon(
                imageVector = AppIcons.NoCache,
                contentDescription = null,
                tint =
                  if (disableCache) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(dimens.iconSM),
              )
            },
            trailingIcon =
              if (disableCache) {
                {
                  Icon(
                    imageVector = AppIcons.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(dimens.iconSM),
                  )
                }
              } else {
                null
              },
            onClick = {
              overflowMenuExpanded = false
              onToggleDisableCache()
            },
            modifier = Modifier.testTag("menu_disable_cache_item"),
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          DropdownMenuItem(
            text = { Text(text = stringResource(R.string.menu_settings)) },
            leadingIcon = {
              Icon(
                imageVector = AppIcons.Settings,
                contentDescription = null,
                modifier = Modifier.size(dimens.iconSM),
              )
            },
            onClick = {
              overflowMenuExpanded = false
              onOpenSettings()
            },
            modifier = Modifier.testTag("menu_settings_item"),
          )
          DropdownMenuItem(
            text = {
              Text(
                text = stringResource(R.string.menu_close_session),
                color = MaterialTheme.colorScheme.error,
              )
            },
            leadingIcon = {
              Icon(
                imageVector = AppIcons.Close,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(dimens.iconSM),
              )
            },
            onClick = {
              overflowMenuExpanded = false
              onHome()
            },
            modifier = Modifier.testTag("menu_close_session_item"),
          )
        }
    }
  }
}

@Composable
private fun LayoutDropdownItem(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  val dimens = WeDebugStyle.dimens
  val tint =
    if (selected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.onSurfaceVariant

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
        tint = tint,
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
      } else {
        null
      },
    onClick = onClick,
    modifier = Modifier.testTag(testTag),
  )
}
