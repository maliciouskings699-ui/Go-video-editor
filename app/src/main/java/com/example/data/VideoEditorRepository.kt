package com.example.data

import com.example.data.model.ClipEntity
import com.example.data.model.CloudSnapshotEntity
import com.example.data.model.ExportRecordEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.TrackEntity
import kotlinx.coroutines.flow.Flow

class VideoEditorRepository(private val dao: VideoEditorDao) {

    val allProjects: Flow<List<ProjectEntity>> = dao.getAllProjects()
    val allExportRecords: Flow<List<ExportRecordEntity>> = dao.getAllExportRecords()
    val allCloudSnapshots: Flow<List<CloudSnapshotEntity>> = dao.getAllCloudSnapshots()

    suspend fun getProjectById(projectId: Long): ProjectEntity? = dao.getProjectById(projectId)

    fun observeProjectById(projectId: Long): Flow<ProjectEntity?> = dao.observeProjectById(projectId)

    fun getTracksForProject(projectId: Long): Flow<List<TrackEntity>> = dao.getTracksForProject(projectId)

    fun getClipsForProject(projectId: Long): Flow<List<ClipEntity>> = dao.getClipsForProject(projectId)

    suspend fun getTracksForProjectSync(projectId: Long): List<TrackEntity> = dao.getTracksForProjectSync(projectId)

    suspend fun getClipsForTrack(trackId: Long): List<ClipEntity> = dao.getClipsForTrack(trackId)

    suspend fun insertProject(project: ProjectEntity): Long = dao.insertProject(project)

    suspend fun updateProject(project: ProjectEntity) = dao.updateProject(project)

    suspend fun deleteProject(projectId: Long) {
        dao.deleteClipsForProject(projectId)
        dao.deleteTracksForProject(projectId)
        dao.deleteProject(projectId)
    }

    suspend fun insertTrack(track: TrackEntity): Long = dao.insertTrack(track)

    suspend fun updateTrack(track: TrackEntity) = dao.updateTrack(track)

    suspend fun insertClip(clip: ClipEntity): Long = dao.insertClip(clip)

    suspend fun updateClip(clip: ClipEntity) = dao.updateClip(clip)

    suspend fun deleteClip(clipId: Long) = dao.deleteClip(clipId)

    suspend fun insertExportRecord(record: ExportRecordEntity): Long = dao.insertExportRecord(record)

    suspend fun deleteExportRecord(recordId: Long) = dao.deleteExportRecord(recordId)

    suspend fun insertCloudSnapshot(snapshot: CloudSnapshotEntity): Long = dao.insertCloudSnapshot(snapshot)

    suspend fun createProjectWithImportedVideo(
        title: String,
        uriString: String,
        durationMs: Long,
        aspectRatio: String,
        thumbnailPath: String?,
        resolution: String = "4K",
        fps: Int = 60
    ): Long {
        val now = System.currentTimeMillis()
        val project = ProjectEntity(
            title = title,
            durationMs = durationMs,
            aspectRatio = aspectRatio,
            resolution = resolution,
            fps = fps,
            thumbnailUri = thumbnailPath ?: "",
            createdAt = now,
            updatedAt = now
        )
        val projectId = dao.insertProject(project)

        val videoTrackId = dao.insertTrack(
            TrackEntity(projectId = projectId, trackType = "VIDEO", trackIndex = 0)
        )
        dao.insertTrack(
            TrackEntity(projectId = projectId, trackType = "OVERLAY", trackIndex = 1)
        )
        dao.insertTrack(
            TrackEntity(projectId = projectId, trackType = "AUDIO", trackIndex = 2)
        )
        dao.insertTrack(
            TrackEntity(projectId = projectId, trackType = "TEXT", trackIndex = 3)
        )
        dao.insertTrack(
            TrackEntity(projectId = projectId, trackType = "EFFECT", trackIndex = 4)
        )

        dao.insertClip(
            ClipEntity(
                trackId = videoTrackId,
                projectId = projectId,
                name = title,
                uri = uriString,
                startOffsetMs = 0L,
                durationMs = durationMs,
                sourceInMs = 0L,
                sourceOutMs = durationMs,
                filterName = "Normal"
            )
        )

        return projectId
    }

