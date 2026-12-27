package com.example.modules.elements

import android.webkit.WebView
import com.example.core.config.AppConfig
import com.example.core.model.SelectedElementDetails
import com.example.core.model.SelectorQueryState
import org.json.JSONObject

/**
 * Interactive DOM inspection bridge via evaluateJavascript + tagged console messages
 * (zero addJavascriptInterface exposure). Supports Tap-to-Inspect picker, live highlight
 * overlay, Box Model & Computed Styles extraction, CSS selector query, and live edits.
 */
object ElementsDomScript {
  private const val COMPUTED_PROPS_JS =
    "['display','position','color','background-color','font-family','font-size','font-weight'," +
      "'font-style','line-height','letter-spacing','text-align','text-decoration'," +
      "'width','height','min-width','max-width','min-height','max-height'," +
      "'margin','padding','border','border-radius','box-sizing','box-shadow'," +
      "'flex','flex-direction','justify-content','align-items','align-self','gap'," +
      "'grid-template-columns','z-index','opacity','visibility','overflow','overflow-x','overflow-y'," +
      "'transform','object-fit','cursor','pointer-events']"

  private fun helperJs(): String {
    val boxId = JSONObject.quote(AppConfig.ELEMENTS_HIGHLIGHT_ID)
    val tipId = JSONObject.quote(AppConfig.ELEMENTS_TOOLTIP_ID)
    val outlineId = JSONObject.quote(AppConfig.ELEMENTS_OUTLINE_STYLE_ID)
    val prefix = JSONObject.quote(AppConfig.ELEMENTS_LOG_PREFIX)
    return """
      function _isInternal(el) {
        if (!el || el.nodeType !== 1) return true;
        var id = el.id || '';
        return id === $boxId || id === $tipId || id === $outlineId;
      }
      function _getPath(el) {
        if (!el || el.nodeType !== 1) return '';
        var parts = [];
        var cur = el;
        while (cur && cur.nodeType === 1 && cur !== document) {
          if (cur === document.documentElement) { parts.unshift('0'); break; }
          var p = cur.parentElement;
          if (!p) break;
          var idx = 0;
          var ch = p.children;
          for (var i = 0; i < ch.length; i++) {
            if (ch[i] === cur) { idx = i; break; }
          }
          parts.unshift(String(idx));
          cur = p;
        }
        return parts.join('.');
      }
      function _byPath(path) {
        if (!path) return null;
        var parts = path.split('.');
        if (parts.length === 0 || parts[0] !== '0') return null;
        var cur = document.documentElement;
        for (var i = 1; i < parts.length; i++) {
          if (!cur || !cur.children) return null;
          var idx = parseInt(parts[i], 10);
          if (isNaN(idx) || idx < 0 || idx >= cur.children.length) return null;
          cur = cur.children[idx];
        }
        return cur;
      }
      function _shortLabel(el) {
        var tag = (el.tagName || 'node').toLowerCase();
        var id = el.id ? ('#' + el.id) : '';
        var cls = '';
        if (el.className && typeof el.className === 'string') {
          var arr = el.className.trim().split(/\s+/).filter(Boolean).slice(0, 2);
          if (arr.length) cls = '.' + arr.join('.');
        }
        return tag + id + cls;
      }
      function _cssSelector(el) {
        if (!el || el.nodeType !== 1) return '';
        if (el.id) return '#' + el.id;
        var segs = [];
        var cur = el;
        var guard = 0;
        while (cur && cur.nodeType === 1 && cur !== document.documentElement && guard < 8) {
          guard++;
          var tag = cur.tagName.toLowerCase();
          if (cur.id) { segs.unshift('#' + cur.id); break; }
          var cls = '';
          if (cur.className && typeof cur.className === 'string') {
            var arr = cur.className.trim().split(/\s+/).filter(Boolean).slice(0, 2);
            if (arr.length) cls = '.' + arr.join('.');
          }
          var part = tag + cls;
          var parent = cur.parentElement;
          if (parent) {
            var same = 0, pos = 0;
            for (var i = 0; i < parent.children.length; i++) {
              var sib = parent.children[i];
              if (sib.tagName === cur.tagName) {
                same++;
                if (sib === cur) pos = same;
              }
            }
            if (same > 1) part += ':nth-of-type(' + pos + ')';
          }
          segs.unshift(part);
          cur = parent;
        }
        return segs.join(' > ') || el.tagName.toLowerCase();
      }
      ${ElementsOverlayJs.drawHighlightFunction()}
      function _pf(v) { return parseFloat(v) || 0; }
      function _collect(el) {
        if (!el || _isInternal(el)) return null;
        var rect = el.getBoundingClientRect();
        var cs = window.getComputedStyle(el);
        var attrs = [];
        if (el.attributes) {
          for (var i = 0; i < el.attributes.length && i < 36; i++) {
            var a = el.attributes[i];
            var av = a.value || '';
            if (av.length > 260) av = av.slice(0, 260) + '…';
            attrs.push({ name: a.name, value: av });
          }
        }
        var inlineStyles = [];
        if (el.style && el.style.length) {
          for (var s = 0; s < el.style.length && s < 40; s++) {
            var sp = el.style[s];
            inlineStyles.push({ name: sp, value: el.style.getPropertyValue(sp) || '' });
          }
        }
        var props = $COMPUTED_PROPS_JS;
        var styles = [];
        for (var j = 0; j < props.length; j++) {
          var p = props[j];
          var val = cs.getPropertyValue(p);
          if (val) styles.push({ name: p, value: val });
        }
        var ancestorTrail = [];
        var anc = el.parentElement;
        while (anc && anc.nodeType === 1 && !_isInternal(anc) && ancestorTrail.length < 10) {
          ancestorTrail.unshift({ path: _getPath(anc), label: _shortLabel(anc) });
          anc = anc.parentElement;
        }
        var prevRef = null;
        var prev = el.previousElementSibling;
        while (prev && _isInternal(prev)) prev = prev.previousElementSibling;
        if (prev) prevRef = { path: _getPath(prev), label: _shortLabel(prev) };
        var nextRef = null;
        var next = el.nextElementSibling;
        while (next && _isInternal(next)) next = next.nextElementSibling;
        if (next) nextRef = { path: _getPath(next), label: _shortLabel(next) };
        var parentRef = null;
        if (el.parentElement && !_isInternal(el.parentElement)) {
          parentRef = { path: _getPath(el.parentElement), label: _shortLabel(el.parentElement) };
        }
        var childRefs = [];
        for (var k = 0; k < el.children.length && k < 14; k++) {
          var ch = el.children[k];
          if (!_isInternal(ch)) {
            childRefs.push({ path: _getPath(ch), label: _shortLabel(ch) });
          }
        }
        var rawHtml = el.outerHTML || '';
        if (rawHtml.length > 6000) rawHtml = rawHtml.slice(0, 6000) + '\n…';
        var directText = (el.textContent || '').replace(/\s+/g, ' ').trim();
        if (directText.length > 240) directText = directText.slice(0, 240) + '…';
        var hidden = cs.display === 'none' || cs.visibility === 'hidden';
        return {
          path: _getPath(el),
          tag: (el.tagName || '').toLowerCase(),
          id: el.id || '',
          classes: (typeof el.className === 'string') ? el.className.trim() : '',
          selector: _cssSelector(el),
          textContent: directText,
          outerHtml: rawHtml,
          isHidden: hidden,
          boxModel: {
            width: Math.round(rect.width),
            height: Math.round(rect.height),
            mt: _pf(cs.marginTop), mr: _pf(cs.marginRight), mb: _pf(cs.marginBottom), ml: _pf(cs.marginLeft),
            bt: _pf(cs.borderTopWidth), br: _pf(cs.borderRightWidth), bb: _pf(cs.borderBottomWidth), bl: _pf(cs.borderLeftWidth),
            pt: _pf(cs.paddingTop), pr: _pf(cs.paddingRight), pb: _pf(cs.paddingBottom), pl: _pf(cs.paddingLeft)
          },
          attributes: attrs,
          inlineStyles: inlineStyles,
          computedStyles: styles,
          ancestorTrail: ancestorTrail,
          prevSiblingRef: prevRef,
          nextSiblingRef: nextRef,
          parentRef: parentRef,
          childRefs: childRefs
        };
      }
      function _emit(payload) {
        try { console.debug($prefix + JSON.stringify(payload)); } catch (e) {}
      }
    """.trimIndent()
  }

