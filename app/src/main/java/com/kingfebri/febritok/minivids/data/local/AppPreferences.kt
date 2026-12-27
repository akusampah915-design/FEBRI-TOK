package com.kingfebri.febritok.minivids.data.local

import android.content.Context
import com.kingfebri.febritok.minivids.data.model.AuthUser
import com.kingfebri.febritok.minivids.data.model.ChatMessage
import com.kingfebri.febritok.minivids.data.model.FeedSource
import com.kingfebri.febritok.minivids.data.model.VideoComment
import com.kingfebri.febritok.minivids.data.model.VideoItem

class AppPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    var apiUrl: String
        get() = prefs.getString(KEY_API_URL, "").orEmpty()
        set(value) {
            prefs.edit().putString(KEY_API_URL, value.trim()).apply()
        }

    fun getFeedSources(): List<FeedSource> {
        val raw = prefs.getString(KEY_FEED_SOURCES, "").orEmpty()
        val parsed = FeedSource.listFromJsonString(raw)
        if (parsed.isNotEmpty()) return parsed
        // Seamless one-time migration from legacy single apiUrl
        val legacyUrl = apiUrl.trim()
        return if (legacyUrl.isNotEmpty()) {
            val migrated = listOf(
                FeedSource(
                    id = "src_${legacyUrl.hashCode()}",
                    url = legacyUrl,
                    enabled = true
                )
            )
            saveFeedSources(migrated)
            migrated
        } else {
            emptyList()
        }
    }

    fun saveFeedSources(sources: List<FeedSource>) {
        prefs.edit()
            .putString(KEY_FEED_SOURCES, FeedSource.listToJsonString(sources))
            .apply()
    }

    var googleWebClientId: String
        get() = prefs.getString(KEY_GOOGLE_WEB_CLIENT_ID, "").orEmpty()
        set(value) {
            prefs.edit().putString(KEY_GOOGLE_WEB_CLIENT_ID, value.trim()).apply()
        }

    var profilePhotoPath: String
        get() = prefs.getString(KEY_PROFILE_PHOTO_PATH, "").orEmpty()
        set(value) {
            prefs.edit()
                .putString(KEY_PROFILE_PHOTO_PATH, value)
                .putLong(KEY_PROFILE_PHOTO_VERSION, System.currentTimeMillis())
                .apply()
        }

    val profilePhotoVersion: Long
        get() = prefs.getLong(KEY_PROFILE_PHOTO_VERSION, 0L)

    var coverPhotoPath: String
        get() = prefs.getString(KEY_COVER_PHOTO_PATH, "").orEmpty()
        set(value) {
            prefs.edit()
                .putString(KEY_COVER_PHOTO_PATH, value)
                .putLong(KEY_COVER_PHOTO_VERSION, System.currentTimeMillis())
                .apply()
        }

    val coverPhotoVersion: Long
        get() = prefs.getLong(KEY_COVER_PHOTO_VERSION, 0L)

    var profileBio: String
        get() = prefs.getString(KEY_PROFILE_BIO, "").orEmpty()
        set(value) {
            prefs.edit().putString(KEY_PROFILE_BIO, value.trim().take(150)).apply()
        }

    var profileThemeId: String
        get() = prefs.getString(KEY_PROFILE_THEME_ID, "").orEmpty()
        set(value) {
            prefs.edit().putString(KEY_PROFILE_THEME_ID, value.trim()).apply()
        }

    var profileWallpaperPath: String
        get() = prefs.getString(KEY_PROFILE_WALLPAPER_PATH, "").orEmpty()
        set(value) {
            prefs.edit()
                .putString(KEY_PROFILE_WALLPAPER_PATH, value)
                .putLong(KEY_PROFILE_WALLPAPER_VERSION, System.currentTimeMillis())
                .apply()
        }

    val profileWallpaperVersion: Long
        get() = prefs.getLong(KEY_PROFILE_WALLPAPER_VERSION, 0L)

    var isMuted: Boolean
        get() = prefs.getBoolean(KEY_MUTED, false)
        set(value) {
            prefs.edit().putBoolean(KEY_MUTED, value).apply()
        }

    var playbackSpeed: Float
        get() = prefs.getFloat(KEY_PLAYBACK_SPEED, 1.0f).takeIf {
            it == 0.75f || it == 1.0f || it == 1.5f || it == 2.0f
        } ?: 1.0f
        set(value) {
            prefs.edit().putFloat(KEY_PLAYBACK_SPEED, value).apply()
        }

    fun getPinnedVideoIds(): Set<String> =
        prefs.getStringSet(KEY_PINNED_VIDEO_IDS, emptySet())?.toSet().orEmpty()

    fun setPinnedVideoIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_PINNED_VIDEO_IDS, HashSet(ids)).apply()
    }

    fun getLikedIds(): Set<String> =
        prefs.getStringSet(KEY_LIKED_IDS, emptySet())?.toSet().orEmpty()

    fun setLikedIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_LIKED_IDS, HashSet(ids)).apply()
    }

    fun getSavedOfflineIds(): Set<String> =
        prefs.getStringSet(KEY_SAVED_OFFLINE_IDS, emptySet())?.toSet().orEmpty()

    fun setSavedOfflineIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_SAVED_OFFLINE_IDS, HashSet(ids)).apply()
    }

    fun getFollowedCreators(): Set<String> =
        prefs.getStringSet(KEY_FOLLOWED_CREATORS, emptySet())?.toSet().orEmpty()

    fun setFollowedCreators(handles: Set<String>) {
        prefs.edit().putStringSet(KEY_FOLLOWED_CREATORS, HashSet(handles)).apply()
    }

    var liveChannelUrl: String
        get() = prefs.getString(KEY_LIVE_CHANNEL_URL, "").orEmpty()
        set(value) {
            prefs.edit().putString(KEY_LIVE_CHANNEL_URL, value.trim()).apply()
        }

    fun getCachedVideos(): List<VideoItem> {
        val raw = prefs.getString(KEY_CACHED_VIDEOS, "").orEmpty()
        return VideoItem.listFromJsonString(raw)
    }

    fun saveCachedVideos(items: List<VideoItem>) {
        prefs.edit().putString(KEY_CACHED_VIDEOS, VideoItem.listToJsonString(items)).apply()
    }

    fun getLocalVideos(): List<VideoItem> {
        val raw = prefs.getString(KEY_LOCAL_VIDEOS, "").orEmpty()
        return VideoItem.listFromJsonString(raw)
    }

    fun saveLocalVideos(items: List<VideoItem>) {
        prefs.edit().putString(KEY_LOCAL_VIDEOS, VideoItem.listToJsonString(items)).apply()
    }

    fun getAuthUser(): AuthUser? {
        val raw = prefs.getString(KEY_AUTH_USER, "").orEmpty()
        return AuthUser.fromJsonString(raw)
    }

    fun saveAuthUser(user: AuthUser?) {
        prefs.edit().putString(KEY_AUTH_USER, user?.toJsonString().orEmpty()).apply()
    }

    fun getCachedMessages(threadId: String): List<ChatMessage> {
        val raw = prefs.getString("${KEY_CHAT_CACHE_PREFIX}$threadId", "").orEmpty()
        return ChatMessage.listFromJsonString(raw)
    }

    fun saveCachedMessages(threadId: String, messages: List<ChatMessage>) {
        prefs.edit()
            .putString(
                "${KEY_CHAT_CACHE_PREFIX}$threadId",
                ChatMessage.listToJsonString(messages.takeLast(100))
            )
            .apply()
    }

    fun getCachedComments(videoId: String): List<VideoComment> {
        val raw = prefs.getString("${KEY_COMMENT_CACHE_PREFIX}${videoId.hashCode()}", "").orEmpty()
        return VideoComment.listFromJsonString(raw)
    }

    fun saveCachedComments(videoId: String, comments: List<VideoComment>) {
        prefs.edit()
            .putString(
                "${KEY_COMMENT_CACHE_PREFIX}${videoId.hashCode()}",
                VideoComment.listToJsonString(comments.takeLast(150))
            )
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "minivids_febritok_prefs"
        private const val KEY_API_URL = "api_url"
        private const val KEY_FEED_SOURCES = "feed_sources_json"
        private const val KEY_GOOGLE_WEB_CLIENT_ID = "google_web_client_id"
        private const val KEY_PROFILE_PHOTO_PATH = "profile_photo_path"
        private const val KEY_PROFILE_PHOTO_VERSION = "profile_photo_version"
        private const val KEY_COVER_PHOTO_PATH = "cover_photo_path"
        private const val KEY_COVER_PHOTO_VERSION = "cover_photo_version"
        private const val KEY_PROFILE_BIO = "profile_bio"
        private const val KEY_PROFILE_THEME_ID = "profile_theme_id"
        private const val KEY_PROFILE_WALLPAPER_PATH = "profile_wallpaper_path"
        private const val KEY_PROFILE_WALLPAPER_VERSION = "profile_wallpaper_version"
        private const val KEY_MUTED = "is_muted"
        private const val KEY_PLAYBACK_SPEED = "playback_speed"
        private const val KEY_PINNED_VIDEO_IDS = "pinned_video_ids"
        private const val KEY_LIKED_IDS = "liked_video_ids"
        private const val KEY_SAVED_OFFLINE_IDS = "saved_offline_ids"
        private const val KEY_FOLLOWED_CREATORS = "followed_creators"
        private const val KEY_LIVE_CHANNEL_URL = "live_channel_url"
        private const val KEY_CACHED_VIDEOS = "cached_videos_json"
        private const val KEY_LOCAL_VIDEOS = "local_videos_json"
        private const val KEY_AUTH_USER = "auth_user_json"
        private const val KEY_CHAT_CACHE_PREFIX = "chat_cache_"
        private const val KEY_COMMENT_CACHE_PREFIX = "comment_cache_"
    }
}
