package com.example.ui.theme

import androidx.compose.ui.graphics.vector.PathBuilder

/**
 * Lightweight SVG path parser for exact Remix Icon path strings (supports M/m, L/l, H/h, V/v, C/c, Z/z).
 * Runs once per lazy icon initialization.
 */
internal fun PathBuilder.parseSvgPath(pathData: String) {
  val tokens = ArrayList<String>(64)
  var i = 0
  val len = pathData.length
  while (i < len) {
    val ch = pathData[i]
    when {
      ch.isWhitespace() || ch == ',' -> i++
      ch.isLetter() -> {
        tokens.add(ch.toString())
        i++
      }
      else -> {
        val start = i
        if (ch == '-' || ch == '+') i++
        var seenDot = false
        while (i < len) {
          val c = pathData[i]
          when {
            c.isDigit() -> i++
            c == '.' && !seenDot -> {
              seenDot = true
              i++
            }
            (c == 'e' || c == 'E') -> {
              i++
              if (i < len && (pathData[i] == '+' || pathData[i] == '-')) i++
            }
            else -> break
          }
        }
        tokens.add(pathData.substring(start, i))
      }
    }
  }

  var idx = 0
  var cmd = ' '
  fun nextFloat(): Float = tokens[idx++].toFloat()

  while (idx < tokens.size) {
    val token = tokens[idx]
    if (token.length == 1 && token[0].isLetter()) {
      cmd = token[0]
      idx++
    }
    when (cmd) {
      'M' -> {
        moveTo(nextFloat(), nextFloat())
        cmd = 'L'
      }
      'm' -> {
        moveToRelative(nextFloat(), nextFloat())
        cmd = 'l'
      }
      'L' -> lineTo(nextFloat(), nextFloat())
      'l' -> lineToRelative(nextFloat(), nextFloat())
      'H' -> horizontalLineTo(nextFloat())
      'h' -> horizontalLineToRelative(nextFloat())
      'V' -> verticalLineTo(nextFloat())
      'v' -> verticalLineToRelative(nextFloat())
      'C' -> curveTo(nextFloat(), nextFloat(), nextFloat(), nextFloat(), nextFloat(), nextFloat())
      'c' ->
        curveToRelative(
          nextFloat(),
          nextFloat(),
          nextFloat(),
          nextFloat(),
          nextFloat(),
          nextFloat(),
        )
      'Z', 'z' -> close()
      else -> break
    }
  }
}
