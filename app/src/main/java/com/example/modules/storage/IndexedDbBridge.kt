package com.example.modules.storage

import android.webkit.WebView
import com.example.core.config.AppConfig
import com.example.core.model.IndexedDbDatabaseSnapshot
import com.example.core.model.IndexedDbRecord
import com.example.core.model.IndexedDbStoreSnapshot
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener

/**
 * Inspects, clears stores, and deletes IndexedDB databases inside the active WebView via safe
 * evaluateJavascript calls and a tagged console.debug payload (no addJavascriptInterface).
 */
object IndexedDbBridge {
  fun readAll(webView: WebView, javascriptEnabled: Boolean) {
    if (!javascriptEnabled) return
    val maxRecords = AppConfig.MAX_IDB_RECORDS_PER_STORE
    val prefix = JSONObject.quote(AppConfig.INDEXED_DB_LOG_PREFIX)
    val script =
      """
      (function() {
        var prefix = $prefix;
        function emit(payload) {
          try { console.debug(prefix + JSON.stringify(payload)); } catch (e) {}
        }
        if (!window.indexedDB || typeof indexedDB.databases !== "function") {
          emit({ supported: false, error: "indexedDB.databases() is unavailable in this WebView", dbs: [] });
          return;
        }
        function safeStringify(val) {
          if (val === undefined) return "undefined";
          if (val === null) return "null";
          if (typeof val === "string") return val;
          try {
            return JSON.stringify(val, function(_, v) {
              if (typeof v === "bigint") return v.toString() + "n";
              return v;
            });
          } catch (e) {
            return String(val);
          }
        }
        function readStore(db, storeName) {
          return new Promise(function(resolve) {
            try {
              var tx = db.transaction(storeName, "readonly");
              var store = tx.objectStore(storeName);
              var keyPath = store.keyPath == null ? "" : (Array.isArray(store.keyPath) ? store.keyPath.join(", ") : String(store.keyPath));
              var total = 0;
              var records = [];
              var countReq = store.count();
              countReq.onsuccess = function() { total = countReq.result || 0; };
              var cursorReq = store.openCursor();
              cursorReq.onsuccess = function(ev) {
                var cursor = ev.target.result;
                if (cursor && records.length < $maxRecords) {
                  var rawVal = safeStringify(cursor.value);
                  if (rawVal.length > 2000) rawVal = rawVal.slice(0, 2000) + "…";
                  records.push({ k: safeStringify(cursor.key), v: rawVal });
                  cursor.continue();
                } else {
                  resolve({ name: storeName, keyPath: keyPath, total: total, records: records });
                }
              };
              cursorReq.onerror = function() {
                resolve({ name: storeName, keyPath: keyPath, total: total, records: records });
              };
            } catch (e) {
              resolve({ name: storeName, keyPath: "", total: 0, records: [] });
            }
          });
        }
        function readDb(info) {
          return new Promise(function(resolve) {
            try {
              var openReq = indexedDB.open(info.name);
              openReq.onsuccess = function() {
                var db = openReq.result;
                var storeNames = Array.prototype.slice.call(db.objectStoreNames || []);
                Promise.all(storeNames.map(function(sn) { return readStore(db, sn); }))
                  .then(function(stores) {
                    var version = db.version || info.version || 1;
                    db.close();
                    resolve({ name: info.name, version: version, stores: stores });
                  })
                  .catch(function() {
                    db.close();
                    resolve({ name: info.name, version: info.version || 1, stores: [] });
                  });
              };
              openReq.onerror = function() {
                resolve({ name: info.name, version: info.version || 1, stores: [] });
              };
            } catch (e) {
              resolve({ name: info.name, version: info.version || 1, stores: [] });
            }
          });
        }
        indexedDB.databases()
          .then(function(list) {
            var valid = (list || []).filter(function(item) { return item && item.name; });
            return Promise.all(valid.map(readDb));
          })
          .then(function(dbs) {
            emit({ supported: true, error: "", dbs: dbs });
          })
          .catch(function(err) {
            emit({ supported: true, error: String(err || "Failed to read IndexedDB"), dbs: [] });
          });
      })();
      """.trimIndent()
    webView.evaluateJavascript(script, null)
  }

