package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.admob.AdMobConfig
import com.example.admob.AdMobManager
import com.example.admob.AdMobStats
import com.example.billing.BillingManager
import com.example.billing.BillingState
import com.example.cloud.CloudSyncManager
import com.example.cloud.CloudSyncStatus
import com.example.data.AppDatabase
import com.example.data.VideoEditorRepository
import com.example.data.model.ClipEntity
import com.example.data.model.CloudSnapshotEntity
import com.example.data.model.ExportRecordEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.TrackEntity
import com.example.engine.RenderProgress
import com.example.engine.TimelinePlaybackState
import com.example.engine.VideoEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class ScreenDestination {
    object Splash : ScreenDestination()
    object Home : ScreenDestination()
    data class Editor(val project: ProjectEntity) : ScreenDestination()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    val repository = VideoEditorRepository(database.videoEditorDao())
    val billingManager = BillingManager(application)
    val adMobManager = AdMobManager(application)
    val cloudSyncManager = CloudSyncManager(repository)
    val videoEngine = VideoEngine(application, repository, viewModelScope)

    val projects: StateFlow<List<ProjectEntity>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val exportRecords: StateFlow<List<ExportRecordEntity>> = repository.allExportRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cloudSnapshots: StateFlow<List<CloudSnapshotEntity>> = repository.allCloudSnapshots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val billingState: StateFlow<BillingState> = billingManager.billingState
    val adMobConfig: StateFlow<AdMobConfig> = adMobManager.config
    val adMobStats: StateFlow<AdMobStats> = adMobManager.stats
    val isShowingInterstitial: StateFlow<Boolean> = adMobManager.isShowingInterstitial
    val isShowingRewarded: StateFlow<Boolean> = adMobManager.isShowingRewarded
    val syncStatus: StateFlow<CloudSyncStatus> = cloudSyncManager.syncStatus
    val playbackState: StateFlow<TimelinePlaybackState> = videoEngine.playbackState
    val renderProgress: StateFlow<RenderProgress> = videoEngine.renderProgress

    private val _currentScreen = MutableStateFlow<ScreenDestination>(ScreenDestination.Splash)
    val currentScreen: StateFlow<ScreenDestination> = _currentScreen.asStateFlow()

    private val _homeActiveTab = MutableStateFlow("projects")
    val homeActiveTab: StateFlow<String> = _homeActiveTab.asStateFlow()

    private val _showPaywallModal = MutableStateFlow(false)
    val showPaywallModal: StateFlow<Boolean> = _showPaywallModal.asStateFlow()

    private val _showExportModal = MutableStateFlow(false)
    val showExportModal: StateFlow<Boolean> = _showExportModal.asStateFlow()

    private val _activeEditorTracks = MutableStateFlow<List<TrackEntity>>(emptyList())
    val activeEditorTracks: StateFlow<List<TrackEntity>> = _activeEditorTracks.asStateFlow()

    private val _activeEditorClips = MutableStateFlow<List<ClipEntity>>(emptyList())
    val activeEditorClips: StateFlow<List<ClipEntity>> = _activeEditorClips.asStateFlow()

    private var tracksJob: Job? = null
    private var clipsJob: Job? = null

    init {
        viewModelScope.launch {
            repository.allProjects.collect { list ->
                if (list.isEmpty()) {
                    repository.createDefaultProject(
                        title = "Cozy Reel Draft",
                        aspectRatio = "9:16"
                    )
                }
            }
        }
    }

    fun finishSplash() {
        _currentScreen.value = ScreenDestination.Home
    }

    fun setHomeTab(tab: String) {
        _homeActiveTab.value = tab
    }

    fun openProject(project: ProjectEntity) {
        _currentScreen.value = ScreenDestination.Editor(project)
        videoEngine.pause()
        videoEngine.setTotalDuration(project.durationMs)
        videoEngine.seekTo(0L)
        videoEngine.setAspectRatio(project.aspectRatio)
        videoEngine.selectClip(null, "Normal")

        tracksJob?.cancel()
        clipsJob?.cancel()

        tracksJob = viewModelScope.launch {
            repository.getTracksForProject(project.id).collect {
                _activeEditorTracks.value = it
            }
        }
        clipsJob = viewModelScope.launch {
            repository.getClipsForProject(project.id).collect { clips ->
                _activeEditorClips.value = clips
                val maxEnd = clips.maxOfOrNull { it.startOffsetMs + it.durationMs } ?: project.durationMs
                videoEngine.setTotalDuration(maxEnd.coerceAtLeast(1000L))
            }
        }
    }

    fun createNewProject(title: String, ratio: String) {
        viewModelScope.launch {
            val projectId = repository.createDefaultProject(title, ratio)
            val newProject = repository.getProjectById(projectId)
            newProject?.let { openProject(it) }
        }
    }

    fun createProjectFromImportedVideo(
        title: String,
        uriString: String,
        durationMs: Long,
        aspectRatio: String,
        thumbnailPath: String?,
        resolution: String = "4K",
        fps: Int = 60
    ) {
        viewModelScope.launch {
            val projectId = repository.createProjectWithImportedVideo(
                title = title,
                uriString = uriString,
                durationMs = durationMs,
                aspectRatio = aspectRatio,
                thumbnailPath = thumbnailPath,
                resolution = resolution,
                fps = fps
            )
            val newProject = repository.getProjectById(projectId)
            newProject?.let { openProject(it) }
        }
    }

    fun addClipToActiveProject(title: String, uriString: String, durationMs: Long) {
        val current = _currentScreen.value
        if (current is ScreenDestination.Editor) {
            viewModelScope.launch {
                repository.addVideoClipToProject(current.project.id, title, uriString, durationMs)
            }
        }
    }

    fun addTextClipToActiveProject(text: String, colorHex: String) {
        val current = _currentScreen.value
        if (current is ScreenDestination.Editor) {
            viewModelScope.launch {
                val id = repository.addTextClipToProject(
                    projectId = current.project.id,
                    text = text,
                    colorHex = colorHex,
                    startOffsetMs = playbackState.value.playheadMs
                )
                videoEngine.selectClip(id)
            }
        }
    }

    fun deleteProject(projectId: Long) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
        }
    }

    fun deleteExportRecord(recordId: Long) {
        viewModelScope.launch {
            repository.deleteExportRecord(recordId)
        }
    }

    fun navigateBackToHome() {
        videoEngine.pause()
        tracksJob?.cancel()
        clipsJob?.cancel()
        _currentScreen.value = ScreenDestination.Home
    }

    fun openPaywall() {
        _showPaywallModal.value = true
    }

    fun closePaywall() {
        _showPaywallModal.value = false
    }

    fun openExportModal() {
        _showExportModal.value = true
    }

    fun closeExportModal() {
        _showExportModal.value = false
        videoEngine.dismissRenderModal()
    }

    fun startExport(
        project: ProjectEntity,
        resolution: String,
        fps: Int,
        includeWatermark: Boolean
    ) {
        val videoTrackId = _activeEditorTracks.value.find { it.trackType == "VIDEO" }?.id
        val primaryClip = _activeEditorClips.value
            .filter { videoTrackId == null || it.trackId == videoTrackId }
            .firstOrNull { it.uri.isNotBlank() }

        videoEngine.startOfflineExport(
            project = project,
            primaryVideoClip = primaryClip,
            resolution = resolution,
            fps = fps,
            includeWatermark = includeWatermark
        ) {
            if (!billingState.value.isAdsRemoved) {
                adMobManager.showInterstitialAd {}
            }
        }
    }

    fun triggerRewardedProUnlock() {
        adMobManager.showRewardedAd {
            billingManager.unlockTemporaryProWithRewardedAd(durationMinutes = 60)
            _showPaywallModal.value = false
        }
    }
}
