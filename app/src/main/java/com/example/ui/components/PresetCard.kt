package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.example.R
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.WeDebugTheme

/**
 * Reusable interactive card for quick-connect presets, the featured sandbox launcher,
 * and recent URL history entries.
 */
@Composable
fun PresetCard(
  title: String,
  urlDisplay: String,
  icon: ImageVector,
  accentColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  badgeText: String? = null,
  isHighlighted: Boolean = false,
  testTag: String = "preset_card",
  onRemove: (() -> Unit)? = null,
) {
  val dimens = WeDebugStyle.dimens
  val hero = WeDebugTheme.hero
  val cardShape = RoundedCornerShape(dimens.radiusXL)
  val borderColor =
    if (isHighlighted) accentColor
    else MaterialTheme.colorScheme.outlineVariant
  val surfaceColor =
    if (isHighlighted) Color.Transparent
    else MaterialTheme.colorScheme.surface
  val tileSize = if (isHighlighted) dimens.sandboxIconTileSize else dimens.iconTileSize
  val tileBg =
    if (isHighlighted) MaterialTheme.colorScheme.surface
    else MaterialTheme.colorScheme.surfaceContainerHigh

  Surface(
    onClick = onClick,
    modifier = modifier
      .fillMaxWidth()
      .testTag(testTag),
    shape = cardShape,
    color = surfaceColor,
    border = BorderStroke(dimens.borderThin, borderColor),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .then(
          if (isHighlighted) {
            Modifier.background(
              Brush.linearGradient(
                colors = listOf(hero.sandboxStart, hero.sandboxEnd),
                start = Offset.Zero,
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
              ),
            )
          } else {
            Modifier
          },
        )
        .padding(
          start = dimens.spaceLG,
          top = dimens.spaceMD + dimens.spaceXXS,
          bottom = dimens.spaceMD + dimens.spaceXXS,
          end = if (onRemove != null) dimens.spaceXS else dimens.spaceLG,
        ),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(dimens.spaceMD),
    ) {
      Surface(
        modifier = Modifier.size(tileSize),
        shape = RoundedCornerShape(dimens.radiusMD),
        color = tileBg,
        border =
          if (isHighlighted) BorderStroke(dimens.borderThin, accentColor.copy(alpha = 0.22f))
          else null,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(if (isHighlighted) dimens.iconLG else dimens.iconMD),
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceXXS),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceSM),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (badgeText != null) {
            StatusBadge(
              text = badgeText,
              accentColor = accentColor,
              outlined = true,
            )
          }
        }
        Text(
          text = urlDisplay,
          style = LogMonoStyles.logMeta,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      if (onRemove != null) {
        IconButton(
          onClick = onRemove,
          modifier = Modifier.testTag("${testTag}_remove"),
        ) {
          Icon(
            imageVector = AppIcons.Close,
            contentDescription = stringResource(R.string.cd_remove_recent),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconSM),
          )
        }
      } else {
        Icon(
          imageVector = AppIcons.ArrowRightS,
          contentDescription = null,
          tint = accentColor.copy(alpha = if (isHighlighted) 0.9f else 0.6f),
          modifier = Modifier.size(dimens.iconMD),
        )
      }
    }
  }
}
