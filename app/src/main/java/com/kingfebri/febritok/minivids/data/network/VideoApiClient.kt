package com.kingfebri.febritok.minivids.data.network

import com.kingfebri.febritok.minivids.data.model.FeedSource
import com.kingfebri.febritok.minivids.data.model.VideoItem

/**
 * Backward-compatible wrapper delegating all feed loading to UniversalFeedLoader.
 */
object VideoApiClient {
    suspend fun fetchVideos(
        apiUrl: String,
        headerName: String = "",
        headerValue: String = ""
    ): Result<List<VideoItem>> {
        val source = FeedSource(
            id = "src_${apiUrl.trim().hashCode()}",
            url = apiUrl.trim(),
            enabled = true,
            headerName = headerName.trim(),
            headerValue = headerValue.trim()
        )
        return UniversalFeedLoader.loadSource(source)
    }
}
