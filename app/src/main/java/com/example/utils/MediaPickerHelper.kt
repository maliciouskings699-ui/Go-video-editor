package com.example.utils

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class VideoImportMetadata(
    val title: String,
    val uriString: String,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val rotation: Int,
    val fps: Int,
    val bitrateBps: Long,
    val resolutionLabel: String,
    val aspectRatio: String,
    val thumbnailPath: String?
)

object MediaPickerHelper {

    fun queryVideoMetadata(context: Context, uri: Uri): VideoImportMetadata {
        var fileName = "Video_${System.currentTimeMillis()}"

        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        fileName = cursor.getString(nameIndex) ?: fileName
                    }
                }
            }
        } catch (_: Exception) {
        }

        var durationMs = 10000L
        var rawWidth = 3840
        var rawHeight = 2160
        var rotation = 0
        var fps = 60
        var bitrateBps = 0L
        var thumbPath: String? = null

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val durStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            if (!durStr.isNullOrEmpty()) {
                durationMs = durStr.toLongOrNull()?.coerceAtLeast(1000L) ?: 10000L
            }

            val wStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
            val hStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
            if (!wStr.isNullOrEmpty() && !hStr.isNullOrEmpty()) {
                rawWidth = wStr.toIntOrNull() ?: 3840
                rawHeight = hStr.toIntOrNull() ?: 2160
            }

            val rotStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)
            rotation = rotStr?.toIntOrNull() ?: 0

            val fpsStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_CAPTURE_FRAMERATE)
            if (!fpsStr.isNullOrEmpty()) {
                fps = fpsStr.toFloatOrNull()?.roundToInt()?.coerceIn(24, 240) ?: 60
            }

            val brStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)
            if (!brStr.isNullOrEmpty()) {
                bitrateBps = brStr.toLongOrNull() ?: 0L
            }

            // High-quality frame thumbnail (JPEG 95, native orientation, no heavy downscaling)
            val frameBitmap = retriever.getFrameAtTime(500_000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.getFrameAtTime()
            if (frameBitmap != null) {
                val thumbFile = File(context.cacheDir, "thumb_${System.currentTimeMillis()}.jpg")
                FileOutputStream(thumbFile).use { out ->
                    frameBitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
                }
                thumbPath = thumbFile.absolutePath
            }
        } catch (_: Exception) {
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }

        val isRotated = rotation == 90 || rotation == 270
        val displayWidth = if (isRotated) rawHeight else rawWidth
        val displayHeight = if (isRotated) rawWidth else rawHeight
        val longEdge = max(displayWidth, displayHeight)
        val shortEdge = min(displayWidth, displayHeight)

        val resolutionLabel = when {
            longEdge >= 7000 || shortEdge >= 4000 -> "8K"
            longEdge >= 3600 || shortEdge >= 2000 -> "4K"
            longEdge >= 2400 || shortEdge >= 1350 -> "1440p"
            longEdge >= 1700 || shortEdge >= 1000 -> "1080p"
            else -> "720p"
        }

        val ratio = when {
            displayWidth == displayHeight -> "1:1"
            displayWidth > displayHeight -> "16:9"
            else -> "9:16"
        }

        return VideoImportMetadata(
            title = fileName,
            uriString = uri.toString(),
            durationMs = durationMs,
            width = displayWidth,
            height = displayHeight,
            rotation = rotation,
            fps = fps,
            bitrateBps = bitrateBps,
            resolutionLabel = resolutionLabel,
            aspectRatio = ratio,
            thumbnailPath = thumbPath
        )
    }

    fun getSampleStockVideos(): List<Pair<String, String>> {
        return listOf(
            "Sunset Horizon Reel" to "9:16",
            "Urban Drift Cinema" to "16:9",
            "Soft Evening Walk" to "9:16",
            "Morning Coffee Vlog" to "1:1"
        )
    }
}
