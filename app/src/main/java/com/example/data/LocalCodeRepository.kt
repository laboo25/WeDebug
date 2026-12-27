package com.example.data

import android.content.Context
import com.example.core.config.AppConfig
import com.example.core.model.LocalCodeBundle
import com.example.core.util.LocalCodeDefaults
import java.io.File

/**
 * Persists the user's local HTML/CSS/JS files in app-private storage (`filesDir/local_code/`).
 * Requires zero storage permissions and avoids bloating SharedPreferences XML.
 */
class LocalCodeRepository(context: Context) {
  private val dir = File(context.filesDir, "local_code")
  private val htmlFile = File(dir, "index.html")
  private val cssFile = File(dir, "style.css")
  private val jsFile = File(dir, "script.js")

  fun load(): LocalCodeBundle {
    if (!htmlFile.exists() && !cssFile.exists() && !jsFile.exists()) {
      return LocalCodeDefaults.defaultBundle()
    }
    return LocalCodeBundle(
      html = readSafe(htmlFile),
      css = readSafe(cssFile),
      js = readSafe(jsFile),
    )
  }

  fun save(bundle: LocalCodeBundle) {
    runCatching {
      if (!dir.exists()) dir.mkdirs()
      htmlFile.writeText(bundle.html.take(AppConfig.LOCAL_CODE_MAX_CHARS), Charsets.UTF_8)
      cssFile.writeText(bundle.css.take(AppConfig.LOCAL_CODE_MAX_CHARS), Charsets.UTF_8)
      jsFile.writeText(bundle.js.take(AppConfig.LOCAL_CODE_MAX_CHARS), Charsets.UTF_8)
    }
  }

  private fun readSafe(file: File): String =
    runCatching {
      if (!file.exists()) ""
      else file.readText(Charsets.UTF_8).take(AppConfig.LOCAL_CODE_MAX_CHARS)
    }.getOrDefault("")
}
