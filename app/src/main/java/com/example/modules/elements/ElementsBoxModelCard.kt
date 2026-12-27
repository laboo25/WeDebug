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
import androidx.compose.foundation.layout.heightIn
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
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Hairline-styled visual CSS Box Model diagram and property swatch row for the Elements inspector.
 */
@Composable
fun BoxModelCard(boxModel: ElementBoxModel) {
  val dimens = WeDebugStyle.dimens
  val marginColor = Color(0xFFF59E0B).copy(alpha = 0.16f)
  val borderColor = Color(0xFFEAB308).copy(alpha = 0.22f)
  val paddingColor = Color(0xFF10B981).copy(alpha = 0.16f)
  val contentColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = dimens.spaceMD, vertical = dimens.spaceSM),
    verticalArrangement = Arrangement.spacedBy(dimens.spaceSM),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.elements_box_model_title),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = "${boxModel.width.roundToInt()} × ${boxModel.height.roundToInt()} px",
        style = LogMonoStyles.logMeta,
        color = MaterialTheme.colorScheme.primary,
      )
    }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(8.dp),
    ) {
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
                text = "${boxModel.width.roundToInt()} × ${boxModel.height.roundToInt()}",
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
  trailing: (@Composable () -> Unit)? = null,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  Column {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = dimens.minTouchTarget)
        .clickable(onClick = onClick)
        .padding(horizontal = dimens.spaceMD, vertical = 6.dp),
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
          modifier = Modifier.size(13.dp),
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
      trailing?.invoke()
    }
    HorizontalDivider(
      thickness = dimens.borderThin,
      color = logColors.dividerSubtle,
    )
  }
}

private fun fmtPx(value: Float): String =
  if (value == 0f) "0" else value.roundToInt().toString()

private val NUMBER_TOKEN_REGEX = Regex("""[\d.]+""")

/**
 * Parses common CSS color strings (`#hex` 3/4/6/8-digit, `rgb()`, `rgba()`, `hsl()`, `hsla()`)
 * into a Compose [Color] for inline inspector swatches.
 */
internal fun parseCssColorOrNull(raw: String): Color? {
  val s = raw.trim().lowercase()
  if (s.startsWith("#")) {
    return parseHexColorOrNull(s.removePrefix("#"))
  }
  if (s.startsWith("rgb(") || s.startsWith("rgba(")) {
    val nums = NUMBER_TOKEN_REGEX.findAll(s).mapNotNull { it.value.toFloatOrNull() }.toList()
    if (nums.size >= 3) {
      val r = nums[0].toInt().coerceIn(0, 255)
      val g = nums[1].toInt().coerceIn(0, 255)
      val b = nums[2].toInt().coerceIn(0, 255)
      val a = if (nums.size >= 4) nums[3].coerceIn(0f, 1f) else 1f
      return Color(r / 255f, g / 255f, b / 255f, a)
    }
  }
  if (s.startsWith("hsl(") || s.startsWith("hsla(")) {
    val nums = NUMBER_TOKEN_REGEX.findAll(s).mapNotNull { it.value.toFloatOrNull() }.toList()
    if (nums.size >= 3) {
      val h = ((nums[0] % 360f) + 360f) % 360f
      val sat = (nums[1] / 100f).coerceIn(0f, 1f)
      val lig = (nums[2] / 100f).coerceIn(0f, 1f)
      val alpha = if (nums.size >= 4) nums[3].coerceIn(0f, 1f) else 1f
      return hslToColor(h, sat, lig, alpha)
    }
  }
  return null
}

private fun parseHexColorOrNull(hex: String): Color? {
  val expanded =
    when (hex.length) {
      3 -> "${hex[0]}${hex[0]}${hex[1]}${hex[1]}${hex[2]}${hex[2]}ff"
      4 -> "${hex[0]}${hex[0]}${hex[1]}${hex[1]}${hex[2]}${hex[2]}${hex[3]}${hex[3]}"
      6 -> "${hex}ff"
      8 -> hex
      else -> return null
    }
  return try {
    val r = expanded.substring(0, 2).toInt(16)
    val g = expanded.substring(2, 4).toInt(16)
    val b = expanded.substring(4, 6).toInt(16)
    val a = expanded.substring(6, 8).toInt(16)
    Color(r / 255f, g / 255f, b / 255f, a / 255f)
  } catch (_: NumberFormatException) {
    null
  }
}

private fun hslToColor(h: Float, s: Float, l: Float, a: Float): Color {
  val c = (1f - abs(2f * l - 1f)) * s
  val x = c * (1f - abs((h / 60f) % 2f - 1f))
  val m = l - c / 2f
  val (r1, g1, b1) =
    when {
      h < 60f -> Triple(c, x, 0f)
      h < 120f -> Triple(x, c, 0f)
      h < 180f -> Triple(0f, c, x)
      h < 240f -> Triple(0f, x, c)
      h < 300f -> Triple(x, 0f, c)
      else -> Triple(c, 0f, x)
    }
  return Color(
    red = (r1 + m).coerceIn(0f, 1f),
    green = (g1 + m).coerceIn(0f, 1f),
    blue = (b1 + m).coerceIn(0f, 1f),
    alpha = a,
  )
}
