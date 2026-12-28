package com.example

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.ai.GeminiChatViewModel
import com.example.ai.configureAppCheck
import com.example.ui.CloudSyncScreen
import com.example.ui.EditorScreen
import com.example.ui.ExportDialog
import com.example.ui.GeminiChatScreen
import com.example.ui.HomeScreen
import com.example.ui.PaywallScreen
import com.example.ui.components.AdMobInterstitialDialog
import com.example.ui.components.AdMobRewardedDialog
import com.example.ui.components.GeminiIslandSplash
import com.example.ui.theme.MyApplicationTheme
import com.example.utils.MediaPickerHelper
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.ScreenDestination

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private val chatViewModel: GeminiChatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModel calls
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        setContent {
            MyApplicationTheme {
                val context = LocalContext.current
                val currentScreen by viewModel.currentScreen.collectAsState()
                val homeActiveTab by viewModel.homeActiveTab.collectAsState()
                val projects by viewModel.projects.collectAsState()
                val exportRecords by viewModel.exportRecords.collectAsState()
                val cloudSnapshots by viewModel.cloudSnapshots.collectAsState()
                val billingState by viewModel.billingState.collectAsState()
                val adMobConfig by viewModel.adMobConfig.collectAsState()
                val isShowingInterstitial by viewModel.isShowingInterstitial.collectAsState()
                val isShowingRewarded by viewModel.isShowingRewarded.collectAsState()
                val syncStatus by viewModel.syncStatus.collectAsState()
                val playbackState by viewModel.playbackState.collectAsState()
                val renderProgress by viewModel.renderProgress.collectAsState()
                val showPaywallModal by viewModel.showPaywallModal.collectAsState()
                val showExportModal by viewModel.showExportModal.collectAsState()
                val activeTracks by viewModel.activeEditorTracks.collectAsState()
                val activeClips by viewModel.activeEditorClips.collectAsState()
                val chatUiState by chatViewModel.uiState.collectAsState()

                val pickVideoLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.PickVisualMedia()
                ) { uri: Uri? ->
                    if (uri != null) {
                        val metadata = MediaPickerHelper.queryVideoMetadata(context, uri)
                        if (currentScreen is ScreenDestination.Editor) {
                            viewModel.addClipToActiveProject(
                                metadata.title,
                                metadata.uriString,
                                metadata.durationMs
                            )
                        } else {
                            viewModel.createProjectFromImportedVideo(
                                title = metadata.title,
                                uriString = metadata.uriString,
                                durationMs = metadata.durationMs,
                                aspectRatio = metadata.aspectRatio,
                                thumbnailPath = metadata.thumbnailPath,
                                resolution = metadata.resolutionLabel,
                                fps = metadata.fps
                            )
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when (val screen = currentScreen) {
                        is ScreenDestination.Splash -> {
                            GeminiIslandSplash(
                                onSplashFinished = { viewModel.finishSplash() }
                            )
                        }

                        is ScreenDestination.Home -> {
                            when (homeActiveTab) {
                                "projects" -> {
                                    HomeScreen(
                                        projects = projects,
                                        exportRecords = exportRecords,
                                        billingState = billingState,
                                        adMobConfig = adMobConfig,
                                        activeTab = homeActiveTab,
                                        onTabSelected = { viewModel.setHomeTab(it) },
                                        onOpenProject = { viewModel.openProject(it) },
                                        onCreateProject = { title, ratio -> viewModel.createNewProject(title, ratio) },
                                        onPickVideoFromDevice = {
                                            pickVideoLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                            )
                                        },
                                        onDeleteProject = { viewModel.deleteProject(it) },
                                        onDeleteExportRecord = { viewModel.deleteExportRecord(it) },
                                        onPaywallClick = { viewModel.openPaywall() },
                                        onCloudClick = { viewModel.setHomeTab("cloud") }
                                    )
                                }

                                "chat" -> {
                                    BackHandler { viewModel.setHomeTab("projects") }
                                    GeminiChatScreen(
                                        uiState = chatUiState,
                                        onSendMessage = { chatViewModel.sendMessage(it) },
                                        onRetry = { chatViewModel.retryLastMessage() },
                                        onClearChat = { chatViewModel.clearChat() },
                                        onBack = { viewModel.setHomeTab("projects") }
                                    )
                                }

                                "cloud" -> {
                                    BackHandler { viewModel.setHomeTab("projects") }
                                    CloudSyncScreen(
                                        cloudSyncManager = viewModel.cloudSyncManager,
                                        syncStatus = syncStatus,
                                        snapshots = cloudSnapshots,
                                        projects = projects,
                                        billingState = billingState,
                                        onUpgradeClick = { viewModel.openPaywall() },
                                        onClose = { viewModel.setHomeTab("projects") }
                                    )
                                }

                                "store" -> {
                                    BackHandler { viewModel.setHomeTab("projects") }
                                    PaywallScreen(
                                        billingManager = viewModel.billingManager,
                                        billingState = billingState,
                                        onWatchRewardedAdClick = { viewModel.triggerRewardedProUnlock() },
                                        onClose = { viewModel.setHomeTab("projects") }
                                    )
                                }
                            }
                        }

                        is ScreenDestination.Editor -> {
                            BackHandler { viewModel.navigateBackToHome() }
                            EditorScreen(
                                project = screen.project,
                                tracks = activeTracks,
                                clips = activeClips,
                                videoEngine = viewModel.videoEngine,
                                playbackState = playbackState,
                                billingState = billingState,
                                onBackClick = { viewModel.navigateBackToHome() },
                                onOpenExportDialog = { viewModel.openExportModal() },
                                onImportVideoClick = {
                                    pickVideoLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                },
                                onOpenAiChat = {
                                    viewModel.navigateBackToHome()
                                    viewModel.setHomeTab("chat")
                                },
                                onAddTextClip = { text, colorHex ->
                                    viewModel.addTextClipToActiveProject(text, colorHex)
                                }
                            )

                            if (showExportModal) {
                                ExportDialog(
                                    project = screen.project,
                                    billingState = billingState,
                                    renderProgress = renderProgress,
                                    onStartExport = { resolution, fps, includeWatermark ->
                                        viewModel.startExport(screen.project, resolution, fps, includeWatermark)
                                    },
                                    onDismiss = { viewModel.closeExportModal() },
                                    onPaywallClick = {
                                        viewModel.closeExportModal()
                                        viewModel.openPaywall()
                                    }
                                )
                            }
                        }
                    }

                    if (showPaywallModal) {
                        BackHandler { viewModel.closePaywall() }
                        PaywallScreen(
                            billingManager = viewModel.billingManager,
                            billingState = billingState,
                            onWatchRewardedAdClick = { viewModel.triggerRewardedProUnlock() },
                            onClose = { viewModel.closePaywall() }
                        )
                    }

                    if (isShowingInterstitial) {
                        AdMobInterstitialDialog(
                            onDismiss = { viewModel.adMobManager.dismissInterstitial() },
                            onUpgradeClick = {
                                viewModel.adMobManager.dismissInterstitial()
                                viewModel.openPaywall()
                            }
                        )
                    }

                    if (isShowingRewarded) {
                        AdMobRewardedDialog(
                            onRewardEarned = { viewModel.adMobManager.completeRewardedAd() },
                            onDismiss = { viewModel.adMobManager.dismissRewardedAdWithoutReward() }
                        )
                    }
                }
            }
        }
    }
}
