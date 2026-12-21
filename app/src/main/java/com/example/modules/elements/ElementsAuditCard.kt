package com.example.modules.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.ElementAuditItem
import com.example.core.model.ElementAuditStatus
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

/**
 * Compact SEO, accessibility, and responsive overflow health audit card.
 */
@Composable
fun ElementsAuditCard(auditItems: List<ElementAuditItem>) {
  if (auditItems.isEmpty()) return
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  val passCount = auditItems.count { it.status == ElementAuditStatus.PASS }
  Surface(
    shape = RoundedCornerShape(dimens.radiusLG),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(dimens.spaceMD),
      verticalArrangement = Arrangement.spacedBy(dimens.spaceXS),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.elements_audit_title),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        StatusBadge(
          text = "$passCount/${auditItems.size} OK",
          accentColor =
            if (passCount == auditItems.size) MaterialTheme.colorScheme.primary
            else logColors.warnBadge,
        )
      }
      auditItems.forEach { item ->
        val (icon, tint) =
          when (item.status) {
            ElementAuditStatus.PASS -> AppIcons.CheckCircle to MaterialTheme.colorScheme.primary
            ElementAuditStatus.WARN -> AppIcons.Alert to logColors.warnBadge
            ElementAuditStatus.FAIL -> AppIcons.ErrorWarning to MaterialTheme.colorScheme.error
          }
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(dimens.iconSM),
          )
          Text(
            text = item.label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(126.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = item.detail,
            style = LogMonoStyles.logMeta,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}
