package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream
import kotlin.math.max

object ImageBase64Helper {
    private const val MAX_DIMENSION_PX = 256
    private const val MAX_BASE64_LENGTH = 140_000

    /**
     * Reads an image URI from the zero-permission Android Photo Picker, downscales it,
     * and compresses it into a compact Base64 string safe for Firestore document storage.
     */
    fun encodeUriToBase64(context: Context, uri: Uri): Result<String> = runCatching {
        val resolver = context.contentResolver
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        } ?: error("ইমেজ পড়া যায়নি।")

        val maxSide = max(boundsOptions.outWidth, boundsOptions.outHeight)
        var sampleSize = 1
        while (maxSide / sampleSize > MAX_DIMENSION_PX * 2) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val rawBitmap = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: error("ইমেজ ডিকোড করা যায়নি।")

        val scaledBitmap = scaleDownIfNeeded(rawBitmap, MAX_DIMENSION_PX)
        val output = ByteArrayOutputStream()
        var quality = 82
        var encoded: String
        do {
            output.reset()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
            encoded = Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
            quality -= 12
        } while (encoded.length > MAX_BASE64_LENGTH && quality >= 30)

        if (scaledBitmap !== rawBitmap) scaledBitmap.recycle()
        rawBitmap.recycle()

        if (encoded.length > MAX_BASE64_LENGTH) {
            error("লোগো ফাইলটি অনেক বড়, অনুগ্রহ করে ছোট ইমেজ নির্বাচন করুন।")
        }
        encoded
    }

    fun decodeBase64ToImageBitmap(base64: String?): ImageBitmap? {
        if (base64.isNullOrBlank()) return null
        return try {
            val clean = base64.substringAfter("base64,", base64)
            val bytes = Base64.decode(clean, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val longest = max(width, height)
        if (longest <= maxDim) return bitmap
        val scale = maxDim.toFloat() / longest.toFloat()
        val targetW = (width * scale).toInt().coerceAtLeast(1)
        val targetH = (height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }
}
