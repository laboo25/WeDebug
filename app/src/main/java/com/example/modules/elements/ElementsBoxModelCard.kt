package com.example.modules.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.ElementBoxModel
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import kotlin.math.roundToInt

/**
 * Reusable visual CSS Box Model diagram and property swatch row for the Elements inspector.
 */
@Composable
fun BoxModelCard(boxModel: ElementBoxModel) {
  val dimens = WeDebugStyle.dimens
  val marginColor = Color(0xFFF59E0B).copy(alpha = 0.16f)
  val borderColor = Color(0xFFEAB308).copy(alpha = 0.22f)
  val paddingColor = Color(0xFF10B981).copy(alpha = 0.16f)
  val contentColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)

  Surface(
    shape = RoundedCornerShape(dimens.radiusLG),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(dimens.spaceMD),
      verticalArrangement = Arrangement.spacedBy(dimens.spaceSM),
    ) {
      Text(
        text = stringResource(R.string.elements_box_model_title),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      BoxLayer(
        label = "margin",
        top = boxModel.marginTop,
        right = boxModel.marginRight,
        bottom = boxModel.marginBottom,
        left = boxModel.marginLeft,
        fill = marginColor,
      ) {
        BoxLayer(
          label = "border",
          top = boxModel.borderTop,
          right = boxModel.borderRight,
          bottom = boxModel.borderBottom,
          left = boxModel.borderLeft,
          fill = borderColor,
        ) {
          BoxLayer(
            label = "padding",
            top = boxModel.paddingTop,
            right = boxModel.paddingRight,
            bottom = boxModel.paddingBottom,
            left = boxModel.paddingLeft,
            fill = paddingColor,
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(contentColor)
                .padding(vertical = 10.dp, horizontal = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "${boxModel.width.roundToInt()} × ${boxModel.height.roundToInt()} px",
                style = LogMonoStyles.badge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun BoxLayer(
  label: String,
  top: Float,
  right: Float,
  bottom: Float,
  left: Float,
  fill: Color,
  content: @Composable () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(8.dp))
      .background(fill)
      .padding(horizontal = 6.dp, vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.weight(1f))
      Text(text = fmtPx(top), style = LogMonoStyles.logMeta, color = MaterialTheme.colorScheme.onSurface)
      Spacer(modifier = Modifier.weight(1f))
      Spacer(modifier = Modifier.width(24.dp))
    }
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = fmtPx(left),
        style = LogMonoStyles.logMeta,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.width(26.dp),
      )
      Box(modifier = Modifier.weight(1f)) { content() }
      Text(
        text = fmtPx(right),
        style = LogMonoStyles.logMeta,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.width(26.dp).padding(start = 4.dp),
      )
    }
    Text(text = fmtPx(bottom), style = LogMonoStyles.logMeta, color = MaterialTheme.colorScheme.onSurface)
  }
}

@Composable
fun KeyValueSwatchRow(
  name: String,
  value: String,
  swatchColor: Color?,
  onClick: () -> Unit,
) {
  val dimens = WeDebugStyle.dimens
  Column {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(vertical = dimens.spaceXS),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
    ) {
      Text(
        text = name,
        style = LogMonoStyles.badge,
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.width(126.dp),
      )
      if (swatchColor != null) {
        Surface(
          modifier = Modifier.size(14.dp),
          shape = RoundedCornerShape(4.dp),
          color = swatchColor,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          content = {},
        )
      }
      Text(
        text = value,
        style = LogMonoStyles.logMeta,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
    }
    HorizontalDivider(
      thickness = dimens.borderThin,
      color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
    )
  }
}

private fun fmtPx(value: Float): String =
  if (value == 0f) "0" else value.roundToInt().toString()

internal fun parseCssColorOrNull(raw: String): Color? {
  val s = raw.trim().lowercase()
  if (s.startsWith("rgb(") || s.startsWith("rgba(")) {
    val nums = Regex("""[\d.]+""").findAll(s).mapNotNull { it.value.toFloatOrNull() }.toList()
    if (nums.size >= 3) {
      val r = nums[0].toInt().coerceIn(0, 255)
      val g = nums[1].toInt().coerceIn(0, 255)
      val b = nums[2].toInt().coerceIn(0, 255)
      val a = if (nums.size >= 4) nums[3].coerceIn(0f, 1f) else 1f
      return Color(r / 255f, g / 255f, b / 255f, a)
    }
  }
  return null
}
