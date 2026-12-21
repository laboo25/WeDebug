package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

/**
 * Shared compact search box used across Console, Network, and Storage debug tools.
 * Eliminates duplicated search chrome while keeping a 48.dp touch target for clear.
 */
@Composable
fun InspectorSearchBox(
  query: String,
  placeholder: String,
  onQueryChange: (String) -> Unit,
  inputTestTag: String,
  clearTestTag: String,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  var isFocused by remember { mutableStateOf(false) }
  val borderColor by animateColorAsState(
    targetValue =
      if (isFocused) MaterialTheme.colorScheme.primary
      else MaterialTheme.colorScheme.outlineVariant,
    label = "inspector_search_border",
  )

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(dimens.radiusSM + 1.dp),
    color = MaterialTheme.colorScheme.background,
    border = BorderStroke(if (isFocused) 1.5.dp else dimens.borderThin, borderColor),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 36.dp)
        .padding(
          start = 10.dp,
          end = if (query.isNotEmpty()) 0.dp else 10.dp,
        ),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = AppIcons.Search,
        contentDescription = null,
        tint =
          if (isFocused) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(dimens.iconSM),
      )
      Box(
        modifier = Modifier
          .weight(1f)
          .padding(horizontal = dimens.spaceSM),
        contentAlignment = Alignment.CenterStart,
      ) {
        if (query.isEmpty()) {
          Text(
            text = placeholder,
            style = LogMonoStyles.logMessage,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        BasicTextField(
          value = query,
          onValueChange = onQueryChange,
          singleLine = true,
          textStyle = LogMonoStyles.logMessage.copy(color = MaterialTheme.colorScheme.onSurface),
          cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
          modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused }
            .testTag(inputTestTag),
        )
      }
      if (query.isNotEmpty()) {
        IconButton(
          onClick = { onQueryChange("") },
          modifier = Modifier.testTag(clearTestTag),
        ) {
          Icon(
            imageVector = AppIcons.Close,
            contentDescription = stringResource(R.string.cd_clear_search),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconSM),
          )
        }
      }
    }
  }
}

/**
 * Search icon button with an active indicator dot when a filter query is applied.
 */
@Composable
fun InspectorSearchToggleButton(
  expanded: Boolean,
  hasActiveQuery: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val active = expanded || hasActiveQuery

  IconButton(
    onClick = onClick,
    modifier = modifier,
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = AppIcons.Search,
        contentDescription = stringResource(R.string.cd_toggle_search),
        tint =
          if (active) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(dimens.iconMD),
      )
      if (hasActiveQuery && !expanded) {
        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .size(6.dp)
            .background(MaterialTheme.colorScheme.primary, CircleShape),
        )
      }
    }
  }
}

/**
 * Compact pill chip for debug tool filters & sub-tabs. Preserves a 48.dp touch target via
 * [minimumInteractiveComponentSize] while keeping visual height crisp inside mobile split panes.
 */
@Composable
fun InspectorPillChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  count: Int? = null,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  showDot: Boolean = false,
  dimWhenZero: Boolean = false,
) {
  val dimens = WeDebugStyle.dimens
  val containerColor by animateColorAsState(
    targetValue =
      if (selected) accentColor.copy(alpha = 0.16f)
      else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f),
    label = "pill_bg_$label",
  )
  val borderColor by animateColorAsState(
    targetValue =
      if (selected) accentColor.copy(alpha = 0.6f)
      else Color.Transparent,
    label = "pill_border_$label",
  )
  val textColor =
    when {
      selected -> accentColor
      dimWhenZero && count == 0 -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.58f)
      else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

  Box(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(dimens.radiusPill))
      .background(containerColor)
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(dimens.radiusPill),
      color = Color.Transparent,
      border = if (selected) BorderStroke(dimens.borderThin, borderColor) else null,
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        if (showDot) {
          Box(
            modifier = Modifier
              .size(5.dp)
              .background(
                color = if (dimWhenZero && count == 0 && !selected) accentColor.copy(alpha = 0.4f) else accentColor,
                shape = CircleShape,
              ),
          )
        }
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = textColor,
          maxLines = 1,
        )
        if (count != null) {
          Text(
            text = count.toString(),
            style = LogMonoStyles.badge,
            color =
              if (selected) accentColor
              else textColor.copy(alpha = 0.78f),
            maxLines = 1,
          )
        }
      }
    }
  }
}
