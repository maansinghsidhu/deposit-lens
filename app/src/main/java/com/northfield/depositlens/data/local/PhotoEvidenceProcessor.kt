package com.northfield.depositlens.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import com.northfield.depositlens.domain.CsvSanitizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class ProcessedPhotoEvidence(
    val filePath: String,
    val sha256Hash: String,
    val timestampLabel: String,
)

class PhotoEvidenceProcessor(private val context: Context) {

    private val evidenceDir: File
        get() = File(context.filesDir, "evidence").apply { mkdirs() }

    suspend fun ingestImageUri(uri: Uri, slotLabel: String): Result<ProcessedPhotoEvidence> =
        withContext(Dispatchers.IO) {
            runCatching {
                val rawBytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.readBytes()
                } ?: error("Unable to open image stream")

                require(CsvSanitizer.validateImportBytes(rawBytes)) {
                    "Image exceeds 15 MB limit or is empty"
                }

                val sha256 = computeSha256(rawBytes)
                val exifDate = extractExifTimestamp(rawBytes)
                val timestamp = exifDate ?: currentTimestampLabel()

                val decoded = decodeSampledBitmap(rawBytes, maxDimension = 1600)
                    ?: error("Unsupported image format")
                val stamped = stampWatermark(decoded, slotLabel, timestamp, sha256)
                if (stamped !== decoded) {
                    decoded.recycle()
                }

                val outFile = File(evidenceDir, "ev_${UUID.randomUUID()}.jpg")
                FileOutputStream(outFile).use { fos ->
                    stamped.compress(Bitmap.CompressFormat.JPEG, 88, fos)
                }
                stamped.recycle()

                ProcessedPhotoEvidence(
                    filePath = outFile.absolutePath,
                    sha256Hash = sha256,
                    timestampLabel = timestamp,
                )
            }
        }

    fun computeSha256(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun createCameraTargetFile(): File {
        val cacheDir = File(context.cacheDir, "camera").apply { mkdirs() }
        return File(cacheDir, "cap_${System.currentTimeMillis()}.jpg")
    }

    private fun extractExifTimestamp(bytes: ByteArray): String? = runCatching {
        val exif = ExifInterface(ByteArrayInputStream(bytes))
        exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
            ?: exif.getAttribute(ExifInterface.TAG_DATETIME)
    }.getOrNull()?.takeIf { it.isNotBlank() }

    private fun currentTimestampLabel(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())

    private fun decodeSampledBitmap(bytes: ByteArray, maxDimension: Int): Bitmap? {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, boundsOpts)
        if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null

        var inSampleSize = 1
        val maxSide = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
        while (maxSide / inSampleSize > maxDimension) {
            inSampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
            inMutable = true
        }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
    }

    private fun stampWatermark(
        source: Bitmap,
        slotLabel: String,
        timestamp: String,
        sha256: String,
    ): Bitmap {
        val target = if (source.isMutable) {
            source
        } else {
            source.copy(Bitmap.Config.ARGB_8888, true)
        }
        val canvas = Canvas(target)
        val bannerHeight = (target.height * 0.09f).coerceIn(44f, 92f)
        val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(190, 20, 19, 17)
            style = Paint.Style.FILL
        }
        canvas.drawRect(
            0f,
            target.height - bannerHeight,
            target.width.toFloat(),
            target.height.toFloat(),
            bannerPaint,
        )
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(250, 247, 242)
            textSize = (bannerHeight * 0.42f).coerceIn(16f, 34f)
            typeface = android.graphics.Typeface.MONOSPACE
        }
        val label = "$slotLabel · $timestamp · #${sha256.take(10)}"
        canvas.drawText(label, 18f, target.height - (bannerHeight * 0.34f), textPaint)
        return target
    }
}
