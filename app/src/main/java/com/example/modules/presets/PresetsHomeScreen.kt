package com.example.modules.presets

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.config.AppConfig
import com.example.core.registry.PresetRegistry
import com.example.core.util.UrlValidator
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PresetCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AppIcons
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.WeDebugTheme
import com.example.ui.theme.bottomSafeWindowInsets

/**
 * Clean, minimalist start screen with WeDebug wordmark header, built-in sandbox launcher,
 * and collapsible Recent Sessions (deduplicated).
 */
@Composable
fun PresetsHomeScreen(
  recentUrls: List<String>,
  onOpenUrl: (String) -> Unit,
  onRemoveRecent: (String) -> Unit,
  onClearRecent: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  var recentExpanded by rememberSaveable { mutableStateOf(true) }
  val chevronRotation by animateFloatAsState(
    targetValue = if (recentExpanded) 0f else -90f,
    label = "recent_sessions_chevron",
  )
  val uniqueRecentUrls =
    remember(recentUrls) {
      recentUrls.distinctBy { it.trim().trimEnd('/').lowercase() }
    }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = dimens.maxContentWidth)
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = dimens.spaceLG, vertical = dimens.spaceMD),
      verticalArrangement = Arrangement.spacedBy(dimens.spaceLG),
    ) {
      // Minimalist Wordmark Header
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = dimens.spaceXS),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceXS),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceSM),
        ) {
          Text(
            text = AppConfig.APP_NAME,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Surface(
            shape = MaterialTheme.shapes.extraSmall,
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Text(
              text = AppConfig.APP_TAG,
              style = WeDebugTheme.mono.chip,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = dimens.spaceSM, vertical = 3.dp),
            )
          }
        }
        Text(
          text = stringResource(R.string.app_tagline),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      // Built-in Console Sandbox Launcher
      PresetCard(
        title = stringResource(R.string.home_try_sandbox),
        urlDisplay = UrlValidator.compactDisplay(PresetRegistry.sandboxPreset.url),
        subtitle = stringResource(R.string.home_sandbox_subtitle),
        badgeText = stringResource(R.string.badge_sandbox),
        icon = AppIcons.Flask,
        accentColor = MaterialTheme.colorScheme.primary,
        isHighlighted = true,
        testTag = "preset_sandbox_card",
        onClick = { onOpenUrl(PresetRegistry.sandboxPreset.url) },
      )

      // Collapsible Recent Sessions Section
      Column(verticalArrangement = Arrangement.spacedBy(dimens.spaceSM)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
        ) {
          Row(
            modifier = Modifier
              .weight(1f)
              .clip(MaterialTheme.shapes.small)
              .clickable { recentExpanded = !recentExpanded }
              .heightIn(min = dimens.minTouchTarget)
              .padding(horizontal = dimens.spaceXS)
              .testTag("recent_sessions_toggle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(dimens.spaceSM),
            ) {
              Icon(
                imageVector = AppIcons.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(dimens.iconSM),
              )
              Text(
                text = stringResource(R.string.home_recent_urls),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              if (uniqueRecentUrls.isNotEmpty()) {
                StatusBadge(
                  text = uniqueRecentUrls.size.toString(),
                  accentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Icon(
              imageVector = AppIcons.ArrowDownS,
              contentDescription = stringResource(R.string.cd_toggle_recent_sessions),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier
                .size(dimens.iconMD)
                .rotate(chevronRotation),
            )
          }

          if (uniqueRecentUrls.isNotEmpty()) {
            TextButton(
              onClick = onClearRecent,
              modifier = Modifier.testTag("recent_clear_all_button"),
            ) {
              Icon(
                imageVector = AppIcons.DeleteBin,
                contentDescription = null,
                modifier = Modifier.size(dimens.iconSM),
              )
              Text(
                text = stringResource(R.string.home_clear_history),
                modifier = Modifier.padding(start = dimens.spaceXS),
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
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(dimens.radiusLG),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
            ) {
              EmptyStateView(
                icon = AppIcons.History,
                title = stringResource(R.string.home_empty_recent_title),
                description = stringResource(R.string.home_empty_recent_desc),
              )
            }
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(dimens.spaceSM)) {
              uniqueRecentUrls.forEachIndexed { index, url ->
                val isLocal = UrlValidator.isLocalUrl(url)
                PresetCard(
                  title = UrlValidator.compactDisplay(url),
                  urlDisplay = url,
                  badgeText = if (isLocal) stringResource(R.string.badge_local) else null,
                  icon = if (isLocal) AppIcons.Code else AppIcons.Global,
                  accentColor =
                    if (isLocal) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  testTag = "recent_url_$index",
                  onClick = { onOpenUrl(url) },
                  onRemove = { onRemoveRecent(url) },
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(dimens.spaceLG))
      Spacer(modifier = Modifier.windowInsetsBottomHeight(bottomSafeWindowInsets()))
    }
  }
}