  fun setPickerEnabled(webView: WebView, enabled: Boolean) {
    val flag = AppConfig.ELEMENTS_PICKER_FLAG
    val script =
      if (enabled) {
        """
        (function(){
          ${helperJs()}
          window.$flag = true;
          if (!window.__wedebug_pick_handler) {
            window.__wedebug_pick_handler = function(ev) {
              if (!window.$flag) return;
              var t = ev.target;
              if (_isInternal(t)) return;
              ev.preventDefault();
              ev.stopPropagation();
              if (ev.stopImmediatePropagation) ev.stopImmediatePropagation();
              _drawHighlight(t);
              var data = _collect(t);
              if (data) _emit({ type: 'picked', element: data });
            };
          }
          document.removeEventListener('click', window.__wedebug_pick_handler, true);
          document.addEventListener('click', window.__wedebug_pick_handler, true);
        })();
        """.trimIndent()
      } else {
        """
        (function(){
          window.$flag = false;
          if (window.__wedebug_pick_handler) {
            document.removeEventListener('click', window.__wedebug_pick_handler, true);
          }
        })();
        """.trimIndent()
      }
    webView.evaluateJavascript(script, null)
  }

  fun clearHighlight(webView: WebView) {
    val boxId = JSONObject.quote(AppConfig.ELEMENTS_HIGHLIGHT_ID)
    val tipId = JSONObject.quote(AppConfig.ELEMENTS_TOOLTIP_ID)
    val script =
      """
      (function(){
        var b = document.getElementById($boxId); if (b && b.parentNode) b.parentNode.removeChild(b);
        var t = document.getElementById($tipId); if (t && t.parentNode) t.parentNode.removeChild(t);
      })();
      """.trimIndent()
    webView.evaluateJavascript(script, null)
  }

