package com.example.modules.presets

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.R
import com.example.core.config.AppConfig
import com.example.core.registry.PresetRegistry
import com.example.core.util.UrlValidator
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.WeDebugTheme
import com.example.ui.theme.bottomSafeWindowInsets
import com.example.ui.theme.horizontalSafeWindowInsets
import com.example.ui.theme.topBarWindowInsets

/**
 * WeDebug Home screen strictly following Design Spec §4 & §5:
 * Blue gradient hero (limited to `.hero`), overlapping address bar (-30dp),
 * 7-icon ghost toolbar, hairline sandbox row, and collapsible hairline recent list.
 */
@Composable
fun PresetsHomeScreen(
  addressInput: String,
  urlInputError: Boolean,
  desktopMode: Boolean,
  isSettingsOpen: Boolean,
  isHomeVisible: Boolean,
  recentUrls: List<String>,
  onAddressChange: (String) -> Unit,
  onAddressSubmit: () -> Unit,
  onToggleDesktop: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenUrl: (String) -> Unit,
  onOpenLocalCodeEditor: () -> Unit,
  onRemoveRecent: (String) -> Unit,
  onClearRecent: () -> Unit,
  onNothingToReload: () -> Unit,
  onClearCacheHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val hero = WeDebugTheme.hero
  val isDarkTheme = WeDebugTheme.palette.isDark
  val colorScheme = MaterialTheme.colorScheme
  val view = LocalView.current
  val focusManager = LocalFocusManager.current
  var recentExpanded by rememberSaveable { mutableStateOf(true) }
  val chevronRotation by animateFloatAsState(
    targetValue = if (recentExpanded) 0f else -90f,
    animationSpec = tween(durationMillis = 200),
    label = "recent_chevron",
  )

  // White status bar icons only while the blue hero is visible on top; restore for Session/Settings.
  if (!view.isInEditMode) {
    DisposableEffect(view, isDarkTheme, isHomeVisible) {
      val window = (view.context as? Activity)?.window
      val controller = window?.let { WindowCompat.getInsetsController(it, view) }
      controller?.isAppearanceLightStatusBars = if (isHomeVisible) false else !isDarkTheme
      onDispose {
        controller?.isAppearanceLightStatusBars = !isDarkTheme
      }
    }
  }

  val uniqueRecentUrls =
    remember(recentUrls) {
      recentUrls.distinctBy { it.trim().trimEnd('/').lowercase() }
    }

  val dismissFocusInteraction = remember { MutableInteractionSource() }

  BoxWithConstraints(modifier = modifier.fillMaxSize().background(colorScheme.background)) {
    val isCompactHeight = maxHeight < 480.dp
    val heroTopPad = if (isCompactHeight) 14.dp else 30.dp
    val heroBottomPad = if (isCompactHeight) 44.dp else 64.dp
    Column(
      modifier = Modifier
        .fillMaxSize()
        .clickable(
          interactionSource = dismissFocusInteraction,
          indication = null,
        ) { focusManager.clearFocus() }
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Hero banner (.hero) + overlapping Address Bar (-30dp)
      Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 30.dp)
            .clip(
              RoundedCornerShape(
                bottomStart = dimens.radiusHeroBottom,
                bottomEnd = dimens.radiusHeroBottom,
              ),
            )
            .background(
              Brush.linearGradient(
                colors = listOf(hero.gradStart, hero.gradEnd),
                start = Offset.Zero,
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
              ),
            ),
          contentAlignment = Alignment.TopCenter,
        ) {
          Column(
            modifier = Modifier
              .windowInsetsPadding(topBarWindowInsets())
              .windowInsetsPadding(horizontalSafeWindowInsets())
              .widthIn(max = dimens.maxContentWidth)
              .fillMaxWidth()
              .padding(start = 24.dp, end = 24.dp, top = heroTopPad, bottom = heroBottomPad),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
          Text(
            text = AppConfig.APP_NAME,
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
          )
          Text(
            text = stringResource(R.string.app_tagline),
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.85f),
          )
        }
      }

      HomeAddressBar(
        value = addressInput,
        isError = urlInputError,
        onValueChange = onAddressChange,
        onSubmit = {
          focusManager.clearFocus()
          onAddressSubmit()
        },
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .windowInsetsPadding(horizontalSafeWindowInsets())
          .widthIn(max = dimens.maxContentWidth)
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
      )
    }

    // 7 ghost icon buttons spaced evenly (.nav per §5.3) — 12dp outer padding keeps 48dp slots on 360dp phones
    Row(
      modifier = Modifier
        .windowInsetsPadding(horizontalSafeWindowInsets())
        .widthIn(max = dimens.maxContentWidth)
        .fillMaxWidth()
        .padding(horizontal = 12.dp)
        .padding(top = 18.dp, bottom = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      GhostNavIcon(
        icon = AppIcons.ArrowLeft,
        contentDescription = stringResource(R.string.cd_back),
        enabled = false,
        testTag = "toolbar_back_button",
        onClick = {},
        modifier = Modifier.weight(1f),
      )
      GhostNavIcon(
        icon = AppIcons.ArrowRight,
        contentDescription = stringResource(R.string.cd_forward),
        enabled = false,
        testTag = "toolbar_forward_button",
        onClick = {},
        modifier = Modifier.weight(1f),
      )
      GhostNavIcon(
        icon = AppIcons.Refresh,
        contentDescription = stringResource(R.string.cd_reload),
        testTag = "toolbar_reload_button",
        onClick = {
          focusManager.clearFocus()
          onNothingToReload()
        },
        modifier = Modifier.weight(1f),
      )
      GhostNavIcon(
        icon = AppIcons.Restart,
        contentDescription = stringResource(R.string.cd_hard_reload),
        testTag = "toolbar_hard_reload_button",
        onClick = {
          focusManager.clearFocus()
          onClearCacheHome()
        },
        modifier = Modifier.weight(1f),
      )
      GhostNavIcon(
        icon = AppIcons.Home,
        contentDescription = stringResource(R.string.cd_home),
        active = true,
        testTag = "toolbar_home_button",
        onClick = {
          focusManager.clearFocus()
          onAddressChange("")
        },
        modifier = Modifier.weight(1f),
      )
      GhostNavIcon(
        icon = if (desktopMode) AppIcons.Computer else AppIcons.Smartphone,
        contentDescription = stringResource(R.string.cd_desktop_mode),
        active = desktopMode,
        testTag = "toolbar_desktop_button",
        onClick = {
          focusManager.clearFocus()
          onToggleDesktop()
        },
        modifier = Modifier.weight(1f),
      )
      GhostNavIcon(
        icon = AppIcons.Settings,
        contentDescription = stringResource(R.string.cd_settings),
        active = isSettingsOpen,
        testTag = "toolbar_settings_button",
        onClick = {
          focusManager.clearFocus()
          onOpenSettings()
        },
        modifier = Modifier.weight(1f),
      )
    }

    // Body content (max-width 430dp, horizontal padding 20dp, bottom padding 48dp per §4)
    Column(
      modifier = Modifier
        .windowInsetsPadding(horizontalSafeWindowInsets())
        .widthIn(max = dimens.maxContentWidth)
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(top = 10.dp, bottom = 48.dp),
    ) {
      // Inline validation error (shown cleanly below the address bar when invalid)
      AnimatedVisibility(visible = urlInputError) {
        Text(
          text = stringResource(R.string.error_invalid_url),
          style = MaterialTheme.typography.bodySmall,
          color = colorScheme.error,
          modifier = Modifier.padding(start = 6.dp, bottom = 10.dp),
        )
      }

      Spacer(modifier = Modifier.height(4.dp))

      // Console sandbox row (.lrow — hairline top/bottom, NO card container)
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable(role = Role.Button) {
            focusManager.clearFocus()
            onOpenUrl(PresetRegistry.sandboxPreset.url)
          }
          .padding(vertical = 15.dp)
          .testTag("preset_sandbox_card"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Icon(
          imageVector = AppIcons.Flask,
          contentDescription = null,
          tint = colorScheme.onSurfaceVariant,
          modifier = Modifier.size(dimens.iconLG),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.home_try_sandbox),
            style = MaterialTheme.typography.titleMedium,
            color = colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = stringResource(R.string.home_sandbox_url_label),
            style = LogMonoStyles.logMeta,
            color = colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Icon(
          imageVector = AppIcons.ArrowRightS,
          contentDescription = null,
          tint = colorScheme.onSurfaceVariant,
          modifier = Modifier.size(dimens.iconSM),
        )
      }
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)

      // Local HTML/CSS/JS editor & runner row (.lrow — hairline bottom, NO card container)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable(role = Role.Button) {
            focusManager.clearFocus()
            onOpenLocalCodeEditor()
          }
          .padding(vertical = 15.dp)
          .testTag("preset_local_code_card"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Icon(
          imageVector = AppIcons.CodeView,
          contentDescription = null,
          tint = colorScheme.primary,
          modifier = Modifier.size(dimens.iconLG),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.home_local_code),
            style = MaterialTheme.typography.titleMedium,
            color = colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = stringResource(R.string.home_local_code_label),
            style = LogMonoStyles.logMeta,
            color = colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Icon(
          imageVector = AppIcons.ArrowRightS,
          contentDescription = null,
          tint = colorScheme.onSurfaceVariant,
          modifier = Modifier.size(dimens.iconSM),
        )
      }
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)

      Spacer(modifier = Modifier.height(20.dp))

      // Recent header ("Recent (n)" + chevron −90° + blue "Clear" link)
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { recentExpanded = !recentExpanded }
            .heightIn(min = 48.dp)
            .padding(end = 8.dp)
            .testTag("recent_sessions_toggle"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = stringResource(R.string.home_recent_count, uniqueRecentUrls.size),
            style = MaterialTheme.typography.labelLarge,
            color = colorScheme.onSurfaceVariant,
          )
          Icon(
            imageVector = AppIcons.ArrowDownS,
            contentDescription = stringResource(R.string.cd_toggle_recent_sessions),
            tint = colorScheme.onSurfaceVariant,
            modifier = Modifier
              .size(dimens.iconSM)
              .rotate(chevronRotation),
          )
        }

        if (uniqueRecentUrls.isNotEmpty()) {
          Box(
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(8.dp))
              .clickable(role = Role.Button, onClick = onClearRecent)
              .padding(horizontal = 8.dp, vertical = 6.dp)
              .testTag("recent_clear_all_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(R.string.home_clear_history),
              style = MaterialTheme.typography.labelLarge,
              color = colorScheme.primary,
            )
          }
        }
      }

      AnimatedVisibility(
        visible = recentExpanded,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
      ) {
        if (uniqueRecentUrls.isEmpty()) {
          Text(
            text = stringResource(R.string.home_empty_recent_title),
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 14.dp),
          )
        } else {
          Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)
            uniqueRecentUrls.forEachIndexed { index, url ->
              val isLocal = UrlValidator.isLocalUrl(url)
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable(role = Role.Button) { onOpenUrl(url) }
                  .padding(vertical = 14.dp)
                  .testTag("recent_url_$index"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  imageVector = if (isLocal) AppIcons.Code else AppIcons.Global,
                  contentDescription = null,
                  tint = colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(dimens.iconMD),
                )
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  Text(
                    text = UrlValidator.compactDisplay(url),
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = url,
                    style = LogMonoStyles.logMeta,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                IconButton(
                  onClick = { onRemoveRecent(url) },
                  modifier = Modifier.testTag("recent_url_${index}_remove"),
                ) {
                  Icon(
                    imageVector = AppIcons.Close,
                    contentDescription = stringResource(R.string.cd_remove_recent),
                    tint = colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                    modifier = Modifier.size(dimens.iconSM),
                  )
                }
              }
              HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)
            }
          }
        }
      }

      Spacer(modifier = Modifier.windowInsetsBottomHeight(bottomSafeWindowInsets()))
      }
    }
  }
}

