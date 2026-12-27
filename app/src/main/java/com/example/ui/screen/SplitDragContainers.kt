package com.example.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.core.config.AppConfig
import com.example.core.model.InspectorDisplayMode
import com.example.core.model.SplitLayoutMode
import com.example.ui.components.InspectorPanelHeader
import com.example.ui.theme.WeDebugStyle
import kotlin.math.roundToInt

/**
 * GPU-accelerated vertical split pane (phone layout).
 *
 * Key optimizations for silky-smooth 60/120fps dragging:
 * 1. Zero ViewModel / Scaffold recompositions during drag — drag state stays local in a
 *    [mutableFloatStateOf] read only inside [graphicsLayer].
 * 2. Zero Chromium WebView relayouts during drag — WebView keeps its fixed committed height until
 *    the finger lifts, then resizes once.
 * 3. Zero pointer coordinate oscillation — the drag touch target is stationary inside the parent
 *    [BoxWithConstraints] coordinate space at the start divider Y.
 */
@Composable
internal fun VerticalSplitPane(
  splitRatio: Float,
  dragDesc: String,
  inspectorDisplayMode: InspectorDisplayMode,
  layoutMode: SplitLayoutMode,
  onSelectPanelLayout: (InspectorDisplayMode, SplitLayoutMode) -> Unit,
  onChevronClick: () -> Unit,
  onCommitRatio: (Float) -> Unit,
  webContent: @Composable (Modifier) -> Unit,
  consoleContent: @Composable (Modifier) -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val density = LocalDensity.current
  val committedRatio = splitRatio.coerceIn(AppConfig.MIN_SPLIT_RATIO, AppConfig.MAX_SPLIT_RATIO)
  val latestCommit by rememberUpdatedState(onCommitRatio)

  var isDragging by remember { mutableStateOf(false) }
  var liveRatio by remember { mutableFloatStateOf(committedRatio) }

  LaunchedEffect(committedRatio, isDragging) {
    if (!isDragging) liveRatio = committedRatio
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .clipToBounds()
      .background(MaterialTheme.colorScheme.background),
  ) {
    val totalPx = with(density) { maxHeight.toPx().coerceAtLeast(1f) }
    val maxPanelFraction = 1f - AppConfig.MIN_SPLIT_RATIO
    val maxPanelHeight = maxHeight * maxPanelFraction
    val committedBottomPad = with(density) {
      (totalPx * (committedRatio - AppConfig.MIN_SPLIT_RATIO)).coerceAtLeast(0f).toDp()
    }
    val baseDividerYPx = (totalPx * committedRatio).roundToInt()
    val grabTouchHalfPx = with(density) { 12.dp.roundToPx() }
    val handlePillColor =
      if (isDragging) MaterialTheme.colorScheme.primary
      else MaterialTheme.colorScheme.outlineVariant

    // WebView layer: fixed size during drag (ZERO Chromium relayout jank)
    webContent(
      Modifier
        .align(Alignment.TopCenter)
        .fillMaxWidth()
        .height(maxHeight * committedRatio),
    )

    // Inspector panel layer: fixed max height translated purely on GPU via graphicsLayer
    Surface(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .height(maxPanelHeight)
        .graphicsLayer {
          translationY = totalPx * (liveRatio - AppConfig.MIN_SPLIT_RATIO)
        },
      shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(
        width = if (isDragging) 1.dp else dimens.borderThin,
        color =
          if (isDragging) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
          else MaterialTheme.colorScheme.outlineVariant,
      ),
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(bottom = committedBottomPad),
      ) {
        InspectorPanelHeader(
          inspectorDisplayMode = inspectorDisplayMode,
          layoutMode = layoutMode,
          isExpanded = false,
          isSheetMode = false,
          onSelectPanelLayout = onSelectPanelLayout,
          onChevronClick = onChevronClick,
        )
        consoleContent(Modifier.weight(1f).fillMaxWidth())
      }
    }

    // Subtle active accent hairline above the panel while dragging for crisp visual feedback
    if (isDragging) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(2.dp)
          .graphicsLayer {
            translationY = totalPx * liveRatio
          }
          .background(MaterialTheme.colorScheme.primary),
      )
      Box(
        modifier = Modifier
          .align(Alignment.TopCenter)
          .width(dimens.dragHandlePillWidth + 8.dp)
          .height(dimens.dragHandlePillHeight + 1.dp)
          .graphicsLayer {
            translationY = totalPx * liveRatio + with(density) { 8.dp.toPx() }
          }
          .background(handlePillColor, RoundedCornerShape(dimens.radiusPill)),
      )
    }

    // Stationary 48dp touch hit-target positioned at the committed divider Y (zero feedback jitter)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(48.dp)
        .offset { IntOffset(0, (baseDividerYPx - grabTouchHalfPx).coerceAtLeast(0)) }
        .semantics { contentDescription = dragDesc }
        .pointerInput(totalPx, committedRatio) {
          detectVerticalDragGestures(
            onDragStart = {
              isDragging = true
              liveRatio = committedRatio
            },
            onDragCancel = {
              isDragging = false
              liveRatio = committedRatio
            },
            onDragEnd = {
              val finalRatio = liveRatio
              isDragging = false
              latestCommit(finalRatio)
            },
          ) { change, dragAmount ->
            change.consume()
            liveRatio = (liveRatio + dragAmount / totalPx)
              .coerceIn(AppConfig.MIN_SPLIT_RATIO, AppConfig.MAX_SPLIT_RATIO)
          }
        }
        .testTag("split_drag_handle_vertical"),
    )
  }
}

