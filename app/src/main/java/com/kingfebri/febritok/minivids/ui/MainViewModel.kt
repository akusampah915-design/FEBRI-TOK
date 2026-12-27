package com.kingfebri.febritok.minivids.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import com.google.firebase.firestore.ListenerRegistration
import com.kingfebri.febritok.minivids.data.auth.AuthManager
import com.kingfebri.febritok.minivids.data.auth.AuthResult
import com.kingfebri.febritok.minivids.data.cache.MediaCacheManager
import com.kingfebri.febritok.minivids.data.chat.ChatRepository
import com.kingfebri.febritok.minivids.data.comments.CommentRepository
import com.kingfebri.febritok.minivids.data.local.AppPreferences
import com.kingfebri.febritok.minivids.data.local.ProfilePhotoManager
import com.kingfebri.febritok.minivids.data.model.AuthUser
import com.kingfebri.febritok.minivids.data.model.ChatMessage
import com.kingfebri.febritok.minivids.data.model.ChatThread
import com.kingfebri.febritok.minivids.data.model.FeedSource
import com.kingfebri.febritok.minivids.data.model.MediaType
import com.kingfebri.febritok.minivids.data.model.ProfileThemeCatalog
import com.kingfebri.febritok.minivids.data.model.VideoComment
import com.kingfebri.febritok.minivids.data.model.VideoItem
import com.kingfebri.febritok.minivids.data.network.NetworkUtils
import com.kingfebri.febritok.minivids.data.network.UniversalFeedLoader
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
    CHAT("Kotak Masuk"),
    FAVORITES("Toko"),
    PROFILE("Profil"),
    SETTINGS("Setelan")
}

enum class FeedFilterTab(val label: String) {
    FRIENDS("Teman"),
    FOLLOWING("Mengikuti"),
    FOR_YOU("Saran")
}

data class MainUiState(
    val currentTab: AppTab = AppTab.HOME,
    val videos: List<VideoItem> = emptyList(),
    val localVideos: List<VideoItem> = emptyList(),
    val allKnownVideos: List<VideoItem> = emptyList(),
    val feedSources: List<FeedSource> = emptyList(),
    val activeFeedTab: FeedFilterTab = FeedFilterTab.FOR_YOU,
    val followedCreators: Set<String> = emptySet(),
    val likedIds: Set<String> = emptySet(),
    val savedOfflineIds: Set<String> = emptySet(),
    val cachedVideoUrls: Set<String> = emptySet(),
    val cachingProgress: Map<String, Float> = emptyMap(),
    val googleWebClientId: String = "",
    // Search overlay
    val isSearchOpen: Boolean = false,
    val searchQuery: String = "",
    // Live / TV screen
    val isLiveScreenOpen: Boolean = false,
    val liveChannelUrl: String = "",
    val activeLiveItem: VideoItem? = null,
    val isLoading: Boolean = false,
    val isOfflineMode: Boolean = false,
    val isOnline: Boolean = true,
    val statusMessage: String? = null,
    val cacheSizeBytes: Long = 0L,
    val isMuted: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val playbackError: String? = null,
    val activeVideoId: String? = null,
    val targetPageIndex: Int? = null,
    val pinnedVideoIds: Set<String> = emptySet(),
    // Auth & profile photo
    val authUser: AuthUser? = null,
    val isAuthBusy: Boolean = false,
    val isFirebaseConfigured: Boolean = false,
    val isGoogleClientIdConfigured: Boolean = false,
    val profilePhotoPath: String = "",
    val profilePhotoVersion: Long = 0L,
    val coverPhotoPath: String = "",
    val coverPhotoVersion: Long = 0L,
    val profileBio: String = "",
    val profileThemeId: String = ProfileThemeCatalog.DEFAULT_THEME_ID,
    val profileWallpaperPath: String = "",
    val profileWallpaperVersion: Long = 0L,
    val viewedCreatorName: String? = null,
    // Comments state
    val commentsSheetVideo: VideoItem? = null,
    val activeComments: List<VideoComment> = emptyList(),
    val commentCounts: Map<String, Int> = emptyMap(),
    val isSendingComment: Boolean = false,
    val commentErrorNote: String? = null,
    // Chat state
    val chatThreads: List<ChatThread> = ChatRepository.defaultThreads(),
    val activeChatThread: ChatThread? = null,
    val chatMessages: List<ChatMessage> = emptyList(),
    val isSendingChat: Boolean = false,
    val chatErrorNote: String? = null
) {
    val offlineVideos: List<VideoItem>
        get() = allKnownVideos.filter {
            it.isLocal || it.id in savedOfflineIds || it.videoUrl in cachedVideoUrls
        }

    val favoriteVideos: List<VideoItem>
        get() = allKnownVideos.filter { it.id in likedIds }

    val ownProfileName: String
        get() = "KING FEBRI"

    val ownHandle: String
        get() = "perkedelkrispy"

    val hasActiveSources: Boolean
        get() = feedSources.any { it.enabled }

    val displayedFeedVideos: List<VideoItem>
        get() = when (activeFeedTab) {
            FeedFilterTab.FOR_YOU -> videos
            FeedFilterTab.FOLLOWING -> videos.filter { video ->
                val handle = video.displayAuthor.lowercase()
                handle.isNotEmpty() && handle in followedCreators
            }
            FeedFilterTab.FRIENDS -> videos.filter { video ->
                val handle = video.displayAuthor.lowercase()
                video.isLocal || video.id in likedIds || (handle.isNotEmpty() && handle in followedCreators)
            }
        }

    val liveChannels: List<VideoItem>
        get() = allKnownVideos.filter { item ->
            val lowerUrl = item.videoUrl.lowercase()
            val lowerTitle = item.title.lowercase()
            val lowerTag = item.tag.lowercase()
            lowerUrl.contains(".m3u8") ||
                lowerTitle.contains("live") ||
                lowerTitle.contains(" tv") ||
                lowerTitle.startsWith("tv ") ||
                lowerTitle.contains("yana") ||
                lowerTag.contains("live") ||
                lowerTag == "tv"
        }

    val searchResults: List<VideoItem>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return allKnownVideos.take(24)
            return allKnownVideos.filter { video ->
                video.displayTitle.lowercase().contains(q) ||
                    video.displayAuthor.lowercase().contains(q) ||
                    video.displayTag.lowercase().contains(q)
            }
        }
}

