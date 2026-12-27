package com.kingfebri.febritok.minivids.data.chat

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.kingfebri.febritok.minivids.data.auth.AuthManager
import com.kingfebri.febritok.minivids.data.model.AuthUser
import com.kingfebri.febritok.minivids.data.model.ChatMessage
import com.kingfebri.febritok.minivids.data.model.ChatThread
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object ChatRepository {
    const val GLOBAL_THREAD_ID = "global"
    const val CREATOR_THREAD_ID = "king_febri"

    fun defaultThreads(): List<ChatThread> = listOf(
        ChatThread(
            id = GLOBAL_THREAD_ID,
            title = "Ruang Komunitas FEBRI TOK",
            subtitle = "Obrolan publik pengguna FEBRI TOK",
            lastMessage = "Belum ada pesan terhubung ke server",
            lastTimestamp = 0L,
            isGlobal = true
        ),
        ChatThread(
            id = CREATOR_THREAD_ID,
            title = "KING FEBRI",
            subtitle = "Kanal info & umpan balik aplikasi",
            lastMessage = "Ketuk untuk membuka ruang chat",
            lastTimestamp = 0L,
            isGlobal = false
        )
    )

    fun isChatBackendReady(context: Context): Boolean {
        return AuthManager.isFirebaseConfigured(context)
    }

    fun observeThreads(
        context: Context,
        onUpdate: (List<ChatThread>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration? {
        if (!isChatBackendReady(context)) {
            onUpdate(defaultThreads())
            return null
        }

        return try {
            val db = FirebaseFirestore.getInstance()
            db.collection("chats")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        onError(error.localizedMessage ?: "Gagal memuat daftar obrolan")
                        return@addSnapshotListener
                    }
                    val defaults = defaultThreads().associateBy { it.id }.toMutableMap()
                    snapshot?.documents?.forEach { doc ->
                        val id = doc.id
                        val title = doc.getString("title")?.takeIf { it.isNotBlank() }
                            ?: defaults[id]?.title
                            ?: id
                        val subtitle = doc.getString("subtitle")?.takeIf { it.isNotBlank() }
                            ?: defaults[id]?.subtitle
                            ?: "Ruang obrolan"
                        val lastMessage = doc.getString("lastMessage")
                            ?: defaults[id]?.lastMessage
                            ?: ""
                        val lastTs = doc.getLong("lastTimestamp") ?: 0L
                        defaults[id] = ChatThread(
                            id = id,
                            title = title,
                            subtitle = subtitle,
                            lastMessage = lastMessage,
                            lastTimestamp = lastTs,
                            isGlobal = id == GLOBAL_THREAD_ID
                        )
                    }
                    onUpdate(defaults.values.sortedByDescending { if (it.isGlobal) Long.MAX_VALUE else it.lastTimestamp })
                }
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Firestore belum siap")
            onUpdate(defaultThreads())
            null
        }
    }

    fun observeMessages(
        context: Context,
        threadId: String,
        currentUserId: String?,
        onUpdate: (List<ChatMessage>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration? {
        if (!isChatBackendReady(context)) return null

        return try {
            val db = FirebaseFirestore.getInstance()
            db.collection("chats")
                .document(threadId)
                .collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .limitToLast(100)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        onError(error.localizedMessage ?: "Gagal memuat pesan")
                        return@addSnapshotListener
                    }
                    val messages = snapshot?.documents?.mapNotNull { doc ->
                        val text = doc.getString("text")?.trim().orEmpty()
                        if (text.isEmpty()) return@mapNotNull null
                        val senderId = doc.getString("senderId").orEmpty()
                        ChatMessage(
                            id = doc.id,
                            threadId = threadId,
                            senderId = senderId,
                            senderName = doc.getString("senderName").orEmpty().ifEmpty { "Pengguna" },
                            text = text,
                            timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
                            isMine = !currentUserId.isNullOrEmpty() && senderId == currentUserId
                        )
                    }.orEmpty()
                    onUpdate(messages)
                }
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Layanan chat belum siap")
            null
        }
    }

    suspend fun sendMessage(
        context: Context,
        thread: ChatThread,
        user: AuthUser,
        text: String
    ): Result<Unit> = suspendCancellableCoroutine { cont ->
        if (!isChatBackendReady(context)) {
            cont.resume(
                Result.failure(
                    IllegalStateException("Backend Firebase belum dikonfigurasi")
                )
            )
            return@suspendCancellableCoroutine
        }

        val cleaned = text.trim()
        if (cleaned.isEmpty()) {
            cont.resume(Result.failure(IllegalArgumentException("Pesan kosong")))
            return@suspendCancellableCoroutine
        }

        try {
            val db = FirebaseFirestore.getInstance()
            val now = System.currentTimeMillis()
            val threadRef = db.collection("chats").document(thread.id)

            val threadMeta = hashMapOf(
                "title" to thread.title,
                "subtitle" to thread.subtitle,
                "lastMessage" to cleaned,
                "lastTimestamp" to now
            )

            val payload = hashMapOf(
                "senderId" to user.uid,
                "senderName" to user.displayName,
                "text" to cleaned,
                "timestamp" to now
            )

            threadRef.set(threadMeta, SetOptions.merge())
            threadRef.collection("messages")
                .add(payload)
                .addOnSuccessListener {
                    if (cont.isActive) cont.resume(Result.success(Unit))
                }
                .addOnFailureListener { e ->
                    if (cont.isActive) cont.resume(Result.failure(e))
                }
        } catch (e: Exception) {
            if (cont.isActive) cont.resume(Result.failure(e))
        }
    }
}
