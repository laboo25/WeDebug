package com.example.core.util

import com.example.core.model.LocalCodeBundle

/**
 * Starter HTML/CSS/JS project and document assembler for local WebView execution & debugging.
 */
object LocalCodeDefaults {
  val starterHtml: String =
    """
    <main class="card">
      <h1>Hello, WeDebug!</h1>
      <p id="status">Edit HTML, CSS &amp; JS locally and tap Run to debug.</p>
      <div class="actions">
        <button id="countBtn" type="button">Count: <span id="num">0</span></button>
        <button id="errBtn" type="button" class="ghost">Test error</button>
      </div>
    </main>
    """.trimIndent()

  val starterCss: String =
    """
    :root {
      color-scheme: light;
      font-family: system-ui, -apple-system, sans-serif;
    }
    body {
      margin: 0;
      min-height: 100vh;
      display: grid;
      place-items: center;
      padding: 20px;
      background: #f4f6fb;
      color: #1e1e1e;
    }
    .card {
      width: 100%;
      max-width: 360px;
      background: #ffffff;
      border-radius: 16px;
      padding: 24px;
      box-shadow: 0 8px 24px rgba(15, 23, 42, 0.08);
    }
    h1 {
      margin: 0 0 8px;
      font-size: 22px;
      color: #2f6bff;
    }
    p {
      margin: 0 0 18px;
      font-size: 14px;
      color: #555;
      line-height: 1.5;
    }
    .actions {
      display: flex;
      gap: 10px;
    }
    button {
      border: 0;
      border-radius: 10px;
      padding: 10px 14px;
      font-size: 14px;
      font-weight: 600;
      background: #2f6bff;
      color: #fff;
      cursor: pointer;
    }
    button.ghost {
      background: #edf1ff;
      color: #2f6bff;
    }
    """.trimIndent()

  val starterJs: String =
    """
    let count = 0;
    const numEl = document.getElementById("num");
    const statusEl = document.getElementById("status");

    document.getElementById("countBtn").addEventListener("click", () => {
      count += 1;
      numEl.textContent = String(count);
      statusEl.textContent = "Button clicked " + count + " time(s).";
      console.log("Counter updated:", count);
    });

    document.getElementById("errBtn").addEventListener("click", () => {
      console.warn("Triggering sample error...");
      throw new Error("Sample runtime error from local JS");
    });

    console.info("Local playground ready.");
    """.trimIndent()

  fun defaultBundle(): LocalCodeBundle =
    LocalCodeBundle(
      html = starterHtml,
      css = starterCss,
      js = starterJs,
    )

  /**
   * Assembles the user's HTML, CSS, and JS into a single runnable HTML5 document.
   * Supports both bare HTML fragments (`<div>...</div>`) and full `<!DOCTYPE html>` documents.
   * Also forwards uncaught errors and rejected promises into `console.error`.
   */
  fun buildDocument(bundle: LocalCodeBundle): String {
    val rawHtml = bundle.html.ifBlank { "<!-- Empty HTML -->" }
    val safeCss = bundle.css.replace("</style", "<\\/style", ignoreCase = true)
    val safeJs = bundle.js.replace("</script", "<\\/script", ignoreCase = true)
    val errorBridge =
      """
      <script>
      window.addEventListener("error", function(e) {
        if (e && e.message) {
          console.error(e.message + (e.lineno ? " (line " + e.lineno + ")" : ""));
        }
      });
      window.addEventListener("unhandledrejection", function(e) {
        console.error("Unhandled promise rejection:", e && e.reason ? e.reason : e);
      });
      </script>
      """.trimIndent()
    val styleBlock = if (safeCss.isNotBlank()) "<style>\n$safeCss\n</style>" else ""
    val scriptBlock = if (safeJs.isNotBlank()) "<script>\n$safeJs\n</script>" else ""

    val looksLikeFullDoc =
      rawHtml.contains("<html", ignoreCase = true) ||
        rawHtml.contains("<!doctype", ignoreCase = true)

    return if (looksLikeFullDoc) {
      var doc = rawHtml
      val headInject = listOf(errorBridge, styleBlock).filter { it.isNotBlank() }.joinToString("\n")
      doc =
        when {
          doc.contains("</head>", ignoreCase = true) ->
            replaceLastIgnoreCase(doc, "</head>", "$headInject\n</head>")
          doc.contains("<body", ignoreCase = true) ->
            replaceFirstIgnoreCase(doc, "<body", "$headInject\n<body")
          else -> "$headInject\n$doc"
        }
      if (scriptBlock.isNotBlank()) {
        doc =
          when {
            doc.contains("</body>", ignoreCase = true) ->
              replaceLastIgnoreCase(doc, "</body>", "$scriptBlock\n</body>")
            doc.contains("</html>", ignoreCase = true) ->
              replaceLastIgnoreCase(doc, "</html>", "$scriptBlock\n</html>")
            else -> "$doc\n$scriptBlock"
          }
      }
      doc
    } else {
      """
      <!DOCTYPE html>
      <html lang="en">
      <head>
        <meta charset="UTF-8" />
        <meta name="viewport" content="width=device-width, initial-scale=1.0" />
        <title>Local Playground</title>
        $errorBridge
        $styleBlock
      </head>
      <body>
        $rawHtml
        $scriptBlock
      </body>
      </html>
      """.trimIndent()
    }
  }

  private fun replaceFirstIgnoreCase(source: String, target: String, replacement: String): String {
    val idx = source.indexOf(target, ignoreCase = true)
    if (idx < 0) return source
    return source.substring(0, idx) + replacement + source.substring(idx + target.length)
  }

  private fun replaceLastIgnoreCase(source: String, target: String, replacement: String): String {
    val idx = source.lastIndexOf(target, ignoreCase = true)
    if (idx < 0) return source
    return source.substring(0, idx) + replacement + source.substring(idx + target.length)
  }
}
