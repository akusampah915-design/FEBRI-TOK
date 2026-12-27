package com.kingfebri.febritok.minivids.data.network

import com.kingfebri.febritok.minivids.data.model.VideoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

object VideoApiClient {
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 15_000

    private val ARRAY_KEYS = listOf(
        "videos", "data", "items", "results", "feed", "list", "records", "clips", "media", "posts"
    )

    suspend fun fetchVideos(apiUrl: String): Result<List<VideoItem>> = withContext(Dispatchers.IO) {
        val trimmed = apiUrl.trim()
        if (trimmed.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("URL API belum diatur"))
        }
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            return@withContext Result.failure(
                IllegalArgumentException("URL harus diawali http:// atau https://")
            )
        }

        var connection: HttpURLConnection? = null
        try {
            val url = URL(trimmed)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "FEBRI-TOK/1.1")
            }

            val code = connection.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(
                    IllegalStateException("Server merespons dengan kode HTTP $code")
                )
            }

            val body = BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8)).use {
                it.readText()
            }

            val parsed = parseVideoJson(body)
            if (parsed.isEmpty()) {
                return@withContext Result.failure(
                    IllegalStateException("Data JSON kosong atau field URL video tidak ditemukan")
                )
            }
            Result.success(parsed)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    private fun parseVideoJson(raw: String): List<VideoItem> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return emptyList()

        return when {
            trimmed.startsWith("[") -> parseArray(JSONArray(trimmed))
            trimmed.startsWith("{") -> {
                val root = JSONObject(trimmed)
                val extracted = extractArrayFromObject(root)
                if (extracted != null) {
                    parseArray(extracted)
                } else {
                    // Single video JSON object fallback
                    listOfNotNull(VideoItem.fromJson(root, 0))
                }
            }
            else -> emptyList()
        }
    }

    private fun extractArrayFromObject(obj: JSONObject): JSONArray? {
        for (key in ARRAY_KEYS) {
            val direct = obj.optJSONArray(key)
            if (direct != null) return direct
        }
        // Check one level deeper (e.g., { "data": { "videos": [...] } })
        for (key in listOf("data", "result", "payload", "response")) {
            val nested = obj.optJSONObject(key) ?: continue
            for (innerKey in ARRAY_KEYS) {
                val arr = nested.optJSONArray(innerKey)
                if (arr != null) return arr
            }
        }
        // Fallback: first JSONArray property found
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val candidate = obj.optJSONArray(key)
            if (candidate != null && candidate.length() > 0) return candidate
        }
        return null
    }

    private fun parseArray(array: JSONArray): List<VideoItem> {
        val items = mutableListOf<VideoItem>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i)
            if (obj != null) {
                VideoItem.fromJson(obj, i)?.let { items.add(it) }
            } else {
                // Support simple string arrays of URLs: ["https://.../a.mp4", ...]
                val rawUrl = array.optString(i).trim()
                if (VideoItem.isPlayableUri(rawUrl)) {
                    items.add(
                        VideoItem(
                            id = "vid_${rawUrl.hashCode()}",
                            title = "Video #${i + 1}",
                            author = "febritok",
                            videoUrl = rawUrl,
                            tag = "FEBRI TOK"
                        )
                    )
                }
            }
        }
        return items
    }
}
