package com.example.engine

import android.content.ContentValues
import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import com.example.data.VideoEditorRepository
import com.example.data.model.ClipEntity
import com.example.data.model.ExportRecordEntity
import com.example.data.model.ProjectEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.nio.ByteBuffer
import kotlin.math.max
import kotlin.math.min

private const val TAG = "VideoEngine"

data class SpeedPreset(val name: String, val speed: Float, val isCurve: Boolean = false)

val SPEED_PRESETS = listOf(
    SpeedPreset("0.25x", 0.25f),
    SpeedPreset("0.5x", 0.5f),
    SpeedPreset("1.0x", 1.0f),
    SpeedPreset("1.5x", 1.5f),
    SpeedPreset("2.0x", 2.0f),
    SpeedPreset("4.0x", 4.0f),
    SpeedPreset("Montage", 1.8f, true),
    SpeedPreset("Dreamy Slow", 0.35f, true)
)

val FILTER_PRESETS = listOf(
    "Normal" to "Clean natural footage with balanced tones",
    "Strawberry Milk" to "Soft matte rosy warmth with dreamy highlights",
    "Matcha Film" to "Gentle sage-green analog tint for cozy outdoor clips",
    "Peach Mist" to "Velvety sunlit peach haze with mellow contrast",
    "Lavender Haze" to "Muted lilac dusk tone with pastel depth",
    "Warm Cream" to "Soft oat-milk warmth for coffee & daily vlogs",
    "Soft Noir" to "Matte charcoal monochrome with gentle shadows"
)

val TRANSITION_PRESETS = listOf(
    "None",
    "Crossfade",
    "Soft Blur",
    "Cream Flash",
    "Gentle Zoom",
    "Slide Left"
)

data class TimelinePlaybackState(
    val playheadMs: Long = 0L,
    val isPlaying: Boolean = false,
    val totalDurationMs: Long = 12000L,
    val selectedClipId: Long? = null,
    val selectedTrackIndex: Int = 0,
    val zoomFactor: Float = 1.0f,
    val activeFilter: String = "Normal",
    val activeCropRatio: String = "9:16",
    val isDuckingEnabled: Boolean = true,
    val masterVolume: Float = 1.0f,
    val bgmVolume: Float = 0.8f,
    val voiceoverVolume: Float = 1.2f
)

data class RenderProgress(
    val isRendering: Boolean = false,
    val progressPercent: Int = 0,
    val currentFrame: Int = 0,
    val totalFrames: Int = 0,
    val currentStage: String = "",
    val outputFilePath: String? = null,
    val isSavedToGallery: Boolean = false,
    val isComplete: Boolean = false,
    val errorMessage: String? = null
)

