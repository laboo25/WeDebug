package com.example.modules.elements

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.ElementsSnapshot
import com.example.core.model.ElementsSubTab
import com.example.core.model.HtmlSliceMode
import com.example.core.model.SelectedElementDetails
import com.example.core.model.SelectorQueryState
import com.example.core.model.ViewportPreset
import com.example.ui.components.EmptyStateView
import com.example.ui.components.InspectorPillChip
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets

/**
 * Streamlined Elements / Viewport Inspector with compact single-strip action controls
 * (Picker, Outlines, Refresh), full-width pill sub-tabs, and maximum space for DOM inspection.
 */
@Composable
fun ElementsModule(
  snapshot: ElementsSnapshot,
  activeTab: ElementsSubTab,
  viewportPreset: ViewportPreset,
  elementOutlinesEnabled: Boolean,
  isPickerActive: Boolean,
  selectedElement: SelectedElementDetails?,
  selectorQuery: String,
  selectorQueryState: SelectorQueryState,
  searchQuery: String,
  htmlSliceMode: HtmlSliceMode,
  javascriptEnabled: Boolean,
  onSelectTab: (ElementsSubTab) -> Unit,
  onSelectViewport: (ViewportPreset) -> Unit,
  onToggleOutlines: () -> Unit,
  onTogglePicker: () -> Unit,
  onSelectorQueryChange: (String) -> Unit,
  onRunSelectorQuery: () -> Unit,
  onClearSelectorQuery: () -> Unit,
  onInspectPath: (String) -> Unit,
  onHighlightPath: (String) -> Unit,
  onToggleHidePath: (String) -> Unit,
  onRemovePath: (String) -> Unit,
  onApplyStyle: (String, String, String) -> Unit,
  onApplyText: (String, String) -> Unit,
  onSearchChange: (String) -> Unit,
  onSelectHtmlSlice: (HtmlSliceMode) -> Unit,
  onRefresh: () -> Unit,
  onCopyText: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors

  Surface(
    modifier = modifier.fillMaxSize(),
    color = logColors.consoleBackground,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(bottomSafeWindowInsets()),
    ) {
      // Compact action strip replacing the redundant duplicate module title row
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surface)
          .padding(start = dimens.spaceSM, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        StatusBadge(
          text =
            if (isPickerActive) stringResource(R.string.elements_badge_picking)
            else viewportPreset.shortLabel,
          accentColor = MaterialTheme.colorScheme.primary,
          showDot = isPickerActive,
        )
        if (elementOutlinesEnabled && !isPickerActive) {
          StatusBadge(
            text = stringResource(R.string.elements_badge_outlines),
            accentColor = MaterialTheme.colorScheme.primary,
            outlined = true,
            modifier = Modifier.padding(start = 6.dp),
          )
        }
        Spacer(modifier = Modifier.weight(1f))
        IconButton(
          onClick = onTogglePicker,
          enabled = javascriptEnabled,
          modifier = Modifier.testTag("elements_picker_header_button"),
        ) {
          Icon(
            imageVector = AppIcons.Crosshair,
            contentDescription = stringResource(R.string.elements_picker_toggle),
            tint =
              if (isPickerActive) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconMD),
          )
        }
        IconButton(
          onClick = onToggleOutlines,
          enabled = javascriptEnabled,
          modifier = Modifier.testTag("elements_outlines_header_button"),
        ) {
          Icon(
            imageVector = AppIcons.Shape,
            contentDescription = stringResource(R.string.elements_toggle_outlines),
            tint =
              if (elementOutlinesEnabled) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconMD),
          )
        }
        IconButton(
          onClick = onRefresh,
          enabled = javascriptEnabled,
          modifier = Modifier.testTag("elements_refresh_button"),
        ) {
          Icon(
            imageVector = AppIcons.Refresh,
            contentDescription = stringResource(R.string.elements_refresh),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconMD),
          )
        }
      }

      if (snapshot.isLoading) {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
      }

      AnimatedVisibility(visible = isPickerActive) {
        Text(
          text = stringResource(R.string.elements_picker_banner),
          style = LogMonoStyles.logMeta,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = dimens.spaceMD, vertical = 5.dp),
        )
      }

      // Full-width compact sub-tab pills
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surface)
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = dimens.spaceSM),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ElementsSubTab.entries.forEach { tab ->
          val count =
            when (tab) {
              ElementsSubTab.TREE -> snapshot.domTree.size.takeIf { it > 0 }
              ElementsSubTab.META -> snapshot.metaTags.size.takeIf { it > 0 }
              else -> null
            }
          InspectorPillChip(
            label = tab.label,
            count = count,
            selected = activeTab == tab,
            accentColor = MaterialTheme.colorScheme.primary,
            showDot = tab == ElementsSubTab.INSPECT && selectedElement != null,
            onClick = { onSelectTab(tab) },
            modifier = Modifier.testTag("elements_subtab_${tab.name.lowercase()}"),
          )
        }
      }

      HorizontalDivider(thickness = dimens.borderThin, color = MaterialTheme.colorScheme.outlineVariant)

      when {
        !javascriptEnabled && activeTab != ElementsSubTab.OVERVIEW -> {
          EmptyStateView(
            icon = AppIcons.Stack,
            title = stringResource(R.string.elements_title),
            description = stringResource(R.string.elements_js_disabled),
            modifier = Modifier.weight(1f),
          )
        }
        activeTab == ElementsSubTab.OVERVIEW -> {
          ElementsOverviewTab(
            snapshot = snapshot,
            viewportPreset = viewportPreset,
            elementOutlinesEnabled = elementOutlinesEnabled,
            isPickerActive = isPickerActive,
            onSelectViewport = onSelectViewport,
            onToggleOutlines = onToggleOutlines,
            onTogglePicker = onTogglePicker,
            modifier = Modifier.weight(1f),
          )
        }
        activeTab == ElementsSubTab.TREE -> {
          ElementsTreeTab(
            nodes = snapshot.domTree,
            selectedPath = selectedElement?.path,
            selectorQuery = selectorQuery,
            queryState = selectorQueryState,
            onSelectorQueryChange = onSelectorQueryChange,
            onRunSelectorQuery = onRunSelectorQuery,
            onClearSelectorQuery = onClearSelectorQuery,
            onSelectNode = onInspectPath,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f),
          )
        }
        activeTab == ElementsSubTab.INSPECT -> {
          ElementsSelectedTab(
            selected = selectedElement,
            isPickerActive = isPickerActive,
            onTogglePicker = onTogglePicker,
            onSelectPath = onInspectPath,
            onHighlight = onHighlightPath,
            onToggleHide = onToggleHidePath,
            onRemove = onRemovePath,
            onApplyStyle = onApplyStyle,
            onApplyText = onApplyText,
            onCopyText = onCopyText,
            modifier = Modifier.weight(1f),
          )
        }
        activeTab == ElementsSubTab.META -> {
          ElementsMetaTab(
            metaTags = snapshot.metaTags,
            searchQuery = searchQuery,
            onSearchChange = onSearchChange,
            onRefresh = onRefresh,
            onCopyMeta = { entry -> onCopyText(ElementsInspectorScript.formatMetaEntry(entry)) },
            modifier = Modifier.weight(1f),
          )
        }
        activeTab == ElementsSubTab.HTML -> {
          ElementsHtmlTab(
            snapshot = snapshot,
            sliceMode = htmlSliceMode,
            onSelectSlice = onSelectHtmlSlice,
            onRefresh = onRefresh,
            onCopyHtml = onCopyText,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}
