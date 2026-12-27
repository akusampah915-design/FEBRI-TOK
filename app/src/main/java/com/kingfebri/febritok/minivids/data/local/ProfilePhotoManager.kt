package com.kingfebri.febritok.minivids.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min

object ProfilePhotoManager {
    private const val AVATAR_FILE_NAME = "febritok_profile_avatar.jpg"
    private const val MAX_DIM_PX = 512

    suspend fun saveProfilePhoto(context: Context, sourceUri: Uri): String? =
        withContext(Dispatchers.IO) {
            try {
                val appContext = context.applicationContext
                val decoded = appContext.contentResolver.openInputStream(sourceUri)?.use { input ->
                    BitmapFactory.decodeStream(input)
                } ?: return@withContext null

                val square = cropCenterSquare(decoded)
                val scaled = if (square.width > MAX_DIM_PX || square.height > MAX_DIM_PX) {
                    Bitmap.createScaledBitmap(square, MAX_DIM_PX, MAX_DIM_PX, true)
                } else {
                    square
                }

                val targetFile = File(appContext.filesDir, AVATAR_FILE_NAME)
                FileOutputStream(targetFile).use { out ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }

                if (scaled !== square) scaled.recycle()
                if (square !== decoded) square.recycle()
                decoded.recycle()

                targetFile.absolutePath
            } catch (_: Exception) {
                null
            }
        }

    fun loadBitmap(path: String?): Bitmap? {
        if (path.isNullOrBlank()) return null
        return try {
            val file = File(path)
            if (!file.exists()) return null
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (_: Exception) {
            null
        }
    }

    fun clearProfilePhoto(context: Context) {
        try {
            val targetFile = File(context.applicationContext.filesDir, AVATAR_FILE_NAME)
            if (targetFile.exists()) targetFile.delete()
        } catch (_: Exception) {
            // Ignore cleanup failure
        }
    }

    private fun cropCenterSquare(source: Bitmap): Bitmap {
        val size = min(source.width, source.height)
        val x = (source.width - size) / 2
        val y = (source.height - size) / 2
        val matrix = Matrix()
        return Bitmap.createBitmap(source, x, y, size, size, matrix, true)
    }
}
