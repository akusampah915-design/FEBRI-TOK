package com.kingfebri.febritok.minivids.data.model

import org.json.JSONArray
import org.json.JSONObject

data class ChatThread(
    val id: String,
    val title: String,
    val subtitle: String,
    val lastMessage: String,
    val lastTimestamp: Long,
    val isGlobal: Boolean = false
)

data class ChatMessage(
    val id: String,
    val threadId: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val timestamp: Long,
    val isMine: Boolean = false
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("threadId", threadId)
        put("senderId", senderId)
        put("senderName", senderName)
        put("text", text)
        put("timestamp", timestamp)
        put("isMine", isMine)
    }

    companion object {
        fun fromJson(obj: JSONObject): ChatMessage? {
            val text = obj.optString("text").trim()
            if (text.isEmpty()) return null
            return ChatMessage(
                id = obj.optString("id").ifEmpty { "msg_${System.currentTimeMillis()}" },
                threadId = obj.optString("threadId").ifEmpty { "global" },
                senderId = obj.optString("senderId"),
                senderName = obj.optString("senderName").ifEmpty { "Pengguna" },
                text = text,
                timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                isMine = obj.optBoolean("isMine", false)
            )
        }

        fun listToJsonString(items: List<ChatMessage>): String {
            val array = JSONArray()
            items.forEach { array.put(it.toJson()) }
            return array.toString()
        }

        fun listFromJsonString(raw: String): List<ChatMessage> {
            if (raw.isBlank()) return emptyList()
            return try {
                val array = JSONArray(raw)
                val result = mutableListOf<ChatMessage>()
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    fromJson(obj)?.let { result.add(it) }
                }
                result
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}
