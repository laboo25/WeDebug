package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.model.InspectorModuleId
import com.example.core.registry.InspectorRegistry
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

/**
 * Equal-width Design Spec segmented tab bar for switching between Console, Network, Storage,
 * and Elements without scrolling or double headers.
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
        .padding(horizontal = dimens.spaceSM, vertical = 6.dp),
    ) {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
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

            val (count, hasAlert, alertColor) =
              when (module.id) {
                InspectorModuleId.CONSOLE ->
                  Triple(consoleCount, consoleErrorCount > 0, logColors.errorBadge)
                InspectorModuleId.NETWORK ->
                  Triple(networkCount, networkErrorCount > 0, logColors.errorBadge)
                InspectorModuleId.STORAGE ->
                  Triple(storageCount, false, MaterialTheme.colorScheme.primary)
                InspectorModuleId.ELEMENTS ->
                  Triple(elementsMetaCount, outlinesEnabled, MaterialTheme.colorScheme.primary)
              }

            Surface(
              shape = RoundedCornerShape(11.dp),
              color = pillColor,
              shadowElevation = if (selected) 1.dp else 0.dp,
              border =
                if (selected) BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant)
                else null,
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(11.dp))
                .clickable { onSelectModule(module.id) }
                .heightIn(min = dimens.minTouchTarget)
                .testTag("inspector_tab_${module.id.name.lowercase()}"),
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 2.dp, vertical = 4.dp),
              ) {
                Box(contentAlignment = Alignment.TopEnd) {
                  Icon(
                    imageVector = module.icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(17.dp),
                  )
                  if (hasAlert) {
                    Box(
                      modifier = Modifier
                        .size(6.dp)
                        .background(alertColor, CircleShape),
                    )
                  }
                }
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Text(
                    text = module.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  if (count > 0) {
                    Text(
                      text = if (count > 99) "99+" else count.toString(),
                      style = LogMonoStyles.badge,
                      color =
                        if (hasAlert) alertColor
                        else if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                      maxLines = 1,
                    )
                  }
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
