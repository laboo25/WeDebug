package com.example.modules.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.SelectedElementDetails
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

private val QUICK_CSS_PROPS = listOf(
  "color",
  "background",
  "font-size",
  "padding",
  "margin",
  "display",
  "border",
  "border-radius",
  "opacity",
  "gap",
  "flex-direction",
)

/**
 * Hairline style inspector section containing:
 * - Quick CSS property chips
 * - Soft live inline CSS editor (with color swatch preview, Apply & Reset)
 * - Active inline style overrides (`style=""`) with 1-tap Reset
 * - Attributes list with 1-tap Copy
 * - Searchable Computed Styles with hex/rgb/rgba/hsl color swatches
 */
@Composable
fun ElementsStyleSection(
  selected: SelectedElementDetails,
  onApplyStyle: (String, String, String) -> Unit,
  onCopyText: (String) -> Unit,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  var styleProp by remember(selected.path) { mutableStateOf("") }
  var styleVal by remember(selected.path) { mutableStateOf("") }
  var computedFilter by remember(selected.path) { mutableStateOf("") }

  val filteredComputed =
    remember(selected.computedStyles, computedFilter) {
      val q = computedFilter.trim().lowercase()
      if (q.isEmpty()) selected.computedStyles
      else selected.computedStyles.filter {
        it.name.lowercase().contains(q) || it.value.lowercase().contains(q)
      }
    }

  val draftSwatch = remember(styleVal) { parseCssColorOrNull(styleVal) }

  // Live Inline CSS Editor
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = dimens.spaceMD, vertical = dimens.spaceSM),
    verticalArrangement = Arrangement.spacedBy(dimens.spaceXS),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.elements_live_css_title),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (styleProp.isNotBlank() || styleVal.isNotBlank()) {
        TextButton(
          onClick = {
            if (styleProp.isNotBlank()) onApplyStyle(selected.path, styleProp, "")
            styleProp = ""
            styleVal = ""
          },
          modifier = Modifier.testTag("element_css_reset_button"),
        ) {
          Text(
            text = stringResource(R.string.elements_reset),
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }
    }

    // Quick CSS property chips
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      QUICK_CSS_PROPS.forEach { prop ->
        val isActive = styleProp.trim().equals(prop, ignoreCase = true)
        Box(
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable {
              styleProp = prop
              val existing =
                selected.inlineStyles.firstOrNull { it.name.equals(prop, ignoreCase = true) }
                  ?: selected.computedStyles.firstOrNull { it.name.equals(prop, ignoreCase = true) }
              if (existing != null) styleVal = existing.value
            },
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .background(
                if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
              )
              .padding(horizontal = 10.dp, vertical = 7.dp),
          ) {
            Text(
              text = prop,
              style = LogMonoStyles.logMeta,
              color =
                if (isActive) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
        }
      }
    }

    // Soft dual input row
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SoftMonoInput(
        value = styleProp,
        onValueChange = { styleProp = it },
        placeholder = "color",
        modifier = Modifier
          .weight(1f)
          .testTag("element_css_prop_input"),
      )
      SoftMonoInput(
        value = styleVal,
        onValueChange = { styleVal = it },
        placeholder = "#2f6bff",
        leading = if (draftSwatch != null) {
          {
            Surface(
              modifier = Modifier.size(14.dp),
              shape = RoundedCornerShape(4.dp),
              color = draftSwatch,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              content = {},
            )
          }
        } else null,
        modifier = Modifier
          .weight(1f)
          .testTag("element_css_val_input"),
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.End,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Button(
        onClick = {
          if (styleProp.isNotBlank()) {
            onApplyStyle(selected.path, styleProp.trim(), styleVal.trim())
          }
        },
        enabled = styleProp.isNotBlank(),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("element_css_apply_button"),
      ) {
        Text(text = stringResource(R.string.elements_apply_css))
      }
    }
  }

  HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)

  // Active inline style overrides with 1-tap Reset
  if (selected.inlineStyles.isNotEmpty()) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Text(
        text = "${stringResource(R.string.elements_inline_styles_title)} (${selected.inlineStyles.size})",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(
          horizontal = dimens.spaceMD,
          vertical = dimens.spaceSM,
        ),
      )
      selected.inlineStyles.forEach { css ->
        KeyValueSwatchRow(
          name = css.name,
          value = css.value,
          swatchColor = remember(css.value) { parseCssColorOrNull(css.value) },
          onClick = {
            styleProp = css.name
            styleVal = css.value
          },
          trailing = {
            IconButton(
              onClick = { onApplyStyle(selected.path, css.name, "") },
              modifier = Modifier.testTag("element_inline_reset_${css.name}"),
            ) {
              Icon(
                imageVector = AppIcons.Close,
                contentDescription = stringResource(R.string.elements_reset),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(dimens.iconSM),
              )
            }
          },
        )
      }
    }
  }

  // Attributes section with 1-tap Copy
  if (selected.attributes.isNotEmpty()) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Text(
        text = "${stringResource(R.string.elements_attributes_title)} (${selected.attributes.size})",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(
          horizontal = dimens.spaceMD,
          vertical = dimens.spaceSM,
        ),
      )
      selected.attributes.forEach { attr ->
        KeyValueSwatchRow(
          name = attr.name,
          value = attr.value.ifBlank { "(boolean)" },
          swatchColor = null,
          onClick = { onCopyText("${attr.name}=\"${attr.value}\"") },
          trailing = {
            Icon(
              imageVector = AppIcons.FileCopy,
              contentDescription = stringResource(R.string.elements_copy),
              tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
              modifier = Modifier.size(14.dp),
            )
          },
        )
      }
    }
  }

  // Searchable Computed Styles with swatches
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = dimens.spaceMD, end = dimens.spaceMD, top = dimens.spaceSM, bottom = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = "${stringResource(R.string.elements_computed_title)} (${filteredComputed.size})",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.size(8.dp))
    }

    Box(modifier = Modifier.padding(horizontal = dimens.spaceMD, vertical = 4.dp)) {
      SoftMonoInput(
        value = computedFilter,
        onValueChange = { computedFilter = it },
        placeholder = stringResource(R.string.elements_computed_search_hint),
        leading = {
          Icon(
            imageVector = AppIcons.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(15.dp),
          )
        },
        trailing = if (computedFilter.isNotEmpty()) {
          {
            IconButton(onClick = { computedFilter = "" }) {
              Icon(
                imageVector = AppIcons.Close,
                contentDescription = stringResource(R.string.cd_clear_search),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp),
              )
            }
          }
        } else null,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("element_computed_search_input"),
      )
    }

    if (filteredComputed.isEmpty()) {
      Text(
        text = stringResource(R.string.elements_computed_empty),
        style = LogMonoStyles.logMeta,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = dimens.spaceMD, vertical = dimens.spaceMD),
      )
    } else {
      filteredComputed.forEach { css ->
        KeyValueSwatchRow(
          name = css.name,
          value = css.value,
          swatchColor = remember(css.value) { parseCssColorOrNull(css.value) },
          onClick = {
            styleProp = css.name
            styleVal = css.value
          },
        )
      }
    }
  }
}

@Composable
internal fun SoftMonoInput(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  modifier: Modifier = Modifier,
  singleLine: Boolean = true,
  maxLines: Int = 1,
  leading: (@Composable () -> Unit)? = null,
  trailing: (@Composable () -> Unit)? = null,
) {
  Row(
    modifier = modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(12.dp))
      .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
      .padding(start = 12.dp, end = if (trailing != null) 2.dp else 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    leading?.invoke()
    Box(
      modifier = Modifier
        .weight(1f)
        .padding(vertical = 8.dp),
      contentAlignment = Alignment.CenterStart,
    ) {
      if (value.isEmpty()) {
        Text(
          text = placeholder,
          style = LogMonoStyles.logMeta,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = singleLine,
        maxLines = maxLines,
        textStyle = LogMonoStyles.logMeta.copy(color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        modifier = Modifier.fillMaxWidth(),
      )
    }
    trailing?.invoke()
  }
}
