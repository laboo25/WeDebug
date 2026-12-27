package com.example.modules.storage

import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebView
import com.example.core.config.AppConfig
import com.example.core.model.IndexedDbDatabaseSnapshot
import com.example.core.model.StorageItem
import com.example.core.model.StorageSnapshot
import com.example.core.model.StorageType
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener

/**
 * Safely reads and mutates localStorage, sessionStorage (via escaped evaluateJavascript), and
 * Cookies (via Android CookieManager for reliable read/write including HttpOnly cookies).
 */
object StorageBridge {
  fun readSnapshot(
    webView: WebView,
    activeUrl: String,
    javascriptEnabled: Boolean,
    onResult: (StorageSnapshot) -> Unit,
  ) {
    val resolvedUrl = resolveCookieUrl(webView.url ?: activeUrl)
    val cookies = readCookies(resolvedUrl)

    if (!javascriptEnabled) {
      onResult(
        StorageSnapshot(
          cookies = cookies,
          isLoading = false,
          errorMessage = "JavaScript is disabled",
        ),
      )
      return
    }

    val readJs =
      """
      (function() {
        function dump(store) {
          var out = [];
          try {
            for (var i = 0; i < store.length; i++) {
              var k = store.key(i);
              if (k !== null) out.push({ k: k, v: String(store.getItem(k) || "") });
            }
          } catch (e) {}
          return out;
        }
        return JSON.stringify({
          local: dump(window.localStorage),
          session: dump(window.sessionStorage)
        });
      })();
      """.trimIndent()

    webView.evaluateJavascript(readJs) { rawResult ->
      val parsed = parseStorageJson(rawResult)
      onResult(
        StorageSnapshot(
          localStorage = parsed.first.sortedBy { it.key.lowercase() },
          sessionStorage = parsed.second.sortedBy { it.key.lowercase() },
          cookies = cookies.sortedBy { it.key.lowercase() },
          isLoading = false,
        ),
      )
    }
    IndexedDbBridge.readAll(webView, javascriptEnabled)
  }

  fun setItem(
    webView: WebView,
    activeUrl: String,
    type: StorageType,
    originalKey: String?,
    key: String,
    value: String,
    onComplete: () -> Unit,
  ) {
    when (type) {
      StorageType.COOKIES -> {
        val url = resolveCookieUrl(webView.url ?: activeUrl)
        val manager = CookieManager.getInstance()
        manager.setAcceptCookie(true)
        if (originalKey != null && originalKey != key) {
          expireCookie(manager, url, originalKey)
        }
        val safeKey = sanitizeCookieToken(key)
        val safeValue = sanitizeCookieToken(value)
        if (safeKey.isEmpty()) {
          onComplete()
          return
        }
        manager.setCookie(url, "$safeKey=$safeValue; Path=/")
        manager.flush()
        onComplete()
      }
      StorageType.LOCAL_STORAGE, StorageType.SESSION_STORAGE -> {
        val target = if (type == StorageType.LOCAL_STORAGE) "window.localStorage" else "window.sessionStorage"
        val removeOld =
          if (originalKey != null && originalKey != key) {
            "$target.removeItem(${JSONObject.quote(originalKey)});"
          } else {
            ""
          }
        val js =
          "(function(){ try { $removeOld $target.setItem(${JSONObject.quote(key)}, ${JSONObject.quote(value)}); return 'ok'; } catch(e) { return String(e); } })();"
        webView.evaluateJavascript(js) { onComplete() }
      }
      StorageType.INDEXED_DB -> onComplete()
    }
  }

  fun removeItem(
    webView: WebView,
    activeUrl: String,
    type: StorageType,
    key: String,
    onComplete: () -> Unit,
  ) {
    when (type) {
      StorageType.COOKIES -> {
        val url = resolveCookieUrl(webView.url ?: activeUrl)
        val manager = CookieManager.getInstance()
        expireCookie(manager, url, key)
        manager.flush()
        onComplete()
      }
      StorageType.LOCAL_STORAGE, StorageType.SESSION_STORAGE -> {
        val target = if (type == StorageType.LOCAL_STORAGE) "window.localStorage" else "window.sessionStorage"
        val js = "(function(){ try { $target.removeItem(${JSONObject.quote(key)}); } catch(e) {} })();"
        webView.evaluateJavascript(js) { onComplete() }
      }
      StorageType.INDEXED_DB -> IndexedDbBridge.deleteDatabase(webView, key, onComplete)
    }
  }