@OptIn(UnstableApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val prefs = AppPreferences(appContext)

    private val _uiState = MutableStateFlow(
        MainUiState(
            feedSources = prefs.getFeedSources(),
            followedCreators = prefs.getFollowedCreators(),
            liveChannelUrl = prefs.liveChannelUrl,
            googleWebClientId = prefs.googleWebClientId,
            likedIds = prefs.getLikedIds(),
            savedOfflineIds = prefs.getSavedOfflineIds(),
            pinnedVideoIds = prefs.getPinnedVideoIds(),
            isMuted = prefs.isMuted,
            playbackSpeed = prefs.playbackSpeed,
            isOnline = NetworkUtils.isOnline(appContext),
            authUser = AuthManager.getCurrentFirebaseUser(appContext) ?: prefs.getAuthUser(),
            isFirebaseConfigured = AuthManager.isFirebaseConfigured(appContext),
            isGoogleClientIdConfigured = AuthManager.resolveWebClientId(
                appContext,
                prefs.googleWebClientId
            ).isNotEmpty(),
            profilePhotoPath = prefs.profilePhotoPath,
            profilePhotoVersion = prefs.profilePhotoVersion,
            coverPhotoPath = prefs.coverPhotoPath,
            coverPhotoVersion = prefs.coverPhotoVersion,
            profileBio = prefs.profileBio,
            profileThemeId = prefs.profileThemeId.ifBlank { ProfileThemeCatalog.DEFAULT_THEME_ID },
            profileWallpaperPath = prefs.profileWallpaperPath,
            profileWallpaperVersion = prefs.profileWallpaperVersion
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    // Single active ExoPlayer instance for the whole app (lightweight on vivo Y18)
    val exoPlayer: ExoPlayer = createSinglePlayer()

    private var currentLoadedUrl: String? = null
    private var preCacheJob: Job? = null
    private val downloadJobs = mutableMapOf<String, Job>()
    private var threadsListener: ListenerRegistration? = null
    private var messagesListener: ListenerRegistration? = null
    private var commentsListener: ListenerRegistration? = null
    private var activeCountListener: ListenerRegistration? = null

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
            val isLocal = currentLoadedUrl?.let { MediaCacheManager.isLocalUri(it) } == true
            val msg = when {
                isLocal -> "Video ini tidak dapat diputar."
                !NetworkUtils.isOnline(appContext) -> "Tidak ada koneksi internet"
                else -> "Video gagal diputar. Geser atau coba lagi."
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
        startChatThreadsListener()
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
                try {
                    setPlaybackSpeed(prefs.playbackSpeed)
                } catch (_: Exception) {
                    setPlaybackSpeed(1.0f)
                }
                playWhenReady = false
            }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            val savedLocal = withContext(Dispatchers.IO) { prefs.getLocalVideos() }
            val cachedHistory = withContext(Dispatchers.IO) { prefs.getCachedVideos() }
            val combined = mergeVideoLists(cachedHistory, savedLocal)
            val online = NetworkUtils.isOnline(appContext)
            val hasEnabledSources = _uiState.value.feedSources.any { it.enabled }

            _uiState.update {
                it.copy(
                    localVideos = savedLocal,
                    allKnownVideos = combined,
                    videos = combined,
                    isOnline = online,
                    isOfflineMode = !online && combined.isNotEmpty()
                )
            }
            refreshCacheIndex()

            if (hasEnabledSources && online) {
                refreshVideos(showSuccessToast = false, shuffle = true)
            } else if (!online && combined.isNotEmpty()) {
                fallbackToCachedVideos("Mode offline")
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update {
            it.copy(
                currentTab = tab,
                viewedCreatorName = if (tab == AppTab.PROFILE) null else it.viewedCreatorName,
                isSearchOpen = false,
                isLiveScreenOpen = false,
                activeLiveItem = null
            )
        }
        if (tab != AppTab.HOME) {
            pausePlayback()
        } else {
            refreshCacheIndex()
        }
        if (tab == AppTab.CHAT || tab == AppTab.PROFILE || tab == AppTab.SETTINGS) {
            _uiState.update {
                it.copy(
                    isOnline = NetworkUtils.isOnline(appContext),
                    isFirebaseConfigured = AuthManager.isFirebaseConfigured(appContext)
                )
            }
        }
    }

    fun openCreatorProfile(authorName: String) {
        val clean = authorName.trim().removePrefix("@")
        val own = _uiState.value.ownHandle
        val isSelf = clean.equals(own, ignoreCase = true) ||
            clean.equals(_uiState.value.ownProfileName, ignoreCase = true) ||
            clean.equals("Saya", ignoreCase = true) ||
            clean.equals("lokal", ignoreCase = true)
        pausePlayback()
        _uiState.update {
            it.copy(
                currentTab = AppTab.PROFILE,
                viewedCreatorName = if (isSelf) null else clean
            )
        }
    }

    fun closeCreatorProfileToOwn() {
        _uiState.update { it.copy(viewedCreatorName = null) }
    }

    // --- Feed Filter Tabs, Follow, Search & Live TV ---

    fun selectFeedTab(tab: FeedFilterTab) {
        if (_uiState.value.activeFeedTab == tab) return
        _uiState.update {
            it.copy(
                activeFeedTab = tab,
                targetPageIndex = 0
            )
        }
        if ((tab == FeedFilterTab.FOLLOWING || tab == FeedFilterTab.FRIENDS) &&
            _uiState.value.displayedFeedVideos.isEmpty()
        ) {
            pausePlayback()
        }
    }

    fun toggleFollowCreator(rawAuthor: String) {
        val handle = VideoItem.sanitizeAuthor(rawAuthor).lowercase()
        if (handle.isEmpty()) {
            showMessage("Akun kreator tidak tersedia")
            return
        }
        val updated = _uiState.value.followedCreators.toMutableSet()
        val nowFollowing = if (updated.contains(handle)) {
            updated.remove(handle)
            false
        } else {
            updated.add(handle)
            true
        }
        prefs.setFollowedCreators(updated)
        _uiState.update { it.copy(followedCreators = updated) }
        showMessage(if (nowFollowing) "Mengikuti @$handle" else "Berhenti mengikuti @$handle")
    }

    fun openSearch() {
        _uiState.update { it.copy(isSearchOpen = true) }
    }

    fun closeSearch() {
        _uiState.update { it.copy(isSearchOpen = false, searchQuery = "") }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openSearchResult(video: VideoItem) {
        _uiState.update {
            it.copy(
                isSearchOpen = false,
                searchQuery = "",
                activeFeedTab = FeedFilterTab.FOR_YOU
            )
        }
        openVideoInFeed(video)
    }

    fun openLiveScreen() {
        pausePlayback()
        _uiState.update {
            it.copy(
                isLiveScreenOpen = true,
                isSearchOpen = false,
                activeLiveItem = null,
                isOnline = NetworkUtils.isOnline(appContext)
            )
        }
    }

    fun closeLiveScreen() {
        _uiState.update {
            it.copy(
                isLiveScreenOpen = false,
                activeLiveItem = null
            )
        }
        resumeIfOnHome()
    }

    fun selectLiveItem(item: VideoItem) {
        pausePlayback()
        _uiState.update { it.copy(activeLiveItem = item) }
    }

    fun closeActiveLivePlayer() {
        pausePlayback()
        _uiState.update { it.copy(activeLiveItem = null) }
    }

    fun saveAndOpenLiveUrl(rawUrl: String, label: String = "Yana TV") {
        val cleaned = rawUrl.trim()
        if (!UniversalFeedLoader.isValidHttpUrl(cleaned)) {
            showMessage("URL live tidak valid — gunakan http:// atau https://")
            return
        }
        prefs.liveChannelUrl = cleaned
        _uiState.update { it.copy(liveChannelUrl = cleaned, isLoading = true) }

        viewModelScope.launch {
            val source = FeedSource(id = "live_${cleaned.hashCode()}", url = cleaned, enabled = true)
            val result = UniversalFeedLoader.loadSource(source)
            _uiState.update { it.copy(isLoading = false) }
            result.fold(
                onSuccess = { items ->
                    val first = items.firstOrNull()
                    if (first != null) {
                        val titled = first.copy(
                            title = first.displayTitle.ifEmpty { label },
                            author = first.displayAuthor.ifEmpty { label.lowercase().replace(" ", "") },
                            tag = "live"
                        )
                        _uiState.update { it.copy(activeLiveItem = titled) }
                    } else {
                        showMessage("Siaran tidak ditemukan")
                    }
                },
                onFailure = { err ->
                    // Safe non-crashing fallback notice
                    showMessage(err.localizedMessage ?: "Gagal membuka siaran")
                }
            )
        }
    }

    // --- Multi-Source Universal Feed Management ---

    fun addFeedSource(rawUrl: String, headerName: String = "", headerValue: String = "") {
        val cleanedUrl = rawUrl.trim()
        if (!UniversalFeedLoader.isValidHttpUrl(cleanedUrl)) {
            showMessage("URL tidak valid — gunakan http:// atau https://")
            return
        }
        val current = _uiState.value.feedSources
        val newSource = FeedSource(
            id = "src_${cleanedUrl.hashCode()}",
            url = cleanedUrl,
            enabled = true,
            headerName = headerName.trim(),
            headerValue = headerValue.trim()
        )
        val updated = (current.filterNot { it.url.equals(cleanedUrl, ignoreCase = true) }) + newSource
        prefs.saveFeedSources(updated)
        prefs.apiUrl = cleanedUrl
        _uiState.update { it.copy(feedSources = updated) }
        refreshVideos(showSuccessToast = true, shuffle = true)
    }

    fun toggleFeedSource(sourceId: String) {
        val updated = _uiState.value.feedSources.map { src ->
            if (src.id == sourceId) src.copy(enabled = !src.enabled) else src
        }
        prefs.saveFeedSources(updated)
        _uiState.update { it.copy(feedSources = updated) }
        refreshVideos(showSuccessToast = false, shuffle = true)
    }

    fun removeFeedSource(sourceId: String) {
        val updated = _uiState.value.feedSources.filterNot { it.id == sourceId }
        prefs.saveFeedSources(updated)
        val updatedFeed = _uiState.value.videos.filterNot { it.sourceId == sourceId }
        val updatedKnown = _uiState.value.allKnownVideos.filterNot { it.sourceId == sourceId }
        prefs.saveCachedVideos(updatedKnown.filterNot { it.isLocal })
        _uiState.update {
            it.copy(
                feedSources = updated,
                videos = updatedFeed,
                allKnownVideos = updatedKnown
            )
        }
        showMessage("Sumber dihapus")
    }

    fun refreshVideos(showSuccessToast: Boolean = true, shuffle: Boolean = true) {
        val enabledSources = _uiState.value.feedSources.filter { it.enabled }
        val online = NetworkUtils.isOnline(appContext)
        _uiState.update { it.copy(isOnline = online) }

        if (enabledSources.isEmpty()) {
            val localOnly = _uiState.value.localVideos
            _uiState.update { it.copy(videos = localOnly) }
            if (showSuccessToast) {
                showMessage("Tambahkan sumber URL di Setelan atau pilih video dari galeri")
            }
            return
        }

        if (!online) {
            fallbackToCachedVideos("Mode offline")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val loadedItems = LinkedHashMap<String, VideoItem>()
            val errors = mutableListOf<String>()

            for (source in enabledSources) {
                val result = UniversalFeedLoader.loadSource(source)
                result.fold(
                    onSuccess = { items ->
                        items.forEach { loadedItems.putIfAbsent(it.videoUrl, it) }
                    },
                    onFailure = { err ->
                        errors.add(err.localizedMessage ?: "Gagal memuat")
                    }
                )
            }

            _uiState.update { it.copy(isLoading = false) }

            if (loadedItems.isNotEmpty()) {
                val remoteList = loadedItems.values.toList()
                val combined = (remoteList + _uiState.value.localVideos).distinctBy { it.id }
                val finalFeed = if (shuffle && combined.size > 1) combined.shuffled() else combined
                val mergedKnown = mergeVideoLists(remoteList, _uiState.value.allKnownVideos)

                withContext(Dispatchers.IO) {
                    prefs.saveCachedVideos(mergedKnown.filterNot { it.isLocal })
                }

                _uiState.update {
                    it.copy(
                        videos = finalFeed,
                        allKnownVideos = mergedKnown,
                        isOfflineMode = false,
                        isOnline = true,
                        targetPageIndex = 0
                    )
                }
                refreshCacheIndex()

                if (showSuccessToast) {
                    val msg = if (errors.isEmpty()) {
                        "${remoteList.size} item dimuat & diacak"
                    } else {
                        "${remoteList.size} item dimuat (sebagian sumber gagal: ${errors.first()})"
                    }
                    showMessage(msg)
                }
            } else {
                val reason = errors.firstOrNull() ?: "Tidak ada video ditemukan"
                fallbackToCachedVideos(reason)
            }
        }
    }

    private fun fallbackToCachedVideos(message: String) {
        viewModelScope.launch {
            val savedLocal = withContext(Dispatchers.IO) { prefs.getLocalVideos() }
            val savedHistory = withContext(Dispatchers.IO) { prefs.getCachedVideos() }
            val combined = mergeVideoLists(savedLocal, savedHistory)
            val cachedUrls = withContext(Dispatchers.IO) {
                combined
                    .filter { it.mediaType == MediaType.DIRECT_VIDEO && MediaCacheManager.isVideoCached(appContext, it.videoUrl) }
                    .map { it.videoUrl }
                    .toSet()
            }
            val savedIds = _uiState.value.savedOfflineIds
            val offlineFirst = combined.sortedByDescending {
                when {
                    it.isLocal -> 3
                    it.id in savedIds && it.videoUrl in cachedUrls -> 2
                    it.videoUrl in cachedUrls -> 1
                    else -> 0
                }
            }
            _uiState.update {
                it.copy(
                    videos = if (offlineFirst.isNotEmpty()) offlineFirst else it.videos,
                    localVideos = savedLocal,
                    allKnownVideos = if (combined.isNotEmpty()) combined else it.allKnownVideos,
                    cachedVideoUrls = cachedUrls,
                    isOfflineMode = !NetworkUtils.isOnline(appContext),
                    isLoading = false
                )
            }
            showMessage(message)
        }
    }

    /**
     * Adds gallery videos cleanly with NO technical labels, folder paths, or raw filenames.
     */
    fun addGalleryVideos(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val authorName = _uiState.value.ownHandle
            val added = withContext(Dispatchers.IO) {
                val resolver = appContext.contentResolver
                uris.mapIndexed { idx, uri ->
                    try {
                        resolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    } catch (_: Exception) {
                        // Some gallery providers do not support persistable flags
                    }
                    VideoItem(
                        id = "gal_${uri.toString().hashCode()}",
                        title = "",
                        author = authorName,
                        videoUrl = uri.toString(),
                        tag = "fyp",
                        isLocal = true,
                        mediaType = MediaType.DIRECT_VIDEO
                    )
                }
            }

            val updatedLocal = mergeVideoLists(added, _uiState.value.localVideos)
            val updatedKnown = mergeVideoLists(added, _uiState.value.allKnownVideos)
            val updatedFeed = mergeVideoLists(added, _uiState.value.videos)

            withContext(Dispatchers.IO) {
                prefs.saveLocalVideos(updatedLocal)
            }

            _uiState.update {
                it.copy(
                    localVideos = updatedLocal,
                    allKnownVideos = updatedKnown,
                    videos = updatedFeed,
                    currentTab = AppTab.HOME,
                    viewedCreatorName = null,
                    targetPageIndex = 0
                )
            }
            refreshCacheIndex()
            showMessage(if (added.size > 1) "${added.size} video ditambahkan" else "Video ditambahkan")
        }
    }

    fun removeLocalVideo(video: VideoItem) {
        viewModelScope.launch(Dispatchers.IO) {
            val updatedLocal = _uiState.value.localVideos.filterNot { it.id == video.id }
            val updatedKnown = _uiState.value.allKnownVideos.filterNot { it.id == video.id }
            val updatedFeed = _uiState.value.videos.filterNot { it.id == video.id }
            prefs.saveLocalVideos(updatedLocal)
            _uiState.update {
                it.copy(
                    localVideos = updatedLocal,
                    allKnownVideos = updatedKnown,
                    videos = updatedFeed
                )
            }
            showMessage("Video dihapus")
        }
    }

    fun updateProfilePhoto(uri: Uri) {
        viewModelScope.launch {
            val savedPath = ProfilePhotoManager.saveProfilePhoto(appContext, uri)
            if (savedPath != null) {
                prefs.profilePhotoPath = savedPath
                _uiState.update {
                    it.copy(
                        profilePhotoPath = savedPath,
                        profilePhotoVersion = prefs.profilePhotoVersion
                    )
                }
                showMessage("Foto profil diperbarui")
            } else {
                showMessage("Gagal memuat foto terpilih")
            }
        }
    }

    fun updateCoverPhoto(uri: Uri) {
        viewModelScope.launch {
            val savedPath = ProfilePhotoManager.saveCoverPhoto(appContext, uri)
            if (savedPath != null) {
                prefs.coverPhotoPath = savedPath
                _uiState.update {
                    it.copy(
                        coverPhotoPath = savedPath,
                        coverPhotoVersion = prefs.coverPhotoVersion
                    )
                }
                showMessage("Foto sampul diperbarui")
            } else {
                showMessage("Gagal memuat foto sampul")
            }
        }
    }

    fun updateProfileBio(rawBio: String) {
        val cleaned = rawBio.trim().take(150)
        prefs.profileBio = cleaned
        _uiState.update { it.copy(profileBio = cleaned) }
        showMessage(if (cleaned.isNotEmpty()) "Bio disimpan" else "Bio dihapus")
    }

    fun selectProfileTheme(themeId: String, clearCustomWallpaper: Boolean = true) {
        val theme = ProfileThemeCatalog.findById(themeId)
        prefs.profileThemeId = theme.id
        if (clearCustomWallpaper && _uiState.value.profileWallpaperPath.isNotBlank()) {
            ProfilePhotoManager.clearThemeWallpaper(appContext)
            prefs.profileWallpaperPath = ""
            _uiState.update {
                it.copy(
                    profileThemeId = theme.id,
                    profileWallpaperPath = "",
                    profileWallpaperVersion = prefs.profileWallpaperVersion
                )
            }
        } else {
            _uiState.update { it.copy(profileThemeId = theme.id) }
        }
        showMessage("Tema: ${theme.name}")
    }

    fun randomizeProfileTheme() {
        val next = ProfileThemeCatalog.pickRandom(excludeId = _uiState.value.profileThemeId)
        selectProfileTheme(next.id, clearCustomWallpaper = true)
    }

    fun updateProfileWallpaper(uri: Uri) {
        viewModelScope.launch {
            val savedPath = ProfilePhotoManager.saveThemeWallpaper(appContext, uri)
            if (savedPath != null) {
                prefs.profileWallpaperPath = savedPath
                _uiState.update {
                    it.copy(
                        profileWallpaperPath = savedPath,
                        profileWallpaperVersion = prefs.profileWallpaperVersion
                    )
                }
                showMessage("Latar galeri diterapkan")
            } else {
                showMessage("Gagal memuat gambar latar")
            }
        }
    }

    fun clearProfileWallpaper() {
        ProfilePhotoManager.clearThemeWallpaper(appContext)
        prefs.profileWallpaperPath = ""
        _uiState.update {
            it.copy(
                profileWallpaperPath = "",
                profileWallpaperVersion = prefs.profileWallpaperVersion
            )
        }
        showMessage("Kembali ke latar tema")
    }

    private fun mergeVideoLists(primary: List<VideoItem>, secondary: List<VideoItem>): List<VideoItem> {
        val map = LinkedHashMap<String, VideoItem>()
        primary.forEach { map[it.id] = it }
        secondary.forEach { if (!map.containsKey(it.id)) map[it.id] = it }
        return map.values.toList()
    }

    fun playVideoAt(video: VideoItem, nextVideo: VideoItem? = null) {
        if (video.mediaType != MediaType.DIRECT_VIDEO) {
            // Pause ExoPlayer immediately so audio never overlaps with YouTube / WebView
            preCacheJob?.cancel()
            exoPlayer.pause()
            _uiState.update {
                it.copy(
                    activeVideoId = video.id,
                    playbackError = null,
                    isBuffering = false,
                    isPlaying = false
                )
            }
            observeCommentCountForActiveVideo(video.id)
            return
        }

        if (currentLoadedUrl != video.videoUrl) {
            currentLoadedUrl = video.videoUrl
            _uiState.update {
                it.copy(
                    activeVideoId = video.id,
                    playbackError = null,
                    isBuffering = !video.isLocal
                )
            }
            exoPlayer.setMediaItem(MediaItem.fromUri(video.videoUrl))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
            observeCommentCountForActiveVideo(video.id)
        } else {
            _uiState.update { it.copy(activeVideoId = video.id) }
            if (!exoPlayer.isPlaying && _uiState.value.playbackError == null) {
                exoPlayer.playWhenReady = true
            }
        }

        schedulePreCache(video, nextVideo)
    }

    private fun observeCommentCountForActiveVideo(videoId: String) {
        activeCountListener?.remove()
        activeCountListener = null
        val cachedCount = prefs.getCachedComments(videoId).size
        if (cachedCount > 0) {
            _uiState.update {
                it.copy(commentCounts = it.commentCounts + (videoId to cachedCount))
            }
        }
        if (!CommentRepository.isReady(appContext)) return
        activeCountListener = CommentRepository.observeComments(
            context = appContext,
            videoId = videoId,
            currentUserId = _uiState.value.authUser?.uid,
            onUpdate = { list ->
                prefs.saveCachedComments(videoId, list)
                _uiState.update {
                    it.copy(commentCounts = it.commentCounts + (videoId to list.size))
                }
            },
            onError = { /* Keep silent on feed overlay */ }
        )
    }

    // --- Comments Sheet ---

    fun openCommentsSheet(video: VideoItem) {
        commentsListener?.remove()
        val cached = prefs.getCachedComments(video.id)
        _uiState.update {
            it.copy(
                commentsSheetVideo = video,
                activeComments = cached,
                commentCounts = it.commentCounts + (video.id to cached.size),
                commentErrorNote = null,
                isOnline = NetworkUtils.isOnline(appContext),
                isFirebaseConfigured = AuthManager.isFirebaseConfigured(appContext)
            )
        }

        if (!CommentRepository.isReady(appContext)) return
        commentsListener = CommentRepository.observeComments(
            context = appContext,
            videoId = video.id,
            currentUserId = _uiState.value.authUser?.uid,
            onUpdate = { comments ->
                prefs.saveCachedComments(video.id, comments)
                _uiState.update {
                    it.copy(
                        activeComments = comments,
                        commentCounts = it.commentCounts + (video.id to comments.size),
                        commentErrorNote = null
                    )
                }
            },
            onError = { err ->
                _uiState.update { it.copy(commentErrorNote = err) }
            }
        )
    }

    fun closeCommentsSheet() {
        commentsListener?.remove()
        commentsListener = null
        _uiState.update {
            it.copy(
                commentsSheetVideo = null,
                activeComments = emptyList(),
                commentErrorNote = null
            )
        }
    }

    fun sendComment(rawText: String) {
        val video = _uiState.value.commentsSheetVideo ?: return
        val text = rawText.trim()
        if (text.isEmpty()) return

        if (!CommentRepository.isReady(appContext)) {
            showMessage("Komentar belum terhubung")
            return
        }
        if (!NetworkUtils.isOnline(appContext)) {
            showMessage("Sedang offline")
            return
        }
        val user = _uiState.value.authUser
        if (user == null) {
            showMessage("Masuk dengan Google untuk mengirim komentar")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSendingComment = true) }
            val result = CommentRepository.sendComment(appContext, video.id, user, text)
            _uiState.update { it.copy(isSendingComment = false) }
            result.onFailure {
                showMessage("Gagal mengirim komentar")
            }
        }
    }

    private fun schedulePreCache(current: VideoItem, next: VideoItem?) {
        preCacheJob?.cancel()
        if (!NetworkUtils.isOnline(appContext)) return

        preCacheJob = viewModelScope.launch(Dispatchers.IO) {
            delay(1_200)
            if (current.mediaType == MediaType.DIRECT_VIDEO &&
                !current.isLocal &&
                !current.videoUrl.lowercase().contains(".m3u8") &&
                !MediaCacheManager.isVideoFullyCached(appContext, current.videoUrl)
            ) {
                MediaCacheManager.cacheVideo(
                    context = appContext,
                    videoUrl = current.videoUrl,
                    maxBytesToPreCache = 8L * 1024L * 1024L
                )
                refreshCacheIndex()
            }
            if (next != null &&
                next.mediaType == MediaType.DIRECT_VIDEO &&
                !next.isLocal &&
                !next.videoUrl.lowercase().contains(".m3u8") &&
                !MediaCacheManager.isVideoCached(appContext, next.videoUrl)
            ) {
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
        if (_uiState.value.isLiveScreenOpen) return
        val activeId = _uiState.value.activeVideoId
        val active = _uiState.value.videos.firstOrNull { it.id == activeId }
        if (_uiState.value.currentTab == AppTab.HOME &&
            currentLoadedUrl != null &&
            active?.mediaType == MediaType.DIRECT_VIDEO
        ) {
            exoPlayer.playWhenReady = true
        }
    }

    fun toggleMute() {
        val next = !_uiState.value.isMuted
        prefs.isMuted = next
        exoPlayer.volume = if (next) 0f else 1f
        _uiState.update { it.copy(isMuted = next) }
    }

    fun setPlaybackSpeed(speed: Float) {
        val safeSpeed = speed.takeIf { it in SPEED_OPTIONS } ?: 1.0f
        prefs.playbackSpeed = safeSpeed
        try {
            exoPlayer.setPlaybackSpeed(safeSpeed)
        } catch (_: Exception) {
            // Safe guard for older devices/streams
        }
        _uiState.update { it.copy(playbackSpeed = safeSpeed) }
        val label = if (safeSpeed == 1.0f) "1x" else "${safeSpeed.toString().removeSuffix(".0")}x"
        showMessage("Kecepatan $label")
    }

    fun cyclePlaybackSpeed() {
        val current = _uiState.value.playbackSpeed
        val idx = SPEED_OPTIONS.indexOfFirst { it == current }
        val next = SPEED_OPTIONS[(idx + 1) % SPEED_OPTIONS.size]
        setPlaybackSpeed(next)
    }

    fun likeVideoFromDoubleTap(video: VideoItem) {
        if (video.id in _uiState.value.likedIds) return
        val updated = _uiState.value.likedIds + video.id
        prefs.setLikedIds(updated)
        val mergedKnown = mergeVideoLists(listOf(video), _uiState.value.allKnownVideos)
        if (!video.isLocal) {
            prefs.saveCachedVideos(mergedKnown.filterNot { it.isLocal })
        }
        _uiState.update {
            it.copy(
                likedIds = updated,
                allKnownVideos = mergedKnown
            )
        }
    }

    fun togglePinVideo(video: VideoItem) {
        val current = _uiState.value.pinnedVideoIds.toMutableSet()
        val msg = if (current.contains(video.id)) {
            current.remove(video.id)
            "Sematan dilepas"
        } else {
            if (current.size >= MAX_PINNED_VIDEOS) {
                showMessage("Maksimal $MAX_PINNED_VIDEOS video disematkan")
                return
            }
            current.add(video.id)
            "Disematkan di teratas"
        }
        prefs.setPinnedVideoIds(current)
        _uiState.update { it.copy(pinnedVideoIds = current) }
        showMessage(msg)
    }

    fun toggleLike(video: VideoItem) {
        val updated = _uiState.value.likedIds.toMutableSet()
        if (updated.contains(video.id)) {
            updated.remove(video.id)
        } else {
            updated.add(video.id)
        }
        prefs.setLikedIds(updated)
        val mergedKnown = mergeVideoLists(listOf(video), _uiState.value.allKnownVideos)
        if (!video.isLocal) {
            prefs.saveCachedVideos(mergedKnown.filterNot { it.isLocal })
        }
        _uiState.update {
            it.copy(
                likedIds = updated,
                allKnownVideos = mergedKnown
            )
        }
    }

    fun toggleSaveOffline(video: VideoItem) {
        if (video.isLocal) {
            removeLocalVideo(video)
            return
        }
        if (video.mediaType != MediaType.DIRECT_VIDEO) {
            showMessage("Tautan web tidak dapat disimpan ke cache")
            return
        }

        val isSaved = video.id in _uiState.value.savedOfflineIds ||
            (video.videoUrl in _uiState.value.cachedVideoUrls &&
                MediaCacheManager.isVideoFullyCached(appContext, video.videoUrl))

        if (downloadJobs[video.id]?.isActive == true) {
            downloadJobs[video.id]?.cancel()
            downloadJobs.remove(video.id)
            _uiState.update { it.copy(cachingProgress = it.cachingProgress - video.id) }
            showMessage("Dibatalkan")
            return
        }

        if (isSaved) {
            viewModelScope.launch(Dispatchers.IO) {
                MediaCacheManager.removeVideoCache(appContext, video.videoUrl)
                val updated = _uiState.value.savedOfflineIds - video.id
                prefs.setSavedOfflineIds(updated)
                _uiState.update { it.copy(savedOfflineIds = updated) }
                refreshCacheIndex()
                showMessage("Dihapus dari tersimpan")
            }
            return
        }

        if (!NetworkUtils.isOnline(appContext)) {
            showMessage("Tidak ada koneksi internet")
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
                prefs.saveCachedVideos(mergedKnown.filterNot { it.isLocal })
                _uiState.update {
                    it.copy(
                        savedOfflineIds = updated,
                        allKnownVideos = mergedKnown
                    )
                }
                refreshCacheIndex()
                showMessage("Disimpan untuk offline")
            } else {
                showMessage("Gagal menyimpan video")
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
                    activeFeedTab = FeedFilterTab.FOR_YOU,
                    isLiveScreenOpen = false,
                    activeLiveItem = null,
                    isSearchOpen = false,
                    viewedCreatorName = null,
                    targetPageIndex = existingIdx
                )
            }
        } else {
            val newFeed = listOf(video) + currentFeed
            _uiState.update {
                it.copy(
                    videos = newFeed,
                    currentTab = AppTab.HOME,
                    activeFeedTab = FeedFilterTab.FOR_YOU,
                    isLiveScreenOpen = false,
                    activeLiveItem = null,
                    isSearchOpen = false,
                    viewedCreatorName = null,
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
                    cachedVideoUrls = _uiState.value.localVideos.map { v -> v.videoUrl }.toSet(),
                    cachingProgress = emptyMap(),
                    cacheSizeBytes = 0L
                )
            }
            showMessage("Cache berhasil dibersihkan")
        }
    }

    fun refreshCacheIndex() {
        viewModelScope.launch(Dispatchers.IO) {
            val known = _uiState.value.allKnownVideos
            val cachedUrls = known
                .filter { it.mediaType == MediaType.DIRECT_VIDEO && MediaCacheManager.isVideoCached(appContext, it.videoUrl) }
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

    // --- Google Sign-In / Auth ---

    fun updateGoogleWebClientId(clientId: String) {
        val cleaned = clientId.trim()
        prefs.googleWebClientId = cleaned
        val resolved = AuthManager.resolveWebClientId(appContext, cleaned)
        _uiState.update {
            it.copy(
                googleWebClientId = cleaned,
                isGoogleClientIdConfigured = resolved.isNotEmpty(),
                isFirebaseConfigured = AuthManager.isFirebaseConfigured(appContext)
            )
        }
        showMessage(
            if (cleaned.isNotEmpty()) "Web Client ID disimpan"
            else "Web Client ID dikosongkan"
        )
    }

    fun signInWithGoogle(activityContext: Context) {
        if (_uiState.value.isAuthBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true) }
            val result = AuthManager.signInWithGoogle(
                activityContext = activityContext,
                customClientId = _uiState.value.googleWebClientId
            )
            _uiState.update { it.copy(isAuthBusy = false) }
            when (result) {
                is AuthResult.Success -> {
                    prefs.saveAuthUser(result.user)
                    _uiState.update {
                        it.copy(
                            authUser = result.user,
                            isFirebaseConfigured = AuthManager.isFirebaseConfigured(appContext)
                        )
                    }
                    showMessage("Masuk sebagai ${result.user.displayName}")
                    _uiState.value.activeChatThread?.let { observeMessagesForThread(it) }
                    _uiState.value.commentsSheetVideo?.let { openCommentsSheet(it) }
                }
                is AuthResult.NotConfigured -> showMessage(result.message)
                is AuthResult.Cancelled -> showMessage(result.message)
                is AuthResult.Failure -> showMessage(result.message)
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true) }
            AuthManager.signOut(appContext)
            prefs.saveAuthUser(null)
            _uiState.update { it.copy(authUser = null, isAuthBusy = false) }
            showMessage("Berhasil keluar")
        }
    }

    // --- Chat ---

    private fun startChatThreadsListener() {
        threadsListener?.remove()
        threadsListener = ChatRepository.observeThreads(
            context = appContext,
            onUpdate = { threads ->
                _uiState.update { it.copy(chatThreads = threads, chatErrorNote = null) }
            },
            onError = { err ->
                _uiState.update { it.copy(chatErrorNote = err) }
            }
        )
    }

    fun openChatThread(thread: ChatThread) {
        _uiState.update {
            it.copy(
                activeChatThread = thread,
                chatMessages = prefs.getCachedMessages(thread.id),
                chatErrorNote = null,
                isOnline = NetworkUtils.isOnline(appContext),
                isFirebaseConfigured = AuthManager.isFirebaseConfigured(appContext)
            )
        }
        observeMessagesForThread(thread)
    }

    fun closeChatThread() {
        messagesListener?.remove()
        messagesListener = null
        _uiState.update { it.copy(activeChatThread = null, chatErrorNote = null) }
    }

    private fun observeMessagesForThread(thread: ChatThread) {
        messagesListener?.remove()
        messagesListener = ChatRepository.observeMessages(
            context = appContext,
            threadId = thread.id,
            currentUserId = _uiState.value.authUser?.uid,
            onUpdate = { messages ->
                prefs.saveCachedMessages(thread.id, messages)
                _uiState.update { it.copy(chatMessages = messages, chatErrorNote = null) }
            },
            onError = { err ->
                _uiState.update { it.copy(chatErrorNote = err) }
            }
        )
    }

    fun sendChatMessage(rawText: String) {
        val text = rawText.trim()
        val thread = _uiState.value.activeChatThread ?: return
        if (text.isEmpty()) return

        if (!ChatRepository.isChatBackendReady(appContext)) {
            showMessage("Chat belum terhubung ke server")
            return
        }
        if (!NetworkUtils.isOnline(appContext)) {
            showMessage("Sedang offline")
            return
        }
        val user = _uiState.value.authUser
        if (user == null) {
            showMessage("Masuk dengan Google terlebih dahulu")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSendingChat = true) }
            val result = ChatRepository.sendMessage(appContext, thread, user, text)
            _uiState.update { it.copy(isSendingChat = false) }
            result.onFailure {
                showMessage("Gagal mengirim pesan")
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
        threadsListener?.remove()
        messagesListener?.remove()
        commentsListener?.remove()
        activeCountListener?.remove()
        preCacheJob?.cancel()
        downloadJobs.values.forEach { it.cancel() }
        downloadJobs.clear()
        exoPlayer.removeListener(playerListener)
        exoPlayer.release()
        super.onCleared()
    }

    companion object {
        val SPEED_OPTIONS = listOf(0.75f, 1.0f, 1.5f, 2.0f)
        private const val MAX_PINNED_VIDEOS = 3
    }
}
