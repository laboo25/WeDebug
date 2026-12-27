package com.example.modules.elements

import com.example.core.config.AppConfig
import org.json.JSONObject

/**
 * Generates the DevTools-style multi-layer Box Model highlight overlay JS
 * (margin amber, border yellow, padding emerald, content blue + rich tooltip).
 */
internal object ElementsOverlayJs {
  fun drawHighlightFunction(): String {
    val boxId = JSONObject.quote(AppConfig.ELEMENTS_HIGHLIGHT_ID)
    val tipId = JSONObject.quote(AppConfig.ELEMENTS_TOOLTIP_ID)
    return """
      function _drawHighlight(el) {
        try {
          if (!el || _isInternal(el)) return;
          var rect = el.getBoundingClientRect();
          var cs = window.getComputedStyle(el);
          var mt = _pf(cs.marginTop), mr = _pf(cs.marginRight), mb = _pf(cs.marginBottom), ml = _pf(cs.marginLeft);
          var bt = _pf(cs.borderTopWidth), br = _pf(cs.borderRightWidth), bb = _pf(cs.borderBottomWidth), bl = _pf(cs.borderLeftWidth);
          var pt = _pf(cs.paddingTop), pr = _pf(cs.paddingRight), pb = _pf(cs.paddingBottom), pl = _pf(cs.paddingLeft);

          var box = document.getElementById($boxId);
          if (!box) {
            box = document.createElement('div');
            box.id = $boxId;
            box.style.cssText = 'position:fixed;pointer-events:none;z-index:2147483646;box-sizing:border-box;overflow:visible;';
            var padLayer = document.createElement('div');
            padLayer.setAttribute('data-layer', 'padding');
            padLayer.style.cssText = 'position:absolute;box-sizing:border-box;border-style:solid;border-color:rgba(16,185,129,0.34);pointer-events:none;';
            var contentLayer = document.createElement('div');
            contentLayer.setAttribute('data-layer', 'content');
            contentLayer.style.cssText = 'position:absolute;box-sizing:border-box;background:rgba(47,107,255,0.22);border:1.5px solid #2F6BFF;pointer-events:none;';
            box.appendChild(padLayer);
            box.appendChild(contentLayer);
            (document.body || document.documentElement).appendChild(box);
          }

          box.style.left = (rect.left - ml) + 'px';
          box.style.top = (rect.top - mt) + 'px';
          box.style.width = Math.max(2, rect.width + ml + mr) + 'px';
          box.style.height = Math.max(2, rect.height + mt + mb) + 'px';
          box.style.borderStyle = 'solid';
          box.style.borderColor = 'rgba(245,158,11,0.28)';
          box.style.borderTopWidth = Math.max(0, mt) + 'px';
          box.style.borderRightWidth = Math.max(0, mr) + 'px';
          box.style.borderBottomWidth = Math.max(0, mb) + 'px';
          box.style.borderLeftWidth = Math.max(0, ml) + 'px';
          box.style.display = 'block';

          var padEl = box.querySelector('[data-layer="padding"]');
          if (padEl) {
            padEl.style.left = bl + 'px';
            padEl.style.top = bt + 'px';
            padEl.style.width = Math.max(0, rect.width - bl - br) + 'px';
            padEl.style.height = Math.max(0, rect.height - bt - bb) + 'px';
            padEl.style.borderTopWidth = Math.max(0, pt) + 'px';
            padEl.style.borderRightWidth = Math.max(0, pr) + 'px';
            padEl.style.borderBottomWidth = Math.max(0, pb) + 'px';
            padEl.style.borderLeftWidth = Math.max(0, pl) + 'px';
          }
          var contentEl = box.querySelector('[data-layer="content"]');
          if (contentEl) {
            contentEl.style.left = (bl + pl) + 'px';
            contentEl.style.top = (bt + pt) + 'px';
            contentEl.style.width = Math.max(1, rect.width - bl - br - pl - pr) + 'px';
            contentEl.style.height = Math.max(1, rect.height - bt - bb - pt - pb) + 'px';
          }

          var tip = document.getElementById($tipId);
          if (!tip) {
            tip = document.createElement('div');
            tip.id = $tipId;
            tip.style.cssText = 'position:fixed;pointer-events:none;z-index:2147483647;background:#141414;color:#F8F8F8;font:600 11px/1.25 monospace;padding:4px 7px;border-radius:6px;white-space:nowrap;box-shadow:0 4px 12px rgba(0,0,0,0.32);max-width:92vw;overflow:hidden;text-overflow:ellipsis;';
            (document.body || document.documentElement).appendChild(tip);
          }
          var fsz = cs.fontSize ? (' · ' + cs.fontSize) : '';
          tip.textContent = _shortLabel(el) + ' · ' + Math.round(rect.width) + '×' + Math.round(rect.height) + fsz;
          var tipTop = rect.top > 34 ? (rect.top - mt - 28) : (rect.bottom + mb + 6);
          if (tipTop < 4) tipTop = Math.min(window.innerHeight - 28, rect.bottom + 6);
          if (tipTop > window.innerHeight - 26) tipTop = Math.max(4, window.innerHeight - 28);
          tip.style.left = Math.max(4, Math.min(rect.left, window.innerWidth - 200)) + 'px';
          tip.style.top = tipTop + 'px';
          tip.style.display = 'block';
        } catch (e) {}
      }
      function _clearHighlight() {
        var b = document.getElementById($boxId); if (b && b.parentNode) b.parentNode.removeChild(b);
        var t = document.getElementById($tipId); if (t && t.parentNode) t.parentNode.removeChild(t);
      }
    """.trimIndent()
  }
}