  fun inspectByPath(
    webView: WebView,
    path: String,
    scrollIntoView: Boolean,
    onResult: (SelectedElementDetails?) -> Unit,
  ) {
    val pathLit = JSONObject.quote(path)
    val script =
      """
      (function(){
        try {
          ${helperJs()}
          var el = _byPath($pathLit);
          if (!el || _isInternal(el)) return 'null';
          if ($scrollIntoView && el.scrollIntoView) {
            el.scrollIntoView({ behavior: 'smooth', block: 'center', inline: 'nearest' });
          }
          _drawHighlight(el);
          return JSON.stringify(_collect(el));
        } catch (e) { return 'null'; }
      })();
      """.trimIndent()
    webView.evaluateJavascript(script) { raw ->
      onResult(parseSelectedFromEval(raw))
    }
  }

  fun querySelector(
    webView: WebView,
    selector: String,
    onResult: (SelectorQueryState) -> Unit,
  ) {
    val trimmed = selector.trim()
    if (trimmed.isEmpty()) {
      onResult(SelectorQueryState())
      return
    }
    val selLit = JSONObject.quote(trimmed)
    val maxResults = AppConfig.MAX_QUERY_RESULTS
    val script =
      """
      (function(){
        try {
          ${helperJs()}
          var list = document.querySelectorAll($selLit);
          var out = [];
          var count = 0;
          for (var i = 0; i < list.length; i++) {
            var el = list[i];
            if (_isInternal(el)) continue;
            count++;
            if (out.length < $maxResults) {
              var txt = (el.textContent || '').replace(/\s+/g, ' ').trim();
              if (txt.length > 60) txt = txt.slice(0, 60) + '…';
              var cs = window.getComputedStyle(el);
              out.push({
                path: _getPath(el),
                tag: (el.tagName || '').toLowerCase(),
                id: el.id || '',
                classes: (typeof el.className === 'string') ? el.className.trim() : '',
                textPreview: txt,
                depth: 0,
                childCount: el.children ? el.children.length : 0,
                isHidden: cs.display === 'none' || cs.visibility === 'hidden'
              });
            }
          }
          if (out.length > 0) {
            var first = _byPath(out[0].path);
            if (first) _drawHighlight(first);
          }
          return JSON.stringify({ matchCount: count, results: out });
        } catch (e) {
          return JSON.stringify({ error: String(e) });
        }
      })();
      """.trimIndent()
    webView.evaluateJavascript(script) { raw ->
      val state = parseQueryResult(trimmed, raw)
      onResult(state)
    }
  }