    suspend fun addVideoClipToProject(
        projectId: Long,
        title: String,
        uriString: String,
        durationMs: Long
    ): Long {
        val tracks = dao.getTracksForProjectSync(projectId)
        val videoTrack = tracks.find { it.trackType == "VIDEO" }
            ?: run {
                val tid = dao.insertTrack(TrackEntity(projectId = projectId, trackType = "VIDEO", trackIndex = 0))
                TrackEntity(id = tid, projectId = projectId, trackType = "VIDEO", trackIndex = 0)
            }
        val existingClips = dao.getClipsForTrack(videoTrack.id)
        val startOffset = existingClips.maxOfOrNull { it.startOffsetMs + it.durationMs } ?: 0L

        val clipId = dao.insertClip(
            ClipEntity(
                trackId = videoTrack.id,
                projectId = projectId,
                name = title,
                uri = uriString,
                startOffsetMs = startOffset,
                durationMs = durationMs,
                sourceInMs = 0L,
                sourceOutMs = durationMs,
                filterName = "Normal"
            )
        )

        val project = dao.getProjectById(projectId)
        if (project != null) {
            val newDuration = maxOf(project.durationMs, startOffset + durationMs)
            dao.updateProject(project.copy(durationMs = newDuration, updatedAt = System.currentTimeMillis()))
        }
        return clipId
    }

    suspend fun addTextClipToProject(
        projectId: Long,
        text: String,
        colorHex: String,
        startOffsetMs: Long,
        durationMs: Long = 3500L
    ): Long {
        val tracks = dao.getTracksForProjectSync(projectId)
        val textTrack = tracks.find { it.trackType == "TEXT" }
            ?: run {
                val tid = dao.insertTrack(TrackEntity(projectId = projectId, trackType = "TEXT", trackIndex = 3))
                TrackEntity(id = tid, projectId = projectId, trackType = "TEXT", trackIndex = 3)
            }
        return dao.insertClip(
            ClipEntity(
                trackId = textTrack.id,
                projectId = projectId,
                name = text.take(18).ifBlank { "Caption" },
                startOffsetMs = startOffsetMs.coerceAtLeast(0L),
                durationMs = durationMs,
                textContent = text,
                textColor = colorHex
            )
        )
    }

    suspend fun createDefaultProject(title: String, aspectRatio: String): Long {
        val now = System.currentTimeMillis()
        val project = ProjectEntity(
            title = title,
            durationMs = 12000L,
            aspectRatio = aspectRatio,
            resolution = "4K",
            fps = 60,
            createdAt = now,
            updatedAt = now
        )
        val projectId = dao.insertProject(project)

        val videoTrackId = dao.insertTrack(
            TrackEntity(projectId = projectId, trackType = "VIDEO", trackIndex = 0)
        )
        dao.insertTrack(
            TrackEntity(projectId = projectId, trackType = "OVERLAY", trackIndex = 1)
        )
        val audioTrackId = dao.insertTrack(
            TrackEntity(projectId = projectId, trackType = "AUDIO", trackIndex = 2)
        )
        val textTrackId = dao.insertTrack(
            TrackEntity(projectId = projectId, trackType = "TEXT", trackIndex = 3)
        )
        dao.insertTrack(
            TrackEntity(projectId = projectId, trackType = "EFFECT", trackIndex = 4)
        )

        dao.insertClip(
            ClipEntity(
                trackId = videoTrackId,
                projectId = projectId,
                name = "Morning Clip.mp4",
                startOffsetMs = 0L,
                durationMs = 6000L,
                sourceInMs = 0L,
                sourceOutMs = 6000L,
                filterName = "Strawberry Milk"
            )
        )
        dao.insertClip(
            ClipEntity(
                trackId = videoTrackId,
                projectId = projectId,
                name = "Golden Hour.mp4",
                startOffsetMs = 6000L,
                durationMs = 6000L,
                sourceInMs = 0L,
                sourceOutMs = 6000L,
                filterName = "Peach Mist",
                transitionType = "Crossfade"
            )
        )
        dao.insertClip(
            ClipEntity(
                trackId = audioTrackId,
                projectId = projectId,
                name = "Soft_LoFi_Beat.mp3",
                startOffsetMs = 0L,
                durationMs = 12000L,
                sourceInMs = 0L,
                sourceOutMs = 12000L,
                volume = 0.8f
            )
        )
        dao.insertClip(
            ClipEntity(
                trackId = textTrackId,
                projectId = projectId,
                name = "Cozy Title",
                startOffsetMs = 1000L,
                durationMs = 4000L,
                textContent = "Made with Go",
                textColor = "#FFFBF8"
            )
        )

        return projectId
    }
}
