package com.ketabkhaneh.app.library

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Manages book cover images inside private internal storage (`filesDir/covers`).
 * Uses Android Photo Picker URIs without requesting broad external storage permissions.
 */
class CoverImageStorage(private val context: Context) {

    private val coversDir: File
        get() = File(context.filesDir, "covers").apply { if (!exists()) mkdirs() }

    suspend fun saveCompressedCover(sourceUri: Uri, quality: Int = 85): String? = withContext(Dispatchers.IO) {
        runCatching {
            val input = context.contentResolver.openInputStream(sourceUri) ?: return@withContext null
            val original = input.use { BitmapFactory.decodeStream(it) } ?: return@withContext null
            val scaled = scaleDownIfNeeded(original, maxDimension = 1024)
            val file = File(coversDir, "cover_${UUID.randomUUID()}.jpg")
            FileOutputStream(file).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(50, 95), out)
            }
            if (scaled !== original) scaled.recycle()
            original.recycle()
            file.absolutePath
        }.getOrNull()
    }

    suspend fun deleteCover(path: String?) = withContext(Dispatchers.IO) {
        if (!path.isNullOrBlank()) {
            runCatching { File(path).takeIf { it.exists() }?.delete() }
        }
    }

    fun calculateCoversStorageBytes(): Long {
        return coversDir.listFiles()?.sumOf { it.length() } ?: 0L
    }

    fun clearUnusedCache(): Long {
        var freed = 0L
        context.cacheDir.listFiles()?.forEach { file ->
            freed += file.length()
            file.deleteRecursively()
        }
        return freed
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDimension && height <= maxDimension) return bitmap
        val ratio = minOf(maxDimension.toFloat() / width, maxDimension.toFloat() / height)
        return Bitmap.createScaledBitmap(
            bitmap,
            (width * ratio).toInt().coerceAtLeast(1),
            (height * ratio).toInt().coerceAtLeast(1),
            true
        )
    }
}
