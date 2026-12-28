package com.example.modules.settings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.config.AppConfig
import com.example.core.model.BrowserSettings
import com.example.core.model.InspectorDisplayMode
import com.example.core.model.ThemeMode
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.ThemeRegistry
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets
import com.example.ui.theme.horizontalSafeWindowInsets
import com.example.ui.theme.topBarWindowInsets

/**
 * Full-page Settings screen matching WeDebug Design Spec §7:
 * Hairline dividers (no cards), underline text option groups (Appearance, Debug panel, Max entries),
 * 42x24 pill switches, plain blue Data actions, and minimal version footer.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
  settings: BrowserSettings,
  onUpdateSettings: (BrowserSettings) -> Unit,
  onClearHistory: () -> Unit,
  onClearCache: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onDismiss)

  val dimens = WeDebugStyle.dimens
  val colorScheme = MaterialTheme.colorScheme
  var showRemoteDebugGuide by remember { mutableStateOf(false) }
  var showPrivacySheet by remember { mutableStateOf(false) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .windowInsetsPadding(topBarWindowInsets())
        .windowInsetsPadding(horizontalSafeWindowInsets())
        .widthIn(max = dimens.maxContentWidth)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .windowInsetsPadding(bottomSafeWindowInsets())
        .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
      // Header "Settings" (24sp SemiBold) + close X
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.settings_title),
          style = MaterialTheme.typography.headlineMedium,
          color = colorScheme.onBackground,
        )
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("settings_close_button"),
        ) {
          Icon(
            imageVector = AppIcons.Close,
            contentDescription = stringResource(R.string.cd_close_sheet),
            tint = colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconLG),
          )
        }
      }

      // Appearance: System + every registered theme from ThemeRegistry (centralized in ThemeTokens.kt)
      SettingsGroupLabel(text = stringResource(R.string.settings_section_appearance))
      val activeSelectedId =
        if (settings.themeMode == ThemeMode.SYSTEM) null
        else ThemeRegistry.findById(settings.selectedThemeId)?.id
          ?: if (settings.themeMode == ThemeMode.LIGHT) ThemeRegistry.defaultLightTheme.id
          else ThemeRegistry.defaultDarkTheme.id
      FlowRow(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        UnderlineOption(
          label = stringResource(R.string.settings_theme_system),
          selected = settings.themeMode == ThemeMode.SYSTEM,
          testTag = "settings_theme_system",
          onClick = { onUpdateSettings(settings.copy(themeMode = ThemeMode.SYSTEM)) },
        )
        ThemeRegistry.allThemes.forEach { palette ->
          UnderlineOption(
            label = stringResource(palette.labelRes),
            selected = activeSelectedId == palette.id,
            testTag = "settings_theme_${palette.id}",
            onClick = {
              val nextMode = if (palette.isDark) ThemeMode.DARK else ThemeMode.LIGHT
              onUpdateSettings(settings.copy(themeMode = nextMode, selectedThemeId = palette.id))
            },
          )
        }
      }
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)

      // Debug panel: Split · Bottom sheet
      SettingsGroupLabel(text = stringResource(R.string.settings_section_inspector_mode))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
      ) {
        UnderlineOption(
          label = stringResource(R.string.layout_split),
          selected = settings.inspectorDisplayMode == InspectorDisplayMode.SPLIT,
          testTag = "settings_inspector_mode_split",
          onClick = { onUpdateSettings(settings.copy(inspectorDisplayMode = InspectorDisplayMode.SPLIT)) },
        )
        UnderlineOption(
          label = stringResource(R.string.layout_sheet_full),
          selected = settings.inspectorDisplayMode == InspectorDisplayMode.FLOAT,
          testTag = "settings_inspector_mode_float",
          onClick = { onUpdateSettings(settings.copy(inspectorDisplayMode = InspectorDisplayMode.FLOAT)) },
        )
      }
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)

      // WebView group
      SettingsGroupLabel(text = stringResource(R.string.settings_section_webview))
      SettingsHairlineSwitch(
        title = stringResource(R.string.settings_js_enabled),
        checked = settings.javascriptEnabled,
        testTag = "settings_js_switch",
        onCheckedChange = { onUpdateSettings(settings.copy(javascriptEnabled = it)) },
      )
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)
      SettingsHairlineSwitch(
        title = stringResource(R.string.settings_dom_storage),
        checked = settings.domStorageEnabled,
        testTag = "settings_dom_switch",
        onCheckedChange = { onUpdateSettings(settings.copy(domStorageEnabled = it)) },
      )
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)
      SettingsHairlineSwitch(
        title = stringResource(R.string.settings_desktop_ua),
        checked = settings.desktopMode,
        testTag = "settings_desktop_switch",
        onCheckedChange = { onUpdateSettings(settings.copy(desktopMode = it)) },
      )
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)
      SettingsHairlineSwitch(
        title = stringResource(R.string.settings_zoom_controls),
        checked = settings.zoomEnabled,
        testTag = "settings_zoom_switch",
        onCheckedChange = { onUpdateSettings(settings.copy(zoomEnabled = it)) },
      )
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)
      SettingsHairlineSwitch(
        title = stringResource(R.string.settings_remote_debug),
        checked = settings.remoteDebuggingEnabled,
        testTag = "settings_remote_debug_switch",
        onCheckedChange = { onUpdateSettings(settings.copy(remoteDebuggingEnabled = it)) },
        titleAction = {
          val helpDesc = stringResource(R.string.cd_remote_debug_help)
          Box(
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .size(22.dp)
              .clip(CircleShape)
              .background(colorScheme.surfaceVariant)
              .clickable(role = Role.Button) { showRemoteDebugGuide = true }
              .semantics { contentDescription = helpDesc }
              .testTag("settings_remote_debug_help_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "?",
              style = LogMonoStyles.logMeta.copy(fontWeight = FontWeight.SemiBold),
              color = colorScheme.primary,
            )
          }
        },
      )
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)
      SettingsHairlineSwitch(
        title = stringResource(R.string.settings_disable_cache),
        checked = settings.disableCache,
        testTag = "settings_disable_cache_switch",
        onCheckedChange = { onUpdateSettings(settings.copy(disableCache = it)) },
      )
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)

      // Console group
      SettingsGroupLabel(text = stringResource(R.string.settings_section_console))
      SettingsHairlineSwitch(
        title = stringResource(R.string.settings_preserve_logs),
        checked = settings.preserveLogsOnReload,
        testTag = "settings_preserve_switch",
        onCheckedChange = { onUpdateSettings(settings.copy(preserveLogsOnReload = it)) },
      )
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)
      SettingsHairlineSwitch(
        title = stringResource(R.string.settings_auto_scroll),
        checked = settings.autoScrollEnabled,
        testTag = "settings_autoscroll_switch",
        onCheckedChange = { onUpdateSettings(settings.copy(autoScrollEnabled = it)) },
      )
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 12.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = stringResource(R.string.settings_buffer_limit),
          style = MaterialTheme.typography.titleMedium,
          color = colorScheme.onBackground,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          AppConfig.MAX_LOG_BUFFER_OPTIONS.forEach { limit ->
            UnderlineOption(
              label = limit.toString(),
              selected = settings.maxLogEntries == limit,
              testTag = "settings_buffer_$limit",
              mono = true,
              onClick = { onUpdateSettings(settings.copy(maxLogEntries = limit)) },
            )
          }
        }
      }
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)

      // Data group (plain blue text actions)
      SettingsGroupLabel(text = stringResource(R.string.settings_section_storage))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
      ) {
        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClearHistory)
            .padding(vertical = 8.dp)
            .testTag("settings_clear_history_button"),
          contentAlignment = Alignment.CenterStart,
        ) {
          Text(
            text = stringResource(R.string.settings_clear_history),
            style = MaterialTheme.typography.titleMedium,
            color = colorScheme.primary,
          )
        }
        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClearCache)
            .padding(vertical = 8.dp)
            .testTag("settings_clear_cache_button"),
          contentAlignment = Alignment.CenterStart,
        ) {
          Text(
            text = stringResource(R.string.settings_clear_cache),
            style = MaterialTheme.typography.titleMedium,
            color = colorScheme.primary,
          )
        }
      }
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)

      // Privacy & Data row (Play Store transparency)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 50.dp)
          .clickable(role = Role.Button) { showPrivacySheet = true }
          .padding(vertical = 4.dp)
          .testTag("settings_privacy_row"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.settings_privacy_data),
          style = MaterialTheme.typography.titleMedium,
          color = colorScheme.onBackground,
        )
        Icon(
          imageVector = AppIcons.ArrowRightS,
          contentDescription = null,
          tint = colorScheme.onSurfaceVariant,
          modifier = Modifier.size(dimens.iconMD),
        )
      }
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)

      // Footer
      Spacer(modifier = Modifier.height(22.dp))
      Text(
        text = stringResource(
          R.string.settings_version_format,
          AppConfig.APP_VERSION,
          AppConfig.APP_VERSION_CODE,
        ),
        style = LogMonoStyles.logMeta,
        color = colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(28.dp))
    }
  }

  if (showRemoteDebugGuide) {
    RemoteDebugGuideSheet(
      remoteDebuggingEnabled = settings.remoteDebuggingEnabled,
      onEnableRemoteDebug = {
        onUpdateSettings(settings.copy(remoteDebuggingEnabled = true))
      },
      onDismiss = { showRemoteDebugGuide = false },
    )
  }

  if (showPrivacySheet) {
    PrivacyInfoSheet(onDismiss = { showPrivacySheet = false })
  }
}

@Composable
private fun SettingsGroupLabel(text: String) {
  Text(
    text = text,
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = Modifier.padding(top = 20.dp, bottom = 6.dp),
  )
}

@Composable
private fun UnderlineOption(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
  mono: Boolean = false,
) {
  val colorScheme = MaterialTheme.colorScheme
  Column(
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .width(IntrinsicSize.Max)
      .clickable(role = Role.Tab, onClick = onClick)
      .semantics { this.selected = selected }
      .testTag(testTag),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Text(
      text = label,
      style =
        if (mono) LogMonoStyles.logMessage.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
        else MaterialTheme.typography.titleMedium.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal),
      color = if (selected) colorScheme.onBackground else colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(vertical = 8.dp),
      maxLines = 1,
    )
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(2.dp)
        .background(if (selected) colorScheme.primary else Color.Transparent),
    )
  }
}

@Composable
private fun SettingsHairlineSwitch(
  title: String,
  checked: Boolean,
  testTag: String,
  onCheckedChange: (Boolean) -> Unit,
  titleAction: (@Composable () -> Unit)? = null,
) {
  val colorScheme = MaterialTheme.colorScheme
  val trackColor by animateColorAsState(
    targetValue = if (checked) colorScheme.primary else colorScheme.outlineVariant,
    animationSpec = tween(durationMillis = 150),
    label = "switch_track",
  )
  val thumbOffset by animateDpAsState(
    targetValue = if (checked) 21.dp else 3.dp,
    animationSpec = tween(durationMillis = 150),
    label = "switch_thumb",
  )

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 50.dp)
      .clickable(role = Role.Switch) { onCheckedChange(!checked) }
      .semantics {
        toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
      }
      .padding(vertical = 4.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier
        .weight(1f)
        .padding(end = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = colorScheme.onBackground,
      )
      titleAction?.invoke()
    }
    // Spec §4 & §7: 42x24 pill toggle with 18dp white knob
    Box(
      modifier = Modifier
        .size(width = 42.dp, height = 24.dp)
        .background(trackColor, CircleShape),
      contentAlignment = Alignment.CenterStart,
    ) {
      Box(
        modifier = Modifier
          .offset(x = thumbOffset)
          .size(18.dp)
          .background(Color.White, CircleShape),
      )
    }
  }
}
