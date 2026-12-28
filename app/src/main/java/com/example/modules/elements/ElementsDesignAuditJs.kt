package com.example.modules.elements

import com.example.core.model.CssPropertyEntry
import com.example.core.model.CssSheetEntry
import com.example.core.model.PageColorEntry
import com.example.core.model.PageFontEntry
import org.json.JSONArray

/**
 * Generates fast, CORS-safe JS collectors for page stylesheets, CSS variables,
 * rendered fonts, and color palette extraction, plus safe Kotlin JSON parsers.
 */
internal object ElementsDesignAuditJs {
  fun collectorJs(): String =
    """
      var cssSheets = [];
      var cssVarMap = {};
      var cssVarCount = 0;
      try {
        var sheets = doc.styleSheets || [];
        for (var si = 0; si < sheets.length && si < 40; si++) {
          var sh = sheets[si];
          var isInline = !sh.href;
          var src = sh.href || (sh.ownerNode && sh.ownerNode.id ? ('<style#' + sh.ownerNode.id + '>') : ('<style> #' + (si + 1)));
          var crossOrigin = false;
          var ruleCount = 0;
          var previews = [];
          try {
            var rules = sh.cssRules || [];
            ruleCount = rules.length;
            for (var ri = 0; ri < rules.length; ri++) {
              var r = rules[ri];
              if (previews.length < 8 && r.cssText) {
                var rt = r.cssText.replace(/\s+/g, ' ').trim();
                previews.push(rt.length > 160 ? rt.slice(0, 160) + '…' : rt);
              }
              if (r.style && r.selectorText && (r.selectorText.indexOf(':root') !== -1 || r.selectorText === 'html')) {
                for (var vi = 0; vi < r.style.length; vi++) {
                  var prop = r.style[vi];
                  if (prop && prop.indexOf('--') === 0 && (cssVarCount < 80 || Object.prototype.hasOwnProperty.call(cssVarMap, prop))) {
                    var val = (r.style.getPropertyValue(prop) || '').trim();
                    if (val) {
                      if (!Object.prototype.hasOwnProperty.call(cssVarMap, prop)) cssVarCount++;
                      cssVarMap[prop] = val;
                    }
                  }
                }
              }
            }
          } catch (ce) {
            crossOrigin = true;
          }
          cssSheets.push({
            source: src,
            ruleCount: ruleCount,
            isInline: isInline,
            isCrossOrigin: crossOrigin,
            previewRules: previews
          });
        }
        if (root && root.style) {
          for (var rvi = 0; rvi < root.style.length; rvi++) {
            var rp = root.style[rvi];
            if (rp && rp.indexOf('--') === 0 && (cssVarCount < 80 || Object.prototype.hasOwnProperty.call(cssVarMap, rp))) {
              var rv = (root.style.getPropertyValue(rp) || '').trim();
              if (rv) {
                if (!Object.prototype.hasOwnProperty.call(cssVarMap, rp)) cssVarCount++;
                cssVarMap[rp] = rv;
              }
            }
          }
        }
      } catch (e) {}
      var cssVars = [];
      for (var vk in cssVarMap) {
        if (Object.prototype.hasOwnProperty.call(cssVarMap, vk)) {
          cssVars.push({ name: vk, value: cssVarMap[vk] });
        }
      }

      var fontStatusMap = {};
      try {
        if (doc.fonts && doc.fonts.forEach) {
          doc.fonts.forEach(function(ff) {
            var fam = (ff.family || '').replace(/^["']|["']$/g, '').trim();
            if (!fam) return;
            var key = fam.toLowerCase();
            if (!fontStatusMap[key] || ff.status === 'loaded') {
              fontStatusMap[key] = ff.status || 'loaded';
            }
          });
        }
      } catch (e) {}

      function _toHex(rgbStr) {
        if (!rgbStr) return null;
        var m = rgbStr.match(/rgba?\(([\d.]+)[,\s]+([\d.]+)[,\s]+([\d.]+)(?:[,/\s]+([\d.]+))?\)/i);
        if (!m) return null;
        var a = m[4] !== undefined ? parseFloat(m[4]) : 1;
        if (isNaN(a) || a <= 0.01) return null;
        function h(v) {
          var n = Math.max(0, Math.min(255, Math.round(parseFloat(v) || 0)));
          return (n < 16 ? '0' : '') + n.toString(16).toUpperCase();
        }
        var hex = '#' + h(m[1]) + h(m[2]) + h(m[3]);
        if (a < 0.995) hex += h(a * 255);
        return { hex: hex, rgba: rgbStr.replace(/\s+/g, ' ').trim() };
      }

      var fontStats = {};
      var colorStats = {};
      function _recordColor(raw, role) {
        var c = _toHex(raw);
        if (!c) return;
        var entry = colorStats[c.hex];
        if (!entry) {
          entry = { hex: c.hex, rgba: c.rgba, count: 0, roles: {} };
          colorStats[c.hex] = entry;
        }
        entry.count += 1;
        entry.roles[role] = true;
      }

      try {
        var scanEls = doc.querySelectorAll('*');
        var scanLimit = Math.min(scanEls.length, 480);
        for (var ei = 0; ei < scanLimit; ei++) {
          var el = scanEls[ei];
          if (isSkip(el)) continue;
          var tagName = (el.tagName || '').toLowerCase();
          if (tagName === 'script' || tagName === 'style' || tagName === 'meta' || tagName === 'link' || tagName === 'head' || tagName === 'title') continue;
          var st = window.getComputedStyle(el);
          if (!st || st.display === 'none') continue;
          _recordColor(st.color, 'text');
          _recordColor(st.backgroundColor, 'bg');
          var bw = parseFloat(st.borderTopWidth) || 0;
          if (bw > 0) _recordColor(st.borderTopColor, 'border');

          var fRaw = (st.fontFamily || '').split(',')[0].replace(/^["']|["']$/g, '').trim();
          if (fRaw) {
            var fk = fRaw.toLowerCase();
            var fe = fontStats[fk];
            if (!fe) {
              fe = { family: fRaw, count: 0, weights: {}, sizes: {}, status: fontStatusMap[fk] || 'system' };
              fontStats[fk] = fe;
            }
            fe.count += 1;
            if (st.fontWeight) fe.weights[st.fontWeight] = true;
            if (st.fontSize) fe.sizes[st.fontSize] = true;
          }
        }
      } catch (e) {}

      var pageFonts = [];
      for (var fKey in fontStats) {
        if (Object.prototype.hasOwnProperty.call(fontStats, fKey)) {
          var it = fontStats[fKey];
          pageFonts.push({
            family: it.family,
            count: it.count,
            weights: Object.keys(it.weights).sort().slice(0, 6),
            sizes: Object.keys(it.sizes).slice(0, 6),
            status: it.status
          });
        }
      }
      pageFonts.sort(function(a, b) { return b.count - a.count; });
      if (pageFonts.length > 40) pageFonts = pageFonts.slice(0, 40);

      var pageColors = [];
      for (var cKey in colorStats) {
        if (Object.prototype.hasOwnProperty.call(colorStats, cKey)) {
          var ce2 = colorStats[cKey];
          pageColors.push({
            hex: ce2.hex,
            rgba: ce2.rgba,
            count: ce2.count,
            roles: Object.keys(ce2.roles)
          });
        }
      }
      pageColors.sort(function(a, b) { return b.count - a.count; });
      if (pageColors.length > 60) pageColors = pageColors.slice(0, 60);
    """.trimIndent()

