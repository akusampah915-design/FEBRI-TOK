package com.kingfebri.febritok.minivids.data.model

import org.json.JSONArray
import org.json.JSONObject

data class VideoComment(
    val id: String,
    val videoId: String,
    val authorId: String,
    val authorName: String,
    val text: String,
    val timestamp: Long,
    val isMine: Boolean = false
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("videoId", videoId)
        put("authorId", authorId)
        put("authorName", authorName)
        put("text", text)
        put("timestamp", timestamp)
        put("isMine", isMine)
    }

    companion object {
        fun fromJson(obj: JSONObject): VideoComment? {
            val text = obj.optString("text").trim()
            if (text.isEmpty()) return null
            return VideoComment(
                id = obj.optString("id").ifEmpty { "c_${System.currentTimeMillis()}" },
                videoId = obj.optString("videoId"),
                authorId = obj.optString("authorId"),
                authorName = obj.optString("authorName").ifEmpty { "Pengguna" },
                text = text,
                timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                isMine = obj.optBoolean("isMine", false)
            )
        }

        fun listToJsonString(items: List<VideoComment>): String {
            val array = JSONArray()
            items.forEach { array.put(it.toJson()) }
            return array.toString()
        }

        fun listFromJsonString(raw: String): List<VideoComment> {
            if (raw.isBlank()) return emptyList()
            return try {
                val array = JSONArray(raw)
                val result = mutableListOf<VideoComment>()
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
