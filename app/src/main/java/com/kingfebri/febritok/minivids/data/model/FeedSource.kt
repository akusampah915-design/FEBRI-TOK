package com.kingfebri.febritok.minivids.data.model

import org.json.JSONArray
import org.json.JSONObject

data class FeedSource(
    val id: String,
    val url: String,
    val enabled: Boolean = true,
    val headerName: String = "",
    val headerValue: String = ""
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("url", url)
        put("enabled", enabled)
        put("headerName", headerName)
        put("headerValue", headerValue)
    }

    companion object {
        fun fromJson(obj: JSONObject): FeedSource? {
            val url = obj.optString("url").trim()
            if (url.isEmpty()) return null
            val id = obj.optString("id").trim().ifEmpty { "src_${url.hashCode()}" }
            return FeedSource(
                id = id,
                url = url,
                enabled = obj.optBoolean("enabled", true),
                headerName = obj.optString("headerName").trim(),
                headerValue = obj.optString("headerValue").trim()
            )
        }

        fun listToJsonString(items: List<FeedSource>): String {
            val array = JSONArray()
            items.forEach { array.put(it.toJson()) }
            return array.toString()
        }

        fun listFromJsonString(raw: String): List<FeedSource> {
            if (raw.isBlank()) return emptyList()
            return try {
                val array = JSONArray(raw)
                val result = mutableListOf<FeedSource>()
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    fromJson(obj)?.let { result.add(it) }
                }
                result
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}
