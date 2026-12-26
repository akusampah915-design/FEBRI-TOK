package com.kingfebri.febritok.minivids.data.model

import org.json.JSONArray
import org.json.JSONObject

data class VideoItem(
    val id: String,
    val title: String,
    val author: String,
    val videoUrl: String,
    val tag: String = "MiniVids"
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("author", author)
        put("video_url", videoUrl)
        put("tag", tag)
    }

    companion object {
        fun fromJson(obj: JSONObject, fallbackIndex: Int = 0): VideoItem? {
            val url = obj.optString("video_url").trim()
                .ifEmpty { obj.optString("videoUrl").trim() }
                .ifEmpty { obj.optString("url").trim() }
            if (url.isEmpty()) return null

            val rawId = obj.optString("id").trim()
            val id = rawId.ifEmpty { url.hashCode().toString() }
            val title = obj.optString("title").trim()
                .ifEmpty { "Video #${fallbackIndex + 1}" }
            val author = obj.optString("author").trim()
                .ifEmpty { "kreator" }
            val tag = obj.optString("tag").trim()
                .ifEmpty { obj.optString("category").trim() }
                .ifEmpty { "MiniVids" }

            return VideoItem(
                id = id,
                title = title,
                author = author,
                videoUrl = url,
                tag = tag
            )
        }

        fun listToJsonString(items: List<VideoItem>): String {
            val array = JSONArray()
            items.forEach { array.put(it.toJson()) }
            return array.toString()
        }

        fun listFromJsonString(json: String): List<VideoItem> {
            if (json.isBlank()) return emptyList()
            return try {
                val array = JSONArray(json)
                val result = mutableListOf<VideoItem>()
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    fromJson(obj, i)?.let { result.add(it) }
                }
                result
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}
