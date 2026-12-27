package com.kingfebri.febritok.minivids.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.LruCache
import android.util.Size
import com.kingfebri.febritok.minivids.data.model.MediaType
import com.kingfebri.febritok.minivids.data.model.VideoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlin.math.max

/**
 * Lightweight thumbnail extractor & cache for FYP profile grid cards.
 * Supports explicit thumbnail URLs, embedded video posters, local gallery frames,
 * and direct remote video frames without heavy image-loading dependencies.
 */
object VideoThumbnailManager {
    private const val DISK_DIR = "video_thumbs"
    private const val MAX_THUMB_PX = 360
    private const val CONNECT_TIMEOUT_MS = 6_000
    private const val READ_TIMEOUT_MS = 8_000

    private val memoryCache: LruCache<String, Bitmap> =
        object : LruCache<String, Bitmap>(12 * 1024) { // ~12 MB cap for vivo Y18 stability
            override fun sizeOf(key: String, value: Bitmap): Int =
                (value.byteCount / 1024).coerceAtLeast(1)
        }

    suspend fun loadThumbnail(context: Context, video: VideoItem): Bitmap? =
        withContext(Dispatchers.IO) {
            val cacheKey = hashKey("${video.id}|${video.thumbnailUrl}|${video.videoUrl}")

            // 1. In-memory cache
            memoryCache.get(cacheKey)?.takeIf { !it.isRecycled }?.let { return@withContext it }

            val diskDir = File(context.applicationContext.cacheDir, DISK_DIR).apply {
                if (!exists()) mkdirs()
            }
            val diskFile = File(diskDir, "$cacheKey.jpg")

            // 2. Disk cache
            if (diskFile.exists() && diskFile.length() > 0L) {
                decodeFileSafe(diskFile)?.let { bmp ->
                    memoryCache.put(cacheKey, bmp)
                    return@withContext bmp
                }
            }

            // 3. Explicit thumbnail URL or embedded poster URL
            val remoteThumbUrl = when {
                video.thumbnailUrl.startsWith("http://") || video.thumbnailUrl.startsWith("https://") ->
                    video.thumbnailUrl
                video.youtubeId.isNotBlank() ->
                    "https://i.ytimg.com/vi/${video.youtubeId.trim()}/hqdefault.jpg"
                else -> ""
            }
            if (remoteThumbUrl.isNotEmpty()) {
                fetchRemoteBitmap(remoteThumbUrl)?.let { raw ->
                    val scaled = downscale(raw, MAX_THUMB_PX)
                    if (scaled !== raw) raw.recycle()
                    saveToDisk(diskFile, scaled)
                    memoryCache.put(cacheKey, scaled)
                    return@withContext scaled
                }
            }

            // 4. Local gallery video frame via ContentResolver / MediaMetadataRetriever
            if (video.isLocal) {
                extractLocalFrame(context.applicationContext, video.videoUrl)?.let { raw ->
                    val scaled = downscale(raw, MAX_THUMB_PX)
                    if (scaled !== raw) raw.recycle()
                    saveToDisk(diskFile, scaled)
                    memoryCache.put(cacheKey, scaled)
                    return@withContext scaled
                }
            }

            // 5. Direct remote video frame (skip HLS playlists / web pages for speed & stability)
            val lowerUrl = video.videoUrl.lowercase()
            if (video.mediaType == MediaType.DIRECT_VIDEO &&
                !video.isLocal &&
                (lowerUrl.startsWith("http://") || lowerUrl.startsWith("https://")) &&
                !lowerUrl.contains(".m3u8") &&
                !lowerUrl.contains(".m3u")
            ) {
                extractRemoteFrame(video.videoUrl)?.let { raw ->
                    val scaled = downscale(raw, MAX_THUMB_PX)
                    if (scaled !== raw) raw.recycle()
                    saveToDisk(diskFile, scaled)
                    memoryCache.put(cacheKey, scaled)
                    return@withContext scaled
                }
            }

            null
        }

    private fun extractLocalFrame(context: Context, uriString: String): Bitmap? {
        val uri = try {
            Uri.parse(uriString)
        } catch (_: Exception) {
            return null
        }

        // Fast system thumbnail on Android 10+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val bmp = context.contentResolver.loadThumbnail(uri, Size(MAX_THUMB_PX, MAX_THUMB_PX), null)
                if (bmp != null) return bmp
            } catch (_: Exception) {
                // Fall back to MediaMetadataRetriever
            }
        }

        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            retriever.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
                // Ignore
            }
        }
    }

    private fun extractRemoteFrame(videoUrl: String): Bitmap? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(videoUrl, emptyMap())
            retriever.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
                // Ignore
            }
        }
    }

    private fun fetchRemoteBitmap(imageUrl: String): Bitmap? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(imageUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                instanceFollowRedirects = true
                requestMethod = "GET"
            }
            if (conn.responseCode !in 200..299) return null
            conn.inputStream.use { input ->
                BitmapFactory.decodeStream(input)
            }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun decodeFileSafe(file: File): Bitmap? {
        return try {
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (_: Exception) {
            null
        }
    }

    private fun saveToDisk(file: File, bitmap: Bitmap) {
        try {
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
            }
        } catch (_: Exception) {
            // Ignore cache write errors
        }
    }

    private fun downscale(source: Bitmap, maxDim: Int): Bitmap {
        val largest = max(source.width, source.height)
        if (largest <= maxDim || largest <= 0) return source
        val scale = maxDim.toFloat() / largest.toFloat()
        val w = (source.width * scale).toInt().coerceAtLeast(1)
        val h = (source.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, w, h, true)
    }

    private fun hashKey(input: String): String {
        return try {
            val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
            bytes.take(12).joinToString("") { "%02x".format(it) }
        } catch (_: Exception) {
            input.hashCode().toString()
        }
    }
}
