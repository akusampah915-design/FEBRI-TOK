package com.kingfebri.febritok.minivids.ui

import android.app.Application
import androidx.annotation.OptIn
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.kingfebri.febritok.minivids.data.cache.MediaCacheManager
import com.kingfebri.febritok.minivids.data.local.AppPreferences
import com.kingfebri.febritok.minivids.data.model.VideoItem
import com.kingfebri.febritok.minivids.data.network.NetworkUtils
import com.kingfebri.febritok.minivids.data.network.VideoApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppTab(val label: String) {
    HOME("Beranda"),
    OFFLINE("Offline"),
    FAVORITES("Favorit"),
    SETTINGS("API / Setelan")
}

data class MainUiState(
    val currentTab: AppTab = AppTab.HOME,
    val videos: List<VideoItem> = emptyList(),
    val allKnownVideos: List<VideoItem> = emptyList(),
    val likedIds: Set<String> = emptySet(),
    val savedOfflineIds: Set<String> = emptySet(),
    val cachedVideoUrls: Set<String> = emptySet(),
    val cachingProgress: Map<String, Float> = emptyMap(),
    val apiUrl: String = "",
    val isLoading: Boolean = false,
    val isOfflineMode: Boolean = false,
    val isOnline: Boolean = true,
    val statusMessage: String? = null,
    val cacheSizeBytes: Long = 0L,
    val isMuted: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val playbackError: String? = null,
    val activeVideoId: String? = null,
    val targetPageIndex: Int? = null
) {
    val offlineVideos: List<VideoItem>
        get() = allKnownVideos.filter {
            it.id in savedOfflineIds || it.videoUrl in cachedVideoUrls
        }

    val favoriteVideos: List<VideoItem>
        get() = allKnownVideos.filter { it.id in likedIds }
}

