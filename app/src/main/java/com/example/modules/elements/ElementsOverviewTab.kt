package com.example.modules.elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.ElementsSnapshot
import com.example.core.model.ViewportPreset
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import java.util.Locale

@Composable
fun ElementsOverviewTab(
  snapshot: ElementsSnapshot,
  viewportPreset: ViewportPreset,
  elementOutlinesEnabled: Boolean,
  isPickerActive: Boolean,
  onSelectViewport: (ViewportPreset) -> Unit,
  onToggleOutlines: () -> Unit,
  onTogglePicker: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val dprFormatted =
    remember(snapshot.devicePixelRatio) {
      String.format(Locale.US, "%.2g", snapshot.devicePixelRatio)
    }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(dimens.spaceMD),
    verticalArrangement = Arrangement.spacedBy(dimens.spaceMD),
  ) {
    // Viewport size presets card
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
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = stringResource(R.string.elements_viewport_title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          StatusBadge(
            text = viewportPreset.dimensionLabel,
            accentColor = MaterialTheme.colorScheme.primary,
          )
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
        ) {
          ViewportPreset.entries.forEach { preset ->
            val icon =
              when (preset) {
                ViewportPreset.RESPONSIVE -> AppIcons.AspectRatio
                ViewportPreset.PHONE -> AppIcons.Smartphone
                ViewportPreset.TABLET -> AppIcons.Tablet
                ViewportPreset.DESKTOP -> AppIcons.Computer
              }
            FilterChip(
              selected = viewportPreset == preset,
              onClick = { onSelectViewport(preset) },
              leadingIcon = {
                Icon(
                  imageVector = icon,
                  contentDescription = null,
                  modifier = Modifier.size(dimens.iconSM),
                )
              },
              label = {
                Text(
                  text = if (preset.widthDp != null) "${preset.label} ${preset.shortLabel}" else preset.label,
                  style = LogMonoStyles.badge,
                )
              },
              modifier = Modifier.testTag("viewport_preset_${preset.name.lowercase()}"),
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                  selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
          }
        }

        if (snapshot.captured) {
          Text(
            text = stringResource(R.string.elements_viewport_live, snapshot.viewportSummary, dprFormatted),
            style = LogMonoStyles.logMeta,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    // Tap-to-Inspect picker card
    Surface(
      shape = RoundedCornerShape(dimens.radiusLG),
      color = MaterialTheme.colorScheme.surfaceContainer,
      border =
        BorderStroke(
          dimens.borderThin,
          if (isPickerActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
          else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(dimens.spaceMD),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceSM),
      ) {
        Icon(
          imageVector = AppIcons.Crosshair,
          contentDescription = null,
          tint =
            if (isPickerActive) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(dimens.iconMD),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.elements_picker_title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.elements_picker_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Switch(
          checked = isPickerActive,
          onCheckedChange = { onTogglePicker() },
          modifier = Modifier.testTag("elements_picker_switch"),
        )
      }
    }

    // Element outlines toggle card
    Surface(
      shape = RoundedCornerShape(dimens.radiusLG),
      color = MaterialTheme.colorScheme.surfaceContainer,
      border =
        BorderStroke(
          dimens.borderThin,
          if (elementOutlinesEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
          else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(dimens.spaceMD),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceSM),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceSM),
        ) {
          Icon(
            imageVector = AppIcons.Shape,
            contentDescription = null,
            tint =
              if (elementOutlinesEnabled) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconMD),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.elements_outlines_title),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = stringResource(R.string.elements_outlines_desc),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = elementOutlinesEnabled,
            onCheckedChange = { onToggleOutlines() },
            modifier = Modifier.testTag("elements_outlines_switch"),
          )
        }
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceMD),
        ) {
          val legend = WeDebugStyle.outlineLegend
          OutlineLegendItem(color = legend.all, label = "All")
          OutlineLegendItem(color = legend.layout, label = "Layout")
          OutlineLegendItem(color = legend.actions, label = "Actions")
          OutlineLegendItem(color = legend.media, label = "Media")
          OutlineLegendItem(color = legend.text, label = "Text")
        }
      }
    }

    if (snapshot.captured) {
      // Quick SEO / A11y / Overflow audit card
      ElementsAuditCard(snapshot.auditItems)

      // Document & Viewport info card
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
          Text(
            text = stringResource(R.string.elements_page_info),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = dimens.spaceXXS),
          )
          InfoRow(stringResource(R.string.elements_label_title), snapshot.title.ifBlank { "—" })
          InfoRow(stringResource(R.string.elements_label_doctype), snapshot.doctype.ifBlank { "—" })
          InfoRow(stringResource(R.string.elements_label_lang), snapshot.lang.ifBlank { "—" })
          InfoRow(stringResource(R.string.elements_label_charset), snapshot.charset.ifBlank { "—" })
          if (snapshot.canonicalUrl.isNotBlank()) {
            InfoRow(stringResource(R.string.elements_label_canonical), snapshot.canonicalUrl)
          }
          InfoRow(stringResource(R.string.elements_label_inner), snapshot.viewportSummary)
          InfoRow(
            stringResource(R.string.elements_label_scroll),
            "${snapshot.scrollWidth} × ${snapshot.scrollHeight} px",
          )
          InfoRow(stringResource(R.string.elements_label_dpr), dprFormatted)
          InfoRow(stringResource(R.string.elements_label_url), snapshot.url.ifBlank { "—" })
        }
      }

      // DOM summary grid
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
            text = stringResource(R.string.elements_dom_summary),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          val nodesLabel = stringResource(R.string.elements_stat_nodes)
          val metaLabel = stringResource(R.string.elements_stat_meta)
          val scriptsLabel = stringResource(R.string.elements_stat_scripts)
          val stylesLabel = stringResource(R.string.elements_stat_styles)
          val imagesLabel = stringResource(R.string.elements_stat_images)
          val linksLabel = stringResource(R.string.elements_stat_links)
          val formsLabel = stringResource(R.string.elements_stat_forms)
          val inputsLabel = stringResource(R.string.elements_stat_inputs)
          val statRows =
            remember(
              snapshot.totalElements,
              snapshot.metaTags.size,
              snapshot.scriptsCount,
              snapshot.stylesCount,
              snapshot.imagesCount,
              snapshot.linksCount,
              snapshot.formsCount,
              snapshot.inputsCount,
            ) {
              listOf(
                nodesLabel to snapshot.totalElements,
                metaLabel to snapshot.metaTags.size,
                scriptsLabel to snapshot.scriptsCount,
                stylesLabel to snapshot.stylesCount,
                imagesLabel to snapshot.imagesCount,
                linksLabel to snapshot.linksCount,
                formsLabel to snapshot.formsCount,
                inputsLabel to snapshot.inputsCount,
              ).chunked(4)
            }
          statRows.forEach { rowItems ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
            ) {
              rowItems.forEach { (label, count) ->
                Surface(
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(dimens.radiusMD),
                  color = MaterialTheme.colorScheme.surface,
                  border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
                ) {
                  Column(
                    modifier = Modifier.padding(vertical = dimens.spaceSM, horizontal = dimens.spaceXS),
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    Text(
                      text = count.toString(),
                      style = LogMonoStyles.badge,
                      color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                      text = label,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Headings outline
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
          Text(
            text = stringResource(R.string.elements_headings),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (snapshot.headings.isEmpty()) {
            Text(
              text = stringResource(R.string.elements_no_headings),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            snapshot.headings.forEach { heading ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(start = ((heading.level - 1) * 10).dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimens.spaceXS),
              ) {
                StatusBadge(
                  text = "H${heading.level}",
                  accentColor = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = heading.text,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun OutlineLegendItem(color: Color, label: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Box(
      modifier = Modifier
        .size(8.dp)
        .clip(CircleShape)
        .background(color),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun InfoRow(label: String, value: String) {
  val dimens = WeDebugStyle.dimens
  Column(verticalArrangement = Arrangement.spacedBy(dimens.spaceXXS)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.width(84.dp),
      )
      Spacer(modifier = Modifier.width(dimens.spaceXS))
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
      color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
    )
  }
}
