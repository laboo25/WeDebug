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
      "'line-height','width','height','margin','padding','border','border-radius','box-sizing'," +
      "'flex-direction','justify-content','align-items','gap','z-index','opacity','overflow']"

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
      function _drawHighlight(el) {
        try {
          if (!el || _isInternal(el)) return;
          var rect = el.getBoundingClientRect();
          var box = document.getElementById($boxId);
          if (!box) {
            box = document.createElement('div');
            box.id = $boxId;
            box.style.cssText = 'position:fixed;pointer-events:none;z-index:2147483646;border:2px solid #2F6BFF;background:rgba(47,107,255,0.16);border-radius:3px;box-sizing:border-box;transition:all 80ms ease;';
            (document.body || document.documentElement).appendChild(box);
          }
          var tip = document.getElementById($tipId);
          if (!tip) {
            tip = document.createElement('div');
            tip.id = $tipId;
            tip.style.cssText = 'position:fixed;pointer-events:none;z-index:2147483647;background:#0F172A;color:#FFFFFF;font:600 11px/1.2 monospace;padding:3px 6px;border-radius:4px;white-space:nowrap;box-shadow:0 2px 8px rgba(0,0,0,0.28);max-width:92vw;overflow:hidden;text-overflow:ellipsis;';
            (document.body || document.documentElement).appendChild(tip);
          }
          box.style.left = rect.left + 'px';
          box.style.top = rect.top + 'px';
          box.style.width = Math.max(2, rect.width) + 'px';
          box.style.height = Math.max(2, rect.height) + 'px';
          box.style.display = 'block';
          tip.textContent = _shortLabel(el) + ' · ' + Math.round(rect.width) + '×' + Math.round(rect.height);
          var tipTop = rect.top > 28 ? (rect.top - 24) : (rect.bottom + 4);
          if (tipTop > window.innerHeight - 24) tipTop = Math.max(4, window.innerHeight - 24);
          tip.style.left = Math.max(4, Math.min(rect.left, window.innerWidth - 180)) + 'px';
          tip.style.top = Math.max(4, tipTop) + 'px';
          tip.style.display = 'block';
        } catch (e) {}
      }
      function _clearHighlight() {
        var b = document.getElementById($boxId); if (b && b.parentNode) b.parentNode.removeChild(b);
        var t = document.getElementById($tipId); if (t && t.parentNode) t.parentNode.removeChild(t);
      }
      function _pf(v) { return parseFloat(v) || 0; }
      function _collect(el) {
        if (!el || _isInternal(el)) return null;
        var rect = el.getBoundingClientRect();
        var cs = window.getComputedStyle(el);
        var attrs = [];
        if (el.attributes) {
          for (var i = 0; i < el.attributes.length && i < 32; i++) {
            var a = el.attributes[i];
            var av = a.value || '';
            if (av.length > 260) av = av.slice(0, 260) + '…';
            attrs.push({ name: a.name, value: av });
          }
        }
        var props = $COMPUTED_PROPS_JS;
        var styles = [];
        for (var j = 0; j < props.length; j++) {
          var p = props[j];
          var val = cs.getPropertyValue(p);
          if (val) styles.push({ name: p, value: val });
        }
        var parentRef = null;
        if (el.parentElement && !_isInternal(el.parentElement)) {
          parentRef = { path: _getPath(el.parentElement), label: _shortLabel(el.parentElement) };
        }
        var childRefs = [];
        for (var k = 0; k < el.children.length && k < 12; k++) {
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
          computedStyles: styles,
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
          el.style.setProperty($propLit, $valLit);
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
