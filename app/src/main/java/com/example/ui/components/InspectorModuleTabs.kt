package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.model.InspectorModuleId
import com.example.core.registry.InspectorRegistry
import com.example.ui.theme.WeDebugStyle

/**
 * Minimal underline tab strip matching the clean WeDebug session design:
 * `Console   Network   Storage   Elements` with a crisp blue bottom indicator on the active tab.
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
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = dimens.spaceMD),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      InspectorRegistry.activeModules.forEach { module ->
        val selected = module.id == activeModuleId
        val textColor by animateColorAsState(
          targetValue =
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
          label = "tab_text_${module.id.name}",
        )
        val dotColor =
          when (module.id) {
            InspectorModuleId.CONSOLE -> if (consoleErrorCount > 0) logColors.errorBadge else null
            InspectorModuleId.NETWORK -> if (networkErrorCount > 0) logColors.errorBadge else null
            InspectorModuleId.ELEMENTS -> if (outlinesEnabled) MaterialTheme.colorScheme.primary else null
            InspectorModuleId.STORAGE -> null
          }

        Column(
          modifier = Modifier
            .clickable { onSelectModule(module.id) }
            .heightIn(min = 42.dp)
            .testTag("inspector_tab_${module.id.name.lowercase()}"),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = module.label,
              style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
              ),
              color = textColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (dotColor != null) {
              Box(
                modifier = Modifier
                  .size(5.dp)
                  .background(dotColor, CircleShape),
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          Box(
            modifier = Modifier
              .width(if (selected) 56.dp else 0.dp)
              .height(2.dp)
              .background(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surface,
              ),
          )
        }
      }
    }
    HorizontalDivider(
      thickness = dimens.borderThin,
      color = MaterialTheme.colorScheme.outlineVariant,
    )
  }
}
