package com.example.modules.network

import com.example.core.config.AppConfig
import com.example.core.model.NetworkRequestEntry
import com.example.core.model.NetworkRequestType
import org.json.JSONObject
import java.util.Locale

/**
 * Idempotent JavaScript hook that observes fetch() and XMLHttpRequest calls without exposing any
 * native addJavascriptInterface object. Reports structured JSON through console.debug using
 * AppConfig.NETWORK_LOG_PREFIX, intercepted by DebugWebChromeClient.
 */
object NetworkHookScript {
  val script: String =
    """
    (function() {
      if (window.__wedebugNetHooked) return;
      window.__wedebugNetHooked = true;
      var PREFIX = ${JSONObject.quote(AppConfig.NETWORK_LOG_PREFIX)};
      function emit(payload) {
        try { console.debug(PREFIX + JSON.stringify(payload)); } catch (e) {}
      }
      function nowMs() {
        return (window.performance && performance.now) ? performance.now() : Date.now();
      }
      if (typeof window.fetch === 'function') {
        var origFetch = window.fetch;
        window.fetch = function(input, init) {
          var start = nowMs();
          var method = 'GET';
          var url = '';
          try {
            if (typeof input === 'string') { url = input; }
            else if (input && input.url) { url = input.url; }
            if (init && init.method) { method = String(init.method); }
            else if (input && input.method) { method = String(input.method); }
          } catch (e) {}
          return origFetch.apply(this, arguments).then(function(res) {
            var dur = Math.max(0, Math.round(nowMs() - start));
            var cType = '';
            var size = null;
            try {
              cType = res.headers.get('content-type') || '';
              var cl = res.headers.get('content-length');
              if (cl && !isNaN(Number(cl))) size = Number(cl);
            } catch (e) {}
            emit({
              t: 'FETCH',
              m: method.toUpperCase(),
              u: res.url || url,
              s: res.status,
              st: res.statusText || '',
              d: dur,
              ct: cType,
              sz: size,
              err: ''
            });
            return res;
          }, function(err) {
            var dur = Math.max(0, Math.round(nowMs() - start));
            emit({
              t: 'FETCH',
              m: method.toUpperCase(),
              u: url,
              s: 0,
              st: '',
              d: dur,
              ct: '',
              sz: null,
              err: (err && err.message) ? String(err.message) : String(err || 'Network error')
            });
            throw err;
          });
        };
      }
      if (window.XMLHttpRequest) {
        var OrigOpen = XMLHttpRequest.prototype.open;
        var OrigSend = XMLHttpRequest.prototype.send;
        XMLHttpRequest.prototype.open = function(method, url) {
          this.__wdMethod = method ? String(method).toUpperCase() : 'GET';
          this.__wdUrl = url ? String(url) : '';
          return OrigOpen.apply(this, arguments);
        };
        XMLHttpRequest.prototype.send = function() {
          var xhr = this;
          var start = nowMs();
          var done = false;
          function report(errMsg) {
            if (done) return;
            done = true;
            var dur = Math.max(0, Math.round(nowMs() - start));
            var cType = '';
            try { cType = xhr.getResponseHeader('content-type') || ''; } catch (e) {}
            var sz = null;
            try {
              var cl = xhr.getResponseHeader('content-length');
              if (cl && !isNaN(Number(cl))) sz = Number(cl);
              else if (xhr.responseText) sz = xhr.responseText.length;
            } catch (e) {}
            emit({
              t: 'XHR',
              m: xhr.__wdMethod || 'GET',
              u: xhr.responseURL || xhr.__wdUrl || '',
              s: xhr.status || 0,
              st: xhr.statusText || '',
              d: dur,
              ct: cType,
              sz: sz,
              err: errMsg || ''
            });
          }
          xhr.addEventListener('load', function() { report(''); });
          xhr.addEventListener('error', function() { report('XHR network error'); });
          xhr.addEventListener('timeout', function() { report('XHR timeout'); });
          xhr.addEventListener('abort', function() { report('XHR aborted'); });
          return OrigSend.apply(this, arguments);
        };
      }
    })();
    """.trimIndent()

  fun parseMessage(rawMessage: String): NetworkRequestEntry? {
    if (!rawMessage.startsWith(AppConfig.NETWORK_LOG_PREFIX)) return null
    val jsonPart = rawMessage.removePrefix(AppConfig.NETWORK_LOG_PREFIX)
    return runCatching {
      val obj = JSONObject(jsonPart)
      val type =
        when (obj.optString("t").uppercase()) {
          "XHR" -> NetworkRequestType.XHR
          "RESOURCE" -> NetworkRequestType.RESOURCE
          else -> NetworkRequestType.FETCH
        }
      val statusVal = if (obj.isNull("s")) null else obj.optInt("s")
      val sizeVal = if (obj.isNull("sz")) null else obj.optLong("sz").takeIf { it >= 0 }
      NetworkRequestEntry(
        id = 0L,
        url = obj.optString("u"),
        method = obj.optString("m", "GET").uppercase(),
        type = type,
        statusCode = statusVal,
        statusText = obj.optString("st"),
        durationMs = obj.optLong("d", 0L).coerceAtLeast(0L),
        contentType = obj.optString("ct"),
        sizeBytes = sizeVal,
        errorMessage = obj.optString("err"),
        timestampMillis = System.currentTimeMillis(),
      )
    }.getOrNull()
  }

  fun formatSummary(entry: NetworkRequestEntry): String =
    buildString {
      append("[${entry.type.badge}] ${entry.method} ${entry.displayStatus}")
      if (entry.durationMs > 0) append(" (${entry.durationMs}ms)")
      append(" ${entry.url}")
      if (entry.errorMessage.isNotBlank()) append("\nError: ${entry.errorMessage}")
    }

  fun formatSize(bytes: Long?): String {
    if (bytes == null || bytes < 0) return "—"
    return when {
      bytes < 1024 -> "$bytes B"
      bytes < 1024 * 1024 -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
      else -> String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
    }
  }
}
