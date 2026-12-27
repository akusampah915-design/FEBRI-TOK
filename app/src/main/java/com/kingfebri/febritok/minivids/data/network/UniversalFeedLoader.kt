package com.kingfebri.febritok.minivids.data.network

import com.kingfebri.febritok.minivids.data.model.FeedSource
import com.kingfebri.febritok.minivids.data.model.MediaType
import com.kingfebri.febritok.minivids.data.model.VideoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URI
import java.net.URL
import java.net.UnknownHostException
import kotlin.math.abs

object UniversalFeedLoader {
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 15_000
    private const val MAX_JSON_DEPTH = 8
    private const val MAX_ITEMS_PER_SOURCE = 250
    private const val MAX_BODY_CHARS = 2_000_000

    private val DIRECT_VIDEO_EXTENSIONS = setOf(
        ".mp4", ".webm", ".mkv", ".mov", ".m4v", ".3gp"
    )
    private val PLAYLIST_EXTENSIONS = setOf(".m3u", ".m3u8")
    private val NON_VIDEO_EXTENSIONS = setOf(
        ".jpg", ".jpeg", ".png", ".webp", ".gif", ".svg", ".ico", ".bmp",
        ".css", ".js", ".woff", ".woff2", ".ttf", ".pdf", ".zip", ".rar"
    )
    private val VARIANT_ARRAY_KEYS = setOf(
        "video_files", "sources", "variants", "streams", "qualities",
        "formats", "renditions", "mp4_urls", "urls", "files"
    )
    private val YOUTUBE_ID_REGEX = Regex("^[A-Za-z0-9_-]{6,15}$")
    private val QUALITY_REGEX = Regex("(\\d{3,4})\\s*p?", RegexOption.IGNORE_CASE)
    private val TVG_LOGO_REGEX = Regex("tvg-logo=\"([^\"]+)\"", RegexOption.IGNORE_CASE)

