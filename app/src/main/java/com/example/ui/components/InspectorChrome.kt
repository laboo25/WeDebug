package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

/**
 * Shared soft search field matching WeDebug Design Spec §6.3 & §9:
 * `--soft` background, blue focus border, no heavy card box.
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
  val colorScheme = MaterialTheme.colorScheme
  var isFocused by remember { mutableStateOf(false) }
  val borderColor by animateColorAsState(
    targetValue = if (isFocused) colorScheme.primary else Color.Transparent,
    label = "inspector_search_border",
  )

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(dimens.radiusSM),
    color = colorScheme.surfaceVariant,
    border = BorderStroke(if (isFocused) 1.5.dp else 0.dp, borderColor),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 38.dp)
        .padding(start = 10.dp, end = if (query.isNotEmpty()) 0.dp else 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = AppIcons.Search,
        contentDescription = null,
        tint = if (isFocused) colorScheme.primary else colorScheme.onSurfaceVariant,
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
            color = colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        BasicTextField(
          value = query,
          onValueChange = onQueryChange,
          singleLine = true,
          textStyle = LogMonoStyles.logMessage.copy(color = colorScheme.onSurface),
          cursorBrush = SolidColor(colorScheme.primary),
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
            tint = colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconSM),
          )
        }
      }
    }
  }
}

/**
 * Search icon button with an active blue dot indicator when a filter query is applied.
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
 * Underline text filter item matching WeDebug Design Spec §6.3 & §9:
 * Plain text with optional dot & muted count, 1.5dp blue underline when selected (no boxed pill).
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
  val colorScheme = MaterialTheme.colorScheme
  val textColor =
    when {
      selected -> colorScheme.onSurface
      dimWhenZero && count == 0 -> colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
      else -> colorScheme.onSurfaceVariant
    }

  Column(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .width(IntrinsicSize.Max)
      .clickable(onClick = onClick)
      .padding(horizontal = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Spacer(modifier = Modifier.height(6.dp))
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (showDot) {
        Box(
          modifier = Modifier
            .size(6.dp)
            .background(
              color = if (dimWhenZero && count == 0 && !selected) accentColor.copy(alpha = 0.45f) else accentColor,
              shape = CircleShape,
            ),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge.copy(
          fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        ),
        color = textColor,
        maxLines = 1,
      )
      if (count != null && count > 0) {
        Text(
          text = count.toString(),
          style = LogMonoStyles.logMeta.copy(fontSize = 10.sp),
          color = if (selected) accentColor else colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
          maxLines = 1,
        )
      }
    }
    Spacer(modifier = Modifier.height(5.dp))
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(1.5.dp)
        .background(if (selected) accentColor else Color.Transparent),
    )
  }
}
