package com.example.ui

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.VoiceOverOff
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.admob.AdMobConfig
import com.example.billing.BillingState
import com.example.data.model.ExportRecordEntity
import com.example.data.model.ProjectEntity
import java.io.File
import com.example.ui.components.AdMobBannerView
import com.example.ui.components.GeminiIslandHeader
import com.example.ui.theme.BasicTierContainer
import com.example.ui.theme.BasicTierInk
import com.example.ui.theme.CloudyDarkBg
import com.example.ui.theme.CloudyDarkSurface
import com.example.ui.theme.CloudySurfaceBorder
import com.example.ui.theme.CloudySurfaceVariant
import com.example.ui.theme.CloudyTextPrimary
import com.example.ui.theme.CloudyTextSecondary
import com.example.ui.theme.CloudyTextTertiary
import com.example.ui.theme.GeminiBlueContainer
import com.example.ui.theme.GeminiBlueDark
import com.example.ui.theme.GeminiBlueLight
import com.example.ui.theme.GeminiBluePrimary
import com.example.ui.theme.MatteLavenderContainer
import com.example.ui.theme.MattePeachContainer
import com.example.ui.theme.ProGoldContainer
import com.example.ui.theme.ProGoldInk
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    projects: List<ProjectEntity>,
    exportRecords: List<ExportRecordEntity> = emptyList(),
    billingState: BillingState,
    adMobConfig: AdMobConfig,
    activeTab: String,
    onTabSelected: (String) -> Unit,
    onOpenProject: (ProjectEntity) -> Unit,
    onCreateProject: (String, String) -> Unit,
    onPickVideoFromDevice: () -> Unit,
    onDeleteProject: (Long) -> Unit,
    onDeleteExportRecord: (Long) -> Unit = {},
    onPaywallClick: () -> Unit,
    onCloudClick: () -> Unit
) {
    val context = LocalContext.current
    var showNewProjectDialog by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen_root"),
        containerColor = CloudyDarkBg,
        topBar = {
            GeminiIslandHeader(
                currentTier = billingState.currentTier,
                isCloudSynced = projects.all { it.isCloudSynced },
                isTempProActive = billingState.rewardedProExpiryTimestamp > System.currentTimeMillis(),
                onPaywallClick = onPaywallClick,
                onCloudClick = onCloudClick
            )
        },
        bottomBar = {
            Column(modifier = Modifier.navigationBarsPadding()) {
                if (!billingState.isAdsRemoved) {
                    AdMobBannerView(
                        adConfig = adMobConfig,
                        onRemoveAdsClick = onPaywallClick
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = CloudySurfaceBorder)

                NavigationBar(
                    containerColor = CloudyDarkSurface,
                    tonalElevation = 0.dp
                ) {
                    NavigationBarItem(
                        selected = activeTab == "projects",
                        onClick = { onTabSelected("projects") },
                        icon = { Icon(Icons.Rounded.VideoLibrary, contentDescription = "Projects") },
                        label = { Text("Projects", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GeminiBlueLight,
                            selectedTextColor = GeminiBlueLight,
                            indicatorColor = GeminiBlueContainer,
                            unselectedIconColor = CloudyTextSecondary,
                            unselectedTextColor = CloudyTextSecondary
                        )
                    )
                    NavigationBarItem(
                        selected = activeTab == "chat",
                        onClick = { onTabSelected("chat") },
                        icon = { Icon(Icons.Rounded.Forum, contentDescription = "AI Chat") },
                        label = { Text("AI Chat", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GeminiBlueLight,
                            selectedTextColor = GeminiBlueLight,
                            indicatorColor = GeminiBlueContainer,
                            unselectedIconColor = CloudyTextSecondary,
                            unselectedTextColor = CloudyTextSecondary
                        )
                    )
                    NavigationBarItem(
                        selected = activeTab == "cloud",
                        onClick = { onTabSelected("cloud") },
                        icon = { Icon(Icons.Rounded.CloudQueue, contentDescription = "Cloud") },
                        label = { Text("Cloud", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BasicTierInk,
                            selectedTextColor = BasicTierInk,
                            indicatorColor = BasicTierContainer,
                            unselectedIconColor = CloudyTextSecondary,
                            unselectedTextColor = CloudyTextSecondary
                        )
                    )
                    NavigationBarItem(
                        selected = activeTab == "store",
                        onClick = { onTabSelected("store") },
                        icon = { Icon(Icons.Rounded.WorkspacePremium, contentDescription = "Plans") },
                        label = { Text("Plans", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ProGoldInk,
                            selectedTextColor = ProGoldInk,
                            indicatorColor = ProGoldContainer,
                            unselectedIconColor = CloudyTextSecondary,
                            unselectedTextColor = CloudyTextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Soft matte strawberry-milk hero card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 12.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .clickable { showNewProjectDialog = true }
                        .testTag("create_new_project_card"),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = GeminiBlueContainer),
                    border = BorderStroke(1.dp, GeminiBluePrimary.copy(alpha = 0.45f)),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(CloudyDarkSurface)
                                    .border(1.dp, CloudySurfaceBorder, RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "New Project",
                                    tint = GeminiBlueDark,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "New Cute Edit",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CloudyTextPrimary
                                )
                                Text(
                                    text = "import a clip & edit offline",
                                    fontSize = 12.sp,
                                    color = GeminiBlueLight
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(CloudyDarkSurface)
                                .padding(horizontal = 11.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Offline",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GeminiBlueLight
                            )
                        }
                    }
                }
            }

            // Little Quick Tools row in matte pastel tones
            item {
                Text(
                    text = "Sweet tools",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CloudyTextPrimary,
                    modifier = Modifier.padding(top = 6.dp, bottom = 8.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickToolChip(
                        icon = Icons.Rounded.AutoAwesome,
                        label = "Auto-Cut",
                        bgColor = MatteLavenderContainer,
                        iconTint = Color(0xFF6B5A94),
                        locked = !billingState.isAiToolsUnlocked,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (billingState.isAiToolsUnlocked) {
                                onCreateProject("Auto Cut Edit", "9:16")
                            } else {
                                onPaywallClick()
                            }
                        }
                    )
                    QuickToolChip(
                        icon = Icons.Rounded.VoiceOverOff,
                        label = "Trim Quiet",
                        bgColor = BasicTierContainer,
                        iconTint = BasicTierInk,
                        locked = !billingState.isAiToolsUnlocked,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (billingState.isAiToolsUnlocked) {
                                onCreateProject("Clean Audio Edit", "9:16")
                            } else {
                                onPaywallClick()
                            }
                        }
                    )
                    QuickToolChip(
                        icon = Icons.Rounded.FormatQuote,
                        label = "Captions",
                        bgColor = MattePeachContainer,
                        iconTint = Color(0xFF9A6642),
                        locked = !billingState.isAiToolsUnlocked,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (billingState.isAiToolsUnlocked) {
                                onCreateProject("Captioned Reel", "9:16")
                            } else {
                                onPaywallClick()
                            }
                        }
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Recent Drafts
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your drafts (${projects.size})",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = CloudyTextPrimary
                    )
                    Text(
                        text = "saved on phone",
                        fontSize = 11.sp,
                        color = CloudyTextSecondary
                    )
                }
            }

            if (projects.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(CloudyDarkSurface)
                            .border(1.dp, CloudySurfaceBorder, RoundedCornerShape(24.dp))
                            .padding(vertical = 36.dp, horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(CloudySurfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Movie,
                                    contentDescription = null,
                                    tint = CloudyTextSecondary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No drafts yet",
                                color = CloudyTextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "tap 'New Cute Edit' to begin",
                                color = CloudyTextTertiary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                items(projects) { project ->
                    ProjectDraftCard(
                        project = project,
                        dateFormat = dateFormat,
                        onOpen = { onOpenProject(project) },
                        onDelete = { onDeleteProject(project.id) }
                    )
                }
            }

            if (exportRecords.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Saved videos (${exportRecords.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = CloudyTextPrimary
                        )
                        Text(
                            text = "Movies/Go",
                            fontSize = 11.sp,
                            color = CloudyTextSecondary
                        )
                    }
                }
                items(exportRecords) { record ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CloudyDarkSurface),
                        border = BorderStroke(1.dp, CloudySurfaceBorder),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BasicTierContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Movie,
                                    contentDescription = null,
                                    tint = BasicTierInk,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = record.projectTitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CloudyTextPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${record.resolution} • ${record.fps}fps • ${dateFormat.format(Date(record.exportedAt))}",
                                    fontSize = 10.sp,
                                    color = CloudyTextSecondary
                                )
                            }
                            if (record.filePath.startsWith("content://")) {
                                IconButton(
                                    onClick = {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "video/mp4"
                                            putExtra(Intent.EXTRA_STREAM, Uri.parse(record.filePath))
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Share video"))
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.IosShare,
                                        contentDescription = "Share exported video",
                                        tint = GeminiBlueDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            IconButton(onClick = { onDeleteExportRecord(record.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Remove from list",
                                    tint = CloudyTextTertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(18.dp)) }
        }
    }

    if (showNewProjectDialog) {
        NewProjectDialog(
            onDismiss = { showNewProjectDialog = false },
            onPickFromDevice = {
                showNewProjectDialog = false
                onPickVideoFromDevice()
            },
            onCreate = { title, ratio ->
                showNewProjectDialog = false
                onCreateProject(title, ratio)
            }
        )
    }
}

@Composable
private fun QuickToolChip(
    icon: ImageVector,
    label: String,
    bgColor: Color,
    iconTint: Color,
    locked: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.dp, CloudySurfaceBorder),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(19.dp)
                )
                if (locked) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "STD",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProGoldInk
                    )
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = CloudyTextPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ProjectDraftCard(
    project: ProjectEntity,
    dateFormat: SimpleDateFormat,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable { onOpen() }
            .testTag("project_draft_card_${project.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CloudyDarkSurface),
        border = BorderStroke(1.dp, CloudySurfaceBorder),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val thumbnailBitmap = remember(project.thumbnailUri) {
                if (project.thumbnailUri.isNotBlank()) {
                    val file = File(project.thumbnailUri)
                    if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
                } else null
            }

            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(GeminiBlueContainer),
                contentAlignment = Alignment.Center
            ) {
                if (thumbnailBitmap != null) {
                    Image(
                        bitmap = thumbnailBitmap,
                        contentDescription = project.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_gemini_island),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CloudyTextPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(CloudySurfaceVariant)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = project.aspectRatio,
                            fontSize = 9.sp,
                            color = CloudyTextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${project.durationMs / 1000}s • ${dateFormat.format(Date(project.updatedAt))}",
                        fontSize = 11.sp,
                        color = CloudyTextSecondary
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete",
                    tint = CloudyTextTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun NewProjectDialog(
    onDismiss: () -> Unit,
    onPickFromDevice: () -> Unit,
    onCreate: (title: String, ratio: String) -> Unit
) {
    var title by remember { mutableStateOf("My Cute Edit") }
    var selectedRatio by remember { mutableStateOf("9:16") }

    val ratios = listOf(
        "9:16" to "Reels",
        "16:9" to "YouTube",
        "1:1" to "Square"
    )

    val demoClips = listOf(
        "Soft Beach Reel" to "9:16",
        "Cafe Morning" to "16:9",
        "Cozy Walk" to "9:16"
    )

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(CloudyDarkSurface)
                .border(1.dp, CloudySurfaceBorder, RoundedCornerShape(28.dp))
                .padding(22.dp)
                .testTag("new_project_dialog")
        ) {
            Column {
                Text(
                    text = "New Video Project",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = CloudyTextPrimary
                )
                Text(
                    text = "pick a video from your phone or start fresh",
                    fontSize = 12.sp,
                    color = CloudyTextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onPickFromDevice,
                    colors = ButtonDefaults.buttonColors(containerColor = GeminiBluePrimary),
                    shape = RoundedCornerShape(50),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("import_device_video_dialog_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = CloudyTextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Select Video from Device",
                        color = CloudyTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "or try a starter template:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = CloudyTextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    demoClips.forEach { (demoName, ratio) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(CloudySurfaceVariant)
                                .border(1.dp, CloudySurfaceBorder, RoundedCornerShape(16.dp))
                                .clickable { onCreate(demoName, ratio) }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = demoName.substringBefore(" "),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CloudyTextPrimary,
                                    maxLines = 1
                                )
                                Text(text = ratio, fontSize = 9.sp, color = CloudyTextSecondary)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "or name a blank draft:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = CloudyTextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Project Title") },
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
                        .fillMaxWidth()
                        .testTag("new_project_title_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    ratios.forEach { (ratio, label) ->
                        val isSelected = selectedRatio == ratio
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) GeminiBlueContainer else CloudySurfaceVariant)
                                .border(1.dp, if (isSelected) GeminiBluePrimary else CloudySurfaceBorder, RoundedCornerShape(16.dp))
                                .clickable { selectedRatio = ratio }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = ratio,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) GeminiBlueLight else CloudyTextPrimary
                                )
                                Text(
                                    text = label,
                                    fontSize = 9.sp,
                                    color = CloudyTextSecondary
                                )
                            }
                        }
                        if (ratio != ratios.last().first) Spacer(modifier = Modifier.width(6.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(text = "Cancel", color = CloudyTextSecondary)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank()) onCreate(title.trim(), selectedRatio)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CloudySurfaceVariant),
                        shape = RoundedCornerShape(50),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        modifier = Modifier.testTag("dialog_create_project_btn")
                    ) {
                        Text(text = "Create", color = CloudyTextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
