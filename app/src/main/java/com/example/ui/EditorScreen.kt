package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FilterVintage
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Transform
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.billing.BillingState
import com.example.data.model.ClipEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.TrackEntity
import com.example.engine.FILTER_PRESETS
import com.example.engine.SPEED_PRESETS
import com.example.engine.TRANSITION_PRESETS
import com.example.engine.TimelinePlaybackState
import com.example.engine.VideoEngine
import com.example.ui.components.RealVideoCanvas
import com.example.ui.theme.CloudyDarkBg
import com.example.ui.theme.CloudyDarkSurface
import com.example.ui.theme.CloudySurfaceBorder
import com.example.ui.theme.CloudySurfaceVariant
import com.example.ui.theme.CloudyTextPrimary
import com.example.ui.theme.CloudyTextSecondary
import com.example.ui.theme.GeminiBlueContainer
import com.example.ui.theme.GeminiBlueDark
import com.example.ui.theme.GeminiBlueLight
import com.example.ui.theme.GeminiBluePrimary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.TrackAudioColor
import com.example.ui.theme.TrackEffectColor
import com.example.ui.theme.TrackOverlayColor
import com.example.ui.theme.TrackTextColor
import com.example.ui.theme.TrackVideoColor
import kotlinx.coroutines.launch

enum class ActiveEditorTool {
    NONE, SPLIT, TRIM, SPEED, AUDIO, CROP, FILTER, TRANSITION, TEXT
}

