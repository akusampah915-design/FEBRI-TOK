package com.kingfebri.febritok.minivids.data.cache

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.CacheWriter
import androidx.media3.datasource.cache.ContentMetadata
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InterruptedIOException

@OptIn(UnstableApi::class)
object MediaCacheManager {
    private const val CACHE_DIR_NAME = "minivids_media_cache"
    // 250 MB LRU cache inside app internal storage — safe & light for vivo Y18
    private const val MAX_CACHE_BYTES = 250L * 1024L * 1024L

    @Volatile
    private var simpleCache: SimpleCache? = null

    fun getCache(context: Context): SimpleCache {
        return simpleCache ?: synchronized(this) {
            simpleCache ?: run {
                val appContext = context.applicationContext
                val cacheDir = File(appContext.filesDir, CACHE_DIR_NAME)
                if (!cacheDir.exists()) {
                    cacheDir.mkdirs()
                }
                val evictor = LeastRecentlyUsedCacheEvictor(MAX_CACHE_BYTES)
                val databaseProvider = StandaloneDatabaseProvider(appContext)
                SimpleCache(cacheDir, evictor, databaseProvider).also {
                    simpleCache = it
                }
            }
        }
    }

    fun createCacheDataSourceFactory(context: Context): CacheDataSource.Factory {
        val appContext = context.applicationContext
        val httpFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(10_000)
            .setReadTimeoutMs(15_000)
            .setUserAgent("FEBRI-TOK/1.1")
        val upstreamFactory = DefaultDataSource.Factory(appContext, httpFactory)

        return CacheDataSource.Factory()
            .setCache(getCache(appContext))
            .setUpstreamDataSourceFactory(upstreamFactory)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    }

    fun getCachedBytes(context: Context, videoUrl: String): Long {
        if (videoUrl.isBlank() || isLocalUri(videoUrl)) return 0L
        return try {
            val cache = getCache(context)
            val spans = cache.getCachedSpans(videoUrl)
            var total = 0L
            for (span in spans) {
                total += span.length
            }
            total
        } catch (_: Exception) {
            0L
        }
    }

    fun isLocalUri(videoUrl: String): Boolean {
        val lower = videoUrl.trim().lowercase()
        return lower.startsWith("content://") || lower.startsWith("file://")
    }

    fun isVideoCached(context: Context, videoUrl: String): Boolean {
        if (isLocalUri(videoUrl)) return true
        return getCachedBytes(context, videoUrl) > 0L
    }

    fun isVideoFullyCached(context: Context, videoUrl: String): Boolean {
        if (videoUrl.isBlank()) return false
        if (isLocalUri(videoUrl)) return true
        return try {
            val cache = getCache(context)
            val contentLength = ContentMetadata.getContentLength(cache.getContentMetadata(videoUrl))
            if (contentLength <= 0L) return false
            val cachedBytes = getCachedBytes(context, videoUrl)
            cachedBytes >= contentLength
        } catch (_: Exception) {
            false
        }
    }

    fun getTotalCacheSizeBytes(context: Context): Long {
        return try {
            getCache(context).cacheSpace
        } catch (_: Exception) {
            0L
        }
    }

    suspend fun cacheVideo(
        context: Context,
        videoUrl: String,
        maxBytesToPreCache: Long? = null,
        onProgress: ((Float) -> Unit)? = null
    ): Boolean = withContext(Dispatchers.IO) {
        if (videoUrl.isBlank() || isLocalUri(videoUrl)) return@withContext isLocalUri(videoUrl)
        val cacheDataSource = createCacheDataSourceFactory(context).createDataSource()
        val dataSpecBuilder = DataSpec.Builder()
            .setUri(Uri.parse(videoUrl))
            .setKey(videoUrl)
        if (maxBytesToPreCache != null && maxBytesToPreCache > 0L) {
            dataSpecBuilder.setLength(maxBytesToPreCache)
        }
        val dataSpec = dataSpecBuilder.build()

        val writer = CacheWriter(
            cacheDataSource,
            dataSpec,
            null
        ) { requestLength, bytesCached, _ ->
            if (requestLength > 0L && onProgress != null) {
                onProgress((bytesCached.toFloat() / requestLength.toFloat()).coerceIn(0f, 1f))
            }
        }

        try {
            writer.cache()
            onProgress?.invoke(1f)
            true
        } catch (_: InterruptedIOException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    fun removeVideoCache(context: Context, videoUrl: String) {
        if (videoUrl.isBlank()) return
        try {
            getCache(context).removeResource(videoUrl)
        } catch (_: Exception) {
            // Ignore cleanup failure
        }
    }

    fun clearAllCache(context: Context) {
        try {
            val cache = getCache(context)
            val keys = cache.keys.toList()
            for (key in keys) {
                cache.removeResource(key)
            }
        } catch (_: Exception) {
            // Ignore cleanup failure
        }
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> String.format(java.util.Locale.US, "%.1f MB", mb)
            else -> String.format(java.util.Locale.US, "%.0f KB", kb)
        }
    }
}
