package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.billing.BillingState
import com.example.cloud.CloudSyncManager
import com.example.cloud.CloudSyncStatus
import com.example.data.model.CloudSnapshotEntity
import com.example.data.model.ProjectEntity
import com.example.ui.theme.BasicTierContainer
import com.example.ui.theme.BasicTierGreen
import com.example.ui.theme.BasicTierInk
import com.example.ui.theme.CloudyDarkBg
import com.example.ui.theme.CloudyDarkSurface
import com.example.ui.theme.CloudySurfaceBorder
import com.example.ui.theme.CloudySurfaceVariant
import com.example.ui.theme.CloudyTextPrimary
import com.example.ui.theme.CloudyTextSecondary
import com.example.ui.theme.GeminiBlueContainer
import com.example.ui.theme.GeminiBlueDark
import com.example.ui.theme.ProGold
import com.example.ui.theme.ProGoldContainer
import com.example.ui.theme.ProGoldInk
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CloudSyncScreen(
    cloudSyncManager: CloudSyncManager,
    syncStatus: CloudSyncStatus,
    snapshots: List<CloudSnapshotEntity>,
    projects: List<ProjectEntity>,
    billingState: BillingState,
    onUpgradeClick: () -> Unit,
    onClose: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val isPro = billingState.isCloudSyncUnlocked
    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CloudyDarkBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("cloud_sync_screen_root")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("cloud_sync_close_btn")
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CloudyDarkSurface)
                        .border(1.dp, CloudySurfaceBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = CloudyTextPrimary, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = "Cloud Backup",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = CloudyTextPrimary
                )
                Text(
                    text = "keep your cute drafts safe everywhere",
                    fontSize = 11.sp,
                    color = CloudyTextSecondary
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CloudyDarkSurface),
                    border = BorderStroke(1.dp, CloudySurfaceBorder),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(BasicTierContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudQueue,
                                        contentDescription = null,
                                        tint = BasicTierInk,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Go Cloud Box",
                                        fontWeight = FontWeight.Bold,
                                        color = CloudyTextPrimary,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "${String.format("%.1f", syncStatus.cloudStorageUsedMb)} MB used • offline first",
                                        fontSize = 11.sp,
                                        color = CloudyTextSecondary
                                    )
                                }
                            }

                            if (syncStatus.isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = BasicTierInk
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(CloudySurfaceVariant)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "Status: ${syncStatus.syncLog}",
                                fontSize = 11.sp,
                                color = CloudyTextPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            if (!isPro) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = ProGoldContainer.copy(alpha = 0.65f)),
                        border = BorderStroke(1.dp, ProGold.copy(alpha = 0.7f)),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = ProGoldInk, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Included in Standard Plan (₹49)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CloudyTextPrimary
                                    )
                                }
                                Text(
                                    text = "Unlock cloud backup, faster speed, and 4K export.",
                                    fontSize = 11.sp,
                                    color = CloudyTextSecondary,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = onUpgradeClick,
                                colors = ButtonDefaults.buttonColors(containerColor = ProGold),
                                shape = RoundedCornerShape(50),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                            ) {
                                Text(text = "Plans", color = CloudyTextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CloudyDarkSurface),
                    border = BorderStroke(1.dp, CloudySurfaceBorder),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto Cloud Save",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CloudyTextPrimary
                            )
                            Text(
                                text = "Back up drafts whenever you make changes.",
                                fontSize = 11.sp,
                                color = CloudyTextSecondary
                            )
                        }
                        Switch(
                            checked = syncStatus.isAutoSyncEnabled && isPro,
                            onCheckedChange = {
                                if (isPro) cloudSyncManager.toggleAutoSync(it) else onUpgradeClick()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CloudyDarkSurface,
                                checkedTrackColor = BasicTierGreen,
                                uncheckedThumbColor = CloudyDarkSurface,
                                uncheckedTrackColor = CloudySurfaceVariant
                            ),
                            enabled = isPro
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Local Drafts (${projects.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CloudyTextPrimary,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
            }

            items(projects) { project ->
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
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = project.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CloudyTextPrimary
                            )
                            Text(
                                text = "${project.aspectRatio} • ${project.durationMs / 1000}s • ${if (project.isCloudSynced) "Backed up" else "On phone only"}",
                                fontSize = 11.sp,
                                color = if (project.isCloudSynced) BasicTierInk else CloudyTextSecondary
                            )
                        }

                        Button(
                            onClick = {
                                if (isPro) {
                                    scope.launch { cloudSyncManager.syncProjectToCloud(project) }
                                } else {
                                    onUpgradeClick()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (project.isCloudSynced) CloudySurfaceVariant else GeminiBlueContainer
                            ),
                            shape = RoundedCornerShape(50),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                            modifier = Modifier.testTag("sync_project_${project.id}")
                        ) {
                            Icon(
                                imageVector = if (project.isCloudSynced) Icons.Rounded.CloudDone else Icons.Rounded.CloudSync,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (project.isCloudSynced) BasicTierInk else GeminiBlueDark
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (project.isCloudSynced) "Re-Sync" else "Save",
                                color = CloudyTextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (snapshots.isNotEmpty()) {
                item {
                    Text(
                        text = "Saved Revisions (${snapshots.size})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CloudyTextPrimary,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                    )
                }

                items(snapshots) { snap ->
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
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = snap.projectTitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CloudyTextPrimary
                                )
                                Text(
                                    text = "Version ${snap.version} • ${dateFormat.format(Date(snap.syncedAt))}",
                                    fontSize = 11.sp,
                                    color = CloudyTextSecondary
                                )
                            }

                            Button(
                                onClick = {
                                    scope.launch { cloudSyncManager.restoreProjectFromCloud(snap) }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CloudySurfaceVariant),
                                shape = RoundedCornerShape(50),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                            ) {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = CloudyTextPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "Restore", color = CloudyTextPrimary, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
