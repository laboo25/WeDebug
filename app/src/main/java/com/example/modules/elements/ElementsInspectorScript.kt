package com.example.modules.elements

import android.webkit.WebView
import com.example.core.config.AppConfig
import com.example.core.model.ElementAuditItem
import com.example.core.model.ElementAuditStatus
import com.example.core.model.ElementsSnapshot
import com.example.core.model.HeadingEntry
import com.example.core.model.MetaTagEntry
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener

/**
 * Read-only DOM/HTML/Meta/Tree/Audit snapshot inspector and idempotent element-outline CSS
 * injector via evaluateJavascript (no addJavascriptInterface exposure).
 */
object ElementsInspectorScript {
  private const val OUTLINE_CSS =
    "* { outline: 1px solid rgba(56,189,248,0.45) !important; outline-offset: -1px !important; } " +
      "header, nav, main, section, article, aside, footer { outline: 1px solid rgba(16,185,129,0.70) !important; } " +
      "a, button, input, select, textarea { outline: 1px solid rgba(245,158,11,0.80) !important; } " +
      "img, svg, video, canvas, iframe { outline: 1px solid rgba(244,63,94,0.80) !important; } " +
      "h1, h2, h3, h4, h5, h6, p { outline: 1px solid rgba(168,85,247,0.65) !important; }"

  fun applyOutlines(webView: WebView, enabled: Boolean) {
    val styleId = JSONObject.quote(AppConfig.ELEMENTS_OUTLINE_STYLE_ID)
    val cssLiteral = JSONObject.quote(OUTLINE_CSS)
    val script =
      if (enabled) {
        """
        (function(){
          try {
            var id = $styleId;
            var existing = document.getElementById(id);
            if (!existing) {
              existing = document.createElement('style');
              existing.id = id;
              existing.type = 'text/css';
              (document.head || document.documentElement).appendChild(existing);
            }
            existing.textContent = $cssLiteral;
          } catch (e) {}
        })();
        """.trimIndent()
      } else {
        """
        (function(){
          try {
            var el = document.getElementById($styleId);
            if (el && el.parentNode) el.parentNode.removeChild(el);
          } catch (e) {}
        })();
        """.trimIndent()
      }
    webView.evaluateJavascript(script, null)
  }

