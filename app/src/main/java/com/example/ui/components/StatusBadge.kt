package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.LogMonoStyles

/** Reusable compact pill badge for version tags, connection labels, and log counters. */
@Composable
fun StatusBadge(
  text: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
  containerColor: Color = accentColor.copy(alpha = 0.14f),
  showDot: Boolean = false,
  outlined: Boolean = false,
) {
  val dimens = WeDebugStyle.dimens
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(dimens.radiusPill),
    color = if (outlined) Color.Transparent else containerColor,
    border = BorderStroke(
      width = dimens.borderThin,
      color = if (outlined) accentColor else accentColor.copy(alpha = 0.35f),
    ),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = dimens.spaceSM, vertical = dimens.spaceXXS + dimens.spaceXXS / 2),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
    ) {
      if (showDot) {
        Box(
          modifier = Modifier
            .size(dimens.statusDotSize)
            .background(accentColor, CircleShape),
        )
      }
      Text(
        text = text,
        style = LogMonoStyles.badge,
        color = accentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun NeutralCounterBadge(
  count: Int,
  modifier: Modifier = Modifier,
  color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
  StatusBadge(
    text = count.toString(),
    accentColor = color,
    modifier = modifier,
  )
}