  fun setInlineStyle(
    webView: WebView,
    path: String,
    property: String,
    value: String,
    onUpdated: (SelectedElementDetails?) -> Unit,
  ) {
    val pathLit = JSONObject.quote(path)
    val propLit = JSONObject.quote(property.trim())
    val valLit = JSONObject.quote(value.trim())
    val script =
      """
      (function(){
        try {
          ${helperJs()}
          var el = _byPath($pathLit);
          if (!el || _isInternal(el)) return 'null';
          if ($valLit === '') {
            el.style.removeProperty($propLit);
          } else {
            el.style.setProperty($propLit, $valLit);
          }
          _drawHighlight(el);
          return JSON.stringify(_collect(el));
        } catch (e) { return 'null'; }
      })();
      """.trimIndent()
    webView.evaluateJavascript(script) { raw -> onUpdated(parseSelectedFromEval(raw)) }
  }

  fun setElementText(
    webView: WebView,
    path: String,
    text: String,
    onUpdated: (SelectedElementDetails?) -> Unit,
  ) {
    val pathLit = JSONObject.quote(path)
    val textLit = JSONObject.quote(text)
    val script =
      """
      (function(){
        try {
          ${helperJs()}
          var el = _byPath($pathLit);
          if (!el || _isInternal(el)) return 'null';
          el.textContent = $textLit;
          _drawHighlight(el);
          return JSON.stringify(_collect(el));
        } catch (e) { return 'null'; }
      })();
      """.trimIndent()
    webView.evaluateJavascript(script) { raw -> onUpdated(parseSelectedFromEval(raw)) }
  }

  fun toggleHideElement(
    webView: WebView,
    path: String,
    onUpdated: (SelectedElementDetails?) -> Unit,
  ) {
    val pathLit = JSONObject.quote(path)
    val script =
      """
      (function(){
        try {
          ${helperJs()}
          var el = _byPath($pathLit);
          if (!el || _isInternal(el)) return 'null';
          var cs = window.getComputedStyle(el);
          if (cs.display === 'none') {
            el.style.display = el.getAttribute('data-wedebug-prev-display') || '';
            el.removeAttribute('data-wedebug-prev-display');
            _drawHighlight(el);
          } else {
            el.setAttribute('data-wedebug-prev-display', el.style.display || '');
            el.style.display = 'none';
            _clearHighlight();
          }
          return JSON.stringify(_collect(el));
        } catch (e) { return 'null'; }
      })();
      """.trimIndent()
    webView.evaluateJavascript(script) { raw -> onUpdated(parseSelectedFromEval(raw)) }
  }

  fun removeElement(webView: WebView, path: String, onDone: (Boolean) -> Unit) {
    val pathLit = JSONObject.quote(path)
    val script =
      """
      (function(){
        try {
          ${helperJs()}
          var el = _byPath($pathLit);
          if (!el || _isInternal(el) || el === document.documentElement || el === document.body) return false;
          _clearHighlight();
          if (el.parentNode) el.parentNode.removeChild(el);
          return true;
        } catch (e) { return false; }
      })();
      """.trimIndent()
    webView.evaluateJavascript(script) { raw -> onDone(raw == "true") }
  }

  fun parsePickedMessage(rawMessage: String): SelectedElementDetails? =
    ElementsDomParser.parsePickedMessage(rawMessage)

  private fun parseSelectedFromEval(rawResult: String?): SelectedElementDetails? =
    ElementsDomParser.parseSelectedFromEval(rawResult)

  private fun parseQueryResult(query: String, rawResult: String?): SelectorQueryState =
    ElementsDomParser.parseQueryResult(query, rawResult)
}