  fun parseCssSheets(array: JSONArray?): List<CssSheetEntry> {
    if (array == null) return emptyList()
    return buildList {
      for (i in 0 until array.length()) {
        val obj = array.optJSONObject(i) ?: continue
        val rulesArr = obj.optJSONArray("previewRules")
        val previews = buildList {
          if (rulesArr != null) {
            for (j in 0 until rulesArr.length()) {
              val line = rulesArr.optString(j)
              if (line.isNotBlank()) add(line)
            }
          }
        }
        add(
          CssSheetEntry(
            source = obj.optString("source"),
            ruleCount = obj.optInt("ruleCount", 0),
            isInline = obj.optBoolean("isInline", false),
            isCrossOrigin = obj.optBoolean("isCrossOrigin", false),
            previewRules = previews,
          ),
        )
      }
    }
  }

  fun parseCssVars(array: JSONArray?): List<CssPropertyEntry> {
    if (array == null) return emptyList()
    return buildList {
      for (i in 0 until array.length()) {
        val obj = array.optJSONObject(i) ?: continue
        val name = obj.optString("name")
        if (name.isNotBlank()) {
          add(CssPropertyEntry(name = name, value = obj.optString("value")))
        }
      }
    }
  }

  fun parseFonts(array: JSONArray?): List<PageFontEntry> {
    if (array == null) return emptyList()
    return buildList {
      for (i in 0 until array.length()) {
        val obj = array.optJSONObject(i) ?: continue
        val family = obj.optString("family")
        if (family.isBlank()) continue
        add(
          PageFontEntry(
            family = family,
            count = obj.optInt("count", 0),
            weights = parseStringList(obj.optJSONArray("weights")),
            sizes = parseStringList(obj.optJSONArray("sizes")),
            status = obj.optString("status", "system"),
          ),
        )
      }
    }
  }

  fun parseColors(array: JSONArray?): List<PageColorEntry> {
    if (array == null) return emptyList()
    return buildList {
      for (i in 0 until array.length()) {
        val obj = array.optJSONObject(i) ?: continue
        val hex = obj.optString("hex")
        if (hex.isBlank()) continue
        add(
          PageColorEntry(
            hex = hex,
            rgba = obj.optString("rgba"),
            count = obj.optInt("count", 0),
            roles = parseStringList(obj.optJSONArray("roles")).toSet(),
          ),
        )
      }
    }
  }

  private fun parseStringList(array: JSONArray?): List<String> {
    if (array == null) return emptyList()
    return buildList {
      for (i in 0 until array.length()) {
        val s = array.optString(i)
        if (s.isNotBlank()) add(s)
      }
    }
  }
}