@OptIn(UnstableApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val prefs = AppPreferences(appContext)

    private val _uiState = MutableStateFlow(
        MainUiState(
            apiUrl = prefs.apiUrl,
            likedIds = prefs.getLikedIds(),
            savedOfflineIds = prefs.getSavedOfflineIds(),
            isMuted = prefs.isMuted,
            isOnline = NetworkUtils.isOnline(appContext)
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    // Single active ExoPlayer instance for the whole app (lightweight on vivo Y18)
    val exoPlayer: ExoPlayer = createSinglePlayer()

    private var currentLoadedUrl: String? = null
    private var preCacheJob: Job? = null
    private val downloadJobs = mutableMapOf<String, Job>()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _uiState.update { it.copy(isPlaying = isPlaying) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val buffering = playbackState == Player.STATE_BUFFERING
            _uiState.update {
                it.copy(
                    isBuffering = buffering,
                    playbackError = if (playbackState == Player.STATE_READY) null else it.playbackError
                )
            }
            if (playbackState == Player.STATE_READY) {
                refreshCacheIndex()
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            val msg = if (!NetworkUtils.isOnline(appContext)) {
                "Offline — video ini belum tersimpan di cache"
            } else {
                "Video gagal diputar. Geser atau coba lagi."
            }
            _uiState.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    playbackError = msg
                )
            }
        }
    }

    init {
        exoPlayer.addListener(playerListener)
        loadInitialData()
    }

    private fun createSinglePlayer(): ExoPlayer {
        val cacheDataSourceFactory = MediaCacheManager.createCacheDataSourceFactory(appContext)
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ 2_500,
                /* maxBufferMs = */ 15_000,
                /* bufferForPlaybackMs = */ 1_000,
                /* bufferForPlaybackAfterRebufferMs = */ 2_000
            )
            .build()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

        return ExoPlayer.Builder(appContext)
            .setMediaSourceFactory(DefaultMediaSourceFactory(cacheDataSourceFactory))
            .setLoadControl(loadControl)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply {
                repeatMode = Player.REPEAT_MODE_ONE
                volume = if (prefs.isMuted) 0f else 1f
                playWhenReady = false
            }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            val cachedHistory = withContext(Dispatchers.IO) { prefs.getCachedVideos() }
            val online = NetworkUtils.isOnline(appContext)
            _uiState.update {
                it.copy(
                    allKnownVideos = cachedHistory,
                    videos = cachedHistory,
                    isOnline = online,
                    isOfflineMode = !online && cachedHistory.isNotEmpty()
                )
            }
            refreshCacheIndex()

            if (prefs.apiUrl.isNotBlank() && online) {
                refreshVideos(showSuccessToast = false)
            } else if (!online && cachedHistory.isNotEmpty()) {
                fallbackToCachedVideos("Mode offline aktif — menampilkan video dari cache")
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab) }
        if (tab != AppTab.HOME) {
            pausePlayback()
        } else {
            refreshCacheIndex()
        }
    }

    fun updateApiUrlAndRefresh(newUrl: String) {
        val cleaned = newUrl.trim()
        prefs.apiUrl = cleaned
        _uiState.update { it.copy(apiUrl = cleaned) }
        if (cleaned.isEmpty()) {
            showMessage("URL API dikosongkan")
            return
        }
        refreshVideos(showSuccessToast = true)
    }

    fun refreshVideos(showSuccessToast: Boolean = true) {
        val url = _uiState.value.apiUrl.trim()
        val online = NetworkUtils.isOnline(appContext)
        _uiState.update { it.copy(isOnline = online) }

        if (url.isEmpty()) {
            showMessage("Masukkan URL API JSON di menu API / Setelan")
            return
        }

        if (!online) {
            fallbackToCachedVideos("Sedang offline — menampilkan video cache lokal")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = VideoApiClient.fetchVideos(url)
            result.fold(
                onSuccess = { fetched ->
                    val mergedKnown = mergeVideoLists(fetched, _uiState.value.allKnownVideos)
                    withContext(Dispatchers.IO) {
                        prefs.saveCachedVideos(mergedKnown)
                    }
                    _uiState.update {
                        it.copy(
                            videos = fetched,
                            allKnownVideos = mergedKnown,
                            isLoading = false,
                            isOfflineMode = false,
                            isOnline = true
                        )
                    }
                    refreshCacheIndex()
                    if (showSuccessToast) {
                        showMessage("${fetched.size} video berhasil dimuat")
                    }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    val detail = error.localizedMessage ?: "Gagal terhubung ke server API"
                    fallbackToCachedVideos("API gagal ($detail) — beralih ke cache lokal")
                }
            )
        }
    }

    private fun fallbackToCachedVideos(message: String) {
        viewModelScope.launch {
            val savedHistory = withContext(Dispatchers.IO) { prefs.getCachedVideos() }
            val cachedUrls = withContext(Dispatchers.IO) {
                savedHistory
                    .filter { MediaCacheManager.isVideoCached(appContext, it.videoUrl) }
                    .map { it.videoUrl }
                    .toSet()
            }
            val savedIds = _uiState.value.savedOfflineIds
            val offlineFirst = savedHistory.sortedByDescending {
                when {
                    it.id in savedIds && it.videoUrl in cachedUrls -> 2
                    it.videoUrl in cachedUrls -> 1
                    else -> 0
                }
            }
            _uiState.update {
                it.copy(
                    videos = if (offlineFirst.isNotEmpty()) offlineFirst else it.videos,
                    allKnownVideos = if (savedHistory.isNotEmpty()) savedHistory else it.allKnownVideos,
                    cachedVideoUrls = cachedUrls,
                    isOfflineMode = true,
                    isLoading = false
                )
            }
            showMessage(message)
        }
    }

    private fun mergeVideoLists(primary: List<VideoItem>, secondary: List<VideoItem>): List<VideoItem> {
        val map = LinkedHashMap<String, VideoItem>()
        primary.forEach { map[it.id] = it }
        secondary.forEach { if (!map.containsKey(it.id)) map[it.id] = it }
        return map.values.toList()
    }

    fun playVideoAt(video: VideoItem, nextVideo: VideoItem? = null) {
        if (currentLoadedUrl != video.videoUrl) {
            currentLoadedUrl = video.videoUrl
            _uiState.update {
                it.copy(
                    activeVideoId = video.id,
                    playbackError = null,
                    isBuffering = true
                )
            }
            exoPlayer.setMediaItem(MediaItem.fromUri(video.videoUrl))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        } else {
            _uiState.update { it.copy(activeVideoId = video.id) }
            if (!exoPlayer.isPlaying && _uiState.value.playbackError == null) {
                exoPlayer.playWhenReady = true
            }
        }

        // Light background pre-cache for smooth replay & offline readiness
        schedulePreCache(video, nextVideo)
    }

    private fun schedulePreCache(current: VideoItem, next: VideoItem?) {
        preCacheJob?.cancel()
        if (!NetworkUtils.isOnline(appContext)) return

        preCacheJob = viewModelScope.launch(Dispatchers.IO) {
            // Delay briefly so active playback buffer gets priority on vivo Y18
            delay(1_200)
            if (!MediaCacheManager.isVideoFullyCached(appContext, current.videoUrl)) {
                MediaCacheManager.cacheVideo(
                    context = appContext,
                    videoUrl = current.videoUrl,
                    maxBytesToPreCache = 8L * 1024L * 1024L
                )
                refreshCacheIndex()
            }
            if (next != null && !MediaCacheManager.isVideoCached(appContext, next.videoUrl)) {
                MediaCacheManager.cacheVideo(
                    context = appContext,
                    videoUrl = next.videoUrl,
                    maxBytesToPreCache = 3L * 1024L * 1024L
                )
                refreshCacheIndex()
            }
        }
    }

    fun togglePlayPause(): Boolean {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
            return false
        } else {
            if (_uiState.value.playbackError != null && currentLoadedUrl != null) {
                _uiState.update { it.copy(playbackError = null, isBuffering = true) }
                exoPlayer.prepare()
            }
            exoPlayer.play()
            return true
        }
    }

    fun pausePlayback() {
        exoPlayer.pause()
    }

    fun resumeIfOnHome() {
        if (_uiState.value.currentTab == AppTab.HOME && currentLoadedUrl != null) {
            exoPlayer.playWhenReady = true
        }
    }

    fun toggleMute() {
        val next = !_uiState.value.isMuted
        prefs.isMuted = next
        exoPlayer.volume = if (next) 0f else 1f
        _uiState.update { it.copy(isMuted = next) }
    }

    fun toggleLike(video: VideoItem) {
        val updated = _uiState.value.likedIds.toMutableSet()
        val nowLiked = if (updated.contains(video.id)) {
            updated.remove(video.id)
            false
        } else {
            updated.add(video.id)
            true
        }
        prefs.setLikedIds(updated)
        val mergedKnown = mergeVideoLists(listOf(video), _uiState.value.allKnownVideos)
        prefs.saveCachedVideos(mergedKnown)
        _uiState.update {
            it.copy(
                likedIds = updated,
                allKnownVideos = mergedKnown
            )
        }
        showMessage(if (nowLiked) "Ditambahkan ke Favorit" else "Dihapus dari Favorit")
    }

    fun toggleSaveOffline(video: VideoItem) {
        val isSaved = video.id in _uiState.value.savedOfflineIds ||
            (video.videoUrl in _uiState.value.cachedVideoUrls &&
                MediaCacheManager.isVideoFullyCached(appContext, video.videoUrl))

        if (downloadJobs[video.id]?.isActive == true) {
            downloadJobs[video.id]?.cancel()
            downloadJobs.remove(video.id)
            _uiState.update { it.copy(cachingProgress = it.cachingProgress - video.id) }
            showMessage("Unduhan cache dibatalkan")
            return
        }

        if (isSaved) {
            viewModelScope.launch(Dispatchers.IO) {
                MediaCacheManager.removeVideoCache(appContext, video.videoUrl)
                val updated = _uiState.value.savedOfflineIds - video.id
                prefs.setSavedOfflineIds(updated)
                _uiState.update { it.copy(savedOfflineIds = updated) }
                refreshCacheIndex()
                showMessage("Cache offline dihapus")
            }
            return
        }

        if (!NetworkUtils.isOnline(appContext)) {
            showMessage("Tidak ada internet untuk menyimpan video")
            return
        }

        val job = viewModelScope.launch {
            _uiState.update {
                it.copy(cachingProgress = it.cachingProgress + (video.id to 0.02f))
            }
            val success = MediaCacheManager.cacheVideo(
                context = appContext,
                videoUrl = video.videoUrl,
                maxBytesToPreCache = null,
                onProgress = { progress ->
                    _uiState.update {
                        it.copy(cachingProgress = it.cachingProgress + (video.id to progress))
                    }
                }
            )
            downloadJobs.remove(video.id)
            _uiState.update { it.copy(cachingProgress = it.cachingProgress - video.id) }

            if (success) {
                val updated = _uiState.value.savedOfflineIds + video.id
                prefs.setSavedOfflineIds(updated)
                val mergedKnown = mergeVideoLists(listOf(video), _uiState.value.allKnownVideos)
                prefs.saveCachedVideos(mergedKnown)
                _uiState.update {
                    it.copy(
                        savedOfflineIds = updated,
                        allKnownVideos = mergedKnown
                    )
                }
                refreshCacheIndex()
                showMessage("Video tersimpan untuk ditonton offline")
            } else {
                showMessage("Gagal menyimpan cache video")
            }
        }
        downloadJobs[video.id] = job
    }

    fun openVideoInFeed(video: VideoItem) {
        val currentFeed = _uiState.value.videos
        val existingIdx = currentFeed.indexOfFirst { it.id == video.id }
        if (existingIdx >= 0) {
            _uiState.update {
                it.copy(
                    currentTab = AppTab.HOME,
                    targetPageIndex = existingIdx
                )
            }
        } else {
            val newFeed = listOf(video) + currentFeed
            _uiState.update {
                it.copy(
                    videos = newFeed,
                    currentTab = AppTab.HOME,
                    targetPageIndex = 0
                )
            }
        }
    }

    fun consumeTargetPageIndex() {
        _uiState.update { it.copy(targetPageIndex = null) }
    }

    fun clearAllCache() {
        viewModelScope.launch(Dispatchers.IO) {
            preCacheJob?.cancel()
            downloadJobs.values.forEach { it.cancel() }
            downloadJobs.clear()
            MediaCacheManager.clearAllCache(appContext)
            prefs.setSavedOfflineIds(emptySet())
            _uiState.update {
                it.copy(
                    savedOfflineIds = emptySet(),
                    cachedVideoUrls = emptySet(),
                    cachingProgress = emptyMap(),
                    cacheSizeBytes = 0L
                )
            }
            showMessage("Semua cache offline berhasil dibersihkan")
        }
    }

    fun refreshCacheIndex() {
        viewModelScope.launch(Dispatchers.IO) {
            val known = _uiState.value.allKnownVideos
            val cachedUrls = known
                .filter { MediaCacheManager.isVideoCached(appContext, it.videoUrl) }
                .map { it.videoUrl }
                .toSet()
            val size = MediaCacheManager.getTotalCacheSizeBytes(appContext)
            val online = NetworkUtils.isOnline(appContext)
            _uiState.update {
                it.copy(
                    cachedVideoUrls = cachedUrls,
                    cacheSizeBytes = size,
                    isOnline = online
                )
            }
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun showMessage(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    override fun onCleared() {
        preCacheJob?.cancel()
        downloadJobs.values.forEach { it.cancel() }
        downloadJobs.clear()
        exoPlayer.removeListener(playerListener)
        exoPlayer.release()
        super.onCleared()
    }
}
