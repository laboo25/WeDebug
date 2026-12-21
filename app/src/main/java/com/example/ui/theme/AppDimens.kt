package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Centralized spacing, corner radius, hairline border, sizing, and touch target constants
 * tuned for crisp, compact mobile ergonomics while keeping 48.dp interactive touch targets.
 */
@Immutable
data class AppDimens(
  val spaceXXS: Dp = 2.dp,
  val spaceXS: Dp = 4.dp,
  val spaceSM: Dp = 8.dp,
  val spaceMD: Dp = 12.dp,
  val spaceLG: Dp = 16.dp,
  val spaceXL: Dp = 18.dp,
  val spaceXXL: Dp = 28.dp,

  val radiusSM: Dp = 9.dp,
  val radiusMD: Dp = 12.dp,
  val radiusLG: Dp = 18.dp,
  val radiusXL: Dp = 20.dp,
  val radiusHeroBottom: Dp = 28.dp,
  val radiusPill: Dp = 999.dp,

  val minTouchTarget: Dp = 48.dp,
  val iconSM: Dp = 15.dp,
  val iconMD: Dp = 18.dp,
  val iconLG: Dp = 21.dp,
  val iconTileSize: Dp = 38.dp,
  val sandboxIconTileSize: Dp = 44.dp,

  val borderThin: Dp = 1.dp,
  val logAccentBarWidth: Dp = 3.dp,
  val dragHandleThickness: Dp = 16.dp,
  val dragHandlePillWidth: Dp = 38.dp,
  val dragHandlePillHeight: Dp = 4.dp,
  val heroBannerHeight: Dp = 140.dp,
  val addressBarHeight: Dp = 44.dp,
  val progressBarHeight: Dp = 2.dp,
  val maxContentWidth: Dp = 760.dp,
  val statusDotSize: Dp = 6.dp,
)

val DefaultAppDimens = AppDimens()
