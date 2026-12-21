package com.example.core.registry

import android.webkit.ConsoleMessage
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.core.model.LogLevel
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogColors

@Immutable
data class LogLevelVisuals(
  val textColor: Color,
  val badgeColor: Color,
  val rowBackground: Color,
)

@Immutable
data class LogLevelMeta(
  val level: LogLevel,
  val shortTag: String,
  val displayName: String,
  val icon: ImageVector,
)

/**
 * Single registry mapping every ConsoleMessage.MessageLevel to domain LogLevel, labels, icons,
 * and semantic colors.
 */
object LogLevelRegistry {
  val orderedLevels: List<LogLevel> =
    listOf(LogLevel.LOG, LogLevel.INFO, LogLevel.WARN, LogLevel.ERROR, LogLevel.DEBUG)

  private val metadataMap: Map<LogLevel, LogLevelMeta> =
    mapOf(
      LogLevel.LOG to LogLevelMeta(LogLevel.LOG, "LOG", "Log", AppIcons.ArrowRightS),
      LogLevel.INFO to LogLevelMeta(LogLevel.INFO, "INF", "Info", AppIcons.Information),
      LogLevel.WARN to LogLevelMeta(LogLevel.WARN, "WRN", "Warn", AppIcons.Alert),
      LogLevel.ERROR to LogLevelMeta(LogLevel.ERROR, "ERR", "Error", AppIcons.ErrorWarning),
      LogLevel.DEBUG to LogLevelMeta(LogLevel.DEBUG, "DBG", "Debug", AppIcons.Bug),
    )

  fun metaFor(level: LogLevel): LogLevelMeta =
    metadataMap[level] ?: LogLevelMeta(LogLevel.LOG, "LOG", "Log", AppIcons.ArrowRightS)

  fun fromWebViewLevel(messageLevel: ConsoleMessage.MessageLevel): LogLevel =
    when (messageLevel) {
      ConsoleMessage.MessageLevel.ERROR -> LogLevel.ERROR
      ConsoleMessage.MessageLevel.WARNING -> LogLevel.WARN
      ConsoleMessage.MessageLevel.DEBUG -> LogLevel.DEBUG
      ConsoleMessage.MessageLevel.TIP -> LogLevel.INFO
      ConsoleMessage.MessageLevel.LOG -> LogLevel.LOG
    }

  fun visualsFor(level: LogLevel, colors: LogColors): LogLevelVisuals =
    when (level) {
      LogLevel.LOG -> LogLevelVisuals(colors.logText, colors.logBadge, colors.logRowBg)
      LogLevel.DEBUG -> LogLevelVisuals(colors.debugText, colors.debugBadge, colors.debugRowBg)
      LogLevel.INFO -> LogLevelVisuals(colors.infoText, colors.infoBadge, colors.infoRowBg)
      LogLevel.WARN -> LogLevelVisuals(colors.warnText, colors.warnBadge, colors.warnRowBg)
      LogLevel.ERROR -> LogLevelVisuals(colors.errorText, colors.errorBadge, colors.errorRowBg)
    }
}
