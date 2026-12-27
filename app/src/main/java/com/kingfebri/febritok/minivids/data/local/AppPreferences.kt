package com.kingfebri.febritok.minivids.data.local

import android.content.Context
import com.kingfebri.febritok.minivids.data.model.AuthUser
import com.kingfebri.febritok.minivids.data.model.ChatMessage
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

    var googleWebClientId: String
        get() = prefs.getString(KEY_GOOGLE_WEB_CLIENT_ID, "").orEmpty()
        set(value) {
            prefs.edit().putString(KEY_GOOGLE_WEB_CLIENT_ID, value.trim()).apply()
        }

    var isMuted: Boolean
        get() = prefs.getBoolean(KEY_MUTED, false)
        set(value) {
            prefs.edit().putBoolean(KEY_MUTED, value).apply()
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

    companion object {
        private const val PREFS_NAME = "minivids_febritok_prefs"
        private const val KEY_API_URL = "api_url"
        private const val KEY_GOOGLE_WEB_CLIENT_ID = "google_web_client_id"
        private const val KEY_MUTED = "is_muted"
        private const val KEY_LIKED_IDS = "liked_video_ids"
        private const val KEY_SAVED_OFFLINE_IDS = "saved_offline_ids"
        private const val KEY_CACHED_VIDEOS = "cached_videos_json"
        private const val KEY_LOCAL_VIDEOS = "local_videos_json"
        private const val KEY_AUTH_USER = "auth_user_json"
        private const val KEY_CHAT_CACHE_PREFIX = "chat_cache_"
    }
}
