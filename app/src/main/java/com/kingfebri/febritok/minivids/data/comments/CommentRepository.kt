package com.kingfebri.febritok.minivids.data.comments

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.kingfebri.febritok.minivids.data.auth.AuthManager
import com.kingfebri.febritok.minivids.data.model.AuthUser
import com.kingfebri.febritok.minivids.data.model.VideoComment
import kotlinx.coroutines.suspendCancellableCoroutine
import java.security.MessageDigest
import kotlin.coroutines.resume

object CommentRepository {
    fun isReady(context: Context): Boolean = AuthManager.isFirebaseConfigured(context)

    private fun safeDocId(videoId: String): String {
        val cleaned = videoId.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_")
        if (cleaned.isNotEmpty() && cleaned.length <= 80) return cleaned
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(videoId.toByteArray(Charsets.UTF_8))
        return digest.take(16).joinToString("") { "%02x".format(it) }
    }

    fun observeComments(
        context: Context,
        videoId: String,
        currentUserId: String?,
        onUpdate: (List<VideoComment>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration? {
        if (!isReady(context)) return null
        return try {
            val db = FirebaseFirestore.getInstance()
            val docId = safeDocId(videoId)
            db.collection("video_comments")
                .document(docId)
                .collection("comments")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .limitToLast(150)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        onError(error.localizedMessage ?: "Gagal memuat komentar")
                        return@addSnapshotListener
                    }
                    val comments = snapshot?.documents?.mapNotNull { doc ->
                        val text = doc.getString("text")?.trim().orEmpty()
                        if (text.isEmpty()) return@mapNotNull null
                        val authorId = doc.getString("authorId").orEmpty()
                        VideoComment(
                            id = doc.id,
                            videoId = videoId,
                            authorId = authorId,
                            authorName = doc.getString("authorName").orEmpty().ifEmpty { "Pengguna" },
                            text = text,
                            timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
                            isMine = !currentUserId.isNullOrEmpty() && authorId == currentUserId
                        )
                    }.orEmpty()
                    onUpdate(comments)
                }
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Komentar belum tersedia")
            null
        }
    }

    suspend fun sendComment(
        context: Context,
        videoId: String,
        user: AuthUser,
        rawText: String
    ): Result<Unit> = suspendCancellableCoroutine { cont ->
        if (!isReady(context)) {
            cont.resume(Result.failure(IllegalStateException("Layanan komentar belum terhubung")))
            return@suspendCancellableCoroutine
        }
        val text = rawText.trim()
        if (text.isEmpty()) {
            cont.resume(Result.failure(IllegalArgumentException("Komentar kosong")))
            return@suspendCancellableCoroutine
        }

        try {
            val db = FirebaseFirestore.getInstance()
            val docId = safeDocId(videoId)
            val payload = hashMapOf(
                "authorId" to user.uid,
                "authorName" to user.displayName,
                "text" to text,
                "timestamp" to System.currentTimeMillis()
            )
            db.collection("video_comments")
                .document(docId)
                .collection("comments")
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