@Composable
fun EditorScreen(
    project: ProjectEntity,
    tracks: List<TrackEntity>,
    clips: List<ClipEntity>,
    videoEngine: VideoEngine,
    playbackState: TimelinePlaybackState,
    billingState: BillingState,
    onBackClick: () -> Unit,
    onOpenExportDialog: () -> Unit,
    onImportVideoClick: () -> Unit,
    onOpenAiChat: () -> Unit = {},
    onAddTextClip: (text: String, colorHex: String) -> Unit = { _, _ -> }
) {
    val scope = rememberCoroutineScope()
    var activeTool by remember { mutableStateOf(ActiveEditorTool.NONE) }
    val selectedClip = clips.find { it.id == playbackState.selectedClipId }

    val videoClips = clips.filter { it.trackId == tracks.find { t -> t.trackType == "VIDEO" }?.id }
    val activeVideoClip = videoClips.find {
        playbackState.playheadMs in it.startOffsetMs..(it.startOffsetMs + it.durationMs)
    } ?: videoClips.firstOrNull() ?: selectedClip

    val textClips = clips.filter { it.trackId == tracks.find { t -> t.trackType == "TEXT" }?.id }
    val currentTextClip = textClips.find {
        playbackState.playheadMs in it.startOffsetMs..(it.startOffsetMs + it.durationMs)
    }

    val previewAspectRatio = when (playbackState.activeCropRatio) {
        "16:9" -> 16f / 9f
        "1:1" -> 1f
        "4:5" -> 4f / 5f
        "21:9" -> 21f / 9f
        else -> 9f / 16f
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CloudyDarkBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("editor_screen_root")
    ) {
        // --- 1. Cute Matte Top Bar ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("editor_back_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CloudyDarkSurface)
                            .border(1.dp, CloudySurfaceBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = CloudyTextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Column {
                    Text(
                        text = project.title,
                        fontWeight = FontWeight.Bold,
                        color = CloudyTextPrimary,
                        fontSize = 15.sp,
                        maxLines = 1
                    )
                    Text(
                        text = "${playbackState.activeCropRatio} • ${project.resolution} ${project.fps} FPS • Lossless",
                        color = CloudyTextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenAiChat,
                    modifier = Modifier.testTag("editor_ai_chat_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GeminiBlueContainer)
                            .border(1.dp, CloudySurfaceBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Ask Gemini Helper",
                            tint = GeminiBlueDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                Button(
                    onClick = onOpenExportDialog,
                    colors = ButtonDefaults.buttonColors(containerColor = GeminiBluePrimary),
                    shape = RoundedCornerShape(50),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("open_export_modal_btn")
                ) {
                    Icon(Icons.Rounded.IosShare, contentDescription = null, tint = CloudyTextPrimary, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(text = "Save", color = CloudyTextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // --- 2. Video Preview Frame ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            RealVideoCanvas(
                uriString = activeVideoClip?.uri ?: "",
                clipName = activeVideoClip?.name ?: "No video yet",
                isPlaying = playbackState.isPlaying,
                playheadMs = (playbackState.playheadMs - (activeVideoClip?.startOffsetMs ?: 0L)).coerceAtLeast(0L),
                speed = activeVideoClip?.speed ?: 1.0f,
                volume = playbackState.masterVolume * (activeVideoClip?.volume ?: 1.0f),
                aspectRatioValue = previewAspectRatio,
                activeFilter = activeVideoClip?.filterName ?: playbackState.activeFilter,
                isWatermarkRemoved = billingState.isWatermarkRemoved,
                captionText = currentTextClip?.textContent,
                captionColorHex = currentTextClip?.textColor ?: "#FFFBF8",
                onVideoLoaded = { dur ->
                    if (activeVideoClip != null && activeVideoClip.durationMs <= 1000L) {
                        videoEngine.setTotalDuration(dur)
                    }
                },
                onImportClick = onImportVideoClick
            )
        }

        // --- 3. Cozy Transport Bar ---
        HorizontalDivider(thickness = 1.dp, color = CloudySurfaceBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CloudyDarkSurface)
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val currentSec = playbackState.playheadMs / 1000f
            val totalSec = playbackState.totalDurationMs / 1000f
            Text(
                text = String.format("%02d:%04.1f / %02d:%04.1f", (currentSec / 60).toInt(), currentSec % 60, (totalSec / 60).toInt(), totalSec % 60),
                fontSize = 11.sp,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Medium,
                color = CloudyTextSecondary
            )

            IconButton(
                onClick = { videoEngine.togglePlayPause() },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("play_pause_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(GeminiBluePrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                        tint = CloudyTextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { videoEngine.setZoom(playbackState.zoomFactor - 0.25f) }) {
                    Icon(Icons.Rounded.ZoomOut, contentDescription = "Zoom Out", tint = CloudyTextSecondary, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = "${(playbackState.zoomFactor * 100).toInt()}%",
                    fontSize = 10.sp,
                    fontFamily = JetBrainsMono,
                    color = CloudyTextSecondary
                )
                IconButton(onClick = { videoEngine.setZoom(playbackState.zoomFactor + 0.25f) }) {
                    Icon(Icons.Rounded.ZoomIn, contentDescription = "Zoom In", tint = CloudyTextSecondary, modifier = Modifier.size(18.dp))
                }
            }
        }

        // --- 4. Interactive Matte Pastel Multi-Track Timeline ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
                .background(CloudyDarkBg)
                .border(width = 1.dp, color = CloudySurfaceBorder)
                .testTag("multi_track_timeline")
        ) {
            val horizontalScrollState = rememberScrollState()
            val density = LocalDensity.current
            val msToDp = 0.05f * playbackState.zoomFactor
            val timelineWidthDp = (playbackState.totalDurationMs * msToDp).dp.coerceAtLeast(400.dp)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(horizontalScrollState)
                    .width(timelineWidthDp)
                    .padding(vertical = 4.dp)
                    .pointerInput(msToDp) {
                        detectTapGestures { offset ->
                            val tappedDp = with(density) { offset.x.toDp().value }
                            val seekMs = (tappedDp / msToDp).toLong()
                            videoEngine.seekTo(seekMs)
                        }
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                ) {
                    var sec = 0
                    while (sec * 1000L <= playbackState.totalDurationMs + 2000L) {
                        Box(modifier = Modifier.width((1000L * msToDp).dp)) {
                            Text(
                                text = "${sec}s",
                                fontSize = 9.sp,
                                fontFamily = JetBrainsMono,
                                color = CloudyTextSecondary,
                                modifier = Modifier.padding(start = 3.dp)
                            )
                        }
                        sec += 2
                    }
                }

                tracks.forEach { track ->
                    TrackRow(
                        track = track,
                        clips = clips.filter { it.trackId == track.id },
                        msToDp = msToDp,
                        selectedClipId = playbackState.selectedClipId,
                        onClipSelect = { clip ->
                            videoEngine.selectClip(clip.id, clip.filterName)
                        }
                    )
                }
            }

            // Soft berry playhead marker (accounts for scroll in px converted cleanly to dp)
            val scrollDp = with(density) { horizontalScrollState.value.toDp() }
            val playheadOffsetDp = (playbackState.playheadMs * msToDp).dp - scrollDp
            Box(
                modifier = Modifier
                    .offset(x = playheadOffsetDp.coerceAtLeast(0.dp))
                    .fillMaxHeight()
                    .width(2.dp)
                    .background(GeminiBlueDark)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .offset(x = (-4).dp, y = 0.dp)
                        .clip(CircleShape)
                        .background(GeminiBlueDark)
                )
            }
        }

        // --- 5. Active Tool Drawer ---
        AnimatedVisibility(visible = activeTool != ActiveEditorTool.NONE) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CloudyDarkSurface)
                    .border(width = 1.dp, color = CloudySurfaceBorder)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                when (activeTool) {
                    ActiveEditorTool.SPEED -> SpeedControlDrawer(selectedClip ?: activeVideoClip, videoEngine)
                    ActiveEditorTool.AUDIO -> AudioMixerDrawer(videoEngine, playbackState)
                    ActiveEditorTool.FILTER -> FilterDrawer(selectedClip ?: activeVideoClip, videoEngine)
                    ActiveEditorTool.CROP -> CropAspectDrawer(videoEngine, playbackState)
                    ActiveEditorTool.TRANSITION -> TransitionDrawer(selectedClip ?: activeVideoClip, videoEngine)
                    ActiveEditorTool.TEXT -> TextOverlayDrawer(
                        selectedTextClip = selectedClip?.takeIf { !it.textContent.isNullOrBlank() || tracks.find { t -> t.id == it.trackId }?.trackType == "TEXT" },
                        videoEngine = videoEngine,
                        onAddTextClip = onAddTextClip
                    )
                    ActiveEditorTool.TRIM -> TrimDrawer(selectedClip ?: activeVideoClip, videoEngine)
                    else -> {}
                }
            }
        }

        // --- 6. Cute Matte Pill Toolbar ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CloudyDarkSurface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EditorToolButton(icon = Icons.Rounded.Add, label = "Add", active = false, onClick = onImportVideoClick)
            EditorToolButton(
                icon = Icons.Rounded.Tune,
                label = "Trim",
                active = activeTool == ActiveEditorTool.TRIM,
                onClick = { activeTool = if (activeTool == ActiveEditorTool.TRIM) ActiveEditorTool.NONE else ActiveEditorTool.TRIM }
            )
            EditorToolButton(
                icon = Icons.Rounded.ContentCut,
                label = "Split",
                active = activeTool == ActiveEditorTool.SPLIT,
                onClick = {
                    val target = selectedClip ?: activeVideoClip
                    if (target != null) {
                        scope.launch { videoEngine.splitClipAtPlayhead(target, playbackState.playheadMs) }
                    }
                }
            )
            EditorToolButton(
                icon = Icons.Rounded.Speed,
                label = "Speed",
                active = activeTool == ActiveEditorTool.SPEED,
                onClick = { activeTool = if (activeTool == ActiveEditorTool.SPEED) ActiveEditorTool.NONE else ActiveEditorTool.SPEED }
            )
            EditorToolButton(
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                label = "Audio",
                active = activeTool == ActiveEditorTool.AUDIO,
                onClick = { activeTool = if (activeTool == ActiveEditorTool.AUDIO) ActiveEditorTool.NONE else ActiveEditorTool.AUDIO }
            )
            EditorToolButton(
                icon = Icons.Rounded.Crop,
                label = "Crop",
                active = activeTool == ActiveEditorTool.CROP,
                onClick = { activeTool = if (activeTool == ActiveEditorTool.CROP) ActiveEditorTool.NONE else ActiveEditorTool.CROP }
            )
            EditorToolButton(
                icon = Icons.Rounded.FilterVintage,
                label = "Filters",
                active = activeTool == ActiveEditorTool.FILTER,
                onClick = { activeTool = if (activeTool == ActiveEditorTool.FILTER) ActiveEditorTool.NONE else ActiveEditorTool.FILTER }
            )
            EditorToolButton(
                icon = Icons.Rounded.Transform,
                label = "Fade",
                active = activeTool == ActiveEditorTool.TRANSITION,
                onClick = { activeTool = if (activeTool == ActiveEditorTool.TRANSITION) ActiveEditorTool.NONE else ActiveEditorTool.TRANSITION }
            )
            EditorToolButton(
                icon = Icons.Rounded.FontDownload,
                label = "Text",
                active = activeTool == ActiveEditorTool.TEXT,
                onClick = { activeTool = if (activeTool == ActiveEditorTool.TEXT) ActiveEditorTool.NONE else ActiveEditorTool.TEXT }
            )
            EditorToolButton(
                icon = Icons.Rounded.ContentCopy,
                label = "Copy",
                active = false,
                onClick = {
                    val target = selectedClip ?: activeVideoClip
                    if (target != null) scope.launch { videoEngine.duplicateClip(target) }
                }
            )
            EditorToolButton(
                icon = Icons.Rounded.DeleteOutline,
                label = "Delete",
                active = false,
                onClick = {
                    if (selectedClip != null) {
                        scope.launch { videoEngine.deleteClip(selectedClip.id) }
                    }
                }
            )
        }
    }
}

