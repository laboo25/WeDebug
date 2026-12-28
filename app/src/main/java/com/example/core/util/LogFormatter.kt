package com.example.core.util

import com.example.core.config.AppConfig
import com.example.core.model.ConsoleLogEntry
import com.example.core.registry.LogLevelRegistry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object LogFormatter {
  private val timeFormat =
    object : ThreadLocal<SimpleDateFormat>() {
      override fun initialValue(): SimpleDateFormat =
        SimpleDateFormat(AppConfig.TIMESTAMP_PATTERN, Locale.US)
    }

  fun formatTimestamp(timestampMillis: Long): String =
    timeFormat.get()?.format(Date(timestampMillis)) ?: ""

  fun formatSourceFile(sourceId: String): String {
    if (sourceId.isBlank()) return ""
    val withoutQuery = sourceId.substringBefore("?").substringBefore("#")
    val segment = withoutQuery.substringAfterLast('/')
    return segment.ifBlank { sourceId.take(40) }
  }

  fun formatSourceWithLine(sourceId: String, lineNumber: Int): String {
    val file = formatSourceFile(sourceId)
    return when {
      file.isBlank() && lineNumber > 0 -> "line $lineNumber"
      file.isBlank() -> ""
      lineNumber > 0 -> "$file:$lineNumber"
      else -> file
    }
  }

  fun formatPreview(message: String): String {
    val clean = message.trim()
    return if (clean.length > AppConfig.PREVIEW_MAX_CHARS) {
      clean.take(AppConfig.PREVIEW_MAX_CHARS) + "…"
    } else {
      clean
    }
  }

  fun formatFullEntry(entry: ConsoleLogEntry): String {
    val meta = LogLevelRegistry.metaFor(entry.level)
    val time = formatTimestamp(entry.timestampMillis)
    val source = formatSourceWithLine(entry.sourceId, entry.lineNumber)
    val sourceSuffix = if (source.isNotBlank()) " ($source)" else ""
    return "[$time] [${meta.shortTag}] ${entry.message}$sourceSuffix"
  }

  fun formatBatch(entries: List<ConsoleLogEntry>): String =
    entries.joinToString(separator = AppConfig.EXPORT_SEPARATOR) { formatFullEntry(it) }
}
