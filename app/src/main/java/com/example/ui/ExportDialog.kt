package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.billing.BillingState
import com.example.data.model.ProjectEntity
import com.example.engine.RenderProgress
import com.example.ui.theme.BasicTierContainer
import com.example.ui.theme.BasicTierInk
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
import com.example.ui.theme.MatteErrorSoft
import com.example.ui.theme.ProGoldInk

@Composable
fun ExportDialog(
    project: ProjectEntity,
    billingState: BillingState,
    renderProgress: RenderProgress,
    onStartExport: (resolution: String, fps: Int, includeWatermark: Boolean) -> Unit,
    onDismiss: () -> Unit,
    onPaywallClick: () -> Unit
) {
    val context = LocalContext.current
    val defaultResolution = when (project.resolution) {
        "8K" -> "8K"
        "4K" -> "4K"
        else -> "4K"
    }
    var selectedResolution by remember(project.id) { mutableStateOf(defaultResolution) }
    var selectedFps by remember(project.id) { mutableIntStateOf(if (project.fps >= 60) project.fps else 60) }
    var watermarkEnabled by remember {
        mutableStateOf(!billingState.isWatermarkRemoved)
    }

    Dialog(
        onDismissRequest = { if (!renderProgress.isRendering) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(28.dp))
                .background(CloudyDarkSurface)
                .border(1.dp, CloudySurfaceBorder, RoundedCornerShape(28.dp))
                .padding(22.dp)
                .testTag("export_dialog_root")
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GeminiBlueContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Movie,
                                contentDescription = null,
                                tint = GeminiBlueDark,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Save Video",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = CloudyTextPrimary
                            )
                            Text(
                                text = "lossless 4K/8K pass-through to Movies/Go",
                                fontSize = 11.sp,
                                color = CloudyTextSecondary
                            )
                        }
                    }

                    if (!renderProgress.isRendering) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = CloudyTextPrimary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                when {
                    renderProgress.errorMessage != null -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = MatteErrorSoft,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Couldn't export yet",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = CloudyTextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = renderProgress.errorMessage,
                                fontSize = 12.sp,
                                color = CloudyTextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(containerColor = GeminiBluePrimary),
                                shape = RoundedCornerShape(50),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(text = "Got it", color = CloudyTextPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    renderProgress.isRendering || renderProgress.isComplete -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        ) {
                            if (!renderProgress.isComplete) {
                                CircularProgressIndicator(
                                    progress = { renderProgress.progressPercent / 100f },
                                    modifier = Modifier.size(80.dp),
                                    strokeWidth = 6.dp,
                                    color = GeminiBlueDark,
                                    trackColor = CloudySurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "${renderProgress.progressPercent}%",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CloudyTextPrimary
                                )
                                Text(
                                    text = "Frame ${renderProgress.currentFrame} / ${renderProgress.totalFrames}",
                                    fontSize = 12.sp,
                                    color = GeminiBlueLight
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = renderProgress.currentStage,
                                    fontSize = 11.sp,
                                    color = CloudyTextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = BasicTierInk,
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (renderProgress.isSavedToGallery) "Saved to Gallery!" else "All saved!",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CloudyTextPrimary
                                )
                                Text(
                                    text = if (renderProgress.isSavedToGallery) {
                                        "Find it in Movies/Go in your gallery app"
                                    } else {
                                        "Saved in Go exports folder"
                                    },
                                    fontSize = 12.sp,
                                    color = CloudyTextSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (renderProgress.isSavedToGallery && !renderProgress.outputFilePath.isNullOrBlank()) {
                                        Button(
                                            onClick = {
                                                val shareUri = Uri.parse(renderProgress.outputFilePath)
                                                val intent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "video/mp4"
                                                    putExtra(Intent.EXTRA_STREAM, shareUri)
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                }
                                                context.startActivity(Intent.createChooser(intent, "Share video"))
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = CloudySurfaceVariant),
                                            shape = RoundedCornerShape(50),
                                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.IosShare, contentDescription = null, tint = CloudyTextPrimary, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(text = "Share", color = CloudyTextPrimary, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                    Button(
                                        onClick = onDismiss,
                                        colors = ButtonDefaults.buttonColors(containerColor = GeminiBluePrimary),
                                        shape = RoundedCornerShape(50),
                                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("export_done_btn")
                                    ) {
                                        Text(text = "Done", color = CloudyTextPrimary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        Text(
                            text = "Quality (Zero Compression)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CloudyTextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            ResolutionOptionChip(
                                label = "1080p",
                                sublabel = "Full HD",
                                selected = selectedResolution == "1080p",
                                locked = false,
                                modifier = Modifier.weight(1f),
                                onClick = { selectedResolution = "1080p" }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            ResolutionOptionChip(
                                label = "4K UHD",
                                sublabel = "Lossless",
                                selected = selectedResolution == "4K",
                                locked = false,
                                modifier = Modifier.weight(1f),
                                onClick = { selectedResolution = "4K" }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            ResolutionOptionChip(
                                label = "8K Master",
                                sublabel = "Native",
                                selected = selectedResolution == "8K",
                                locked = false,
                                modifier = Modifier.weight(1f),
                                onClick = { selectedResolution = "8K" }
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Uses bit-exact pass-through to keep 100% of your clip's original resolution, HDR, bitrate, and orientation — never downgraded.",
                            fontSize = 11.sp,
                            color = CloudyTextSecondary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Frame Rate",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CloudyTextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            FpsOptionChip(
                                label = "30 FPS",
                                selected = selectedFps == 30,
                                modifier = Modifier.weight(1f),
                                onClick = { selectedFps = 30 }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            FpsOptionChip(
                                label = "60 FPS",
                                selected = selectedFps == 60,
                                modifier = Modifier.weight(1f),
                                onClick = { selectedFps = 60 }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            FpsOptionChip(
                                label = "120 FPS",
                                selected = selectedFps == 120,
                                modifier = Modifier.weight(1f),
                                onClick = { selectedFps = 120 }
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(CloudyDarkBg)
                                .border(1.dp, CloudySurfaceBorder, RoundedCornerShape(18.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Go Watermark",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CloudyTextPrimary
                                    )
                                    if (!billingState.isWatermarkRemoved) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(BasicTierContainer)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = "₹19 removes", fontSize = 9.sp, color = BasicTierInk, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                                Text(
                                    text = if (watermarkEnabled) "tiny badge in bottom corner" else "clean watermark-free export",
                                    fontSize = 11.sp,
                                    color = CloudyTextSecondary
                                )
                            }

                            Switch(
                                checked = watermarkEnabled,
                                onCheckedChange = {
                                    if (billingState.isWatermarkRemoved) watermarkEnabled = it else onPaywallClick()
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = CloudyDarkSurface,
                                    checkedTrackColor = GeminiBluePrimary,
                                    uncheckedThumbColor = CloudyDarkSurface,
                                    uncheckedTrackColor = CloudySurfaceVariant
                                ),
                                enabled = billingState.isWatermarkRemoved
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = { onStartExport(selectedResolution, selectedFps, watermarkEnabled) },
                            colors = ButtonDefaults.buttonColors(containerColor = GeminiBluePrimary),
                            shape = RoundedCornerShape(50),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("start_export_btn")
                        ) {
                            Icon(imageVector = Icons.Rounded.Movie, contentDescription = null, tint = CloudyTextPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Save MP4 ($selectedResolution • ${selectedFps}fps)",
                                color = CloudyTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResolutionOptionChip(
    label: String,
    sublabel: String,
    selected: Boolean,
    locked: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) GeminiBlueContainer else CloudySurfaceVariant)
            .border(
                1.dp,
                if (selected) GeminiBluePrimary else CloudySurfaceBorder,
                RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) GeminiBlueLight else CloudyTextPrimary
                )
                if (locked) {
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = ProGoldInk, modifier = Modifier.size(11.dp))
                }
            }
            Text(
                text = sublabel,
                fontSize = 9.sp,
                color = if (locked) ProGoldInk else CloudyTextSecondary
            )
        }
    }
}

@Composable
private fun FpsOptionChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) GeminiBlueContainer else CloudySurfaceVariant)
            .border(
                1.dp,
                if (selected) GeminiBluePrimary else CloudySurfaceBorder,
                RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) GeminiBlueLight else CloudyTextPrimary
        )
    }
}
