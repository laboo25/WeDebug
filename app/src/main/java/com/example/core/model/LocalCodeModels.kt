package com.example.core.model

import androidx.compose.runtime.Immutable

/**
 * Editable file tabs for the built-in local HTML/CSS/JS playground & debugger.
 */
enum class CodeTab(val label: String, val extension: String) {
  HTML("HTML", "html"),
  CSS("CSS", "css"),
  JS("JS", "js"),
}

@Immutable
data class LocalCodeBundle(
  val html: String = "",
  val css: String = "",
  val js: String = "",
) {
  fun contentFor(tab: CodeTab): String =
    when (tab) {
      CodeTab.HTML -> html
      CodeTab.CSS -> css
      CodeTab.JS -> js
    }

  fun updateTab(tab: CodeTab, content: String): LocalCodeBundle =
    when (tab) {
      CodeTab.HTML -> copy(html = content)
      CodeTab.CSS -> copy(css = content)
      CodeTab.JS -> copy(js = content)
    }
}
