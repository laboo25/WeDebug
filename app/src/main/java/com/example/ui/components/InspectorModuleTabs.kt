package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.InspectorModuleId
import com.example.core.registry.InspectorRegistry
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

/**
 * Inspector tab strip matching WeDebug Design Spec §6.3:
 * Text tabs (`Console · Network · Storage · Elements`) with 2dp blue underline on active,
 * muted superscript counts, and a 7dp red dot on Network when a request failed.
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
  val colorScheme = MaterialTheme.colorScheme

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(colorScheme.surface),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      InspectorRegistry.activeModules.forEach { module ->
        val isSelected = module.id == activeModuleId
        val count =
          when (module.id) {
            InspectorModuleId.CONSOLE -> consoleCount
            InspectorModuleId.NETWORK -> networkCount
            InspectorModuleId.STORAGE -> storageCount
            InspectorModuleId.ELEMENTS -> elementsMetaCount
          }
        val showRedDot =
          (module.id == InspectorModuleId.NETWORK && networkErrorCount > 0) ||
            (module.id == InspectorModuleId.CONSOLE && consoleErrorCount > 0)

        Column(
          modifier = Modifier
            .width(IntrinsicSize.Max)
            .clickable(role = Role.Tab) { onSelectModule(module.id) }
            .semantics { selected = isSelected }
            .heightIn(min = 48.dp)
            .padding(horizontal = 2.dp)
            .testTag("inspector_tab_${module.id.name.lowercase()}"),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = module.label,
              style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
              ),
              color = if (isSelected) colorScheme.onSurface else colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (count > 0) {
              Text(
                text = if (count > 99) "99+" else count.toString(),
                style = LogMonoStyles.logMeta.copy(fontSize = 10.sp),
                color = colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier.padding(bottom = 5.dp),
                maxLines = 1,
              )
            }
            if (showRedDot) {
              Box(
                modifier = Modifier
                  .size(dimens.statusDotSize)
                  .background(logColors.errorBadge, CircleShape),
              )
            } else if (module.id == InspectorModuleId.ELEMENTS && outlinesEnabled) {
              Box(
                modifier = Modifier
                  .size(dimens.statusDotSize)
                  .background(colorScheme.primary, CircleShape),
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(2.dp)
              .background(if (isSelected) colorScheme.primary else Color.Transparent),
          )
        }
      }
    }
    HorizontalDivider(
      thickness = dimens.borderThin,
      color = colorScheme.outlineVariant,
    )
  }
}
