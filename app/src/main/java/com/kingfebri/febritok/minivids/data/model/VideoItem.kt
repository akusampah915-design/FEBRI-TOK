package com.kingfebri.febritok.minivids.data.model

import org.json.JSONArray
import org.json.JSONObject

enum class MediaType {
    DIRECT_VIDEO,
    YOUTUBE,
    WEB_FALLBACK
}

data class VideoItem(
    val id: String,
    val title: String,
    val author: String,
    val videoUrl: String,
    val tag: String = "FEBRI TOK",
    val isLocal: Boolean = videoUrl.startsWith("content://") || videoUrl.startsWith("file://"),
    val mediaType: MediaType = MediaType.DIRECT_VIDEO,
    val thumbnailUrl: String = "",
    val youtubeId: String = "",
    val sourceId: String = ""
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("author", author)
        put("video_url", videoUrl)
        put("tag", tag)
        put("is_local", isLocal)
        put("media_type", mediaType.name)
        put("thumbnail_url", thumbnailUrl)
        put("youtube_id", youtubeId)
        put("source_id", sourceId)
    }

    companion object {
        private val URL_KEYS = listOf(
            "video_url", "videoUrl", "url", "src", "stream_url",
            "streamUrl", "media_url", "mediaUrl", "link", "file", "mp4", "hls", "m3u8"
        )
        private val ID_KEYS = listOf("id", "_id", "video_id", "videoId", "uid")
        private val TITLE_KEYS = listOf("title", "caption", "description", "desc", "name", "text")
        private val AUTHOR_KEYS = listOf(
            "author", "creator", "username", "user", "channel", "owner", "author_name"
        )
        private val THUMB_KEYS = listOf(
            "thumbnail_url", "thumbnailUrl", "thumbnail", "thumb", "poster", "cover", "image", "picture"
        )
        private val TAG_KEYS = listOf("tag", "category", "hashtag", "genre", "topic", "tags")

        fun isPlayableUri(value: String): Boolean {
            val lower = value.trim().lowercase()
            return lower.startsWith("http://") ||
                lower.startsWith("https://") ||
                lower.startsWith("content://") ||
                lower.startsWith("file://")
        }

        private fun firstNonEmptyString(obj: JSONObject, keys: List<String>): String {
            for (key in keys) {
                val raw = obj.opt(key) ?: continue
                when (raw) {
                    is String -> {
                        val cleaned = raw.trim()
                        if (cleaned.isNotEmpty() && cleaned != "null") return cleaned
                    }
                    is Number -> return raw.toString()
                    is JSONObject -> {
                        val nested = raw.optString("username").trim()
                            .ifEmpty { raw.optString("name").trim() }
                            .ifEmpty { raw.optString("displayName").trim() }
                            .ifEmpty { raw.optString("url").trim() }
                            .ifEmpty { raw.optString("src").trim() }
                        if (nested.isNotEmpty() && nested != "null") return nested
                    }
                    is JSONArray -> {
                        val first = raw.optString(0).trim()
                        if (first.isNotEmpty() && first != "null") return first
                    }
                }
            }
            return ""
        }

        fun fromJson(obj: JSONObject, fallbackIndex: Int = 0): VideoItem? {
            val url = firstNonEmptyString(obj, URL_KEYS)
            if (url.isEmpty() || !isPlayableUri(url)) return null

            val rawId = firstNonEmptyString(obj, ID_KEYS)
            val id = rawId.ifEmpty { "vid_${url.hashCode()}" }
            val title = firstNonEmptyString(obj, TITLE_KEYS)
                .ifEmpty { "Video #${fallbackIndex + 1}" }
            val author = firstNonEmptyString(obj, AUTHOR_KEYS)
                .ifEmpty { if (url.startsWith("content://") || url.startsWith("file://")) "febritok" else "kreator" }
            val thumb = firstNonEmptyString(obj, THUMB_KEYS)
            val tag = firstNonEmptyString(obj, TAG_KEYS)
                .ifEmpty { "FEBRI TOK" }
            val isLocal = obj.optBoolean("is_local", false) ||
                url.startsWith("content://") ||
                url.startsWith("file://")
            val rawType = obj.optString("media_type").trim()
            val mediaType = try {
                if (rawType.isNotEmpty()) MediaType.valueOf(rawType) else MediaType.DIRECT_VIDEO
            } catch (_: Exception) {
                MediaType.DIRECT_VIDEO
            }
            val youtubeId = obj.optString("youtube_id").trim()
            val sourceId = obj.optString("source_id").trim()

            return VideoItem(
                id = id,
                title = title,
                author = author,
                videoUrl = url,
                tag = tag,
                isLocal = isLocal,
                mediaType = mediaType,
                thumbnailUrl = thumb,
                youtubeId = youtubeId,
                sourceId = sourceId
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
