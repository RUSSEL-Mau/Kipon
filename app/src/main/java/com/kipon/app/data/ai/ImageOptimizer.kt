package com.kipon.app.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Base64
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Optimizes Camera/Gallery images before Gemini Vision Base64 upload:
 * - Fixes EXIF orientation
 * - Scales longest edge to <= 1280px
 * - Compresses to JPEG ~80%
 */
object ImageOptimizer {

    suspend fun prepareJpegBase64(context: Context, uri: Uri, maxLongestEdge: Int = 1280): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

                val rawW = bounds.outWidth
                val rawH = bounds.outHeight
                if (rawW <= 0 || rawH <= 0) return@runCatching null

                var sampleSize = 1
                while (max(rawW / sampleSize, rawH / sampleSize) > maxLongestEdge * 2) {
                    sampleSize *= 2
                }

                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = resolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, decodeOpts)
                } ?: return@runCatching null

                val rotationDegrees = resolver.openInputStream(uri)?.use { stream ->
                    val exif = ExifInterface(stream)
                    when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                        else -> 0f
                    }
                } ?: 0f

                val rotated = if (rotationDegrees != 0f) {
                    val m = Matrix().apply { postRotate(rotationDegrees) }
                    Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, m, true).also {
                        if (it != decoded) decoded.recycle()
                    }
                } else {
                    decoded
                }

                val longest = max(rotated.width, rotated.height)
                val finalBitmap = if (longest > maxLongestEdge) {
                    val scale = maxLongestEdge.toFloat() / longest.toFloat()
                    val targetW = max(1, (rotated.width * scale).roundToInt())
                    val targetH = max(1, (rotated.height * scale).roundToInt())
                    Bitmap.createScaledBitmap(rotated, targetW, targetH, true).also {
                        if (it != rotated) rotated.recycle()
                    }
                } else {
                    rotated
                }

                val baos = ByteArrayOutputStream()
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos)
                finalBitmap.recycle()

                Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            }.getOrNull()
        }

    /**
     * Copies and optimizes a user-selected place photo into persistent app-internal storage
     * so Saver Spot photos never expire after app restarts.
     */
    suspend fun saveSpotPhoto(context: Context, uri: Uri, maxLongestEdge: Int = 1080): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

                val rawW = bounds.outWidth
                val rawH = bounds.outHeight
                if (rawW <= 0 || rawH <= 0) return@runCatching null

                var sampleSize = 1
                while (max(rawW / sampleSize, rawH / sampleSize) > maxLongestEdge * 2) {
                    sampleSize *= 2
                }

                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = resolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, decodeOpts)
                } ?: return@runCatching null

                val rotationDegrees = resolver.openInputStream(uri)?.use { stream ->
                    val exif = ExifInterface(stream)
                    when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                        else -> 0f
                    }
                } ?: 0f

                val rotated = if (rotationDegrees != 0f) {
                    val m = Matrix().apply { postRotate(rotationDegrees) }
                    Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, m, true).also {
                        if (it != decoded) decoded.recycle()
                    }
                } else decoded

                val longest = max(rotated.width, rotated.height)
                val finalBitmap = if (longest > maxLongestEdge) {
                    val scale = maxLongestEdge.toFloat() / longest.toFloat()
                    val targetW = max(1, (rotated.width * scale).roundToInt())
                    val targetH = max(1, (rotated.height * scale).roundToInt())
                    Bitmap.createScaledBitmap(rotated, targetW, targetH, true).also {
                        if (it != rotated) rotated.recycle()
                    }
                } else rotated

                val dir = File(context.filesDir, "spot_photos").apply { mkdirs() }
                val outFile = File(dir, "spot_${UUID.randomUUID()}.jpg")
                FileOutputStream(outFile).use { fos ->
                    finalBitmap.compress(Bitmap.CompressFormat.JPEG, 84, fos)
                }
                finalBitmap.recycle()
                outFile.absolutePath
            }.getOrNull()
        }
}
