package com.example.modules.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.config.AppConfig
import com.example.core.model.BrowserSettings
import com.example.core.model.InspectorDisplayMode
import com.example.core.model.ThemeMode
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ThemeRegistry
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets

/**
 * Centralized Debugger Settings bottom sheet controlling theme, WebView engine options, console
 * capture preferences, storage cleanup, and live version metadata sourced from AppConfig.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
  settings: BrowserSettings,
  onUpdateSettings: (BrowserSettings) -> Unit,
  onClearHistory: () -> Unit,
  onClearCache: () -> Unit,
  onDismiss: () -> Unit,
) {
  val dimens = WeDebugStyle.dimens
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
        .windowInsetsPadding(bottomSafeWindowInsets())
        .padding(horizontal = dimens.spaceLG)
        .padding(bottom = dimens.spaceXL),
      verticalArrangement = Arrangement.spacedBy(dimens.spaceLG),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.settings_title),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        StatusBadge(
          text = AppConfig.APP_TAG,
          accentColor = MaterialTheme.colorScheme.primary,
          outlined = true,
        )
      }

      // Appearance (auto-scales from ThemeRegistry as more themes are added)
      SettingsSection(title = stringResource(R.string.settings_section_appearance)) {
        val registeredThemes = ThemeRegistry.allThemes
        val totalOptions = 1 + registeredThemes.size

        if (totalOptions <= 3) {
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
              selected = settings.themeMode == ThemeMode.SYSTEM,
              onClick = { onUpdateSettings(settings.copy(themeMode = ThemeMode.SYSTEM)) },
              shape = SegmentedButtonDefaults.itemShape(index = 0, count = totalOptions),
              modifier = Modifier.testTag("settings_theme_${ThemeMode.SYSTEM.storageKey}"),
            ) {
              Text(
                text = stringResource(R.string.settings_theme_system),
                style = MaterialTheme.typography.labelLarge,
              )
            }
            registeredThemes.forEachIndexed { i, palette ->
              val targetMode = if (palette.isDark) ThemeMode.DARK else ThemeMode.LIGHT
              val isSelected =
                settings.themeMode != ThemeMode.SYSTEM && settings.selectedThemeId == palette.id
              SegmentedButton(
                selected = isSelected,
                onClick = {
                  onUpdateSettings(
                    settings.copy(themeMode = targetMode, selectedThemeId = palette.id),
                  )
                },
                shape = SegmentedButtonDefaults.itemShape(index = i + 1, count = totalOptions),
                modifier = Modifier.testTag("settings_theme_${palette.id}"),
              ) {
                Text(
                  text = stringResource(palette.labelRes),
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }
        } else {
          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimens.spaceSM),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceXS),
          ) {
            FilterChip(
              selected = settings.themeMode == ThemeMode.SYSTEM,
              onClick = { onUpdateSettings(settings.copy(themeMode = ThemeMode.SYSTEM)) },
              label = { Text(text = stringResource(R.string.settings_theme_system)) },
              modifier = Modifier.testTag("settings_theme_${ThemeMode.SYSTEM.storageKey}"),
            )
            registeredThemes.forEach { palette ->
              val targetMode = if (palette.isDark) ThemeMode.DARK else ThemeMode.LIGHT
              val isSelected =
                settings.themeMode != ThemeMode.SYSTEM && settings.selectedThemeId == palette.id
              FilterChip(
                selected = isSelected,
                onClick = {
                  onUpdateSettings(
                    settings.copy(themeMode = targetMode, selectedThemeId = palette.id),
                  )
                },
                leadingIcon = {
                  Box(
                    modifier = Modifier
                      .size(14.dp)
                      .clip(CircleShape)
                      .background(palette.previewBackground)
                      .border(1.5.dp, palette.previewAccent, CircleShape),
                  )
                },
                label = { Text(text = stringResource(palette.labelRes)) },
                modifier = Modifier.testTag("settings_theme_${palette.id}"),
              )
            }
          }
        }
      }

      // Debug Panel Layout (Split Screen vs Float)
      SettingsSection(title = stringResource(R.string.settings_section_inspector_mode)) {
        val layoutOptions =
          listOf(
            InspectorDisplayMode.SPLIT to R.string.layout_split_screen,
            InspectorDisplayMode.FLOAT to R.string.layout_float,
          )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          layoutOptions.forEachIndexed { index, (mode, labelRes) ->
            SegmentedButton(
              selected = settings.inspectorDisplayMode == mode,
              onClick = { onUpdateSettings(settings.copy(inspectorDisplayMode = mode)) },
              shape = SegmentedButtonDefaults.itemShape(index = index, count = layoutOptions.size),
              modifier = Modifier.testTag("settings_inspector_mode_${mode.storageKey}"),
            ) {
              Text(text = stringResource(labelRes), style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }

      // WebView Engine
      SettingsSection(title = stringResource(R.string.settings_section_webview)) {
        SettingsSwitchRow(
          title = stringResource(R.string.settings_js_enabled),
          subtitle = stringResource(R.string.settings_js_desc),
          checked = settings.javascriptEnabled,
          testTag = "settings_js_switch",
          onCheckedChange = { onUpdateSettings(settings.copy(javascriptEnabled = it)) },
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        SettingsSwitchRow(
          title = stringResource(R.string.settings_dom_storage),
          subtitle = stringResource(R.string.settings_dom_desc),
          checked = settings.domStorageEnabled,
          testTag = "settings_dom_switch",
          onCheckedChange = { onUpdateSettings(settings.copy(domStorageEnabled = it)) },
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        SettingsSwitchRow(
          title = stringResource(R.string.settings_desktop_ua),
          subtitle = stringResource(R.string.settings_desktop_desc),
          checked = settings.desktopMode,
          testTag = "settings_desktop_switch",
          onCheckedChange = { onUpdateSettings(settings.copy(desktopMode = it)) },
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        SettingsSwitchRow(
          title = stringResource(R.string.settings_zoom_controls),
          subtitle = stringResource(R.string.settings_zoom_desc),
          checked = settings.zoomEnabled,
          testTag = "settings_zoom_switch",
          onCheckedChange = { onUpdateSettings(settings.copy(zoomEnabled = it)) },
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        SettingsSwitchRow(
          title = stringResource(R.string.settings_remote_debug),
          subtitle = stringResource(R.string.settings_remote_desc),
          checked = settings.remoteDebuggingEnabled,
          testTag = "settings_remote_debug_switch",
          onCheckedChange = { onUpdateSettings(settings.copy(remoteDebuggingEnabled = it)) },
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        SettingsSwitchRow(
          title = stringResource(R.string.settings_disable_cache),
          subtitle = stringResource(R.string.settings_disable_cache_desc),
          checked = settings.disableCache,
          testTag = "settings_disable_cache_switch",
          onCheckedChange = { onUpdateSettings(settings.copy(disableCache = it)) },
        )
      }

      // Console Capture
      SettingsSection(title = stringResource(R.string.settings_section_console)) {
        SettingsSwitchRow(
          title = stringResource(R.string.settings_preserve_logs),
          subtitle = stringResource(R.string.settings_preserve_desc),
          checked = settings.preserveLogsOnReload,
          testTag = "settings_preserve_switch",
          onCheckedChange = { onUpdateSettings(settings.copy(preserveLogsOnReload = it)) },
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        SettingsSwitchRow(
          title = stringResource(R.string.settings_auto_scroll),
          subtitle = stringResource(R.string.settings_auto_scroll_desc),
          checked = settings.autoScrollEnabled,
          testTag = "settings_autoscroll_switch",
          onCheckedChange = { onUpdateSettings(settings.copy(autoScrollEnabled = it)) },
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Column(
          modifier = Modifier.padding(top = dimens.spaceSM),
          verticalArrangement = Arrangement.spacedBy(dimens.spaceXS),
        ) {
          Text(
            text = stringResource(R.string.settings_buffer_limit, settings.maxLogEntries),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(dimens.spaceSM),
          ) {
            AppConfig.MAX_LOG_BUFFER_OPTIONS.forEach { limit ->
              FilterChip(
                selected = settings.maxLogEntries == limit,
                onClick = { onUpdateSettings(settings.copy(maxLogEntries = limit)) },
                label = { Text(text = limit.toString()) },
                modifier = Modifier.testTag("settings_buffer_$limit"),
              )
            }
          }
        }
      }

      // Data & Cache
      SettingsSection(title = stringResource(R.string.settings_section_storage)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceSM),
        ) {
          OutlinedButton(
            onClick = onClearHistory,
            modifier = Modifier
              .weight(1f)
              .testTag("settings_clear_history_button"),
          ) {
            Text(text = stringResource(R.string.settings_clear_history))
          }
          OutlinedButton(
            onClick = onClearCache,
            modifier = Modifier
              .weight(1f)
              .testTag("settings_clear_cache_button"),
          ) {
            Text(text = stringResource(R.string.settings_clear_cache))
          }
        }
      }

      // About
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusLG),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier.padding(dimens.spaceMD),
          verticalArrangement = Arrangement.spacedBy(dimens.spaceXS),
        ) {
          Text(
            text = AppConfig.APP_NAME,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(
              R.string.settings_version_format,
              AppConfig.APP_VERSION,
              AppConfig.APP_VERSION_CODE,
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = stringResource(R.string.settings_open_source_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(dimens.spaceXS))
    }
  }
}

@Composable
private fun SettingsSection(
  title: String,
  content: @Composable () -> Unit,
) {
  val dimens = WeDebugStyle.dimens
  Column(verticalArrangement = Arrangement.spacedBy(dimens.spaceSM)) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary,
    )
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(dimens.radiusLG),
      color = MaterialTheme.colorScheme.surfaceContainer,
      border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(
        modifier = Modifier.padding(dimens.spaceMD),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceXS),
      ) {
        content()
      }
    }
  }
}

@Composable
private fun SettingsSwitchRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  testTag: String,
  onCheckedChange: (Boolean) -> Unit,
) {
  val dimens = WeDebugStyle.dimens
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = dimens.spaceXS),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(dimens.spaceMD),
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}
