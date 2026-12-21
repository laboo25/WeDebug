package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.R
import com.example.core.model.InspectorDisplayMode
import com.example.core.model.LogLevel
import com.example.core.model.PageLoadState
import com.example.core.model.SplitLayoutMode
import com.example.core.model.ViewportPreset
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

/**
 * Minimal browser control toolbar keeping primary navigation and a 1-tap Debug Panel layout
 * dropdown directly accessible while tucking secondary options into a 3-dot overflow menu.
 */
@Composable
fun BrowserToolbar(
  isOnHomeScreen: Boolean,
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
    if (!isOnHomeScreen) {
      IconButton(
        onClick = onBack,
        enabled = canGoBack,
        modifier = Modifier.testTag("toolbar_back_button"),
      ) {
        Icon(
          imageVector = AppIcons.ArrowLeft,
          contentDescription = stringResource(R.string.cd_back),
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
          modifier = Modifier.size(dimens.iconMD),
        )
      }
    }

    IconButton(
      onClick = onHome,
      modifier = Modifier.testTag("toolbar_home_button"),
    ) {
      Icon(
        imageVector = AppIcons.Home,
        contentDescription = stringResource(R.string.cd_home),
        tint =
          if (isOnHomeScreen) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(dimens.iconMD),
      )
    }

    Spacer(modifier = Modifier.weight(1f))

    if (!isOnHomeScreen) {
      Box {
        val currentIcon =
          when {
            inspectorDisplayMode == InspectorDisplayMode.FLOAT -> AppIcons.PictureInPicture
            isExpanded -> AppIcons.SplitCells
            layoutMode == SplitLayoutMode.WEB_ONLY -> AppIcons.LayoutTop
            layoutMode == SplitLayoutMode.CONSOLE_ONLY -> AppIcons.TerminalBox
            else -> AppIcons.SplitCells
          }
        val currentLabel =
          when {
            inspectorDisplayMode == InspectorDisplayMode.FLOAT -> stringResource(R.string.layout_float)
            isExpanded -> stringResource(R.string.layout_split)
            layoutMode == SplitLayoutMode.WEB_ONLY -> stringResource(R.string.layout_web)
            layoutMode == SplitLayoutMode.CONSOLE_ONLY -> stringResource(R.string.layout_console)
            else -> stringResource(R.string.layout_split)
          }

        Surface(
          onClick = { layoutMenuExpanded = true },
          shape = RoundedCornerShape(dimens.radiusMD),
          color = MaterialTheme.colorScheme.primaryContainer,
          border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("toolbar_layout_dropdown"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = dimens.spaceSM, vertical = dimens.spaceXS),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.spaceXXS),
          ) {
            Icon(
              imageVector = currentIcon,
              contentDescription = stringResource(R.string.cd_layout_mode),
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(dimens.iconSM),
            )
            Text(
              text = currentLabel,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Icon(
              imageVector = AppIcons.ArrowDownS,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(dimens.iconSM),
            )
          }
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
            label = stringResource(R.string.layout_float),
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
                imageVector = AppIcons.Equalizer,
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
        }
      }
    } else {
      IconButton(
        onClick = onOpenSettings,
        modifier = Modifier.testTag("toolbar_settings_button"),
      ) {
        Icon(
          imageVector = AppIcons.Equalizer,
          contentDescription = stringResource(R.string.cd_settings),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(dimens.iconMD),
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

/**
 * Compact live status strip showing Error/Warning counter badges and NO CACHE indicator even
 * when the Console panel is closed. Tapping a badge opens Console filtered to that level.
 */
@Composable
fun BrowserStatusStrip(
  errorCount: Int,
  warnCount: Int,
  disableCache: Boolean,
  viewportPreset: ViewportPreset,
  elementOutlinesEnabled: Boolean,
  onBadgeClick: (LogLevel) -> Unit,
  onToggleCache: () -> Unit,
  onResetViewport: () -> Unit,
  onToggleOutlines: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  val isFixedViewport = viewportPreset != ViewportPreset.RESPONSIVE
  val visible = errorCount > 0 || warnCount > 0 || disableCache || isFixedViewport || elementOutlinesEnabled

  AnimatedVisibility(visible = visible, modifier = modifier) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surface)
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = dimens.spaceMD, vertical = dimens.spaceXXS),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(dimens.spaceSM),
    ) {
      if (errorCount > 0) {
        ClickableStatusBadge(
          icon = AppIcons.ErrorWarning,
          text = stringResource(R.string.badge_errors_format, errorCount),
          accentColor = logColors.errorBadge,
          testTag = "toolbar_error_badge",
          onClick = { onBadgeClick(LogLevel.ERROR) },
        )
      }
      if (warnCount > 0) {
        ClickableStatusBadge(
          icon = AppIcons.Alert,
          text = stringResource(R.string.badge_warns_format, warnCount),
          accentColor = logColors.warnBadge,
          testTag = "toolbar_warn_badge",
          onClick = { onBadgeClick(LogLevel.WARN) },
        )
      }
      if (disableCache) {
        ClickableStatusBadge(
          icon = AppIcons.NoCache,
          text = stringResource(R.string.badge_no_cache),
          accentColor = MaterialTheme.colorScheme.primary,
          testTag = "toolbar_no_cache_badge",
          onClick = onToggleCache,
        )
      }
      if (isFixedViewport) {
        ClickableStatusBadge(
          icon = AppIcons.AspectRatio,
          text = "${viewportPreset.label.uppercase()} ${viewportPreset.shortLabel}",
          accentColor = MaterialTheme.colorScheme.primary,
          testTag = "toolbar_viewport_badge",
          onClick = onResetViewport,
        )
      }
      if (elementOutlinesEnabled) {
        ClickableStatusBadge(
          icon = AppIcons.Shape,
          text = stringResource(R.string.elements_badge_outlines),
          accentColor = MaterialTheme.colorScheme.primary,
          testTag = "toolbar_outlines_badge",
          onClick = onToggleOutlines,
        )
      }
    }
  }
}

@Composable
private fun ClickableStatusBadge(
  icon: ImageVector,
  text: String,
  accentColor: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  val dimens = WeDebugStyle.dimens
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(dimens.radiusPill),
    color = accentColor.copy(alpha = 0.14f),
    border = BorderStroke(dimens.borderThin, accentColor.copy(alpha = 0.45f)),
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = dimens.spaceSM, vertical = dimens.spaceXS),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = text,
        tint = accentColor,
        modifier = Modifier.size(dimens.iconSM - dimens.spaceXXS),
      )
      Text(
        text = text,
        style = LogMonoStyles.badge,
        color = accentColor,
      )
    }
  }
}
