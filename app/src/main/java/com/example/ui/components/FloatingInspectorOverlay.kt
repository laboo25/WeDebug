package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets
import kotlin.math.roundToInt

/**
 * Float-mode debugger backed by a native Material 3 [ModalBottomSheet] for smooth swipe-to-dismiss
 * ergonomics, paired with a compact draggable FAB bubble showing live error/warning counts.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FloatingInspectorOverlay(
  isPanelOpen: Boolean,
  errorCount: Int,
  warnCount: Int,
  onExpand: () -> Unit,
  onMinimize: () -> Unit,
  onDockToSplit: () -> Unit,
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

    // Compact draggable floating pill bubble when sheet is dismissed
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
            .height(40.dp)
            .padding(horizontal = 14.dp),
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

  // Native Material 3 ModalBottomSheet for effortless swipe-to-dismiss float debugging
  if (isPanelOpen) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = onMinimize,
      sheetState = sheetState,
      shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
      containerColor = MaterialTheme.colorScheme.surface,
      contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
      dragHandle = {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 2.dp),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .width(36.dp)
              .height(4.dp)
              .background(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                shape = RoundedCornerShape(dimens.radiusPill),
              ),
          )
        }
      },
      modifier = Modifier.testTag("floating_inspector_panel"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .fillMaxHeight(0.72f),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = dimens.spaceMD, end = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = AppIcons.TerminalBox,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(dimens.iconSM),
          )
          Text(
            text = stringResource(R.string.float_mode_label),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (errorCount > 0) {
            StatusBadge(
              text = "$errorCount ERR",
              accentColor = logColors.errorBadge,
            )
          } else if (warnCount > 0) {
            StatusBadge(
              text = "$warnCount WRN",
              accentColor = logColors.warnBadge,
            )
          }
          Spacer(modifier = Modifier.weight(1f))
          IconButton(
            onClick = onDockToSplit,
            modifier = Modifier.testTag("floating_panel_dock_button"),
          ) {
            Icon(
              imageVector = AppIcons.SplitCells,
              contentDescription = stringResource(R.string.cd_float_dock),
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(dimens.iconMD),
            )
          }
          IconButton(
            onClick = onMinimize,
            modifier = Modifier.testTag("floating_panel_minimize_button"),
          ) {
            Icon(
              imageVector = AppIcons.Close,
              contentDescription = stringResource(R.string.cd_float_minimize),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(dimens.iconMD),
            )
          }
        }
        HorizontalDivider(
          thickness = dimens.borderThin,
          color = MaterialTheme.colorScheme.outlineVariant,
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