  fun clearStore(
    webView: WebView,
    dbName: String,
    storeName: String,
    onComplete: () -> Unit,
  ) {
    val dbQuoted = JSONObject.quote(dbName)
    val storeQuoted = JSONObject.quote(storeName)
    val script =
      """
      (function() {
        try {
          var req = indexedDB.open($dbQuoted);
          req.onsuccess = function() {
            var db = req.result;
            try {
              var tx = db.transaction($storeQuoted, "readwrite");
              tx.objectStore($storeQuoted).clear();
              tx.oncomplete = function() { db.close(); };
              tx.onerror = function() { db.close(); };
            } catch (e) { db.close(); }
          };
        } catch (e) {}
      })();
      """.trimIndent()
    webView.evaluateJavascript(script) { onComplete() }
  }

  fun deleteDatabase(
    webView: WebView,
    dbName: String,
    onComplete: () -> Unit,
  ) {
    val dbQuoted = JSONObject.quote(dbName)
    val script = "(function(){ try { indexedDB.deleteDatabase($dbQuoted); } catch(e) {} })();"
    webView.evaluateJavascript(script) { onComplete() }
  }

  data class ParsedResult(
    val supported: Boolean,
    val error: String?,
    val databases: List<IndexedDbDatabaseSnapshot>,
  )

  fun parseMessage(rawMessage: String): ParsedResult? {
    if (!rawMessage.startsWith(AppConfig.INDEXED_DB_LOG_PREFIX)) return null
    val jsonText = rawMessage.removePrefix(AppConfig.INDEXED_DB_LOG_PREFIX)
    return runCatching {
      val root = JSONObject(jsonText)
      val supported = root.optBoolean("supported", true)
      val error = root.optString("error").takeIf { it.isNotBlank() }
      val dbsArray = root.optJSONArray("dbs") ?: JSONArray()
      val dbs =
        buildList {
          for (i in 0 until dbsArray.length()) {
            val dbObj = dbsArray.optJSONObject(i) ?: continue
            val name = dbObj.optString("name")
            if (name.isBlank()) continue
            val version = dbObj.optLong("version", 1L)
            val storesArray = dbObj.optJSONArray("stores") ?: JSONArray()
            val stores =
              buildList {
                for (j in 0 until storesArray.length()) {
                  val sObj = storesArray.optJSONObject(j) ?: continue
                  val storeName = sObj.optString("name")
                  if (storeName.isBlank()) continue
                  val recordsArray = sObj.optJSONArray("records") ?: JSONArray()
                  val records =
                    buildList {
                      for (k in 0 until recordsArray.length()) {
                        val rObj = recordsArray.optJSONObject(k) ?: continue
                        add(IndexedDbRecord(key = rObj.optString("k"), value = rObj.optString("v")))
                      }
                    }
                  add(
                    IndexedDbStoreSnapshot(
                      name = storeName,
                      keyPath = sObj.optString("keyPath"),
                      totalCount = sObj.optInt("total", records.size),
                      records = records,
                    ),
                  )
                }
              }
            add(IndexedDbDatabaseSnapshot(name = name, version = version, stores = stores))
          }
        }.sortedBy { it.name.lowercase() }
      ParsedResult(supported = supported, error = error, databases = dbs)
    }.getOrNull()
  }

  /** Format byte sizes cleanly for Storage headers and rows. */
  fun formatBytes(bytes: Int): String =
    when {
      bytes < 1024 -> "$bytes B"
      bytes < 1024 * 1024 -> String.format(java.util.Locale.US, "%.1f KB", bytes / 1024.0)
      else -> String.format(java.util.Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    }

  /** Pretty-prints valid JSON strings; returns null if input is not a JSON object or array. */
  fun tryPrettyJson(raw: String): String? {
    val trimmed = raw.trim()
    if (!(trimmed.startsWith("{") || trimmed.startsWith("["))) return null
    return runCatching {
      when (val parsed = JSONTokener(trimmed).nextValue()) {
        is JSONObject -> parsed.toString(2)
        is JSONArray -> parsed.toString(2)
        else -> null
      }
    }.getOrNull()
  }
}
