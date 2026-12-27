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
    private const val COVER_FILE_NAME = "febritok_profile_cover.jpg"
    private const val WALLPAPER_FILE_NAME = "febritok_profile_wallpaper.jpg"
    private const val MAX_DIM_PX = 512
    private const val MAX_COVER_WIDTH_PX = 1080
    private const val MAX_COVER_HEIGHT_PX = 480
    private const val MAX_WALLPAPER_WIDTH_PX = 1080
    private const val MAX_WALLPAPER_HEIGHT_PX = 1440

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

    suspend fun saveCoverPhoto(context: Context, sourceUri: Uri): String? =
        withContext(Dispatchers.IO) {
            try {
                val appContext = context.applicationContext
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                appContext.contentResolver.openInputStream(sourceUri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, bounds)
                }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

                var sampleSize = 1
                while (bounds.outWidth / sampleSize > MAX_COVER_WIDTH_PX * 2) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = appContext.contentResolver.openInputStream(sourceUri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, decodeOpts)
                } ?: return@withContext null

                val cropped = cropCenterAspect(decoded, MAX_COVER_WIDTH_PX.toFloat() / MAX_COVER_HEIGHT_PX.toFloat())
                val scaled = if (cropped.width > MAX_COVER_WIDTH_PX) {
                    val targetH = (cropped.height * (MAX_COVER_WIDTH_PX.toFloat() / cropped.width)).toInt().coerceAtLeast(1)
                    Bitmap.createScaledBitmap(cropped, MAX_COVER_WIDTH_PX, targetH, true)
                } else {
                    cropped
                }

                val targetFile = File(appContext.filesDir, COVER_FILE_NAME)
                FileOutputStream(targetFile).use { out ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 86, out)
                }

                if (scaled !== cropped) scaled.recycle()
                if (cropped !== decoded) cropped.recycle()
                decoded.recycle()

                targetFile.absolutePath
            } catch (_: Exception) {
                null
            }
        }

    suspend fun saveThemeWallpaper(context: Context, sourceUri: Uri): String? =
        withContext(Dispatchers.IO) {
            try {
                val appContext = context.applicationContext
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                appContext.contentResolver.openInputStream(sourceUri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, bounds)
                }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

                var sampleSize = 1
                while (
                    bounds.outWidth / sampleSize > MAX_WALLPAPER_WIDTH_PX * 2 ||
                    bounds.outHeight / sampleSize > MAX_WALLPAPER_HEIGHT_PX * 2
                ) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                val decoded = appContext.contentResolver.openInputStream(sourceUri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, decodeOpts)
                } ?: return@withContext null

                val scale = min(
                    MAX_WALLPAPER_WIDTH_PX.toFloat() / decoded.width.coerceAtLeast(1),
                    MAX_WALLPAPER_HEIGHT_PX.toFloat() / decoded.height.coerceAtLeast(1)
                ).coerceAtMost(1f)
                val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
                val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)
                val scaled = if (scale < 1f) {
                    Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
                } else {
                    decoded
                }

                val targetFile = File(appContext.filesDir, WALLPAPER_FILE_NAME)
                FileOutputStream(targetFile).use { out ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
                }

                if (scaled !== decoded) scaled.recycle()
                decoded.recycle()

                targetFile.absolutePath
            } catch (_: OutOfMemoryError) {
                null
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
        } catch (_: OutOfMemoryError) {
            null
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

    fun clearCoverPhoto(context: Context) {
        try {
            val targetFile = File(context.applicationContext.filesDir, COVER_FILE_NAME)
            if (targetFile.exists()) targetFile.delete()
        } catch (_: Exception) {
            // Ignore cleanup failure
        }
    }

    fun clearThemeWallpaper(context: Context) {
        try {
            val targetFile = File(context.applicationContext.filesDir, WALLPAPER_FILE_NAME)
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

    private fun cropCenterAspect(source: Bitmap, targetAspect: Float): Bitmap {
        val srcW = source.width
        val srcH = source.height
        val srcAspect = srcW.toFloat() / srcH.toFloat().coerceAtLeast(1f)
        return if (srcAspect > targetAspect) {
            val newW = (srcH * targetAspect).toInt().coerceIn(1, srcW)
            val x = (srcW - newW) / 2
            Bitmap.createBitmap(source, x, 0, newW, srcH)
        } else {
            val newH = (srcW / targetAspect).toInt().coerceIn(1, srcH)
            val y = (srcH - newH) / 2
            Bitmap.createBitmap(source, 0, y, srcW, newH)
        }
    }
}
