package com.example.modules.elements

import com.example.core.config.AppConfig
import com.example.core.model.CssPropertyEntry
import com.example.core.model.DomTreeNode
import com.example.core.model.ElementAttributeEntry
import com.example.core.model.ElementBoxModel
import com.example.core.model.ElementNodeRef
import com.example.core.model.SelectedElementDetails
import com.example.core.model.SelectorQueryState
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener

/**
 * Safe JSON parser for Elements DOM inspection, picker events, and CSS selector queries.
 */
internal object ElementsDomParser {
  fun parsePickedMessage(rawMessage: String): SelectedElementDetails? {
    if (!rawMessage.startsWith(AppConfig.ELEMENTS_LOG_PREFIX)) return null
    val json = rawMessage.removePrefix(AppConfig.ELEMENTS_LOG_PREFIX)
    return try {
      val obj = JSONObject(json)
      if (obj.optString("type") != "picked") return null
      val el = obj.optJSONObject("element") ?: return null
      parseSelectedObject(el)
    } catch (_: Exception) {
      null
    }
  }

  fun parseSelectedFromEval(rawResult: String?): SelectedElementDetails? {
    if (rawResult.isNullOrBlank() || rawResult == "null") return null
    return try {
      val decoded = JSONTokener(rawResult).nextValue()
      val jsonText = decoded as? String ?: return null
      if (jsonText == "null") return null
      parseSelectedObject(JSONObject(jsonText))
    } catch (_: Exception) {
      null
    }
  }

  fun parseQueryResult(query: String, rawResult: String?): SelectorQueryState {
    if (rawResult.isNullOrBlank() || rawResult == "null") {
      return SelectorQueryState(query = query, executed = true)
    }
    return try {
      val decoded = JSONTokener(rawResult).nextValue() as? String
        ?: return SelectorQueryState(query = query, executed = true)
      val obj = JSONObject(decoded)
      if (obj.has("error")) {
        return SelectorQueryState(query = query, error = obj.optString("error"), executed = true)
      }
      val results = parseDomNodes(obj.optJSONArray("results"))
      SelectorQueryState(
        query = query,
        matchCount = obj.optInt("matchCount", results.size),
        results = results,
        executed = true,
      )
    } catch (e: Exception) {
      SelectorQueryState(query = query, error = e.message ?: "Invalid selector", executed = true)
    }
  }

  fun parseDomNodes(array: JSONArray?): List<DomTreeNode> {
    if (array == null) return emptyList()
    return buildList {
      for (i in 0 until array.length()) {
        val item = array.optJSONObject(i) ?: continue
        add(
          DomTreeNode(
            path = item.optString("path"),
            tag = item.optString("tag"),
            id = item.optString("id"),
            classes = item.optString("classes"),
            textPreview = item.optString("textPreview"),
            depth = item.optInt("depth", 0),
            childCount = item.optInt("childCount", 0),
            isHidden = item.optBoolean("isHidden", false),
          ),
        )
      }
    }
  }

  private fun parseSelectedObject(obj: JSONObject): SelectedElementDetails {
    val bm = obj.optJSONObject("boxModel")
    val boxModel =
      if (bm != null) {
        ElementBoxModel(
          width = bm.optDouble("width", 0.0).toFloat(),
          height = bm.optDouble("height", 0.0).toFloat(),
          marginTop = bm.optDouble("mt", 0.0).toFloat(),
          marginRight = bm.optDouble("mr", 0.0).toFloat(),
          marginBottom = bm.optDouble("mb", 0.0).toFloat(),
          marginLeft = bm.optDouble("ml", 0.0).toFloat(),
          borderTop = bm.optDouble("bt", 0.0).toFloat(),
          borderRight = bm.optDouble("br", 0.0).toFloat(),
          borderBottom = bm.optDouble("bb", 0.0).toFloat(),
          borderLeft = bm.optDouble("bl", 0.0).toFloat(),
          paddingTop = bm.optDouble("pt", 0.0).toFloat(),
          paddingRight = bm.optDouble("pr", 0.0).toFloat(),
          paddingBottom = bm.optDouble("pb", 0.0).toFloat(),
          paddingLeft = bm.optDouble("pl", 0.0).toFloat(),
        )
      } else {
        ElementBoxModel()
      }
    val parentObj = obj.optJSONObject("parentRef")
    val parentRef =
      parentObj?.let { ElementNodeRef(it.optString("path"), it.optString("label")) }
    val children =
      obj.optJSONArray("childRefs")?.let { arr ->
        buildList {
          for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            add(ElementNodeRef(item.optString("path"), item.optString("label")))
          }
        }
      } ?: emptyList()
    val attrs =
      obj.optJSONArray("attributes")?.let { arr ->
        buildList {
          for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            add(ElementAttributeEntry(item.optString("name"), item.optString("value")))
          }
        }
      } ?: emptyList()
    val inlineStyles =
      obj.optJSONArray("inlineStyles")?.let { arr ->
        buildList {
          for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            add(CssPropertyEntry(item.optString("name"), item.optString("value")))
          }
        }
      } ?: emptyList()
    val styles =
      obj.optJSONArray("computedStyles")?.let { arr ->
        buildList {
          for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            add(CssPropertyEntry(item.optString("name"), item.optString("value")))
          }
        }
      } ?: emptyList()
    val ancestors =
      obj.optJSONArray("ancestorTrail")?.let { arr ->
        buildList {
          for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            add(ElementNodeRef(item.optString("path"), item.optString("label")))
          }
        }
      } ?: emptyList()
    val prevSiblingRef =
      obj.optJSONObject("prevSiblingRef")?.let { ElementNodeRef(it.optString("path"), it.optString("label")) }
    val nextSiblingRef =
      obj.optJSONObject("nextSiblingRef")?.let { ElementNodeRef(it.optString("path"), it.optString("label")) }
    return SelectedElementDetails(
      path = obj.optString("path"),
      tag = obj.optString("tag"),
      id = obj.optString("id"),
      classes = obj.optString("classes"),
      selector = obj.optString("selector"),
      textContent = obj.optString("textContent"),
      outerHtml = obj.optString("outerHtml"),
      isHidden = obj.optBoolean("isHidden"),
      boxModel = boxModel,
      attributes = attrs,
      inlineStyles = inlineStyles,
      computedStyles = styles,
      ancestorTrail = ancestors,
      prevSiblingRef = prevSiblingRef,
      nextSiblingRef = nextSiblingRef,
      parentRef = parentRef,
      childRefs = children,
    )
  }
}
