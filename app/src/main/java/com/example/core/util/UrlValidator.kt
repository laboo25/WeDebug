package com.example.core.util

import android.net.Uri
import com.example.core.config.AppConfig
import com.example.core.model.UrlSecurityType

object UrlValidator {
  private val ipRegex = Regex("^\\d{1,3}(\\.\\d{1,3}){3}(:\\d+)?(/.*)?$")
  private val localPrefixRegex = Regex("^(localhost|127\\.0\\.0\\.1|10\\.0\\.2\\.2|10\\.0\\.3\\.2|0\\.0\\.0\\.0)(:\\d+)?(/.*)?$", RegexOption.IGNORE_CASE)
  private val barePortRegex = Regex("^:\\d{2,5}(/.*)?$")

  /**
   * Normalizes user input into a valid http/https URL or returns null if invalid.
   * Supports shortcuts like ":3000", "localhost:5173", "10.0.2.2:8080", "192.168.1.5:3000",
   * and bare domains like "example.com".
   */
  fun normalizeOrNull(rawInput: String): String? {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() }) return null

    if (trimmed.equals(AppConfig.SANDBOX_URL, ignoreCase = true)) {
      return AppConfig.SANDBOX_URL
    }
    if (trimmed.equals(AppConfig.LOCAL_CODE_URL, ignoreCase = true)) {
      return AppConfig.LOCAL_CODE_URL
    }

    val candidate =
      when {
        barePortRegex.matches(trimmed) -> "${AppConfig.DEFAULT_LOCAL_SCHEME}10.0.2.2$trimmed"
        trimmed.startsWith("http://", ignoreCase = true) ||
          trimmed.startsWith("https://", ignoreCase = true) -> trimmed
        localPrefixRegex.matches(trimmed) || ipRegex.matches(trimmed) ->
          "${AppConfig.DEFAULT_LOCAL_SCHEME}$trimmed"
        trimmed.contains("://") -> return null
        trimmed.contains(".") -> "${AppConfig.DEFAULT_WEB_SCHEME}$trimmed"
        else -> return null
      }

    val uri = Uri.parse(candidate)
    val scheme = uri.scheme?.lowercase() ?: return null
    val host = uri.host?.lowercase() ?: return null

    if (scheme !in AppConfig.ALLOWED_SCHEMES || host.isBlank()) return null
    if (uri.port > 65535 || (uri.port != -1 && uri.port <= 0)) return null
    return uri.toString()
  }

  fun isLocalUrl(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    if (url == AppConfig.SANDBOX_URL || url == AppConfig.LOCAL_CODE_URL) return true
    val host = Uri.parse(url).host?.lowercase() ?: return false
    return host in AppConfig.LOCAL_HOSTS ||
      host.startsWith("192.168.") ||
      host.startsWith("10.") ||
      host.endsWith(".local")
  }

  fun securityType(url: String?): UrlSecurityType {
    if (url.isNullOrBlank()) return UrlSecurityType.LOCAL_DEV
    if (url == AppConfig.SANDBOX_URL || url == AppConfig.LOCAL_CODE_URL) return UrlSecurityType.SANDBOX
    if (isLocalUrl(url)) return UrlSecurityType.LOCAL_DEV
    return if (url.startsWith("https://", ignoreCase = true)) {
      UrlSecurityType.SECURE_HTTPS
    } else {
      UrlSecurityType.INSECURE_HTTP
    }
  }

  fun compactDisplay(url: String): String {
    if (url == AppConfig.SANDBOX_URL) return "sandbox://console"
    if (url == AppConfig.LOCAL_CODE_URL) return AppConfig.LOCAL_CODE_DISPLAY
    return url
      .replaceFirst(Regex("^https?://", RegexOption.IGNORE_CASE), "")
      .removeSuffix("/")
  }

  fun isAllowedNavigationScheme(uri: Uri?): Boolean {
    val scheme = uri?.scheme?.lowercase() ?: return false
    return scheme in AppConfig.ALLOWED_SCHEMES
  }
}
