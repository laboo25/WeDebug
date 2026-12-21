package com.example.modules.presets

import android.app.Activity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.R
import com.example.core.config.AppConfig
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.WeDebugTheme
import com.example.ui.theme.topBarWindowInsets

/**
 * Edge-to-edge Home hero banner with the WeDebug Design Spec gradient, top-right radial glow,
 * decorative concentric translucent rings, white wordmark, and frosted version chip.
 */
@Composable
fun HomeHeroHeader(
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val hero = WeDebugTheme.hero
  val isDarkTheme = WeDebugTheme.palette.isDark
  val view = LocalView.current

  // Keep status bar icons crisp white over the rich hero gradient, then restore on exit.
  if (!view.isInEditMode) {
    DisposableEffect(view, isDarkTheme) {
      val window = (view.context as? Activity)?.window
      val controller = window?.let { WindowCompat.getInsetsController(it, view) }
      controller?.isAppearanceLightStatusBars = false
      onDispose {
        controller?.isAppearanceLightStatusBars = !isDarkTheme
      }
    }
  }

  val heroShape =
    RoundedCornerShape(
      bottomStart = dimens.radiusHeroBottom,
      bottomEnd = dimens.radiusHeroBottom,
    )

  Box(
    modifier = modifier
      .fillMaxWidth()
      .clip(heroShape)
      .background(
        Brush.linearGradient(
          colors = listOf(hero.gradStart, hero.gradEnd),
          start = Offset.Zero,
          end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        ),
      ),
    contentAlignment = Alignment.TopCenter,
  ) {
    // Top-right radial glow and decorative concentric translucent rings
    Canvas(modifier = Modifier.matchParentSize()) {
      val glowCenter = Offset(x = size.width * 0.96f, y = size.height * 0.04f)
      val glowRadius = maxOf(size.width, size.height) * 0.95f
      drawRect(
        brush = Brush.radialGradient(
          colors = listOf(hero.gradGlow.copy(alpha = 0.72f), Color.Transparent),
          center = glowCenter,
          radius = glowRadius,
        ),
      )

      val ringCenter = Offset(x = size.width - 28.dp.toPx(), y = 26.dp.toPx())
      val baseRadius = 95.dp.toPx()
      drawCircle(
        color = hero.heroRingStroke,
        radius = baseRadius,
        center = ringCenter,
        style = Stroke(width = 1.dp.toPx()),
      )
      drawCircle(
        color = hero.heroRingStroke.copy(alpha = 0.14f),
        radius = baseRadius + 28.dp.toPx(),
        center = ringCenter,
        style = Stroke(width = 1.dp.toPx()),
      )
      drawCircle(
        color = hero.heroRingStroke.copy(alpha = 0.08f),
        radius = baseRadius + 56.dp.toPx(),
        center = ringCenter,
        style = Stroke(width = 1.dp.toPx()),
      )
    }

    Column(
      modifier = Modifier
        .windowInsetsPadding(topBarWindowInsets())
        .widthIn(max = dimens.maxContentWidth)
        .fillMaxWidth()
        .padding(
          start = 22.dp,
          end = 22.dp,
          top = 28.dp,
          bottom = 68.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(dimens.spaceSM),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceMD),
      ) {
        Text(
          text = AppConfig.APP_NAME,
          style = MaterialTheme.typography.headlineLarge,
          color = hero.onHero,
        )
        Surface(
          shape = RoundedCornerShape(dimens.radiusPill),
          color = hero.heroChipBg,
        ) {
          Text(
            text = AppConfig.APP_TAG,
            style = WeDebugTheme.mono.chip,
            color = hero.onHero,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
      Text(
        text = stringResource(R.string.app_tagline),
        style = MaterialTheme.typography.bodyMedium,
        color = hero.onHero.copy(alpha = 0.88f),
      )
    }
  }
}
