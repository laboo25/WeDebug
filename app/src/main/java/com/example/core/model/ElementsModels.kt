package com.example.core.model

import androidx.compose.runtime.Immutable

/**
 * Viewport size presets for testing responsive CSS layouts inside WebView.
 * widthDp == null means responsive (fill available pane).
 */
enum class ViewportPreset(
  val label: String,
  val shortLabel: String,
  val widthDp: Int?,
  val heightDp: Int?,
) {
  RESPONSIVE("Responsive", "Auto", null, null),
  PHONE("Phone", "390", 390, 844),
  TABLET("Tablet", "768", 768, 1024),
  DESKTOP("Desktop", "1280", 1280, 800);

  val dimensionLabel: String
    get() = if (widthDp != null && heightDp != null) "${widthDp} × ${heightDp} dp" else "Full pane"
}

enum class ElementsSubTab(val label: String) {
  OVERVIEW("Overview"),
  TREE("Tree"),
  INSPECT("Inspect"),
  CSS("CSS"),
  FONTS("Fonts"),
  COLORS("Colors"),
  META("Meta"),
  HTML("HTML"),
}

enum class HtmlSliceMode(val label: String) {
  FULL("Full"),
  HEAD("Head"),
  BODY("Body"),
}

enum class MetaFilterKind(val label: String) {
  ALL("All"),
  META("Meta"),
  SOCIAL("Social"),
  LINKS("Links"),
}

enum class ElementAuditStatus {
  PASS,
  WARN,
  FAIL,
}

@Immutable
data class ElementAuditItem(
  val key: String,
  val label: String,
  val detail: String,
  val status: ElementAuditStatus,
)

@Immutable
data class MetaTagEntry(
  val key: String,
  val value: String,
  val kind: String,
)

@Immutable
data class HeadingEntry(
  val level: Int,
  val text: String,
)

@Immutable
data class CssSheetEntry(
  val source: String,
  val ruleCount: Int,
  val isInline: Boolean,
  val isCrossOrigin: Boolean,
  val previewRules: List<String> = emptyList(),
)

@Immutable
data class PageFontEntry(
  val family: String,
  val count: Int,
  val weights: List<String> = emptyList(),
  val sizes: List<String> = emptyList(),
  val status: String = "system",
)

@Immutable
data class PageColorEntry(
  val hex: String,
  val rgba: String,
  val count: Int,
  val roles: Set<String> = emptySet(),
)

@Immutable
data class DomTreeNode(
  val path: String,
  val tag: String,
  val id: String = "",
  val classes: String = "",
  val textPreview: String = "",
  val depth: Int = 0,
  val childCount: Int = 0,
  val isHidden: Boolean = false,
) {
  val shortSignature: String
    get() = buildString {
      append(tag)
      if (id.isNotBlank()) append("#$id")
      if (classes.isNotBlank()) {
        classes.split(' ').filter { it.isNotBlank() }.take(2).forEach { append(".$it") }
      }
    }
}

@Immutable
data class ElementAttributeEntry(
  val name: String,
  val value: String,
)

@Immutable
data class CssPropertyEntry(
  val name: String,
  val value: String,
)

@Immutable
data class ElementBoxModel(
  val width: Float = 0f,
  val height: Float = 0f,
  val marginTop: Float = 0f,
  val marginRight: Float = 0f,
  val marginBottom: Float = 0f,
  val marginLeft: Float = 0f,
  val borderTop: Float = 0f,
  val borderRight: Float = 0f,
  val borderBottom: Float = 0f,
  val borderLeft: Float = 0f,
  val paddingTop: Float = 0f,
  val paddingRight: Float = 0f,
  val paddingBottom: Float = 0f,
  val paddingLeft: Float = 0f,
)

@Immutable
data class ElementNodeRef(
  val path: String,
  val label: String,
)

@Immutable
data class SelectedElementDetails(
  val path: String,
  val tag: String,
  val id: String = "",
  val classes: String = "",
  val selector: String = "",
  val textContent: String = "",
  val outerHtml: String = "",
  val isHidden: Boolean = false,
  val boxModel: ElementBoxModel = ElementBoxModel(),
  val attributes: List<ElementAttributeEntry> = emptyList(),
  val inlineStyles: List<CssPropertyEntry> = emptyList(),
  val computedStyles: List<CssPropertyEntry> = emptyList(),
  val ancestorTrail: List<ElementNodeRef> = emptyList(),
  val prevSiblingRef: ElementNodeRef? = null,
  val nextSiblingRef: ElementNodeRef? = null,
  val parentRef: ElementNodeRef? = null,
  val childRefs: List<ElementNodeRef> = emptyList(),
) {
  val titleSignature: String
    get() = buildString {
      append("<")
      append(tag)
      if (id.isNotBlank()) append("#$id")
      if (classes.isNotBlank()) {
        classes.split(' ').filter { it.isNotBlank() }.take(2).forEach { append(".$it") }
      }
      append(">")
    }
}

@Immutable
data class SelectorQueryState(
  val query: String = "",
  val matchCount: Int = 0,
  val results: List<DomTreeNode> = emptyList(),
  val error: String? = null,
  val executed: Boolean = false,
)

@Immutable
data class ElementsSnapshot(
  val isLoading: Boolean = false,
  val captured: Boolean = false,
  val title: String = "",
  val url: String = "",
  val doctype: String = "",
  val lang: String = "",
  val charset: String = "",
  val canonicalUrl: String = "",
  val innerWidth: Int = 0,
  val innerHeight: Int = 0,
  val outerWidth: Int = 0,
  val outerHeight: Int = 0,
  val scrollWidth: Int = 0,
  val scrollHeight: Int = 0,
  val devicePixelRatio: Double = 1.0,
  val totalElements: Int = 0,
  val scriptsCount: Int = 0,
  val stylesCount: Int = 0,
  val imagesCount: Int = 0,
  val linksCount: Int = 0,
  val formsCount: Int = 0,
  val inputsCount: Int = 0,
  val missingAltCount: Int = 0,
  val duplicateIdCount: Int = 0,
  val metaTags: List<MetaTagEntry> = emptyList(),
  val headings: List<HeadingEntry> = emptyList(),
  val domTree: List<DomTreeNode> = emptyList(),
  val auditItems: List<ElementAuditItem> = emptyList(),
  val cssSheets: List<CssSheetEntry> = emptyList(),
  val cssVariables: List<CssPropertyEntry> = emptyList(),
  val pageFonts: List<PageFontEntry> = emptyList(),
  val pageColors: List<PageColorEntry> = emptyList(),
  val fullHtml: String = "",
  val headHtml: String = "",
  val bodyHtml: String = "",
  val htmlTruncated: Boolean = false,
  val htmlTotalLength: Int = 0,
  val errorMessage: String? = null,
) {
  fun htmlFor(mode: HtmlSliceMode): String =
    when (mode) {
      HtmlSliceMode.FULL -> fullHtml
      HtmlSliceMode.HEAD -> headHtml
      HtmlSliceMode.BODY -> bodyHtml
    }

  val viewportSummary: String
    get() = if (innerWidth > 0 && innerHeight > 0) "${innerWidth} × ${innerHeight} px" else "—"

  val hasHorizontalOverflow: Boolean
    get() = captured && innerWidth > 0 && scrollWidth > innerWidth + 1
}
