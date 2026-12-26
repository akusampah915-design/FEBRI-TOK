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
                setRequestProperty("User-Agent", "MiniVids-FEBRI-TOK/1.0")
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
                    IllegalStateException("Data JSON kosong atau format video_url tidak valid")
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

        val array: JSONArray = when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val obj = JSONObject(trimmed)
                obj.optJSONArray("videos")
                    ?: obj.optJSONArray("data")
                    ?: obj.optJSONArray("items")
                    ?: return emptyList()
            }
            else -> return emptyList()
        }

        val items = mutableListOf<VideoItem>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            VideoItem.fromJson(obj, i)?.let { items.add(it) }
        }
        return items
    }
}
