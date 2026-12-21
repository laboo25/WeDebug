package com.example.modules.console

import android.webkit.WebView
import org.json.JSONObject
import org.json.JSONTokener

/**
 * Wraps user-entered JavaScript expressions/statements for safe WebView.evaluateJavascript
 * execution and formats primitives, objects, arrays, undefined, and thrown errors cleanly.
 */
object JsReplHelper {
  fun evaluate(
    webView: WebView,
    expression: String,
    onResult: (isError: Boolean, output: String) -> Unit,
  ) {
    val quotedCode = JSONObject.quote(expression)
    val wrapperJs =
      """
      (function() {
        var __wd_code__ = $quotedCode;
        function __wd_fmt__(val) {
          if (val === undefined) return "undefined";
          if (val === null) return "null";
          if (typeof val === "string") return val;
          if (typeof val === "function") return val.toString();
          if (val instanceof Error) return val.name + ": " + val.message;
          try {
            var s = JSON.stringify(val, null, 2);
            return s === undefined ? String(val) : s;
          } catch (e) {
            return String(val);
          }
        }
        try {
          var __wd_res__ = eval(__wd_code__);
          return JSON.stringify({ ok: true, out: __wd_fmt__(__wd_res__) });
        } catch (err) {
          var msg = (err && err.name && err.message) ? (err.name + ": " + err.message) : String(err);
          return JSON.stringify({ ok: false, out: msg });
        }
      })();
      """.trimIndent()

    webView.evaluateJavascript(wrapperJs) { rawResult ->
      val parsed = parseResult(rawResult)
      onResult(parsed.first, parsed.second)
    }
  }

  private fun parseResult(rawResult: String?): Pair<Boolean, String> {
    if (rawResult.isNullOrBlank() || rawResult == "null") return false to "undefined"
    return runCatching {
      val unwrapped = JSONTokener(rawResult).nextValue()
      val jsonString = unwrapped as? String ?: rawResult
      val obj = JSONObject(jsonString)
      val ok = obj.optBoolean("ok", true)
      val out = obj.optString("out", "undefined")
      (!ok) to out
    }.getOrElse {
      false to rawResult
    }
  }
}
