package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.WeDebugStyle

/** Reusable empty state view used across console, filtered results, and recent sessions. */
@Composable
fun EmptyStateView(
  icon: ImageVector,
  title: String,
  description: String,
  modifier: Modifier = Modifier,
  actionLabel: String? = null,
  actionTestTag: String = "empty_state_action",
  onAction: (() -> Unit)? = null,
) {
  val dimens = WeDebugStyle.dimens
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = dimens.spaceXL, vertical = dimens.spaceLG),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Surface(
      modifier = Modifier.size(56.dp),
      shape = RoundedCornerShape(dimens.radiusXL),
      color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
      border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(dimens.iconLG),
        )
      }
    }
    Spacer(modifier = Modifier.height(dimens.spaceMD))
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(dimens.spaceXS))
    Text(
      text = description,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
      modifier = Modifier.widthIn(max = 360.dp),
    )
    if (actionLabel != null && onAction != null) {
      Spacer(modifier = Modifier.height(dimens.spaceMD))
      OutlinedButton(
        onClick = onAction,
        modifier = Modifier.testTag(actionTestTag),
      ) {
        Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}