  fun inspect(
    webView: WebView,
    javascriptEnabled: Boolean,
    onResult: (ElementsSnapshot) -> Unit,
  ) {
    if (!javascriptEnabled) {
      onResult(ElementsSnapshot(isLoading = false, captured = false))
      return
    }
    val maxChars = AppConfig.MAX_HTML_SNAPSHOT_CHARS
    val maxTree = AppConfig.MAX_DOM_TREE_NODES
    val boxId = JSONObject.quote(AppConfig.ELEMENTS_HIGHLIGHT_ID)
    val tipId = JSONObject.quote(AppConfig.ELEMENTS_TOOLTIP_ID)
    val outlineId = JSONObject.quote(AppConfig.ELEMENTS_OUTLINE_STYLE_ID)
    val script =
      """
      (function(){
        try {
          var doc = document;
          var root = doc.documentElement;
          var body = doc.body;
          var head = doc.head;
          var doctype = doc.doctype ? ('<!DOCTYPE ' + doc.doctype.name + '>') : 'None';
          var canonicalEl = doc.querySelector('link[rel="canonical"]');
          var iconEl = doc.querySelector('link[rel~="icon"]');
          var viewportEl = doc.querySelector('meta[name="viewport"]');
          var descEl = doc.querySelector('meta[name="description"]');
          var metaList = [];
          var metas = doc.querySelectorAll('meta');
          for (var i = 0; i < metas.length && i < 150; i++) {
            var m = metas[i];
            if (m.hasAttribute('charset')) {
              metaList.push({ kind: 'charset', key: 'charset', value: m.getAttribute('charset') || '' });
            } else if (m.hasAttribute('name')) {
              metaList.push({ kind: 'name', key: m.getAttribute('name') || '', value: m.getAttribute('content') || '' });
            } else if (m.hasAttribute('property')) {
              metaList.push({ kind: 'property', key: m.getAttribute('property') || '', value: m.getAttribute('content') || '' });
            } else if (m.hasAttribute('http-equiv')) {
              metaList.push({ kind: 'http-equiv', key: m.getAttribute('http-equiv') || '', value: m.getAttribute('content') || '' });
            } else {
              metaList.push({ kind: 'meta', key: m.tagName.toLowerCase(), value: m.outerHTML || '' });
            }
          }
          if (canonicalEl && canonicalEl.getAttribute('href')) {
            metaList.push({ kind: 'link', key: 'canonical', value: canonicalEl.getAttribute('href') || '' });
          }
          if (iconEl && iconEl.getAttribute('href')) {
            metaList.push({ kind: 'link', key: 'icon', value: iconEl.getAttribute('href') || '' });
          }
          var headingList = [];
          var hs = doc.querySelectorAll('h1,h2,h3,h4,h5,h6');
          var h1Count = 0;
          for (var j = 0; j < hs.length && j < 80; j++) {
            var h = hs[j];
            if (h.tagName === 'H1') h1Count++;
            var txt = (h.textContent || '').replace(/\s+/g, ' ').trim();
            if (txt.length > 140) txt = txt.slice(0, 140) + '…';
            headingList.push({ level: parseInt(h.tagName.substring(1), 10) || 1, text: txt });
          }
          var missingAlt = 0;
          var imgs = doc.images || [];
          for (var im = 0; im < imgs.length; im++) {
            var altVal = imgs[im].getAttribute('alt');
            if (altVal === null || altVal.trim() === '') missingAlt++;
          }
          var idCounts = {};
          var dupIds = 0;
          var allWithId = doc.querySelectorAll('[id]');
          for (var di = 0; di < allWithId.length; di++) {
            var idv = allWithId[di].id;
            if (!idv || idv === $boxId || idv === $tipId || idv === $outlineId) continue;
            idCounts[idv] = (idCounts[idv] || 0) + 1;
            if (idCounts[idv] === 2) dupIds++;
          }
          var tree = [];
          function isSkip(el) {
            var id = el.id || '';
            return id === $boxId || id === $tipId || id === $outlineId;
          }
          function walk(el, path, depth) {
            if (!el || tree.length >= $maxTree || depth > 14 || isSkip(el)) return;
            var tag = (el.tagName || '').toLowerCase();
            var direct = '';
            for (var n = 0; n < el.childNodes.length; n++) {
              if (el.childNodes[n].nodeType === 3) {
                var s = (el.childNodes[n].nodeValue || '').replace(/\s+/g, ' ').trim();
                if (s) { direct = s; break; }
              }
            }
            if (direct.length > 48) direct = direct.slice(0, 48) + '…';
            var hidden = false;
            try { hidden = window.getComputedStyle(el).display === 'none'; } catch (e) {}
            tree.push({
              path: path,
              tag: tag,
              id: el.id || '',
              classes: (typeof el.className === 'string') ? el.className.trim() : '',
              textPreview: direct,
              depth: depth,
              childCount: el.children ? el.children.length : 0,
              isHidden: hidden
            });
            if (!el.children || tag === 'script' || tag === 'style' || tag === 'svg') return;
            for (var c = 0; c < el.children.length && tree.length < $maxTree; c++) {
              walk(el.children[c], path + '.' + c, depth + 1);
            }
          }
          if (root) walk(root, '0', 0);
          var rawFull = root ? root.outerHTML : '';
          var totalLen = rawFull.length;
          var truncated = totalLen > $maxChars;
          var fullHtml = truncated ? rawFull.slice(0, $maxChars) : rawFull;
          var rawHead = head ? head.outerHTML : '';
          var headHtml = rawHead.length > $maxChars ? rawHead.slice(0, $maxChars) : rawHead;
          var rawBody = body ? body.outerHTML : '';
          var bodyHtml = rawBody.length > $maxChars ? rawBody.slice(0, $maxChars) : rawBody;
          ${ElementsDesignAuditJs.collectorJs()}
          return JSON.stringify({
            title: doc.title || '',
            url: location.href || '',
            doctype: doctype,
            lang: (root && root.getAttribute('lang')) ? root.getAttribute('lang') : '',
            charset: doc.characterSet || '',
            canonicalUrl: canonicalEl ? (canonicalEl.getAttribute('href') || '') : '',
            hasViewportMeta: Boolean(viewportEl),
            hasDescription: Boolean(descEl && (descEl.getAttribute('content') || '').trim()),
            h1Count: h1Count,
            missingAltCount: missingAlt,
            duplicateIdCount: dupIds,
            innerWidth: window.innerWidth || 0,
            innerHeight: window.innerHeight || 0,
            outerWidth: window.outerWidth || 0,
            outerHeight: window.outerHeight || 0,
            scrollWidth: root ? (root.scrollWidth || 0) : 0,
            scrollHeight: root ? (root.scrollHeight || 0) : 0,
            devicePixelRatio: window.devicePixelRatio || 1,
            totalElements: doc.getElementsByTagName('*').length,
            scriptsCount: doc.scripts ? doc.scripts.length : 0,
            stylesCount: doc.querySelectorAll('style, link[rel="stylesheet"]').length,
            imagesCount: imgs.length,
            linksCount: doc.links ? doc.links.length : 0,
            formsCount: doc.forms ? doc.forms.length : 0,
            inputsCount: doc.querySelectorAll('input, textarea, select').length,
            metaTags: metaList,
            headings: headingList,
            domTree: tree,
            cssSheets: cssSheets,
            cssVariables: cssVars,
            pageFonts: pageFonts,
            pageColors: pageColors,
            fullHtml: fullHtml,
            headHtml: headHtml,
            bodyHtml: bodyHtml,
            htmlTruncated: truncated,
            htmlTotalLength: totalLen
          });
        } catch (e) {
          return JSON.stringify({ error: String(e) });
        }
      })();
      """.trimIndent()

    webView.evaluateJavascript(script) { rawResult ->
      onResult(parseSnapshot(rawResult))
    }
  }