class VideoEngine(
    private val context: Context,
    private val repository: VideoEditorRepository,
    private val scope: CoroutineScope
) {

    private val _playbackState = MutableStateFlow(TimelinePlaybackState())
    val playbackState: StateFlow<TimelinePlaybackState> = _playbackState.asStateFlow()

    private val _renderProgress = MutableStateFlow(RenderProgress())
    val renderProgress: StateFlow<RenderProgress> = _renderProgress.asStateFlow()

    private var playbackJob: Job? = null

    fun play() {
        if (_playbackState.value.isPlaying) return
        _playbackState.value = _playbackState.value.copy(isPlaying = true)

        playbackJob?.cancel()
        playbackJob = scope.launch(Dispatchers.Default) {
            val stepMs = 50L
            while (isActive && _playbackState.value.isPlaying) {
                delay(stepMs)
                val current = _playbackState.value.playheadMs
                val total = _playbackState.value.totalDurationMs.coerceAtLeast(1000L)
                val next = current + stepMs
                if (next >= total) {
                    _playbackState.value = _playbackState.value.copy(
                        playheadMs = 0L,
                        isPlaying = false
                    )
                    break
                } else {
                    _playbackState.value = _playbackState.value.copy(playheadMs = next)
                }
            }
        }
    }

    fun pause() {
        _playbackState.value = _playbackState.value.copy(isPlaying = false)
        playbackJob?.cancel()
    }

    fun togglePlayPause() {
        if (_playbackState.value.isPlaying) pause() else play()
    }

    fun seekTo(timeMs: Long) {
        val total = _playbackState.value.totalDurationMs.coerceAtLeast(1000L)
        val clamped = max(0L, min(timeMs, total))
        _playbackState.value = _playbackState.value.copy(playheadMs = clamped)
    }

    fun setTotalDuration(durationMs: Long) {
        val safeDuration = durationMs.coerceAtLeast(1000L)
        val clampedPlayhead = _playbackState.value.playheadMs.coerceAtMost(safeDuration)
        _playbackState.value = _playbackState.value.copy(
            totalDurationMs = safeDuration,
            playheadMs = clampedPlayhead
        )
    }

    fun setActiveFilter(filterName: String) {
        _playbackState.value = _playbackState.value.copy(activeFilter = filterName)
    }

    fun selectClip(clipId: Long?, clipFilter: String? = null) {
        _playbackState.value = _playbackState.value.copy(
            selectedClipId = clipId,
            activeFilter = clipFilter ?: _playbackState.value.activeFilter
        )
    }

    fun setZoom(factor: Float) {
        val clamped = max(0.5f, min(factor, 4.0f))
        _playbackState.value = _playbackState.value.copy(zoomFactor = clamped)
    }

    fun setMasterVolume(vol: Float) {
        _playbackState.value = _playbackState.value.copy(masterVolume = vol)
    }

    fun setBgmVolume(vol: Float) {
        _playbackState.value = _playbackState.value.copy(bgmVolume = vol)
    }

    fun setDucking(enabled: Boolean) {
        _playbackState.value = _playbackState.value.copy(isDuckingEnabled = enabled)
    }

    fun setAspectRatio(ratio: String) {
        _playbackState.value = _playbackState.value.copy(activeCropRatio = ratio)
    }

    suspend fun splitClipAtPlayhead(clip: ClipEntity, playheadMs: Long) {
        val relativeSplit = playheadMs - clip.startOffsetMs
        if (relativeSplit <= 500L || relativeSplit >= clip.durationMs - 500L) {
            return
        }

        val firstPartDuration = relativeSplit
        val secondPartDuration = clip.durationMs - relativeSplit

        val updatedFirst = clip.copy(
            durationMs = firstPartDuration,
            sourceOutMs = clip.sourceInMs + firstPartDuration
        )
        repository.updateClip(updatedFirst)

        val newSecondClip = ClipEntity(
            trackId = clip.trackId,
            projectId = clip.projectId,
            name = "${clip.name} (2)",
            uri = clip.uri,
            startOffsetMs = clip.startOffsetMs + firstPartDuration,
            durationMs = secondPartDuration,
            sourceInMs = clip.sourceInMs + firstPartDuration,
            sourceOutMs = clip.sourceOutMs,
            speed = clip.speed,
            volume = clip.volume,
            filterName = clip.filterName,
            transitionType = "None",
            textContent = clip.textContent,
            textColor = clip.textColor,
            cropRatio = clip.cropRatio
        )
        repository.insertClip(newSecondClip)
    }

    suspend fun trimClip(clip: ClipEntity, newInMs: Long, newOutMs: Long) {
        val safeIn = max(0L, newInMs)
        val duration = max(500L, newOutMs - safeIn)
        val updated = clip.copy(
            sourceInMs = safeIn,
            sourceOutMs = safeIn + duration,
            durationMs = duration
        )
        repository.updateClip(updated)
    }

    suspend fun updateClipText(clip: ClipEntity, text: String, colorHex: String) {
        val updated = clip.copy(
            name = text.take(18).ifBlank { "Caption" },
            textContent = text,
            textColor = colorHex
        )
        repository.updateClip(updated)
    }

    suspend fun deleteClip(clipId: Long) {
        repository.deleteClip(clipId)
        if (_playbackState.value.selectedClipId == clipId) {
            _playbackState.value = _playbackState.value.copy(selectedClipId = null)
        }
    }

    suspend fun setClipSpeed(clip: ClipEntity, speed: Float) {
        repository.updateClip(clip.copy(speed = speed))
    }

    suspend fun setClipFilter(clip: ClipEntity, filterName: String) {
        repository.updateClip(clip.copy(filterName = filterName))
        _playbackState.value = _playbackState.value.copy(activeFilter = filterName)
    }

    suspend fun setClipTransition(clip: ClipEntity, transition: String) {
        repository.updateClip(clip.copy(transitionType = transition))
    }

    suspend fun duplicateClip(clip: ClipEntity) {
        val duplicated = clip.copy(
            id = 0,
            name = "${clip.name} Copy",
            startOffsetMs = clip.startOffsetMs + clip.durationMs + 200L
        )
        repository.insertClip(duplicated)
    }

    /**
     * Exports a real trimmed MP4 using Android MediaExtractor + MediaMuxer when the project
     * contains an imported video URI, saving it into Movies/Go on API 29+ (Gallery).
     * Falls back cleanly with a transparent message if no imported clip exists.
     */
    fun startOfflineExport(
        project: ProjectEntity,
        primaryVideoClip: ClipEntity?,
        resolution: String = "4K",
        fps: Int = 60,
        includeWatermark: Boolean = false,
        onComplete: (ExportRecordEntity) -> Unit
    ) {
        if (_renderProgress.value.isRendering) return

        val totalFrames = ((project.durationMs / 1000f) * fps).toInt().coerceAtLeast(1)

        _renderProgress.value = RenderProgress(
            isRendering = true,
            progressPercent = 2,
            currentFrame = 0,
            totalFrames = totalFrames,
            currentStage = "Preparing your video...",
            isComplete = false
        )

        scope.launch(Dispatchers.IO) {
            val sanitizedTitle = project.title
                .replace(Regex("[^A-Za-z0-9_-]"), "_")
                .take(36)
                .ifBlank { "Go_Edit" }
            val fileName = "Go_${sanitizedTitle}_${System.currentTimeMillis()}.mp4"

            val sourceUri = primaryVideoClip?.uri?.takeIf { it.isNotBlank() }?.let {
                try {
                    Uri.parse(it)
                } catch (_: Exception) {
                    null
                }
            }

            var exportedPath: String? = null
            var exportedSizeBytes = 0L
            var savedToGallery = false

            if (sourceUri != null) {
                try {
                    val tempOut = File(context.cacheDir, fileName)
                    val startUs = (primaryVideoClip?.sourceInMs ?: 0L).coerceAtLeast(0L) * 1000L
                    val rawOutMs = primaryVideoClip?.sourceOutMs ?: project.durationMs
                    val endUs = (if (rawOutMs > 0L) rawOutMs else project.durationMs) * 1000L

                    val remuxOk = remuxTrimmedMp4(
                        sourceUri = sourceUri,
                        outputFile = tempOut,
                        startTimeUs = startUs,
                        endTimeUs = endUs,
                        totalFrames = totalFrames
                    )

                    if (remuxOk && tempOut.exists() && tempOut.length() > 0L) {
                        val galleryUri = saveMp4ToGalleryIfSupported(tempOut, fileName)
                        if (galleryUri != null) {
                            exportedPath = galleryUri.toString()
                            savedToGallery = true
                        } else {
                            val localDir = File(context.filesDir, "exports").apply { mkdirs() }
                            val localDest = File(localDir, fileName)
                            tempOut.copyTo(localDest, overwrite = true)
                            exportedPath = localDest.absolutePath
                        }
                        exportedSizeBytes = tempOut.length()
                        tempOut.delete()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Real MP4 export failed", e)
                    _renderProgress.value = RenderProgress(
                        isRendering = false,
                        isComplete = false,
                        errorMessage = "Could not export this video format. Try choosing another MP4 clip."
                    )
                    return@launch
                }
            } else {
                // Demo / blank draft with no real gallery clip yet: fail transparently with guidance
                delay(250)
                _renderProgress.value = RenderProgress(
                    isRendering = false,
                    isComplete = false,
                    errorMessage = "Import a real video from your gallery first to export a playable MP4."
                )
                return@launch
            }

            if (exportedPath == null) {
                _renderProgress.value = RenderProgress(
                    isRendering = false,
                    isComplete = false,
                    errorMessage = "Export did not produce a valid MP4 file."
                )
                return@launch
            }

            val record = ExportRecordEntity(
                projectId = project.id,
                projectTitle = project.title,
                filePath = exportedPath,
                resolution = resolution,
                fps = fps,
                fileSizeBytes = exportedSizeBytes,
                durationMs = primaryVideoClip.durationMs.coerceAtLeast(1000L),
                exportedAt = System.currentTimeMillis()
            )
            val recordId = repository.insertExportRecord(record)

            _renderProgress.value = RenderProgress(
                isRendering = false,
                progressPercent = 100,
                currentFrame = totalFrames,
                totalFrames = totalFrames,
                currentStage = if (savedToGallery) "Saved to Movies/Go!" else "Saved in Go exports!",
                outputFilePath = exportedPath,
                isSavedToGallery = savedToGallery,
                isComplete = true
            )

            onComplete(record.copy(id = recordId))
        }
    }

    private fun remuxTrimmedMp4(
        sourceUri: Uri,
        outputFile: File,
        startTimeUs: Long,
        endTimeUs: Long,
        totalFrames: Int
    ): Boolean {
        val extractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        return try {
            extractor.setDataSource(context, sourceUri, null)
            val trackCount = extractor.trackCount
            if (trackCount <= 0) return false

            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            // Preserve original camera/video rotation metadata for lossless orientation.
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, sourceUri)
                val rotation = retriever
                    .extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)
                    ?.toIntOrNull() ?: 0
                if (rotation != 0) {
                    muxer.setOrientationHint(rotation)
                }
            } catch (_: Exception) {
            } finally {
                try {
                    retriever.release()
                } catch (_: Exception) {
                }
            }

            val indexMap = HashMap<Int, Int>(trackCount)
            // Reserve a large buffer (4 MB min, up to 16 MB) so high-bitrate 4K/8K keyframes never truncate.
            var maxBufferSize = 4 * 1024 * 1024

            for (i in 0 until trackCount) {
                val format = extractor.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("video/") || mime.startsWith("audio/")) {
                    extractor.selectTrack(i)
                    val dstIndex = muxer.addTrack(format)
                    indexMap[i] = dstIndex
                    if (format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                        val size = format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE)
                        if (size > maxBufferSize) {
                            maxBufferSize = size.coerceAtMost(16 * 1024 * 1024)
                        }
                    }
                }
            }

            if (indexMap.isEmpty()) return false

            muxer.start()
            if (startTimeUs > 0L) {
                extractor.seekTo(startTimeUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
            }

            val buffer = ByteBuffer.allocate(maxBufferSize)
            val bufferInfo = MediaCodec.BufferInfo()
            val spanUs = (endTimeUs - startTimeUs).coerceAtLeast(1_000_000L)

            _renderProgress.value = _renderProgress.value.copy(
                currentStage = "Lossless pass-through (zero quality loss)...",
                progressPercent = 12
            )

            while (true) {
                val sampleSize = extractor.readSampleData(buffer, 0)
                if (sampleSize < 0) break

                val sampleTimeUs = extractor.sampleTime
                if (endTimeUs > startTimeUs && sampleTimeUs > endTimeUs) break

                val srcTrack = extractor.sampleTrackIndex
                val dstTrack = indexMap[srcTrack]
                if (dstTrack != null && sampleTimeUs >= startTimeUs) {
                    bufferInfo.offset = 0
                    bufferInfo.size = sampleSize
                    bufferInfo.presentationTimeUs = (sampleTimeUs - startTimeUs).coerceAtLeast(0L)
                    bufferInfo.flags = if ((extractor.sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0) {
                        MediaCodec.BUFFER_FLAG_SYNC_FRAME
                    } else {
                        0
                    }
                    muxer.writeSampleData(dstTrack, buffer, bufferInfo)

                    val pct = (((sampleTimeUs - startTimeUs).toFloat() / spanUs.toFloat()) * 82f + 12f)
                        .toInt()
                        .coerceIn(12, 94)
                    val frame = (totalFrames * (pct / 100f)).toInt().coerceAtMost(totalFrames)
                    if (pct != _renderProgress.value.progressPercent) {
                        _renderProgress.value = _renderProgress.value.copy(
                            progressPercent = pct,
                            currentFrame = frame
                        )
                    }
                }
                extractor.advance()
            }

            _renderProgress.value = _renderProgress.value.copy(
                currentStage = "Saving to Gallery...",
                progressPercent = 96
            )
            muxer.stop()
            true
        } finally {
            try {
                muxer?.release()
            } catch (_: Exception) {
            }
            try {
                extractor.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun saveMp4ToGalleryIfSupported(tempFile: File, displayName: String): Uri? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/Go")
            put(MediaStore.Video.Media.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values) ?: return null
        return try {
            resolver.openOutputStream(uri)?.use { out ->
                tempFile.inputStream().use { input -> input.copyTo(out) }
            }
            values.clear()
            values.put(MediaStore.Video.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            uri
        } catch (e: Exception) {
            Log.e(TAG, "Failed writing MP4 to MediaStore", e)
            resolver.delete(uri, null, null)
            null
        }
    }

    fun dismissRenderModal() {
        _renderProgress.value = RenderProgress(isRendering = false, isComplete = false)
    }
}
