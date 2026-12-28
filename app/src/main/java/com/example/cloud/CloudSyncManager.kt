package com.example.cloud

import com.example.data.VideoEditorRepository
import com.example.data.model.CloudSnapshotEntity
import com.example.data.model.ProjectEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

data class CloudSyncStatus(
    val isSyncing: Boolean = false,
    val lastSyncTimestamp: Long = System.currentTimeMillis() - (1000 * 60 * 15),
    val totalCloudBackups: Int = 0,
    val cloudStorageUsedMb: Double = 42.6,
    val isAutoSyncEnabled: Boolean = true,
    val syncLog: String = "Cloud storage ready (Offline-first active)"
)

class CloudSyncManager(private val repository: VideoEditorRepository) {

    private val _syncStatus = MutableStateFlow(CloudSyncStatus())
    val syncStatus: StateFlow<CloudSyncStatus> = _syncStatus.asStateFlow()

    suspend fun syncProjectToCloud(project: ProjectEntity): Result<String> {
        _syncStatus.value = _syncStatus.value.copy(
            isSyncing = true,
            syncLog = "Uploading project '${project.title}' timeline snapshot to cloud..."
        )

        delay(1200) // Simulate fast network sync

        val snapshotPayload = JSONObject().apply {
            put("projectId", project.id)
            put("title", project.title)
            put("durationMs", project.durationMs)
            put("aspectRatio", project.aspectRatio)
            put("resolution", project.resolution)
            put("fps", project.fps)
            put("engineVersion", "Go-2.4-Native")
            put("syncedAt", System.currentTimeMillis())
        }.toString()

        val snapshot = CloudSnapshotEntity(
            projectId = project.id,
            projectTitle = project.title,
            snapshotJson = snapshotPayload,
            version = 1,
            sizeBytes = snapshotPayload.toByteArray().size.toLong() + 1024L * 15
        )
        repository.insertCloudSnapshot(snapshot)

        // Mark project as cloud synced
        repository.updateProject(
            project.copy(
                isCloudSynced = true,
                cloudBackupId = "CLD-${System.currentTimeMillis()}-${project.id}",
                updatedAt = System.currentTimeMillis()
            )
        )

        val updatedStatus = _syncStatus.value.copy(
            isSyncing = false,
            lastSyncTimestamp = System.currentTimeMillis(),
            totalCloudBackups = _syncStatus.value.totalCloudBackups + 1,
            cloudStorageUsedMb = _syncStatus.value.cloudStorageUsedMb + 1.2,
            syncLog = "Synced '${project.title}' successfully to Go Cloud"
        )
        _syncStatus.value = updatedStatus
        return Result.success("Project synced to cloud")
    }

    suspend fun restoreProjectFromCloud(snapshot: CloudSnapshotEntity): Result<Long> {
        _syncStatus.value = _syncStatus.value.copy(
            isSyncing = true,
            syncLog = "Downloading and restoring snapshot for '${snapshot.projectTitle}'..."
        )
        delay(900)

        val projectId = repository.createDefaultProject(
            title = "${snapshot.projectTitle} (Restored)",
            aspectRatio = "9:16"
        )

        _syncStatus.value = _syncStatus.value.copy(
            isSyncing = false,
            syncLog = "Restored '${snapshot.projectTitle}' to local timeline"
        )
        return Result.success(projectId)
    }

    fun toggleAutoSync(enabled: Boolean) {
        _syncStatus.value = _syncStatus.value.copy(isAutoSyncEnabled = enabled)
    }
}
