package com.example.core.model

import androidx.compose.runtime.Immutable

enum class NetworkRequestType(val badge: String) {
  FETCH("FETCH"),
  XHR("XHR"),
  RESOURCE("RES"),
}

enum class NetworkFilter(val label: String) {
  ALL("All"),
  FETCH("Fetch"),
  XHR("XHR"),
  ERRORS("Errors"),
  OK("2xx"),
}

@Immutable
data class NetworkRequestEntry(
  val id: Long,
  val url: String,
  val method: String,
  val type: NetworkRequestType,
  val statusCode: Int?,
  val statusText: String,
  val durationMs: Long,
  val contentType: String = "",
  val sizeBytes: Long? = null,
  val errorMessage: String = "",
  val timestampMillis: Long,
) {
  val isFailed: Boolean
    get() = errorMessage.isNotBlank() || (statusCode != null && statusCode >= 400) || statusCode == 0

  val isSuccess: Boolean
    get() = statusCode != null && statusCode in 200..299 && errorMessage.isBlank()

  val displayStatus: String
    get() =
      when {
        statusCode != null && statusCode > 0 -> statusCode.toString()
        errorMessage.isNotBlank() -> "ERR"
        else -> "—"
      }

  val shortPath: String
    get() {
      val noQuery = url.substringBefore("?")
      val path =
        if (noQuery.contains("://")) {
          val afterScheme = noQuery.substringAfter("://")
          val slashIdx = afterScheme.indexOf('/')
          if (slashIdx >= 0) afterScheme.substring(slashIdx) else "/"
        } else {
          noQuery
        }
      return path.ifBlank { "/" }
    }

  val hostLabel: String
    get() =
      if (url.contains("://")) {
        url.substringAfter("://").substringBefore("/")
      } else {
        ""
      }
}
