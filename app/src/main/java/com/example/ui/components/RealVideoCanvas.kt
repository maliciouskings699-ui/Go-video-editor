package com.example.ui.components

import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.Uri
import android.os.Build
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.ui.theme.CloudyDarkSurface
import com.example.ui.theme.CloudySurfaceBorder
import com.example.ui.theme.CloudyTextPrimary
import com.example.ui.theme.CloudyTextSecondary
import com.example.ui.theme.GeminiBlueContainer
import com.example.ui.theme.GeminiBlueDark
import com.example.ui.theme.GeminiBluePrimary
import com.example.ui.theme.VideoFrameMatte
import kotlin.math.abs

@Composable
fun RealVideoCanvas(
    uriString: String,
    clipName: String,
    isPlaying: Boolean,
    playheadMs: Long,
    speed: Float,
    volume: Float,
    aspectRatioValue: Float,
    activeFilter: String,
    isWatermarkRemoved: Boolean,
    captionText: String?,
    captionColorHex: String,
    onVideoLoaded: (durationMs: Long) -> Unit,
    onImportClick: () -> Unit
) {
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var isVideoReady by remember { mutableStateOf(false) }

    LaunchedEffect(isPlaying) {
        val vv = videoViewRef
        if (vv != null && isVideoReady) {
            if (isPlaying && !vv.isPlaying) {
                vv.start()
            } else if (!isPlaying && vv.isPlaying) {
                vv.pause()
            }
        }
    }

    LaunchedEffect(playheadMs) {
        val vv = videoViewRef
        if (vv != null && isVideoReady) {
            val currentPos = vv.currentPosition
            if (abs(currentPos - playheadMs) > 350) {
                vv.seekTo(playheadMs.toInt())
            }
        }
    }

    LaunchedEffect(speed, volume) {
        mediaPlayerRef?.let { mp ->
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    val params = mp.playbackParams
                    params.speed = speed
                    mp.playbackParams = params
                }
                mp.setVolume(volume, volume)
            } catch (_: Exception) {
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.95f)
            .aspectRatio(aspectRatioValue, matchHeightConstraintsFirst = true)
            .clip(RoundedCornerShape(24.dp))
            .background(if (uriString.isNotEmpty()) VideoFrameMatte else CloudyDarkSurface)
            .border(1.5.dp, CloudySurfaceBorder, RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (uriString.isNotEmpty()) {
            AndroidView(
                factory = { context ->
                    VideoView(context).apply {
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        try {
                            setVideoURI(Uri.parse(uriString))
                            setOnPreparedListener { mp ->
                                mediaPlayerRef = mp
                                isVideoReady = true
                                mp.isLooping = true
                                onVideoLoaded(mp.duration.toLong().coerceAtLeast(1000L))
                                try {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                        val params = PlaybackParams()
                                        params.speed = speed
                                        mp.playbackParams = params
                                    }
                                } catch (_: Exception) {
                                }
                                mp.setVolume(volume, volume)
                                if (isPlaying) mp.start()
                            }
                            setOnErrorListener { _, _, _ ->
                                isVideoReady = false
                                true
                            }
                        } catch (_: Exception) {
                            isVideoReady = false
                        }
                        videoViewRef = this
                    }
                },
                update = { vv ->
                    if (vv.tag != uriString) {
                        vv.tag = uriString
                        try {
                            vv.setVideoURI(Uri.parse(uriString))
                            vv.start()
                        } catch (_: Exception) {
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("real_video_view")
            )

            if (activeFilter != "Normal") {
                val (topTint, bottomTint) = when (activeFilter) {
                    "Strawberry Milk" -> Color(0x30E79AAA) to Color(0x22FCEEE6)
                    "Matcha Film" -> Color(0x288EC5AE) to Color(0x20F3EAE4)
                    "Peach Mist" -> Color(0x30ECC08A) to Color(0x22FBE9EE)
                    "Lavender Haze" -> Color(0x30B3A2DC) to Color(0x22E79AAA)
                    "Warm Cream" -> Color(0x26E4B465) to Color(0x1EFAF4F0)
                    "Soft Noir" -> Color(0x55241F20) to Color(0x66241F20)
                    else -> Color.Transparent to Color.Transparent
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                listOf(topTint, bottomTint)
                            )
                        )
                )
            }

            // Change Video Pill
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(CloudyDarkSurface.copy(alpha = 0.92f))
                    .border(1.dp, CloudySurfaceBorder, RoundedCornerShape(50))
                    .clickable { onImportClick() }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .testTag("change_video_btn")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = "Replace Video",
                        tint = GeminiBlueDark,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Swap",
                        fontSize = 11.sp,
                        color = CloudyTextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Active clip pill
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(CloudyDarkSurface.copy(alpha = 0.92f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = clipName,
                    fontSize = 10.sp,
                    color = CloudyTextPrimary,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }

            if (!captionText.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 36.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(VideoFrameMatte.copy(alpha = 0.72f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = captionText,
                        color = try {
                            Color(android.graphics.Color.parseColor(captionColorHex))
                        } catch (_: Exception) {
                            Color.White
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // Cozy matte empty video slot
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(GeminiBlueContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VideoLibrary,
                        contentDescription = "Add Video",
                        tint = GeminiBlueDark,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Pop a video in!",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = CloudyTextPrimary
                )

                Text(
                    text = "Pick any clip from your gallery to start editing",
                    fontSize = 12.sp,
                    color = CloudyTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onImportClick,
                    colors = ButtonDefaults.buttonColors(containerColor = GeminiBluePrimary),
                    shape = RoundedCornerShape(50),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("choose_video_file_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FolderOpen,
                        contentDescription = null,
                        tint = CloudyTextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Choose Video",
                        color = CloudyTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        if (!isWatermarkRemoved && uriString.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(CloudyDarkSurface.copy(alpha = 0.88f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_gemini_island),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Go",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CloudyTextPrimary
                    )
                }
            }
        }
    }
}