/**
 * GPU-accelerated horizontal split pane (tablet/expanded layout).
 * Keeps WebView and Inspector widths fixed while dragging and renders a crisp GPU-translated
 * preview divider bar; commits the new split ratio once on release.
 */
@Composable
internal fun HorizontalSplitPane(
  splitRatio: Float,
  dragDesc: String,
  inspectorDisplayMode: InspectorDisplayMode,
  layoutMode: SplitLayoutMode,
  onSelectPanelLayout: (InspectorDisplayMode, SplitLayoutMode) -> Unit,
  onChevronClick: () -> Unit,
  onCommitRatio: (Float) -> Unit,
  webContent: @Composable (Modifier) -> Unit,
  consoleContent: @Composable (Modifier) -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val density = LocalDensity.current
  val committedRatio = splitRatio.coerceIn(AppConfig.MIN_SPLIT_RATIO, AppConfig.MAX_SPLIT_RATIO)
  val latestCommit by rememberUpdatedState(onCommitRatio)

  var isDragging by remember { mutableStateOf(false) }
  var liveRatio by remember { mutableFloatStateOf(committedRatio) }

  LaunchedEffect(committedRatio, isDragging) {
    if (!isDragging) liveRatio = committedRatio
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .clipToBounds(),
  ) {
    val totalPx = with(density) { maxWidth.toPx().coerceAtLeast(1f) }
    val handleHalfPx = with(density) { (dimens.dragHandleThickness / 2).toPx() }

    Row(modifier = Modifier.fillMaxSize()) {
      webContent(Modifier.weight(committedRatio).fillMaxHeight())
      Box(
        modifier = Modifier
          .width(dimens.dragHandleThickness)
          .fillMaxHeight()
          .background(MaterialTheme.colorScheme.background)
          .semantics { contentDescription = dragDesc }
          .pointerInput(totalPx, committedRatio) {
            detectHorizontalDragGestures(
              onDragStart = {
                isDragging = true
                liveRatio = committedRatio
              },
              onDragCancel = {
                isDragging = false
                liveRatio = committedRatio
              },
              onDragEnd = {
                val finalRatio = liveRatio
                isDragging = false
                latestCommit(finalRatio)
              },
            ) { change, dragAmount ->
              change.consume()
              liveRatio = (liveRatio + dragAmount / totalPx)
                .coerceIn(AppConfig.MIN_SPLIT_RATIO, AppConfig.MAX_SPLIT_RATIO)
            }
          }
          .testTag("split_drag_handle_horizontal"),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier = Modifier
            .width(dimens.dragHandlePillHeight)
            .height(dimens.dragHandlePillWidth)
            .background(
              if (isDragging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
              RoundedCornerShape(dimens.radiusPill),
            ),
        )
      }
      Surface(
        modifier = Modifier
          .weight(1f - committedRatio)
          .fillMaxHeight(),
        shape = RoundedCornerShape(topStart = 22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.fillMaxSize()) {
          InspectorPanelHeader(
            inspectorDisplayMode = inspectorDisplayMode,
            layoutMode = layoutMode,
            isExpanded = true,
            isSheetMode = false,
            onSelectPanelLayout = onSelectPanelLayout,
            onChevronClick = onChevronClick,
          )
          consoleContent(Modifier.weight(1f).fillMaxWidth())
        }
      }
    }

    // GPU-translated divider indicator while dragging horizontally
    if (isDragging) {
      Box(
        modifier = Modifier
          .width(3.dp)
          .fillMaxHeight()
          .graphicsLayer {
            translationX = (totalPx * liveRatio) - handleHalfPx / 8f
          }
          .background(MaterialTheme.colorScheme.primary),
      )
    }
  }
}
