package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Centralized spacing, corner radius, hairline border, sizing, and touch target constants
 * aligned to the WeDebug Design Spec.
 */
@Immutable
data class AppDimens(
  val spaceXXS: Dp = 2.dp,
  val spaceXS: Dp = 4.dp,
  val spaceSM: Dp = 8.dp,
  val spaceMD: Dp = 12.dp,
  val spaceLG: Dp = 18.dp,
  val spaceXL: Dp = 24.dp,
  val spaceXXL: Dp = 32.dp,

  val radiusSM: Dp = 10.dp,
  val radiusMD: Dp = 13.dp,
  val radiusLG: Dp = 20.dp,
  val radiusXL: Dp = 22.dp,
  val radiusHeroBottom: Dp = 32.dp,
  val radiusPill: Dp = 999.dp,

  val minTouchTarget: Dp = 48.dp,
  val iconSM: Dp = 16.dp,
  val iconMD: Dp = 20.dp,
  val iconLG: Dp = 24.dp,
  val iconTileSize: Dp = 42.dp,
  val sandboxIconTileSize: Dp = 50.dp,

  val borderThin: Dp = 1.dp,
  val logAccentBarWidth: Dp = 3.dp,
  val dragHandleThickness: Dp = 18.dp,
  val dragHandlePillWidth: Dp = 42.dp,
  val dragHandlePillHeight: Dp = 4.dp,
  val heroBannerHeight: Dp = 152.dp,
  val addressBarHeight: Dp = 52.dp,
  val progressBarHeight: Dp = 2.dp,
  val maxContentWidth: Dp = 760.dp,
  val statusDotSize: Dp = 6.dp,
)

val DefaultAppDimens = AppDimens()
