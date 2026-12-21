package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.InspectorDisplayMode
import com.example.core.model.SplitLayoutMode
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets
import kotlin.math.roundToInt

/**
 * Float-mode debugger backed by a native Material 3 [ModalBottomSheet] sharing the exact
 * [InspectorPanelHeader] chrome as Split mode, with a compact draggable FAB when minimized.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FloatingInspectorOverlay(
  isPanelOpen: Boolean,
  errorCount: Int,
  warnCount: Int,
  inspectorDisplayMode: InspectorDisplayMode,
  layoutMode: SplitLayoutMode,
  isExpanded: Boolean,
  onExpand: () -> Unit,
  onMinimize: () -> Unit,
  onSelectPanelLayout: (InspectorDisplayMode, SplitLayoutMode) -> Unit,
  webContent: @Composable (Modifier) -> Unit,
  inspectorContent: @Composable (Modifier) -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  val density = LocalDensity.current

  var bubbleOffsetX by remember { mutableFloatStateOf(0f) }
  var bubbleOffsetY by remember { mutableFloatStateOf(0f) }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    webContent(Modifier.fillMaxSize())

    val maxWidthPx = with(density) { maxWidth.toPx() }
    val maxHeightPx = with(density) { maxHeight.toPx() }
    val maxBubbleDragX = (maxWidthPx - with(density) { 120.dp.toPx() }).coerceAtLeast(0f)
    val maxBubbleDragY = (maxHeightPx - with(density) { 80.dp.toPx() }).coerceAtLeast(0f)
    val clampedBubbleX = bubbleOffsetX.coerceIn(-maxBubbleDragX, 0f)
    val clampedBubbleY = bubbleOffsetY.coerceIn(-maxBubbleDragY, 0f)

    if (!isPanelOpen) {
      Surface(
        onClick = onExpand,
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .windowInsetsPadding(bottomSafeWindowInsets())
          .padding(end = dimens.spaceMD, bottom = dimens.spaceMD)
          .offset { IntOffset(clampedBubbleX.roundToInt(), clampedBubbleY.roundToInt()) }
          .pointerInput(maxBubbleDragX, maxBubbleDragY) {
            detectDragGestures { change, dragAmount ->
              change.consume()
              bubbleOffsetX = (bubbleOffsetX + dragAmount.x).coerceIn(-maxBubbleDragX, 0f)
              bubbleOffsetY = (bubbleOffsetY + dragAmount.y).coerceIn(-maxBubbleDragY, 0f)
            }
          }
          .minimumInteractiveComponentSize()
          .testTag("floating_inspector_bubble"),
        shape = RoundedCornerShape(dimens.radiusPill),
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shadowElevation = 6.dp,
        border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)),
      ) {
        Row(
          modifier = Modifier
            .height(38.dp)
            .padding(horizontal = 13.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = AppIcons.TerminalBox,
            contentDescription = stringResource(R.string.cd_float_bubble),
            modifier = Modifier.size(dimens.iconMD),
          )
          Text(
            text = stringResource(R.string.float_mode_label),
            style = MaterialTheme.typography.labelLarge,
          )
          if (errorCount > 0 || warnCount > 0) {
            val badgeBg = if (errorCount > 0) logColors.errorBadge else logColors.warnBadge
            val count = if (errorCount > 0) errorCount else warnCount
            Box(
              modifier = Modifier
                .background(badgeBg, CircleShape)
                .padding(horizontal = 5.dp, vertical = 1.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (count > 99) "99+" else count.toString(),
                style = LogMonoStyles.badge,
                color = MaterialTheme.colorScheme.onError,
              )
            }
          }
        }
      }
    }
  }

  if (isPanelOpen) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = onMinimize,
      sheetState = sheetState,
      shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
      containerColor = MaterialTheme.colorScheme.surface,
      contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
      dragHandle = null,
      modifier = Modifier.testTag("floating_inspector_panel"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .fillMaxHeight(0.68f),
      ) {
        InspectorPanelHeader(
          inspectorDisplayMode = inspectorDisplayMode,
          layoutMode = layoutMode,
          isExpanded = isExpanded,
          isSheetMode = true,
          onSelectPanelLayout = onSelectPanelLayout,
          onChevronClick = onMinimize,
        )
        inspectorContent(
          Modifier
            .weight(1f)
            .fillMaxWidth(),
        )
      }
    }
  }
}