@Composable
private fun TrackRow(
    track: TrackEntity,
    clips: List<ClipEntity>,
    msToDp: Float,
    selectedClipId: Long?,
    onClipSelect: (ClipEntity) -> Unit
) {
    val trackBgColor = when (track.trackType) {
        "VIDEO" -> TrackVideoColor
        "OVERLAY" -> TrackOverlayColor
        "AUDIO" -> TrackAudioColor
        "TEXT" -> TrackTextColor
        "EFFECT" -> TrackEffectColor
        else -> TrackVideoColor
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .padding(vertical = 2.dp)
            .background(CloudySurfaceVariant.copy(alpha = 0.65f))
    ) {
        clips.forEach { clip ->
            val clipStartDp = (clip.startOffsetMs * msToDp).dp
            val clipWidthDp = (clip.durationMs * msToDp).dp.coerceAtLeast(38.dp)
            val isSelected = clip.id == selectedClipId

            Box(
                modifier = Modifier
                    .offset(x = clipStartDp)
                    .width(clipWidthDp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .background(trackBgColor.copy(alpha = if (isSelected) 0.95f else 0.72f))
                    .border(
                        width = if (isSelected) 1.5.dp else 0.5.dp,
                        color = if (isSelected) CloudyTextPrimary else trackBgColor,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { onClipSelect(clip) }
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = clip.name,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CloudyTextPrimary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun EditorToolButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (active) GeminiBlueContainer else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) GeminiBlueDark else CloudyTextPrimary,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            color = if (active) GeminiBlueLight else CloudyTextSecondary,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}

@Composable
private fun SpeedControlDrawer(selectedClip: ClipEntity?, videoEngine: VideoEngine) {
    val scope = rememberCoroutineScope()
    var currentSpeed by remember(selectedClip?.id) { mutableFloatStateOf(selectedClip?.speed ?: 1.0f) }

    Column {
        Text(text = "Speed (${currentSpeed}x)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CloudyTextPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SPEED_PRESETS.forEach { preset ->
                val isSelected = currentSpeed == preset.speed
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (isSelected) GeminiBluePrimary else CloudySurfaceVariant)
                        .border(1.dp, if (isSelected) GeminiBluePrimary else CloudySurfaceBorder, RoundedCornerShape(50))
                        .clickable {
                            currentSpeed = preset.speed
                            if (selectedClip != null) scope.launch { videoEngine.setClipSpeed(selectedClip, preset.speed) }
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(text = preset.name, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = CloudyTextPrimary)
                }
            }
        }
    }
}

@Composable
private fun AudioMixerDrawer(videoEngine: VideoEngine, playbackState: TimelinePlaybackState) {
    Column {
        Text(text = "Audio Mix", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CloudyTextPrimary)
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Music", fontSize = 11.sp, color = CloudyTextSecondary, modifier = Modifier.width(60.dp))
            Slider(
                value = playbackState.bgmVolume,
                onValueChange = { videoEngine.setBgmVolume(it) },
                valueRange = 0f..2f,
                colors = SliderDefaults.colors(
                    thumbColor = GeminiBlueDark,
                    activeTrackColor = GeminiBluePrimary,
                    inactiveTrackColor = CloudySurfaceVariant
                ),
                modifier = Modifier.weight(1f)
            )
            Text(text = "${(playbackState.bgmVolume * 100).toInt()}%", fontSize = 10.sp, color = CloudyTextPrimary)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Softly lower music during speech", fontSize = 11.sp, color = CloudyTextSecondary)
            Switch(
                checked = playbackState.isDuckingEnabled,
                onCheckedChange = { videoEngine.setDucking(it) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = CloudyDarkSurface,
                    checkedTrackColor = GeminiBluePrimary,
                    uncheckedThumbColor = CloudyDarkSurface,
                    uncheckedTrackColor = CloudySurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun FilterDrawer(selectedClip: ClipEntity?, videoEngine: VideoEngine) {
    val scope = rememberCoroutineScope()
    Column {
        Text(text = "Matte Film Filters", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CloudyTextPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FILTER_PRESETS.forEach { (filterName, _) ->
                val isSelected = selectedClip?.filterName == filterName
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (isSelected) GeminiBlueContainer else CloudySurfaceVariant)
                        .border(1.dp, if (isSelected) GeminiBluePrimary else CloudySurfaceBorder, RoundedCornerShape(50))
                        .clickable {
                            if (selectedClip != null) {
                                scope.launch { videoEngine.setClipFilter(selectedClip, filterName) }
                            } else {
                                videoEngine.setActiveFilter(filterName)
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = filterName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) GeminiBlueLight else CloudyTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun CropAspectDrawer(videoEngine: VideoEngine, playbackState: TimelinePlaybackState) {
    val ratios = listOf("9:16" to "Reels", "16:9" to "YouTube", "1:1" to "Square", "4:5" to "Post", "21:9" to "Wide")
    Column {
        Text(text = "Canvas Size", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CloudyTextPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ratios.forEach { (ratio, label) ->
                val isSelected = playbackState.activeCropRatio == ratio
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (isSelected) GeminiBluePrimary else CloudySurfaceVariant)
                        .border(1.dp, if (isSelected) GeminiBluePrimary else CloudySurfaceBorder, RoundedCornerShape(50))
                        .clickable { videoEngine.setAspectRatio(ratio) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(text = "$ratio • $label", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = CloudyTextPrimary)
                }
            }
        }
    }
}

@Composable
private fun TransitionDrawer(selectedClip: ClipEntity?, videoEngine: VideoEngine) {
    val scope = rememberCoroutineScope()
    Column {
        Text(text = "Transitions", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CloudyTextPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TRANSITION_PRESETS.forEach { trans ->
                val isSelected = selectedClip?.transitionType == trans
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (isSelected) GeminiBluePrimary else CloudySurfaceVariant)
                        .border(1.dp, if (isSelected) GeminiBluePrimary else CloudySurfaceBorder, RoundedCornerShape(50))
                        .clickable {
                            if (selectedClip != null) scope.launch { videoEngine.setClipTransition(selectedClip, trans) }
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(text = trans, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = CloudyTextPrimary)
                }
            }
        }
    }
}

@Composable
private fun TextOverlayDrawer(
    selectedTextClip: ClipEntity?,
    videoEngine: VideoEngine,
    onAddTextClip: (text: String, colorHex: String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val palette = listOf(
        "#FFFBF8" to Color(0xFFFFFBF8),
        "#3E3033" to Color(0xFF3E3033),
        "#E79AAA" to Color(0xFFE79AAA),
        "#8EC5AE" to Color(0xFF8EC5AE),
        "#E4B465" to Color(0xFFE4B465),
        "#B3A2DC" to Color(0xFFB3A2DC)
    )
    var textDraft by remember(selectedTextClip?.id) {
        mutableStateOf(selectedTextClip?.textContent ?: "")
    }
    var selectedColor by remember(selectedTextClip?.id) {
        mutableStateOf(selectedTextClip?.textColor ?: "#FFFBF8")
    }

    Column {
        Text(
            text = if (selectedTextClip != null) "Edit Cute Caption" else "Add Cute Caption",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = CloudyTextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = textDraft,
                onValueChange = { textDraft = it },
                placeholder = { Text("type your caption...", fontSize = 12.sp) },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CloudyDarkBg,
                    unfocusedContainerColor = CloudyDarkBg,
                    focusedBorderColor = GeminiBluePrimary,
                    unfocusedBorderColor = CloudySurfaceBorder,
                    focusedTextColor = CloudyTextPrimary,
                    unfocusedTextColor = CloudyTextPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("caption_text_input")
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    val trimmed = textDraft.trim()
                    if (trimmed.isNotEmpty()) {
                        if (selectedTextClip != null) {
                            scope.launch { videoEngine.updateClipText(selectedTextClip, trimmed, selectedColor) }
                        } else {
                            onAddTextClip(trimmed, selectedColor)
                            textDraft = ""
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GeminiBluePrimary),
                shape = RoundedCornerShape(50),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("save_caption_btn")
            ) {
                Text(
                    text = if (selectedTextClip != null) "Save" else "Add",
                    color = CloudyTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Color", fontSize = 11.sp, color = CloudyTextSecondary)
            palette.forEach { (hex, color) ->
                val isSelected = selectedColor.equals(hex, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) GeminiBlueDark else CloudySurfaceBorder,
                            shape = CircleShape
                        )
                        .clickable {
                            selectedColor = hex
                            if (selectedTextClip != null && textDraft.isNotBlank()) {
                                scope.launch { videoEngine.updateClipText(selectedTextClip, textDraft.trim(), hex) }
                            }
                        }
                )
            }
        }
    }
}

@Composable
private fun TrimDrawer(selectedClip: ClipEntity?, videoEngine: VideoEngine) {
    val scope = rememberCoroutineScope()
    if (selectedClip == null) {
        Text(
            text = "Tap a clip on the timeline to trim it.",
            fontSize = 12.sp,
            color = CloudyTextSecondary
        )
        return
    }

    val maxSec = maxOf(selectedClip.sourceOutMs, selectedClip.durationMs, 1000L) / 1000f
    var range by remember(selectedClip.id, selectedClip.sourceInMs, selectedClip.sourceOutMs) {
        mutableStateOf((selectedClip.sourceInMs / 1000f)..(selectedClip.sourceOutMs.coerceAtLeast(selectedClip.sourceInMs + 500L) / 1000f))
    }

    LaunchedEffect(selectedClip.id) {
        range = (selectedClip.sourceInMs / 1000f)..(selectedClip.sourceOutMs.coerceAtLeast(selectedClip.sourceInMs + 500L) / 1000f)
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Trim: ${selectedClip.name}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = CloudyTextPrimary,
                maxLines = 1
            )
            Text(
                text = String.format("%.1fs – %.1fs", range.start, range.endInclusive),
                fontSize = 11.sp,
                fontFamily = JetBrainsMono,
                color = GeminiBlueLight
            )
        }
        RangeSlider(
            value = range,
            onValueChange = { updated ->
                if (updated.endInclusive - updated.start >= 0.5f) {
                    range = updated
                }
            },
            valueRange = 0f..maxSec.coerceAtLeast(1f),
            onValueChangeFinished = {
                scope.launch {
                    videoEngine.trimClip(
                        clip = selectedClip,
                        newInMs = (range.start * 1000f).toLong(),
                        newOutMs = (range.endInclusive * 1000f).toLong()
                    )
                }
            },
            colors = SliderDefaults.colors(
                thumbColor = GeminiBlueDark,
                activeTrackColor = GeminiBluePrimary,
                inactiveTrackColor = CloudySurfaceVariant
            ),
            modifier = Modifier.testTag("trim_range_slider")
        )
    }
}