  private fun parseSnapshot(rawResult: String?): ElementsSnapshot {
    if (rawResult.isNullOrBlank() || rawResult == "null") {
      return ElementsSnapshot(isLoading = false, captured = false)
    }
    return try {
      val decoded = JSONTokener(rawResult).nextValue()
      val jsonText = decoded as? String ?: return ElementsSnapshot(isLoading = false, captured = false)
      val obj = JSONObject(jsonText)
      if (obj.has("error")) {
        return ElementsSnapshot(
          isLoading = false,
          captured = false,
          errorMessage = obj.optString("error"),
        )
      }
      val title = obj.optString("title")
      val lang = obj.optString("lang")
      val innerWidth = obj.optInt("innerWidth")
      val scrollWidth = obj.optInt("scrollWidth")
      val missingAlt = obj.optInt("missingAltCount")
      val dupIds = obj.optInt("duplicateIdCount")
      val h1Count = obj.optInt("h1Count")
      val hasViewport = obj.optBoolean("hasViewportMeta")
      val hasDesc = obj.optBoolean("hasDescription")
      val audits =
        buildList {
          add(
            ElementAuditItem(
              key = "overflow",
              label = "Horizontal overflow",
              detail = if (innerWidth > 0 && scrollWidth > innerWidth + 1) "${scrollWidth}px > ${innerWidth}px" else "Fits viewport",
              status = if (innerWidth > 0 && scrollWidth > innerWidth + 1) ElementAuditStatus.FAIL else ElementAuditStatus.PASS,
            ),
          )
          add(
            ElementAuditItem(
              key = "viewport",
              label = "Viewport meta",
              detail = if (hasViewport) "Configured" else "Missing meta[name=viewport]",
              status = if (hasViewport) ElementAuditStatus.PASS else ElementAuditStatus.WARN,
            ),
          )
          add(
            ElementAuditItem(
              key = "alt",
              label = "Image alt text",
              detail = if (missingAlt == 0) "All images have alt" else "$missingAlt image(s) missing alt",
              status = if (missingAlt == 0) ElementAuditStatus.PASS else ElementAuditStatus.WARN,
            ),
          )
          add(
            ElementAuditItem(
              key = "h1",
              label = "H1 heading",
              detail = when (h1Count) {
                1 -> "Single H1 found"
                0 -> "No H1 found"
                else -> "$h1Count H1 tags found"
              },
              status = when (h1Count) {
                1 -> ElementAuditStatus.PASS
                else -> ElementAuditStatus.WARN
              },
            ),
          )
          add(
            ElementAuditItem(
              key = "lang",
              label = "Document lang",
              detail = if (lang.isNotBlank()) "lang=\"$lang\"" else "Missing html[lang]",
              status = if (lang.isNotBlank()) ElementAuditStatus.PASS else ElementAuditStatus.WARN,
            ),
          )
          add(
            ElementAuditItem(
              key = "title_desc",
              label = "Title & description",
              detail = when {
                title.isBlank() -> "Missing <title>"
                !hasDesc -> "Title ok, no description"
                else -> "Both configured"
              },
              status = when {
                title.isBlank() -> ElementAuditStatus.FAIL
                !hasDesc -> ElementAuditStatus.WARN
                else -> ElementAuditStatus.PASS
              },
            ),
          )
          add(
            ElementAuditItem(
              key = "dup_ids",
              label = "Unique IDs",
              detail = if (dupIds == 0) "No duplicate IDs" else "$dupIds duplicate ID(s)",
              status = if (dupIds == 0) ElementAuditStatus.PASS else ElementAuditStatus.FAIL,
            ),
          )
        }
      ElementsSnapshot(
        isLoading = false,
        captured = true,
        title = title,
        url = obj.optString("url"),
        doctype = obj.optString("doctype"),
        lang = lang,
        charset = obj.optString("charset"),
        canonicalUrl = obj.optString("canonicalUrl"),
        innerWidth = innerWidth,
        innerHeight = obj.optInt("innerHeight"),
        outerWidth = obj.optInt("outerWidth"),
        outerHeight = obj.optInt("outerHeight"),
        scrollWidth = scrollWidth,
        scrollHeight = obj.optInt("scrollHeight"),
        devicePixelRatio = obj.optDouble("devicePixelRatio", 1.0),
        totalElements = obj.optInt("totalElements"),
        scriptsCount = obj.optInt("scriptsCount"),
        stylesCount = obj.optInt("stylesCount"),
        imagesCount = obj.optInt("imagesCount"),
        linksCount = obj.optInt("linksCount"),
        formsCount = obj.optInt("formsCount"),
        inputsCount = obj.optInt("inputsCount"),
        missingAltCount = missingAlt,
        duplicateIdCount = dupIds,
        metaTags = parseMetas(obj.optJSONArray("metaTags")),
        headings = parseHeadings(obj.optJSONArray("headings")),
        domTree = ElementsDomParser.parseDomNodes(obj.optJSONArray("domTree")),
        auditItems = audits,
        cssSheets = ElementsDesignAuditJs.parseCssSheets(obj.optJSONArray("cssSheets")),
        cssVariables = ElementsDesignAuditJs.parseCssVars(obj.optJSONArray("cssVariables")),
        pageFonts = ElementsDesignAuditJs.parseFonts(obj.optJSONArray("pageFonts")),
        pageColors = ElementsDesignAuditJs.parseColors(obj.optJSONArray("pageColors")),
        fullHtml = obj.optString("fullHtml"),
        headHtml = obj.optString("headHtml"),
        bodyHtml = obj.optString("bodyHtml"),
        htmlTruncated = obj.optBoolean("htmlTruncated"),
        htmlTotalLength = obj.optInt("htmlTotalLength"),
      )
    } catch (e: Exception) {
      ElementsSnapshot(
        isLoading = false,
        captured = false,
        errorMessage = e.message ?: "Failed to parse DOM snapshot",
      )
    }
  }

  private fun parseMetas(array: JSONArray?): List<MetaTagEntry> {
    if (array == null) return emptyList()
    return buildList {
      for (i in 0 until array.length()) {
        val item = array.optJSONObject(i) ?: continue
        add(
          MetaTagEntry(
            key = item.optString("key"),
            value = item.optString("value"),
            kind = item.optString("kind", "meta"),
          ),
        )
      }
    }
  }

  private fun parseHeadings(array: JSONArray?): List<HeadingEntry> {
    if (array == null) return emptyList()
    return buildList {
      for (i in 0 until array.length()) {
        val item = array.optJSONObject(i) ?: continue
        add(
          HeadingEntry(
            level = item.optInt("level", 1).coerceIn(1, 6),
            text = item.optString("text"),
          ),
        )
      }
    }
  }

  fun formatMetaEntry(entry: MetaTagEntry): String =
    "${entry.key} (${entry.kind}): ${entry.value}"
}
