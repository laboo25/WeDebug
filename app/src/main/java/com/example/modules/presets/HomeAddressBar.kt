package com.example.modules.presets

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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ScrollableUrlInput
import com.example.ui.theme.AppIcons
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.WeDebugTheme

@Composable
internal fun HomeAddressBar(
  value: String,
  isError: Boolean,
  onValueChange: (String) -> Unit,
  onSubmit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val colorScheme = MaterialTheme.colorScheme
  var isFocused by remember { mutableStateOf(false) }
  val borderColor by animateColorAsState(
    targetValue =
      when {
        isError -> colorScheme.error
        isFocused -> colorScheme.primary
        else -> colorScheme.outlineVariant
      },
    label = "home_url_border",
  )
  val barShape = RoundedCornerShape(dimens.radiusLG)
  val shadowTint = WeDebugTheme.hero.urlBarGlow.copy(alpha = 0.22f)

  Surface(
    shape = barShape,
    color = colorScheme.surface,
    border = BorderStroke(if (isFocused || isError) 1.5.dp else dimens.borderThin, borderColor),
    modifier = modifier.shadow(
      elevation = 16.dp,
      shape = barShape,
      ambientColor = shadowTint,
      spotColor = shadowTint,
    ),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 54.dp)
        .padding(start = 16.dp, end = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = AppIcons.Code,
        contentDescription = null,
        tint = colorScheme.onSurfaceVariant,
        modifier = Modifier.size(dimens.iconMD),
      )
      ScrollableUrlInput(
        value = value,
        placeholder = stringResource(R.string.url_placeholder),
        containerColor = colorScheme.surface,
        isFocused = isFocused,
        onFocusChange = { isFocused = it },
        onValueChange = onValueChange,
        onSubmit = onSubmit,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 54.dp),
        testTag = "url_input",
      )
      if (value.isNotEmpty()) {
        IconButton(
          onClick = { onValueChange("") },
          modifier = Modifier.testTag("url_clear_button"),
        ) {
          Icon(
            imageVector = AppIcons.Close,
            contentDescription = stringResource(R.string.cd_clear_url),
            tint = colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconSM),
          )
        }
      }
      val goCd = stringResource(R.string.cd_go)
      Box(
        modifier = Modifier
          .size(48.dp)
          .clip(CircleShape)
          .clickable(role = Role.Button, onClick = onSubmit)
          .semantics { contentDescription = goCd }
          .testTag("url_go_button"),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier = Modifier
            .size(38.dp)
            .background(colorScheme.primary, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = AppIcons.ArrowRightSlim,
            contentDescription = null,
            tint = colorScheme.onPrimary,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
internal fun GhostNavIcon(
  icon: ImageVector,
  contentDescription: String,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  active: Boolean = false,
) {
  val colorScheme = MaterialTheme.colorScheme
  val iconTint =
    when {
      !enabled -> colorScheme.onSurfaceVariant.copy(alpha = 0.32f)
      active -> colorScheme.primary
      else -> colorScheme.onSurfaceVariant
    }

  Box(
    modifier = modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(12.dp))
      .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
      .semantics { this.contentDescription = contentDescription }
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier
        .size(40.dp)
        .background(
          color = if (active) colorScheme.surfaceVariant else Color.Transparent,
          shape = RoundedCornerShape(12.dp),
        ),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(19.dp),
      )
    }
  }
}