  fun clearType(
    webView: WebView,
    activeUrl: String,
    type: StorageType,
    onComplete: () -> Unit,
  ) {
    when (type) {
      StorageType.COOKIES -> {
        val url = resolveCookieUrl(webView.url ?: activeUrl)
        val manager = CookieManager.getInstance()
        val existing = readCookies(url)
        existing.forEach { expireCookie(manager, url, it.key) }
        manager.flush()
        onComplete()
      }
      StorageType.LOCAL_STORAGE, StorageType.SESSION_STORAGE -> {
        val target = if (type == StorageType.LOCAL_STORAGE) "window.localStorage" else "window.sessionStorage"
        webView.evaluateJavascript("(function(){ try { $target.clear(); } catch(e) {} })();") {
          onComplete()
        }
      }
      StorageType.INDEXED_DB -> onComplete()
    }
  }

  /** Serializes the active storage tab as pretty-printed JSON for clipboard export. */
  fun exportAsJson(type: StorageType, snapshot: StorageSnapshot): String =
    when (type) {
      StorageType.INDEXED_DB -> exportIndexedDbJson(snapshot.indexedDbs)
      else -> {
        val obj = JSONObject()
        snapshot.itemsFor(type).forEach { obj.put(it.key, it.value) }
        obj.toString(2)
      }
    }

  private fun exportIndexedDbJson(dbs: List<IndexedDbDatabaseSnapshot>): String {
    val root = JSONObject()
    dbs.forEach { db ->
      val dbObj = JSONObject()
      db.stores.forEach { store ->
        val arr = JSONArray()
        store.records.forEach { rec ->
          arr.put(JSONObject().put("key", rec.key).put("value", rec.value))
        }
        dbObj.put(store.name, arr)
      }
      root.put(db.name, dbObj)
    }
    return root.toString(2)
  }

  private fun resolveCookieUrl(url: String): String =
    when {
      url.startsWith(AppConfig.SANDBOX_URL) -> AppConfig.SANDBOX_BASE_URL
      url.startsWith(AppConfig.LOCAL_CODE_URL) -> AppConfig.LOCAL_CODE_BASE_URL
      else -> url
    }

  private fun readCookies(url: String): List<StorageItem> {
    if (url.isBlank()) return emptyList()
    val rawCookieHeader = CookieManager.getInstance().getCookie(url).orEmpty()
    if (rawCookieHeader.isBlank()) return emptyList()
    return rawCookieHeader
      .split(";")
      .mapNotNull { part ->
        val trimmed = part.trim()
        val idx = trimmed.indexOf('=')
        if (idx <= 0) return@mapNotNull null
        StorageItem(
          key = trimmed.substring(0, idx).trim(),
          value = trimmed.substring(idx + 1).trim(),
        )
      }
  }

  private fun sanitizeCookieToken(raw: String): String =
    raw.replace(";", "").replace("\r", "").replace("\n", "").trim()

  private fun expireCookie(manager: CookieManager, url: String, key: String) {
    val safeKey = sanitizeCookieToken(key)
    if (safeKey.isEmpty()) return
    val host = runCatching { Uri.parse(url).host.orEmpty() }.getOrDefault("")
    manager.setCookie(url, "$safeKey=; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT; Path=/")
    if (host.isNotBlank()) {
      manager.setCookie(
        url,
        "$safeKey=; Domain=$host; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT; Path=/",
      )
      manager.setCookie(
        url,
        "$safeKey=; Domain=.$host; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT; Path=/",
      )
    }
  }

  private fun parseStorageJson(rawResult: String?): Pair<List<StorageItem>, List<StorageItem>> {
    if (rawResult.isNullOrBlank() || rawResult == "null") return emptyList<StorageItem>() to emptyList()
    return runCatching {
      val unwrapped = JSONTokener(rawResult).nextValue()
      val jsonString = unwrapped as? String ?: rawResult
      val root = JSONObject(jsonString)
      val local = parseArray(root.optJSONArray("local"))
      val session = parseArray(root.optJSONArray("session"))
      local to session
    }.getOrDefault(emptyList<StorageItem>() to emptyList())
  }

  private fun parseArray(array: JSONArray?): List<StorageItem> {
    if (array == null) return emptyList()
    return buildList {
      for (i in 0 until array.length()) {
        val obj = array.optJSONObject(i) ?: continue
        val key = obj.optString("k")
        if (key.isNotEmpty()) {
          add(StorageItem(key = key, value = obj.optString("v")))
        }
      }
    }
  }
}
