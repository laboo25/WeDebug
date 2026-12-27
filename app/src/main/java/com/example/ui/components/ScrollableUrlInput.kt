package com.example.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LogMonoStyles
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Reusable single-line URL input with browser-standard scrolling behavior:
 * - Free horizontal drag/fling scrolling from start to end of long URLs (focused or unfocused).
 * - Smoothly resets back to start (scheme + host) when focus leaves or URL updates externally.
 * - Subtle left/right edge fades drawn cleanly over content without blocking edge touch drags.
 * - Built-in TextFieldState handle/selection dragging with automatic edge scrolling.
 */
@Composable
fun ScrollableUrlInput(
  value: String,
  placeholder: String,
  containerColor: Color,
  isFocused: Boolean,
  onFocusChange: (Boolean) -> Unit,
  onValueChange: (String) -> Unit,
  onSubmit: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String = "url_input",
) {
  val colorScheme = MaterialTheme.colorScheme
  val textFieldState = rememberTextFieldState(initialText = value)
  val scrollState = rememberScrollState()
  val currentValue by rememberUpdatedState(value)
  val currentIsFocused by rememberUpdatedState(isFocused)
  val currentOnValueChange by rememberUpdatedState(onValueChange)
  val currentOnSubmit by rememberUpdatedState(onSubmit)

  // Propagate user edits from TextFieldState back to ViewModel state.
  LaunchedEffect(textFieldState) {
    snapshotFlow { textFieldState.text.toString() }
      .distinctUntilChanged()
      .collect { newText ->
        if (newText != currentValue) {
          currentOnValueChange(newText)
        }
      }
  }

  // Sync external updates (navigation, redirects, Back/Forward, clear) into TextFieldState.
  LaunchedEffect(value) {
    if (textFieldState.text.toString() != value) {
      textFieldState.edit {
        replace(0, length, value)
        selection = if (currentIsFocused) TextRange(value.length) else TextRange.Zero
      }
      if (!currentIsFocused) {
        scrollState.scrollTo(0)
      }
    }
  }

  // Like mobile browsers, glide back to the start (scheme + host) when focus leaves the bar.
  LaunchedEffect(isFocused) {
    if (!isFocused) {
      if (textFieldState.selection != TextRange.Zero) {
        textFieldState.edit { selection = TextRange.Zero }
      }
      if (scrollState.value > 0) {
        scrollState.animateScrollTo(0)
      }
    }
  }

  Box(
    modifier = modifier.drawWithContent {
      drawContent()
      val fadeWidth = 20.dp.toPx().coerceAtMost(size.width / 3f)
      if (scrollState.canScrollBackward && fadeWidth > 0f) {
        drawRect(
          brush = Brush.horizontalGradient(
            colors = listOf(containerColor, Color.Transparent),
            startX = 0f,
            endX = fadeWidth,
          ),
          topLeft = Offset.Zero,
          size = Size(fadeWidth, size.height),
        )
      }
      if (scrollState.canScrollForward && fadeWidth > 0f) {
        drawRect(
          brush = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, containerColor),
            startX = size.width - fadeWidth,
            endX = size.width,
          ),
          topLeft = Offset(size.width - fadeWidth, 0f),
          size = Size(fadeWidth, size.height),
        )
      }
    },
    contentAlignment = Alignment.CenterStart,
  ) {
    BasicTextField(
      state = textFieldState,
      lineLimits = TextFieldLineLimits.SingleLine,
      scrollState = scrollState,
      textStyle = LogMonoStyles.urlInput.copy(color = colorScheme.onSurface),
      cursorBrush = SolidColor(colorScheme.primary),
      keyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Uri,
        imeAction = ImeAction.Go,
        autoCorrectEnabled = false,
      ),
      onKeyboardAction = {
        val latest = textFieldState.text.toString()
        if (latest != currentValue) {
          currentOnValueChange(latest)
        }
        currentOnSubmit()
      },
      decorator = { innerTextField ->
        Box(
          modifier = Modifier.fillMaxWidth(),
          contentAlignment = Alignment.CenterStart,
        ) {
          if (textFieldState.text.isEmpty()) {
            Text(
              text = placeholder,
              style = LogMonoStyles.urlInput,
              color = colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          innerTextField()
        }
      },
      modifier = Modifier
        .fillMaxWidth()
        .onFocusChanged { onFocusChange(it.isFocused) }
        .testTag(testTag),
    )
  }
}
