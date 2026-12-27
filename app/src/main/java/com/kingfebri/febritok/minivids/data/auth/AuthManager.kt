package com.kingfebri.febritok.minivids.data.auth

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.kingfebri.febritok.minivids.data.model.AuthUser
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

sealed class AuthResult {
    data class Success(val user: AuthUser, val usedFirebase: Boolean) : AuthResult()
    data class NotConfigured(val message: String) : AuthResult()
    data class Cancelled(val message: String) : AuthResult()
    data class Failure(val message: String) : AuthResult()
}

object AuthManager {
    fun isFirebaseConfigured(context: Context): Boolean {
        return try {
            FirebaseApp.getApps(context.applicationContext).isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Safely resolves Web Client ID from user settings or from google-services.json
     * (default_web_client_id string resource generated at build time when present).
     */
    fun resolveWebClientId(context: Context, customClientId: String): String {
        val cleaned = customClientId.trim()
        if (cleaned.isNotEmpty()) return cleaned
        return try {
            val resId = context.resources.getIdentifier(
                "default_web_client_id",
                "string",
                context.packageName
            )
            if (resId != 0) context.getString(resId).trim() else ""
        } catch (_: Exception) {
            ""
        }
    }

    fun getCurrentFirebaseUser(context: Context): AuthUser? {
        if (!isFirebaseConfigured(context)) return null
        return try {
            val user = FirebaseAuth.getInstance().currentUser ?: return null
            AuthUser(
                uid = user.uid,
                displayName = user.displayName?.takeIf { it.isNotBlank() }
                    ?: user.email?.substringBefore("@")
                    ?: "Pengguna FEBRI TOK",
                email = user.email.orEmpty(),
                photoUrl = user.photoUrl?.toString()
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun signInWithGoogle(
        activityContext: Context,
        customClientId: String
    ): AuthResult {
        val clientId = resolveWebClientId(activityContext, customClientId)
        if (clientId.isEmpty()) {
            return AuthResult.NotConfigured(
                "Google Sign-In belum dikonfigurasi. Tambahkan app/google-services.json atau isi Web Client ID di menu Setelan."
            )
        }

        val credentialManager = CredentialManager.create(activityContext)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val idTokenCredential = try {
            val result = credentialManager.getCredential(
                context = activityContext,
                request = request
            )
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                GoogleIdTokenCredential.createFrom(credential.data)
            } else {
                return AuthResult.Failure("Jenis kredensial Google tidak dikenali.")
            }
        } catch (_: GetCredentialCancellationException) {
            return AuthResult.Cancelled("Login Google dibatalkan.")
        } catch (_: NoCredentialException) {
            return AuthResult.Failure(
                "Tidak ada akun Google yang tersedia di perangkat atau SHA-1/Web Client ID belum cocok."
            )
        } catch (e: GoogleIdTokenParsingException) {
            return AuthResult.Failure("Token Google tidak valid: ${e.localizedMessage ?: "error parsing"}")
        } catch (e: GetCredentialException) {
            return AuthResult.Failure(
                e.localizedMessage ?: "Gagal membuka dialog Google Sign-In."
            )
        } catch (e: Exception) {
            return AuthResult.Failure(
                e.localizedMessage ?: "Terjadi kesalahan saat login dengan Google."
            )
        }

        val idToken = idTokenCredential.idToken
        val fallbackUser = AuthUser(
            uid = idTokenCredential.id,
            displayName = idTokenCredential.displayName?.takeIf { it.isNotBlank() }
                ?: idTokenCredential.id.substringBefore("@").ifEmpty { "Pengguna Google" },
            email = idTokenCredential.id,
            photoUrl = idTokenCredential.profilePictureUri?.toString()
        )

        if (!isFirebaseConfigured(activityContext)) {
            return AuthResult.Success(user = fallbackUser, usedFirebase = false)
        }

        return signInToFirebase(idToken, fallbackUser)
    }

    private suspend fun signInToFirebase(
        idToken: String,
        fallbackUser: AuthUser
    ): AuthResult = suspendCancellableCoroutine { cont ->
        try {
            val auth = FirebaseAuth.getInstance()
            val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
            auth.signInWithCredential(firebaseCredential)
                .addOnSuccessListener { authResult ->
                    val fbUser = authResult.user
                    val resolved = if (fbUser != null) {
                        AuthUser(
                            uid = fbUser.uid,
                            displayName = fbUser.displayName?.takeIf { it.isNotBlank() }
                                ?: fallbackUser.displayName,
                            email = fbUser.email?.takeIf { it.isNotBlank() }
                                ?: fallbackUser.email,
                            photoUrl = fbUser.photoUrl?.toString() ?: fallbackUser.photoUrl
                        )
                    } else {
                        fallbackUser
                    }
                    if (cont.isActive) {
                        cont.resume(AuthResult.Success(user = resolved, usedFirebase = true))
                    }
                }
                .addOnFailureListener { e ->
                    if (cont.isActive) {
                        cont.resume(
                            AuthResult.Failure(
                                e.localizedMessage ?: "Autentikasi Firebase gagal."
                            )
                        )
                    }
                }
        } catch (e: Exception) {
            if (cont.isActive) {
                cont.resume(
                    AuthResult.Failure(e.localizedMessage ?: "Firebase Auth belum siap.")
                )
            }
        }
    }

    suspend fun signOut(context: Context) {
        if (isFirebaseConfigured(context)) {
            try {
                FirebaseAuth.getInstance().signOut()
            } catch (_: Exception) {
                // Ignore if FirebaseAuth unavailable
            }
        }
        try {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        } catch (_: Exception) {
            // Ignore credential state clear failure
        }
    }
}
