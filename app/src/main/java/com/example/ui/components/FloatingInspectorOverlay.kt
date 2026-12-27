package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.InspectorDisplayMode
import com.example.core.model.SplitLayoutMode
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class SheetSnap { PEEK, HALF, FULL }

/**
 * GPU-accelerated full-width bottom sheet debug overlay matching WeDebug Design Spec §6.2:
 * Three snap points — peek (76dp), half (52%), full (90% + dim scrim).
 * Uses fixed sheet height + GPU [graphicsLayer] translationY, stationary drag hit-target
 * (zero coordinate oscillation), spring snap physics, and fling velocity detection so WebView
 * never relayouts while dragging.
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
  val scope = rememberCoroutineScope()
  val dragDesc = stringResource(R.string.cd_drag_divider)

  var snap by rememberSaveable { mutableStateOf(if (isPanelOpen) SheetSnap.HALF else SheetSnap.PEEK) }
  var isDragging by remember { mutableStateOf(false) }
  var dragOffsetPx by remember { mutableFloatStateOf(0f) }
  val animatedOffsetPx = remember { Animatable(0f) }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .clipToBounds(),
  ) {
    val maxHeightDp = maxHeight
    val maxHeightPx = with(density) { maxHeightDp.toPx() }.coerceAtLeast(1f)
    val peekDp = 76.dp
    val halfDp = (maxHeightDp * 0.52f).coerceAtLeast(160.dp)
    val fullDp = (maxHeightDp * 0.90f).coerceAtLeast(halfDp)

    val fullPx = with(density) { fullDp.toPx() }
    val halfPx = with(density) { halfDp.toPx() }
    val peekPx = with(density) { peekDp.toPx() }
    val maxOffsetPx = (fullPx - peekPx).coerceAtLeast(0f)
    val halfOffsetPx = (fullPx - halfPx).coerceIn(0f, maxOffsetPx)

    val targetOffsetPx =
      when (snap) {
        SheetSnap.PEEK -> maxOffsetPx
        SheetSnap.HALF -> halfOffsetPx
        SheetSnap.FULL -> 0f
      }

    LaunchedEffect(targetOffsetPx, isDragging) {
      if (!isDragging) {
        animatedOffsetPx.animateTo(
          targetValue = targetOffsetPx,
          animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
          ),
        )
      }
    }

    // Keep WebView bottom padding fixed to the committed snap (ZERO Chromium relayouts during drag)
    val webBottomPadding =
      when (snap) {
        SheetSnap.PEEK -> peekDp
        SheetSnap.HALF, SheetSnap.FULL -> halfDp
      }

    webContent(
      Modifier
        .fillMaxSize()
        .padding(bottom = webBottomPadding.coerceAtMost(maxHeightDp * 0.85f)),
    )

    // Dim scrim rendered purely via GPU layer alpha based on live sheet position
    val scrimVisible = snap == SheetSnap.FULL || isDragging
    if (scrimVisible) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .graphicsLayer {
            val currentOff = if (isDragging) dragOffsetPx else animatedOffsetPx.value
            val progress =
              if (halfOffsetPx > 0f) (1f - (currentOff / halfOffsetPx)).coerceIn(0f, 1f)
              else 0f
            alpha = progress * 0.36f
          }
          .background(Color.Black)
          .then(
            if (snap == SheetSnap.FULL && !isDragging) {
              Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { snap = SheetSnap.HALF },
              )
            } else {
              Modifier
            },
          ),
      )
    }

    // Fixed-height Surface moved purely via GPU translationY (no height relayout or shadow thrash)
    val sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val sheetBottomPad = with(density) { targetOffsetPx.toDp() }
    Surface(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .height(fullDp)
        .graphicsLayer {
          translationY = if (isDragging) dragOffsetPx else animatedOffsetPx.value
        }
        .testTag("floating_inspector_panel"),
      shape = sheetShape,
      color = colorScheme.surface,
      border = BorderStroke(dimens.borderThin, colorScheme.outlineVariant),
      shadowElevation = 10.dp,
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(bottom = sheetBottomPad)
          .windowInsetsPadding(bottomSafeWindowInsets()),
      ) {
        // Visual grab handle pill (active primary tint while dragging)
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier = Modifier
              .width(dimens.dragHandlePillWidth)
              .height(dimens.dragHandlePillHeight)
              .background(
                if (isDragging) colorScheme.primary else colorScheme.outlineVariant,
                RoundedCornerShape(dimens.radiusPill),
              ),
          )
        }

        if (snap == SheetSnap.PEEK && !isDragging) {
          // Peek summary row (§6.2)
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

    // Stationary 48dp touch hit-target anchored at the sheet's committed top edge (zero jitter)
    val sheetBaseTopPx = (maxHeightPx - fullPx + targetOffsetPx).roundToInt()
    val grabTouchHalfPx = with(density) { 10.dp.roundToPx() }
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(48.dp)
        .offset { IntOffset(0, (sheetBaseTopPx - grabTouchHalfPx).coerceAtLeast(0)) }
        .clickable(role = Role.Button) {
          snap =
            when (snap) {
              SheetSnap.PEEK -> SheetSnap.HALF
              SheetSnap.HALF -> SheetSnap.FULL
              SheetSnap.FULL -> SheetSnap.HALF
            }
          if (snap == SheetSnap.PEEK) onMinimize() else onExpand()
        }
        .pointerInput(maxOffsetPx, halfOffsetPx, targetOffsetPx) {
          val velocityTracker = VelocityTracker()
          detectVerticalDragGestures(
            onDragStart = {
              velocityTracker.resetTracking()
              dragOffsetPx = animatedOffsetPx.value.coerceIn(0f, maxOffsetPx)
              isDragging = true
            },
            onDragCancel = {
              val current = dragOffsetPx
              isDragging = false
              scope.launch { animatedOffsetPx.snapTo(current) }
            },
            onDragEnd = {
              val velocityY = velocityTracker.calculateVelocity().y
              val current = dragOffsetPx
              val nextSnap =
                when {
                  velocityY < -700f -> if (current > halfOffsetPx + 24f) SheetSnap.HALF else SheetSnap.FULL
                  velocityY > 700f -> if (current < halfOffsetPx - 24f) SheetSnap.HALF else SheetSnap.PEEK
                  else -> listOf(
                    SheetSnap.FULL to 0f,
                    SheetSnap.HALF to halfOffsetPx,
                    SheetSnap.PEEK to maxOffsetPx,
                  ).minByOrNull { abs(it.second - current) }?.first ?: SheetSnap.HALF
                }
              scope.launch { animatedOffsetPx.snapTo(current) }
              snap = nextSnap
              isDragging = false
              if (nextSnap == SheetSnap.PEEK) onMinimize() else onExpand()
            },
          ) { change, dragAmount ->
            change.consume()
            velocityTracker.addPosition(change.uptimeMillis, change.position)
            dragOffsetPx = (dragOffsetPx + dragAmount).coerceIn(0f, maxOffsetPx)
          }
        }
        .semantics { contentDescription = dragDesc }
        .testTag("sheet_grab_handle"),
    )
  }
}
