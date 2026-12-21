package com.example.core.util

import com.example.core.config.AppConfig

/**
 * Built-in local HTML/JS diagnostic page loaded directly into Android WebView so developers can
 * verify real console.log / info / debug / warn / error capture without running a separate server.
 */
object SandboxHtml {
  fun build(): String {
    val bg = "#F4F7FA"
    val card = "#FFFFFF"
    val border = "#CBD5E1"
    val text = "#0F172A"
    val muted = "#475569"
    val accent = "#0284C7"

    return """
      <!DOCTYPE html>
      <html lang="en">
      <head>
        <meta charset="UTF-8" />
        <meta name="viewport" content="width=device-width, initial-scale=1.0" />
        <meta name="description" content="Built-in local WeDebug WebView diagnostic sandbox for console, network, storage, and viewport testing." />
        <meta property="og:title" content="WeDebug Sandbox" />
        <meta name="theme-color" content="#0284C7" />
        <title>WeDebug Sandbox</title>
        <style>
          * { box-sizing: border-box; font-family: system-ui, "Segoe UI", Roboto, sans-serif; }
          body { margin: 0; padding: 16px; background: $bg; color: $text; }
          .card { background: $card; border: 1px solid $border; border-radius: 14px; padding: 16px; margin-bottom: 12px; }
          h1 { margin: 0 0 6px; font-size: 18px; }
          h2 { margin: 14px 0 8px; font-size: 14px; color: $muted; }
          p { margin: 0 0 12px; font-size: 13px; color: $muted; line-height: 1.45; }
          .grid { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; }
          @media (min-width: 700px) { .grid { grid-template-columns: repeat(3, 1fr); } }
          @media (min-width: 1024px) { .grid { grid-template-columns: repeat(4, 1fr); } }
          button {
            appearance: none; border: 1px solid $border; border-radius: 10px;
            padding: 12px 10px; font-size: 13px; font-weight: 600; cursor: pointer;
            background: $card; color: $text; transition: transform 0.08s ease;
          }
          button:active { transform: scale(0.97); }
          .log { border-color: #64748B; }
          .info { border-color: $accent; color: $accent; }
          .warn { border-color: #F59E0B; color: #F59E0B; }
          .error { border-color: #EF4444; color: #EF4444; }
          .debug { border-color: #8B5CF6; color: #8B5CF6; }
          .full { grid-column: span 2; }
          .badge { display: inline-block; font-size: 11px; padding: 2px 8px; border-radius: 99px; border: 1px solid $accent; color: $accent; margin-bottom: 8px; }
        </style>
      </head>
      <body>
        <div class="card">
          <div class="badge">${AppConfig.APP_NAME} ${AppConfig.APP_TAG}</div>
          <h1>WebView Console Sandbox</h1>
          <p>Tap any button below to emit a real JavaScript console event from this WebView and inspect it live in the Console panel.</p>
          <h2>Diagnostic Actions</h2>
          <div class="grid">
            <button class="log" onclick="emitLog()">console.log()</button>
            <button class="info" onclick="emitInfo()">console.info()</button>
            <button class="warn" onclick="emitWarn()">console.warn()</button>
            <button class="error" onclick="emitError()">console.error()</button>
            <button class="debug" onclick="emitDebug()">console.debug()</button>
            <button class="log" onclick="emitJson()">Log JSON Object</button>
            <button class="error full" onclick="emitException()">Throw Uncaught Error</button>
            <button class="info full" onclick="seedStorage()">Seed Demo Storage, Cookie &amp; IndexedDB</button>
            <button class="warn full" onclick="testNetwork()">Test Fetch / XHR / Failed Request</button>
          </div>
        </div>
        <script>
          let counter = 1;
          function emitLog() {
            console.log("Log #" + (counter++) + ": Hello from Android WebView!");
          }
          function emitInfo() {
            console.info("Viewport: " + window.innerWidth + "x" + window.innerHeight + " DPR=" + window.devicePixelRatio);
          }
          function emitWarn() {
            console.warn("Deprecated API call simulated at " + new Date().toLocaleTimeString());
          }
          function emitError() {
            console.error("Failed to fetch /api/demo — HTTP 500 Internal Server Error");
          }
          function emitDebug() {
            console.debug("State tick #" + (counter++) + " readyState=" + document.readyState);
          }
          function emitJson() {
            const payload = { app: "${AppConfig.APP_NAME}", version: "${AppConfig.APP_VERSION}", ok: true, seq: counter++ };
            console.log(JSON.stringify(payload, null, 2));
          }
          function emitException() {
            throw new TypeError("Simulated uncaught TypeError: cannot read property 'id' of undefined");
          }
          function seedStorage() {
            localStorage.setItem("wedebug_theme", "dark");
            localStorage.setItem("wedebug_config", JSON.stringify({ debug: true, version: "${AppConfig.APP_VERSION}", modules: ["console", "network", "storage", "elements"] }));
            localStorage.setItem("wedebug_visit_count", String(counter++));
            sessionStorage.setItem("session_id", "sess_" + Date.now());
            document.cookie = "wedebug_demo=enabled; Path=/";
            try {
              const req = indexedDB.open("wedebug_demo_db", 1);
              req.onupgradeneeded = function(e) {
                const db = e.target.result;
                if (!db.objectStoreNames.contains("notes")) {
                  db.createObjectStore("notes", { keyPath: "id" });
                }
              };
              req.onsuccess = function(e) {
                const db = e.target.result;
                const tx = db.transaction("notes", "readwrite");
                tx.objectStore("notes").put({ id: "note_1", title: "Hello IndexedDB", updatedAt: new Date().toISOString() });
                tx.objectStore("notes").put({ id: "note_2", title: "Inspect offline data", count: counter });
                tx.oncomplete = function() { db.close(); };
              };
            } catch (e) {}
            console.info("Seeded localStorage, sessionStorage, cookie, and IndexedDB — open Storage to inspect.");
          }
          function testNetwork() {
            fetch("https://jsonplaceholder.typicode.com/todos/1").catch(function() {});
            const xhr = new XMLHttpRequest();
            xhr.open("GET", "https://jsonplaceholder.typicode.com/posts/1");
            xhr.send();
            fetch("https://sandbox.wedebug.local/api/missing-endpoint").catch(function() {});
            console.info("Triggered fetch, XHR, and failing request — open the Network tab to inspect.");
          }
          console.info("${AppConfig.APP_NAME} sandbox loaded — tap buttons above to test console capture.");
        </script>
      </body>
      </html>
    """.trimIndent()
  }
}
