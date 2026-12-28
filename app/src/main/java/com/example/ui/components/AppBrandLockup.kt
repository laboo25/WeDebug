package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.config.AppConfig
import com.example.ui.theme.Jakarta
import com.example.ui.theme.WeDebugTheme
import kotlin.math.min

/**
 * Reusable WeDebug mascot logo rendered directly from the transparent adaptive-icon foreground
 * so the robotic face sits cleanly on any hero gradient without a redundant background box.
 */
@Composable
fun AppBrandIcon(
  size: Dp,
  modifier: Modifier = Modifier,
) {
  val contentDesc = stringResource(R.string.cd_app_logo)

  Box(
    modifier = modifier
      .size(size)
      .testTag("home_brand_icon"),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      painter = painterResource(R.drawable.ic_launcher_foreground),
      contentDescription = contentDesc,
      contentScale = ContentScale.Fit,
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
          // Enlarge past the adaptive-icon safe padding so the robot face sits flush with the wordmark.
          scaleX = 1.38f
          scaleY = 1.38f
        },
    )
  }
}

/**
 * Stylized dual-weight "WeDebug" wordmark with a luminous gradient highlight on "Debug"
 * and a subtle mint beacon dot echoing the app icon's glowing antenna.
 */
@Composable
fun AppBrandWordmark(
  modifier: Modifier = Modifier,
  fontSize: TextUnit = 31.sp,
  dotSize: Dp = 7.dp,
) {
  val hero = WeDebugTheme.hero
  val appName = AppConfig.APP_NAME
  val onHero = hero.onHero
  val wordmarkTint = hero.brandWordmarkTint
  val beacon = hero.brandBeacon

  val debugBrush =
    remember(onHero, wordmarkTint) {
      Brush.verticalGradient(colors = listOf(onHero, wordmarkTint))
    }

  val styledName =
    remember(appName, onHero, debugBrush) {
      val splitIndex = if (appName.startsWith("We") && appName.length > 2) 2 else 0
      buildAnnotatedString {
        if (splitIndex > 0) {
          withStyle(
            SpanStyle(
              color = onHero.copy(alpha = 0.88f),
              fontWeight = FontWeight.Medium,
              letterSpacing = (-0.03).em,
            ),
          ) {
            append(appName.substring(0, splitIndex))
          }
          withStyle(
            SpanStyle(
              brush = debugBrush,
              fontWeight = FontWeight.Bold,
              letterSpacing = (-0.035).em,
            ),
          ) {
            append(appName.substring(splitIndex))
          }
        } else {
          withStyle(
            SpanStyle(
              brush = debugBrush,
              fontWeight = FontWeight.Bold,
              letterSpacing = (-0.03).em,
            ),
          ) {
            append(appName)
          }
        }
      }
    }

  Row(
    modifier = modifier
      .clearAndSetSemantics { contentDescription = appName }
      .testTag("home_brand_wordmark"),
    verticalAlignment = Alignment.Bottom,
  ) {
    Text(
      text = styledName,
      modifier = Modifier.weight(1f, fill = false),
      style = TextStyle(
        fontFamily = Jakarta,
        fontSize = fontSize,
        lineHeight = fontSize * 1.12f,
      ),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    // Glowing antenna-matched dot mark sitting optically on the text baseline
    Box(
      modifier = Modifier
        .padding(start = 3.dp)
        .offset(y = (-6).dp)
        .size(dotSize + 6.dp),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(beacon.copy(alpha = 0.24f), CircleShape),
      )
      Box(
        modifier = Modifier
          .size(dotSize)
          .background(beacon, CircleShape),
      )
    }
  }
}

/**
 * Complete horizontal brand lockup pairing the main launcher icon, stylized wordmark, and tagline.
 */
@Composable
fun AppBrandHeroLockup(
  tagline: String,
  compact: Boolean,
  modifier: Modifier = Modifier,
) {
  val hero = WeDebugTheme.hero
  val iconSize = if (compact) 52.dp else 64.dp
  val wordmarkSize = if (compact) 26.sp else 32.sp
  val dotSize = if (compact) 6.dp else 7.dp
  val taglineSize = if (compact) 13.sp else 14.sp

  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 12.dp),
  ) {
    AppBrandIcon(size = iconSize)
    Column(
      verticalArrangement = Arrangement.spacedBy(if (compact) 1.dp else 3.dp),
      modifier = Modifier.weight(1f),
    ) {
      AppBrandWordmark(
        fontSize = wordmarkSize,
        dotSize = dotSize,
      )
      Text(
        text = tagline,
        style = TextStyle(
          fontFamily = Jakarta,
          fontWeight = FontWeight.Normal,
          fontSize = taglineSize,
          lineHeight = taglineSize * 1.35f,
          letterSpacing = 0.005.em,
        ),
        color = hero.onHero.copy(alpha = 0.84f),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

/**
 * Subtle layered radial glow and faded developer dot-grid painted behind the hero gradient
 * to give the banner crisp depth without adding visual clutter.
 */
fun Modifier.heroAtmosphericBackdrop(
  glowColor: Color,
  gridColor: Color,
): Modifier =
  this.drawBehind {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return@drawBehind

    // Luminous halo behind the left-aligned brand icon
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(gridColor.copy(alpha = 0.14f), Color.Transparent),
        center = Offset(w * 0.16f, h * 0.42f),
        radius = min(w, h * 2.2f) * 0.56f,
      ),
      radius = min(w, h * 2.2f) * 0.56f,
      center = Offset(w * 0.16f, h * 0.42f),
    )

    // Soft cool glow near bottom-right curve
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(glowColor.copy(alpha = 0.16f), Color.Transparent),
        center = Offset(w * 0.90f, h * 0.88f),
        radius = w * 0.45f,
      ),
      radius = w * 0.45f,
      center = Offset(w * 0.90f, h * 0.88f),
    )

    // Subtle dot-matrix grid anchored on the top-right edge (fades smoothly leftward & down)
    val step = 18.dp.toPx()
    val dotRadius = 1.25.dp.toPx()
    val startX = w * 0.48f
    var x = w - step * 0.7f
    while (x >= startX) {
      val xProgress = ((x - startX) / (w - startX)).coerceIn(0f, 1f)
      var y = step * 0.8f
      while (y <= h * 0.82f) {
        val yProgress = (1f - (y / (h * 0.82f))).coerceIn(0f, 1f)
        val alpha = xProgress * yProgress * 0.11f
        if (alpha > 0.008f) {
          drawCircle(
            color = gridColor.copy(alpha = alpha),
            radius = dotRadius,
            center = Offset(x, y),
          )
        }
        y += step
      }
      x -= step
    }
  }
