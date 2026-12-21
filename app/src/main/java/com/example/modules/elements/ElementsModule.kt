package com.example.modules.elements

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets

/**
 * Minimal Elements / Viewport Inspector matching the clean reference layout:
 * ONE calm sub-tab row (`Overview  Tree  Inspect  Meta  HTML` + `Picker` + `⋮`).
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
  var optionsMenuOpen by remember { mutableStateOf(false) }

  Surface(
    modifier = modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(bottomSafeWindowInsets()),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = dimens.spaceSM, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier
            .weight(1f)
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          ElementsSubTab.entries.forEach { tab ->
            InspectorPillChip(
              label = tab.label,
              selected = activeTab == tab,
              accentColor = MaterialTheme.colorScheme.primary,
              showDot = tab == ElementsSubTab.INSPECT && selectedElement != null,
              onClick = { onSelectTab(tab) },
              modifier = Modifier.testTag("elements_subtab_${tab.name.lowercase()}"),
            )
          }
        }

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

        Box {
          IconButton(
            onClick = { optionsMenuOpen = true },
            modifier = Modifier.testTag("elements_more_button"),
          ) {
            Icon(
              imageVector = AppIcons.More2,
              contentDescription = stringResource(R.string.cd_more_options),
              tint =
                if (elementOutlinesEnabled) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(dimens.iconMD),
            )
          }
          DropdownMenu(
            expanded = optionsMenuOpen,
            onDismissRequest = { optionsMenuOpen = false },
          ) {
            DropdownMenuItem(
              text = { Text(stringResource(R.string.elements_outlines_title)) },
              leadingIcon = {
                Icon(
                  AppIcons.Shape,
                  null,
                  tint = if (elementOutlinesEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(dimens.iconSM),
                )
              },
              trailingIcon =
                if (elementOutlinesEnabled) {
                  { Icon(AppIcons.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(dimens.iconSM)) }
                } else null,
              enabled = javascriptEnabled,
              onClick = {
                optionsMenuOpen = false
                onToggleOutlines()
              },
              modifier = Modifier.testTag("elements_outlines_header_button"),
            )
            DropdownMenuItem(
              text = { Text(stringResource(R.string.elements_refresh)) },
              leadingIcon = { Icon(AppIcons.Refresh, null, Modifier.size(dimens.iconSM)) },
              enabled = javascriptEnabled,
              onClick = {
                optionsMenuOpen = false
                onRefresh()
              },
              modifier = Modifier.testTag("elements_refresh_button"),
            )
          }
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
            .padding(horizontal = dimens.spaceMD, vertical = 4.dp),
        )
      }

      HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)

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
