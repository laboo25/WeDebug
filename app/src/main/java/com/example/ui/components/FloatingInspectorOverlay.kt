package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.InspectorDisplayMode
import com.example.core.model.SplitLayoutMode
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets
import kotlin.math.abs

private enum class SheetSnap { PEEK, HALF, FULL }

/**
 * Full-width bottom sheet debug overlay matching WeDebug Design Spec §6.2:
 * Three snap points — peek (76dp: handle + summary row), half (52% default), full (90% + dim scrim).
 * Drag handle moves continuously and snaps on release; tap handle cycles peek -> half -> full -> half.
 */
@Composable
fun FloatingInspectorOverlay(
  isPanelOpen: Boolean,
  errorCount: Int,
  warnCount: Int,
  latestLogPreview: String?,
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
  val colorScheme = MaterialTheme.colorScheme
  val density = LocalDensity.current
  val dragDesc = stringResource(R.string.cd_drag_divider)

  var snap by rememberSaveable { mutableStateOf(if (isPanelOpen) SheetSnap.HALF else SheetSnap.PEEK) }
  var isDragging by remember { mutableStateOf(false) }
  var dragHeightPx by remember { mutableFloatStateOf(0f) }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val maxHeightDp = maxHeight
    val maxHeightPx = with(density) { maxHeightDp.toPx() }.coerceAtLeast(1f)
    val peekDp = 76.dp
    val halfDp = (maxHeightDp * 0.52f).coerceAtLeast(160.dp)
    val fullDp = (maxHeightDp * 0.90f).coerceAtLeast(halfDp)

    val targetHeightDp =
      when (snap) {
        SheetSnap.PEEK -> peekDp
        SheetSnap.HALF -> halfDp
        SheetSnap.FULL -> fullDp
      }
    val animatedHeightDp by animateDpAsState(
      targetValue = if (isDragging) with(density) { dragHeightPx.toDp() } else targetHeightDp,
      animationSpec = tween(durationMillis = if (isDragging) 0 else 220),
      label = "sheet_height",
    )
    val webBottomPadding =
      when (snap) {
        SheetSnap.FULL -> halfDp
        else -> animatedHeightDp
      }

    // Keep full page accessible with bottom padding equal to the visible sheet height
    webContent(
      Modifier
        .fillMaxSize()
        .padding(bottom = webBottomPadding.coerceAtMost(maxHeightDp * 0.85f)),
    )

    val scrimColor by animateColorAsState(
      targetValue = if (snap == SheetSnap.FULL) Color.Black.copy(alpha = 0.36f) else Color.Transparent,
      animationSpec = tween(durationMillis = 220),
      label = "sheet_scrim",
    )
    if (snap == SheetSnap.FULL) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(scrimColor)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = { snap = SheetSnap.HALF },
          ),
      )
    }

    val sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    Surface(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .height(animatedHeightDp)
        .testTag("floating_inspector_panel"),
      shape = sheetShape,
      color = colorScheme.surface,
      border = BorderStroke(dimens.borderThin, colorScheme.outlineVariant),
      shadowElevation = 14.dp,
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .windowInsetsPadding(bottomSafeWindowInsets()),
      ) {
        // Grab handle: drag continuously to snap; tap cycles peek -> half -> full -> half
        val peekPx = with(density) { peekDp.toPx() }
        val halfPx = with(density) { halfDp.toPx() }
        val fullPx = with(density) { fullDp.toPx() }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button) {
              snap =
                when (snap) {
                  SheetSnap.PEEK -> SheetSnap.HALF
                  SheetSnap.HALF -> SheetSnap.FULL
                  SheetSnap.FULL -> SheetSnap.HALF
                }
              if (snap == SheetSnap.PEEK) onMinimize() else onExpand()
            }
            .pointerInput(maxHeightPx) {
              detectDragGestures(
                onDragStart = {
                  isDragging = true
                  dragHeightPx = with(density) { animatedHeightDp.toPx() }
                },
                onDragCancel = {
                  isDragging = false
                },
                onDragEnd = {
                  isDragging = false
                  val points = listOf(
                    SheetSnap.PEEK to peekPx,
                    SheetSnap.HALF to halfPx,
                    SheetSnap.FULL to fullPx,
                  )
                  snap = points.minByOrNull { abs(it.second - dragHeightPx) }?.first ?: SheetSnap.HALF
                  if (snap == SheetSnap.PEEK) onMinimize() else onExpand()
                },
              ) { change, dragAmount ->
                change.consume()
                dragHeightPx = (dragHeightPx - dragAmount.y).coerceIn(peekPx, fullPx)
              }
            }
            .semantics { contentDescription = dragDesc }
            .padding(vertical = 10.dp)
            .testTag("sheet_grab_handle"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .width(dimens.dragHandlePillWidth)
              .height(dimens.dragHandlePillHeight)
              .background(colorScheme.outlineVariant, RoundedCornerShape(dimens.radiusPill)),
          )
        }

        if (snap == SheetSnap.PEEK) {
          // Peek summary row (§6.2): error/warning dots + latest log line; tapping opens half
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f)
              .clickable(role = Role.Button) {
                snap = SheetSnap.HALF
                onExpand()
              }
              .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            if (errorCount > 0) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Box(modifier = Modifier.size(dimens.statusDotSize).background(logColors.errorBadge, CircleShape))
                Text(text = errorCount.toString(), style = LogMonoStyles.logMeta, color = logColors.errorText)
              }
            }
            if (warnCount > 0) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Box(modifier = Modifier.size(dimens.statusDotSize).background(logColors.warnBadge, CircleShape))
                Text(text = warnCount.toString(), style = LogMonoStyles.logMeta, color = logColors.warnText)
              }
            }
            if (errorCount == 0 && warnCount == 0) {
              Box(modifier = Modifier.size(dimens.statusDotSize).background(logColors.securitySecure, CircleShape))
            }
            Text(
              text = latestLogPreview ?: stringResource(R.string.console_empty_title),
              style = LogMonoStyles.logMeta,
              color = colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
          }
        } else {
          HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)
          inspectorContent(
            Modifier
              .weight(1f)
              .fillMaxWidth(),
          )
        }
      }
    }
  }
}
