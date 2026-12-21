package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.config.AppConfig
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets
import kotlin.math.roundToInt

/**
 * Floating draggable and resizable debugger overlay rendered above the full-screen browser.
 * Collapses cleanly into a draggable debug bubble with live error/warning count badges.
 */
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
  val dragDesc = stringResource(R.string.cd_float_drag)
  val resizeDesc = stringResource(R.string.cd_float_resize)

  var heightFraction by remember { mutableFloatStateOf(AppConfig.DEFAULT_FLOAT_HEIGHT_FRACTION) }
  var panelOffsetX by remember { mutableFloatStateOf(0f) }
  var panelOffsetY by remember { mutableFloatStateOf(0f) }
  var bubbleOffsetX by remember { mutableFloatStateOf(0f) }
  var bubbleOffsetY by remember { mutableFloatStateOf(0f) }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    webContent(Modifier.fillMaxSize())

    val marginPx = with(density) { dimens.spaceMD.toPx() }
    val maxWidthPx = with(density) { maxWidth.toPx() }
    val maxHeightPx = with(density) { maxHeight.toPx() }

    val panelWidthDp = minOf((maxWidth - dimens.spaceMD * 2).coerceAtLeast(240.dp), 480.dp)
    val panelHeightDp =
      (maxHeight * heightFraction).coerceIn(
        220.dp.coerceAtMost((maxHeight - dimens.spaceLG).coerceAtLeast(160.dp)),
        (maxHeight - dimens.spaceLG).coerceAtLeast(160.dp),
      )

    val panelWidthPx = with(density) { panelWidthDp.toPx() }
    val panelHeightPx = with(density) { panelHeightDp.toPx() }
    val maxPanelDragX = ((maxWidthPx - panelWidthPx) / 2f - marginPx).coerceAtLeast(0f)
    val maxPanelDragY = (maxHeightPx - panelHeightPx - marginPx * 2f).coerceAtLeast(0f)

    val clampedPanelX = panelOffsetX.coerceIn(-maxPanelDragX, maxPanelDragX)
    val clampedPanelY = panelOffsetY.coerceIn(-maxPanelDragY, 0f)

    val maxBubbleDragX = (maxWidthPx - with(density) { 120.dp.toPx() }).coerceAtLeast(0f)
    val maxBubbleDragY = (maxHeightPx - with(density) { 80.dp.toPx() }).coerceAtLeast(0f)
    val clampedBubbleX = bubbleOffsetX.coerceIn(-maxBubbleDragX, 0f)
    val clampedBubbleY = bubbleOffsetY.coerceIn(-maxBubbleDragY, 0f)

    AnimatedContent(
      targetState = isPanelOpen,
      transitionSpec = {
        (fadeIn() + scaleIn(initialScale = 0.92f)) togetherWith
          (fadeOut() + scaleOut(targetScale = 0.92f))
      },
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .windowInsetsPadding(bottomSafeWindowInsets())
        .padding(bottom = dimens.spaceMD),
      label = "floating_inspector_transition",
    ) { expanded ->
      if (expanded) {
        Surface(
          modifier = Modifier
            .offset { IntOffset(clampedPanelX.roundToInt(), clampedPanelY.roundToInt()) }
            .width(panelWidthDp)
            .height(panelHeightDp)
            .testTag("floating_inspector_panel"),
          shape = RoundedCornerShape(dimens.radiusXL),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
          shadowElevation = 14.dp,
        ) {
          Column(modifier = Modifier.fillMaxSize()) {
            // Top-Edge Height Resize Strip (tracks finger naturally for bottom-anchored panel)
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(dimens.dragHandleThickness)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f))
                .semantics { contentDescription = resizeDesc }
                .pointerInput(maxHeightPx) {
                  detectDragGestures { change, dragAmount ->
                    change.consume()
                    val delta = -dragAmount.y / maxHeightPx.coerceAtLeast(1f)
                    heightFraction =
                      (heightFraction + delta).coerceIn(
                        AppConfig.MIN_FLOAT_HEIGHT_FRACTION,
                        AppConfig.MAX_FLOAT_HEIGHT_FRACTION,
                      )
                  }
                }
                .testTag("floating_panel_resize_handle"),
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier = Modifier
                  .width(dimens.dragHandlePillWidth)
                  .height(dimens.dragHandlePillHeight)
                  .background(
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                    RoundedCornerShape(dimens.radiusPill),
                  ),
              )
            }

            // Draggable Floating Header
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f))
                .semantics { contentDescription = dragDesc }
                .pointerInput(maxPanelDragX, maxPanelDragY) {
                  detectDragGestures { change, dragAmount ->
                    change.consume()
                    panelOffsetX = (panelOffsetX + dragAmount.x).coerceIn(-maxPanelDragX, maxPanelDragX)
                    panelOffsetY = (panelOffsetY + dragAmount.y).coerceIn(-maxPanelDragY, 0f)
                  }
                }
                .padding(start = dimens.spaceMD, end = dimens.spaceXXS)
                .testTag("floating_panel_drag_header"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(dimens.spaceSM),
            ) {
              Icon(
                imageVector = AppIcons.Draggable,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(dimens.iconMD),
              )
              Text(
                text = stringResource(R.string.float_mode_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              if (errorCount > 0) {
                StatusBadge(
                  text = errorCount.toString(),
                  accentColor = logColors.errorBadge,
                )
              } else if (warnCount > 0) {
                StatusBadge(
                  text = warnCount.toString(),
                  accentColor = logColors.warnBadge,
                )
              }
              Box(modifier = Modifier.weight(1f))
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
                  imageVector = AppIcons.Subtract,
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
      } else {
        // Minimized Draggable Floating Bubble
        Box(
          modifier = Modifier.fillMaxWidth(),
          contentAlignment = Alignment.BottomEnd,
        ) {
          Surface(
            onClick = onExpand,
            modifier = Modifier
              .padding(end = dimens.spaceMD, bottom = dimens.spaceXS)
              .offset { IntOffset(clampedBubbleX.roundToInt(), clampedBubbleY.roundToInt()) }
              .pointerInput(maxBubbleDragX, maxBubbleDragY) {
                detectDragGestures { change, dragAmount ->
                  change.consume()
                  bubbleOffsetX = (bubbleOffsetX + dragAmount.x).coerceIn(-maxBubbleDragX, 0f)
                  bubbleOffsetY = (bubbleOffsetY + dragAmount.y).coerceIn(-maxBubbleDragY, 0f)
                }
              }
              .testTag("floating_inspector_bubble"),
            shape = RoundedCornerShape(dimens.radiusPill),
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shadowElevation = 8.dp,
            border = BorderStroke(dimens.borderThin, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f)),
          ) {
            Row(
              modifier = Modifier
                .height(dimens.minTouchTarget)
                .padding(horizontal = dimens.spaceMD),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(dimens.spaceSM),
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
                    .padding(horizontal = 6.dp, vertical = 2.dp),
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
    }
  }
}
