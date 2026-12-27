package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.model.InspectorDisplayMode
import com.example.core.model.SplitLayoutMode
import com.example.ui.theme.WeDebugStyle

/**
 * Minimal grab handle header matching WeDebug Design Spec §6.2 & §6.3.
 */
@Composable
fun InspectorPanelHeader(
  inspectorDisplayMode: InspectorDisplayMode,
  layoutMode: SplitLayoutMode,
  isExpanded: Boolean,
  isSheetMode: Boolean,
  onSelectPanelLayout: (InspectorDisplayMode, SplitLayoutMode) -> Unit,
  onChevronClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  Box(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 24.dp)
      .padding(vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier
        .width(dimens.dragHandlePillWidth)
        .height(dimens.dragHandlePillHeight)
        .background(
          color = MaterialTheme.colorScheme.outlineVariant,
          shape = RoundedCornerShape(dimens.radiusPill),
        ),
    )
  }
}
