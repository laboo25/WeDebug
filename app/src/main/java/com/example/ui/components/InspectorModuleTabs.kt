package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.model.InspectorModuleId
import com.example.core.registry.InspectorRegistry
import com.example.ui.theme.WeDebugStyle

/**
 * Reusable registry-driven segmented pill bar for switching between active Inspector modules.
 */
@Composable
fun InspectorModuleTabs(
  activeModuleId: InspectorModuleId,
  consoleCount: Int,
  consoleErrorCount: Int,
  networkCount: Int,
  networkErrorCount: Int,
  storageCount: Int,
  elementsMetaCount: Int,
  outlinesEnabled: Boolean,
  onSelectModule: (InspectorModuleId) -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(MaterialTheme.colorScheme.surface),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = dimens.spaceSM, vertical = dimens.spaceXS),
    ) {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusMD),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
        border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(3.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          InspectorRegistry.activeModules.forEach { module ->
            val selected = module.id == activeModuleId
            val pillColor by animateColorAsState(
              targetValue =
                if (selected) MaterialTheme.colorScheme.surface
                else MaterialTheme.colorScheme.surface.copy(alpha = 0f),
              label = "tab_pill_${module.id.name}",
            )
            val contentColor by animateColorAsState(
              targetValue =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              label = "tab_text_${module.id.name}",
            )

            val badgeText: String?
            val showErrorDot: Boolean
            val badgeColor =
              when (module.id) {
                InspectorModuleId.CONSOLE -> {
                  badgeText = if (consoleCount > 0) consoleCount.toString() else null
                  showErrorDot = consoleErrorCount > 0
                  if (consoleErrorCount > 0) logColors.errorBadge
                  else if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant
                }
                InspectorModuleId.NETWORK -> {
                  badgeText = if (networkCount > 0) networkCount.toString() else null
                  showErrorDot = networkErrorCount > 0
                  if (networkErrorCount > 0) logColors.errorBadge
                  else if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant
                }
                InspectorModuleId.STORAGE -> {
                  badgeText = if (storageCount > 0) storageCount.toString() else null
                  showErrorDot = false
                  if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant
                }
                InspectorModuleId.ELEMENTS -> {
                  badgeText = if (elementsMetaCount > 0) elementsMetaCount.toString() else null
                  showErrorDot = outlinesEnabled
                  if (outlinesEnabled || selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant
                }
              }

            Surface(
              shape = RoundedCornerShape(dimens.radiusSM + 1.dp),
              color = pillColor,
              shadowElevation = if (selected) 1.5.dp else 0.dp,
              border =
                if (selected) BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant)
                else null,
              modifier = Modifier
                .clip(RoundedCornerShape(dimens.radiusSM + 1.dp))
                .clickable { onSelectModule(module.id) }
                .heightIn(min = dimens.minTouchTarget)
                .testTag("inspector_tab_${module.id.name.lowercase()}"),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS + 1.dp),
                modifier = Modifier.padding(horizontal = dimens.spaceMD, vertical = dimens.spaceXS + 2.dp),
              ) {
                Icon(
                  imageVector = module.icon,
                  contentDescription = null,
                  tint = contentColor,
                  modifier = Modifier.size(dimens.iconSM),
                )
                Text(
                  text = module.label,
                  style = MaterialTheme.typography.titleSmall,
                  color = contentColor,
                )
                if (badgeText != null) {
                  StatusBadge(
                    text = badgeText,
                    accentColor = badgeColor,
                    showDot = showErrorDot,
                  )
                }
              }
            }
          }
        }
      }
    }
    HorizontalDivider(
      thickness = dimens.borderThin,
      color = MaterialTheme.colorScheme.outlineVariant,
    )
  }
}
