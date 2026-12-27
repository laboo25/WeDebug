package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.R

val Jakarta =
  FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
  )

val JetBrainsMono =
  FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
  )

/**
 * Typography matching WeDebug Design Spec §3:
 * Hero 28/600, Settings 24/600, UI 15/400, Row titles 14.5-15/500, Section labels 13/500.
 */
val AppTypography =
  Typography(
    // Hero title (28px / 600, -0.02em)
    headlineLarge =
      TextStyle(
        fontFamily = Jakarta,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.02).em,
      ),
    // Settings title (24px / 600)
    headlineMedium =
      TextStyle(
        fontFamily = Jakarta,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.015).em,
      ),
    // Sheet / dialog titles
    titleLarge =
      TextStyle(
        fontFamily = Jakarta,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.01).em,
      ),
    // Row titles .nm & menu items (15px / 500)
    titleMedium =
      TextStyle(
        fontFamily = Jakarta,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.005).em,
      ),
    // Compact row / tab titles (14.5px / 500)
    titleSmall =
      TextStyle(
        fontFamily = Jakarta,
        fontWeight = FontWeight.Medium,
        fontSize = 14.5.sp,
        lineHeight = 20.sp,
      ),
    // UI text (15px / 400, line-height 1.5)
    bodyLarge =
      TextStyle(
        fontFamily = Jakarta,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.5.sp,
      ),
    // Helper / muted text (13.5px / 400)
    bodyMedium =
      TextStyle(
        fontFamily = Jakarta,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
      ),
    // Small helper text (12.5px / 400)
    bodySmall =
      TextStyle(
        fontFamily = Jakarta,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 17.sp,
      ),
    // Section labels & tabs (13px / 500)
    labelLarge =
      TextStyle(
        fontFamily = Jakarta,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
      ),
    // Filters & compact actions (12.5px / 500)
    labelMedium =
      TextStyle(
        fontFamily = Jakarta,
        fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp,
        lineHeight = 16.sp,
      ),
    // Tiny meta labels (11px / 500)
    labelSmall =
      TextStyle(
        fontFamily = Jakarta,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
      ),
  )

/** Monospace styles for addresses, inputs, logs, versions, and counts (11–15px). */
@Immutable
data class MonoStyles(
  val url: TextStyle,
  val address: TextStyle,
  val log: TextStyle,
  val chip: TextStyle,
)

val AppMono =
  MonoStyles(
    url =
      TextStyle(
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        letterSpacing = (-0.01).em,
      ),
    address =
      TextStyle(
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
      ),
    log =
      TextStyle(
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
      ),
    chip =
      TextStyle(
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 14.sp,
      ),
  )

/** Centralized monospace text styles for URLs, console output, timestamps, and counts. */
object LogMonoStyles {
  val urlInput = AppMono.url

  val logMessage = AppMono.log

  val logDetail =
    TextStyle(
      fontFamily = JetBrainsMono,
      fontWeight = FontWeight.Normal,
      fontSize = 12.5.sp,
      lineHeight = 19.sp,
    )

  val logMeta =
    TextStyle(
      fontFamily = JetBrainsMono,
      fontWeight = FontWeight.Normal,
      fontSize = 11.sp,
      lineHeight = 14.sp,
    )

  val badge =
    TextStyle(
      fontFamily = JetBrainsMono,
      fontWeight = FontWeight.Medium,
      fontSize = 11.sp,
      lineHeight = 13.sp,
    )
}
