package com.kingfebri.febritok.minivids.data.model

import org.json.JSONObject

data class AuthUser(
    val uid: String,
    val displayName: String,
    val email: String,
    val photoUrl: String? = null
) {
    fun toJsonString(): String = JSONObject().apply {
        put("uid", uid)
        put("displayName", displayName)
        put("email", email)
        put("photoUrl", photoUrl.orEmpty())
    }.toString()

    companion object {
        fun fromJsonString(raw: String): AuthUser? {
            if (raw.isBlank()) return null
            return try {
                val obj = JSONObject(raw)
                val uid = obj.optString("uid").trim()
                val email = obj.optString("email").trim()
                if (uid.isEmpty() && email.isEmpty()) return null
                AuthUser(
                    uid = uid.ifEmpty { email },
                    displayName = obj.optString("displayName").trim().ifEmpty {
                        email.substringBefore("@").ifEmpty { "Pengguna FEBRI TOK" }
                    },
                    email = email,
                    photoUrl = obj.optString("photoUrl").trim().ifEmpty { null }
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}