    suspend fun loadSource(source: FeedSource): Result<List<VideoItem>> =
        withContext(Dispatchers.IO) {
            val rawUrl = source.url.trim()
            if (!isValidHttpUrl(rawUrl)) {
                return@withContext Result.failure(
                    IllegalArgumentException("URL tidak valid — gunakan http:// atau https://")
                )
            }

            // 1. YouTube direct embed detection (no extra HTTP probe needed)
            val ytId = extractYouTubeId(rawUrl)
            if (ytId != null) {
                return@withContext Result.success(
                    listOf(
                        VideoItem(
                            id = "emb_${ytId}",
                            title = "",
                            author = "",
                            videoUrl = rawUrl,
                            tag = "",
                            mediaType = MediaType.YOUTUBE,
                            thumbnailUrl = "https://i.ytimg.com/vi/$ytId/hqdefault.jpg",
                            youtubeId = ytId,
                            sourceId = source.id
                        )
                    )
                )
            }

            // 2. Social media URLs -> direct official WebView fallback (never bypass/scrape protections)
            if (isKnownSocialWebUrl(rawUrl)) {
                return@withContext Result.success(listOf(createWebFallbackItem(rawUrl, source.id)))
            }

            // 3. Direct video extension check (fast path for .mp4, .webm, .mkv, etc.)
            val lowerPath = cleanPath(rawUrl)
            if (DIRECT_VIDEO_EXTENSIONS.any { lowerPath.endsWith(it) }) {
                return@withContext Result.success(listOf(createDirectVideoItem(rawUrl, source.id)))
            }

            // 4. Probe remote URL with optional custom Header API
            var connection: HttpURLConnection? = null
            try {
                connection = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    instanceFollowRedirects = true
                    setRequestProperty("Accept", "application/json, application/vnd.apple.mpegurl, text/plain, text/html, */*")
                    setRequestProperty("User-Agent", "FEBRI-TOK/1.2")
                    val hName = source.headerName.trim()
                    val hVal = source.headerValue.trim()
                    if (hName.isNotEmpty() && hVal.isNotEmpty()) {
                        setRequestProperty(hName, hVal)
                    }
                }

                val code = connection.responseCode
                val contentType = connection.contentType.orEmpty().lowercase()

                if (code !in 200..299) {
                    // For non-JSON/non-playlist web URLs blocked with 401/403/405/406, fall back to WebView
                    if (code in setOf(403, 405, 406) &&
                        !lowerPath.endsWith(".json") &&
                        !PLAYLIST_EXTENSIONS.any { lowerPath.endsWith(it) }
                    ) {
                        return@withContext Result.success(listOf(createWebFallbackItem(rawUrl, source.id)))
                    }
                    return@withContext Result.failure(
                        IllegalStateException("Server merespons HTTP $code")
                    )
                }

                // Direct video MIME type (video/*)
                if (contentType.startsWith("video/")) {
                    return@withContext Result.success(listOf(createDirectVideoItem(rawUrl, source.id)))
                }

                val isPlaylistHint = contentType.contains("mpegurl") ||
                    PLAYLIST_EXTENSIONS.any { lowerPath.endsWith(it) }

                val body = readBodySafely(connection)
                val trimmedBody = body.trim()

                // Playlist (.m3u / .m3u8) handling
                if (isPlaylistHint || trimmedBody.startsWith("#EXTM3U")) {
                    val parsed = parsePlaylist(rawUrl, trimmedBody, source.id)
                    return@withContext Result.success(
                        parsed.ifEmpty { listOf(createDirectVideoItem(rawUrl, source.id)) }
                    )
                }

                // Universal recursive JSON handling
                if (contentType.contains("json") ||
                    lowerPath.endsWith(".json") ||
                    trimmedBody.startsWith("[") ||
                    trimmedBody.startsWith("{")
                ) {
                    val parsed = parseUniversalJson(trimmedBody, source.id)
                    if (parsed.isNotEmpty()) {
                        return@withContext Result.success(parsed)
                    }
                    if (contentType.contains("json") || lowerPath.endsWith(".json")) {
                        return@withContext Result.failure(
                            IllegalStateException("Tidak ditemukan URL video valid di JSON")
                        )
                    }
                }

                // 5. Universal WebView fallback for any other valid webpage
                Result.success(listOf(createWebFallbackItem(rawUrl, source.id)))
            } catch (_: SocketTimeoutException) {
                Result.failure(IllegalStateException("Waktu koneksi habis"))
            } catch (_: UnknownHostException) {
                Result.failure(IllegalStateException("Host tidak ditemukan / offline"))
            } catch (e: Exception) {
                Result.failure(
                    IllegalStateException(e.localizedMessage ?: "Gagal memuat sumber")
                )
            } finally {
                connection?.disconnect()
            }
        }

    private fun readBodySafely(connection: HttpURLConnection): String {
        val sb = StringBuilder()
        BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8)).use { reader ->
            val buf = CharArray(4096)
            var total = 0
            while (total < MAX_BODY_CHARS) {
                val read = reader.read(buf)
                if (read <= 0) break
                val allowed = minOf(read, MAX_BODY_CHARS - total)
                sb.append(buf, 0, allowed)
                total += allowed
            }
        }
        return sb.toString()
    }

    fun isValidHttpUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) return false
        return try {
            val uri = URI(trimmed)
            !uri.host.isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }

    fun extractYouTubeId(rawUrl: String): String? {
        return try {
            val uri = URI(rawUrl.trim())
            val host = uri.host?.lowercase().orEmpty()
            val path = uri.path.orEmpty()
            val candidate: String? = when {
                host == "youtu.be" || host.endsWith(".youtu.be") ->
                    path.trimStart('/').substringBefore('/')
                host.contains("youtube.com") || host.contains("youtube-nocookie.com") -> {
                    when {
                        path.startsWith("/shorts/") ->
                            path.removePrefix("/shorts/").substringBefore('/')
                        path.startsWith("/embed/") ->
                            path.removePrefix("/embed/").substringBefore('/')
                        path.startsWith("/live/") ->
                            path.removePrefix("/live/").substringBefore('/')
                        else -> extractQueryParam(uri.rawQuery, "v")
                    }
                }
                else -> null
            }
            candidate?.takeIf { YOUTUBE_ID_REGEX.matches(it) }
        } catch (_: Exception) {
            null
        }
    }

    private fun extractQueryParam(rawQuery: String?, name: String): String? {
        if (rawQuery.isNullOrBlank()) return null
        return rawQuery.split("&")
            .firstOrNull { it.startsWith("$name=") }
            ?.substringAfter("$name=")
            ?.substringBefore("&")
    }

    private fun isKnownSocialWebUrl(url: String): Boolean {
        return try {
            val host = URI(url).host?.lowercase().orEmpty()
            host.contains("tiktok.com") ||
                host.contains("facebook.com") ||
                host == "fb.watch" ||
                host.endsWith(".fb.watch") ||
                host.contains("instagram.com") ||
                host == "x.com" ||
                host.endsWith(".x.com") ||
                host.contains("twitter.com")
        } catch (_: Exception) {
            false
        }
    }

    private fun cleanPath(rawUrl: String): String {
        return try {
            URI(rawUrl).path?.lowercase().orEmpty()
        } catch (_: Exception) {
            rawUrl.substringBefore("?").substringBefore("#").lowercase()
        }
    }

    private fun cleanHost(rawUrl: String): String {
        return try {
            URI(rawUrl).host?.removePrefix("www.").orEmpty().ifEmpty { "web" }
        } catch (_: Exception) {
            "web"
        }
    }

    private fun platformTag(rawUrl: String): String {
        val host = cleanHost(rawUrl).lowercase()
        return when {
            host.contains("tiktok") -> "tiktok"
            host.contains("facebook") || host.contains("fb.watch") -> "facebook"
            host.contains("instagram") -> "instagram"
            host.contains("twitter") || host == "x.com" -> "x"
            host.contains("youtube") || host.contains("youtu.be") -> "video"
            else -> "web"
        }
    }

    private fun createDirectVideoItem(url: String, sourceId: String): VideoItem {
        val host = cleanHost(url)
        return VideoItem(
            id = "dir_${url.hashCode()}",
            title = "FEBRI TOK",
            author = host,
            videoUrl = url,
            tag = if (cleanPath(url).endsWith(".m3u8")) "live" else "video",
            mediaType = MediaType.DIRECT_VIDEO,
            sourceId = sourceId
        )
    }

    private fun createWebFallbackItem(url: String, sourceId: String): VideoItem {
        val tag = platformTag(url)
        val host = cleanHost(url)
        val title = when (tag) {
            "tiktok" -> "Video TikTok"
            "facebook" -> "Video Facebook"
            "instagram" -> "Post Instagram"
            "x" -> "Post X"
            else -> host
        }
        return VideoItem(
            id = "web_${url.hashCode()}",
            title = title,
            author = host,
            videoUrl = url,
            tag = tag,
            mediaType = MediaType.WEB_FALLBACK,
            sourceId = sourceId
        )
    }

    // --- Playlist (.m3u / .m3u8) Parser ---

    private fun parsePlaylist(baseUrl: String, body: String, sourceId: String): List<VideoItem> {
        val lines = body.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        // If this is a single HLS media/master playlist, play it directly with ExoPlayer
        val isSingleHlsStream = lines.any {
            it.startsWith("#EXT-X-STREAM-INF") ||
                it.startsWith("#EXT-X-TARGETDURATION") ||
                it.startsWith("#EXT-X-MEDIA-SEQUENCE")
        }
        if (isSingleHlsStream) {
            return listOf(createDirectVideoItem(baseUrl, sourceId))
        }

        val items = mutableListOf<VideoItem>()
        var pendingTitle = ""
        var pendingThumb = ""
        val baseUri = try { URI(baseUrl) } catch (_: Exception) { null }

        for (line in lines) {
            if (items.size >= MAX_ITEMS_PER_SOURCE) break
            if (line.startsWith("#EXTINF")) {
                pendingTitle = line.substringAfterLast(",", "").trim()
                pendingThumb = TVG_LOGO_REGEX.find(line)?.groupValues?.getOrNull(1).orEmpty().trim()
                continue
            }
            if (line.startsWith("#")) continue

            val resolvedUrl = resolveUrl(baseUri, line)
            if (resolvedUrl.isNotEmpty() && isValidHttpUrl(resolvedUrl)) {
                val ytId = extractYouTubeId(resolvedUrl)
                val item = if (ytId != null) {
                    VideoItem(
                        id = "emb_$ytId",
                        title = VideoItem.sanitizeTitle(pendingTitle),
                        author = "",
                        videoUrl = resolvedUrl,
                        tag = "",
                        mediaType = MediaType.YOUTUBE,
                        thumbnailUrl = pendingThumb.ifEmpty { "https://i.ytimg.com/vi/$ytId/hqdefault.jpg" },
                        youtubeId = ytId,
                        sourceId = sourceId
                    )
                } else {
                    VideoItem(
                        id = "pl_${resolvedUrl.hashCode()}",
                        title = pendingTitle.ifEmpty { "Video #${items.size + 1}" },
                        author = cleanHost(resolvedUrl),
                        videoUrl = resolvedUrl,
                        tag = "playlist",
                        mediaType = MediaType.DIRECT_VIDEO,
                        thumbnailUrl = pendingThumb,
                        sourceId = sourceId
                    )
                }
                items.add(item)
            }
            pendingTitle = ""
            pendingThumb = ""
        }
        return items
    }

    private fun resolveUrl(baseUri: URI?, candidate: String): String {
        val cleaned = candidate.trim()
        if (cleaned.startsWith("http://") || cleaned.startsWith("https://")) return cleaned
        return try {
            baseUri?.resolve(cleaned)?.toString().orEmpty()
        } catch (_: Exception) {
            ""
        }
    }

    // --- Universal Recursive JSON Parser (with 720p Quality Picker) ---

    private fun parseUniversalJson(raw: String, sourceId: String): List<VideoItem> {
        val collected = LinkedHashMap<String, VideoItem>()
        try {
            val trimmed = raw.trim()
            val root: Any = when {
                trimmed.startsWith("[") -> JSONArray(trimmed)
                trimmed.startsWith("{") -> JSONObject(trimmed)
                else -> return emptyList()
            }
            traverseJson(root, depth = 0, sourceId = sourceId, out = collected)
        } catch (_: Exception) {
            return emptyList()
        }
        return collected.values.toList()
    }

    private fun traverseJson(
        node: Any?,
        depth: Int,
        sourceId: String,
        out: LinkedHashMap<String, VideoItem>
    ) {
        if (node == null || depth > MAX_JSON_DEPTH || out.size >= MAX_ITEMS_PER_SOURCE) return

        when (node) {
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    if (out.size >= MAX_ITEMS_PER_SOURCE) break
                    val elem = node.opt(i)
                    when (elem) {
                        is String -> addUrlIfVideoCandidate(elem, null, sourceId, out)
                        else -> traverseJson(elem, depth + 1, sourceId, out)
                    }
                }
            }
            is JSONObject -> {
                // First try extracting a single cohesive video item from this object (legacy + smart 720p picker)
                val directItem = extractItemFromObject(node, sourceId, out.size)
                if (directItem != null) {
                    out.putIfAbsent(directItem.videoUrl, directItem)
                    return
                }
                // Otherwise recursively inspect nested values
                val keys = node.keys()
                while (keys.hasNext() && out.size < MAX_ITEMS_PER_SOURCE) {
                    val key = keys.next()
                    traverseJson(node.opt(key), depth + 1, sourceId, out)
                }
            }
        }
    }

    private fun extractItemFromObject(
        obj: JSONObject,
        sourceId: String,
        indexHint: Int
    ): VideoItem? {
        // Check if object has a quality variant array (e.g., Pexels video_files / HLS sources)
        var pickedUrl = ""
        for (variantKey in VARIANT_ARRAY_KEYS) {
            val arr = obj.optJSONArray(variantKey) ?: continue
            val best = pickBest720pFromVariants(arr)
            if (best.isNotEmpty()) {
                pickedUrl = best
                break
            }
        }

        // Fall back to direct URL fields on this object (supports all legacy formats)
        if (pickedUrl.isEmpty()) {
            val legacyItem = VideoItem.fromJson(obj, indexHint)
            if (legacyItem != null && isLikelyVideoOrEmbedUrl(legacyItem.videoUrl)) {
                val ytId = extractYouTubeId(legacyItem.videoUrl)
                val mediaType = when {
                    ytId != null -> MediaType.YOUTUBE
                    isKnownSocialWebUrl(legacyItem.videoUrl) -> MediaType.WEB_FALLBACK
                    else -> MediaType.DIRECT_VIDEO
                }
                return legacyItem.copy(
                    title = VideoItem.sanitizeTitle(legacyItem.title),
                    author = if (ytId != null) VideoItem.sanitizeAuthor(legacyItem.author) else VideoItem.sanitizeAuthor(legacyItem.author).ifEmpty { cleanHost(legacyItem.videoUrl) },
                    tag = VideoItem.sanitizeTag(legacyItem.tag),
                    mediaType = mediaType,
                    youtubeId = ytId.orEmpty(),
                    sourceId = sourceId
                )
            }
            // Scan string fields for any video/stream/YouTube URL
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val kLow = key.lowercase()
                if (kLow.contains("thumb") || kLow.contains("image") || kLow.contains("avatar") || kLow.contains("poster") || kLow.contains("cover")) {
                    continue
                }
                val v = obj.opt(key)
                if (v is String && isLikelyVideoOrEmbedUrl(v)) {
                    pickedUrl = v.trim()
                    break
                }
            }
        }

        if (pickedUrl.isEmpty() || !isValidHttpUrl(pickedUrl)) return null

        val ytId = extractYouTubeId(pickedUrl)
        val mediaType = when {
            ytId != null -> MediaType.YOUTUBE
            isKnownSocialWebUrl(pickedUrl) -> MediaType.WEB_FALLBACK
            else -> MediaType.DIRECT_VIDEO
        }
        val title = VideoItem.sanitizeTitle(
            readString(obj, listOf("title", "caption", "description", "desc", "name", "text"))
        )
        val rawAuthor = readString(obj, listOf("author", "creator", "username", "user", "channel", "owner"))
        val author = VideoItem.sanitizeAuthor(rawAuthor)
            .ifEmpty { if (ytId != null) "" else cleanHost(pickedUrl) }
        val thumb = readString(obj, listOf("thumbnail_url", "thumbnailUrl", "thumbnail", "thumb", "poster", "cover", "image"))
        val tag = VideoItem.sanitizeTag(
            readString(obj, listOf("tag", "category", "hashtag", "genre", "topic"))
        )
        val id = readString(obj, listOf("id", "_id", "video_id", "videoId"))
            .ifEmpty { "j_${pickedUrl.hashCode()}" }

        return VideoItem(
            id = id,
            title = title,
            author = author,
            videoUrl = pickedUrl,
            tag = tag,
            mediaType = mediaType,
            thumbnailUrl = thumb,
            youtubeId = ytId.orEmpty(),
            sourceId = sourceId
        )
    }

    private fun pickBest720pFromVariants(array: JSONArray): String {
        var bestUrl = ""
        var bestScore = Int.MAX_VALUE

        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val candidateUrl = readString(
                obj,
                listOf("link", "url", "video_url", "videoUrl", "src", "file", "stream_url", "mp4")
            )
            if (candidateUrl.isEmpty() || !isLikelyVideoOrEmbedUrl(candidateUrl)) continue

            val height = parseQualityHeight(obj)
            val isDirectBonus = if (DIRECT_VIDEO_EXTENSIONS.any { cleanPath(candidateUrl).endsWith(it) } ||
                cleanPath(candidateUrl).endsWith(".m3u8")
            ) 0 else 500
            val score = if (height > 0) abs(height - 720) + isDirectBonus else 900 + isDirectBonus
            if (score < bestScore) {
                bestScore = score
                bestUrl = candidateUrl
            }
        }
        return bestUrl
    }

    private fun parseQualityHeight(obj: JSONObject): Int {
        val h = obj.optInt("height", 0)
        if (h in 144..4320) return h
        val rawQuality = readString(obj, listOf("quality", "label", "res", "resolution", "size"))
        val match = QUALITY_REGEX.find(rawQuality)?.groupValues?.getOrNull(1)?.toIntOrNull()
        if (match != null && match in 144..4320) return match
        return when (rawQuality.lowercase()) {
            "hd" -> 720
            "fhd" -> 1080
            "sd" -> 480
            else -> 0
        }
    }

    private fun addUrlIfVideoCandidate(
        url: String,
        meta: JSONObject?,
        sourceId: String,
        out: LinkedHashMap<String, VideoItem>
    ) {
        val cleaned = url.trim()
        if (!isLikelyVideoOrEmbedUrl(cleaned)) return
        val ytId = extractYouTubeId(cleaned)
        val item = VideoItem(
            id = if (ytId != null) "emb_$ytId" else "u_${cleaned.hashCode()}",
            title = VideoItem.sanitizeTitle(
                meta?.let { readString(it, listOf("title", "name", "caption")) }.orEmpty()
            ),
            author = if (ytId != null) "" else VideoItem.sanitizeAuthor(cleanHost(cleaned)),
            videoUrl = cleaned,
            tag = "",
            mediaType = when {
                ytId != null -> MediaType.YOUTUBE
                isKnownSocialWebUrl(cleaned) -> MediaType.WEB_FALLBACK
                else -> MediaType.DIRECT_VIDEO
            },
            youtubeId = ytId.orEmpty(),
            sourceId = sourceId
        )
        out.putIfAbsent(cleaned, item)
    }

    private fun isLikelyVideoOrEmbedUrl(raw: String): Boolean {
        val trimmed = raw.trim()
        if (!isValidHttpUrl(trimmed)) return false
        val path = cleanPath(trimmed)
        if (NON_VIDEO_EXTENSIONS.any { path.endsWith(it) }) return false
        return DIRECT_VIDEO_EXTENSIONS.any { path.endsWith(it) } ||
            PLAYLIST_EXTENSIONS.any { path.endsWith(it) } ||
            extractYouTubeId(trimmed) != null ||
            isKnownSocialWebUrl(trimmed) ||
            path.contains("/video") ||
            path.contains("/stream") ||
            path.contains("/mp4")
    }

    private fun readString(obj: JSONObject, keys: List<String>): String {
        for (key in keys) {
            val v = obj.opt(key) ?: continue
            when (v) {
                is String -> {
                    val s = v.trim()
                    if (s.isNotEmpty() && s != "null") return s
                }
                is Number -> return v.toString()
                is JSONObject -> {
                    val nested = v.optString("name").trim()
                        .ifEmpty { v.optString("username").trim() }
                        .ifEmpty { v.optString("url").trim() }
                    if (nested.isNotEmpty() && nested != "null") return nested
                }
            }
        }
        return ""
    }
}
