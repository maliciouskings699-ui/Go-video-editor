package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val durationMs: Long = 15000L,
    val aspectRatio: String = "9:16", // 9:16, 16:9, 1:1, 4:5
    val resolution: String = "1080p", // 720p, 1080p, 4K
    val fps: Int = 30,
    val thumbnailUri: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isCloudSynced: Boolean = false,
    val cloudBackupId: String? = null
)

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val trackType: String, // VIDEO, OVERLAY, AUDIO, TEXT, EFFECT
    val trackIndex: Int,
    val isMuted: Boolean = false,
    val isLocked: Boolean = false,
    val volume: Float = 1.0f
)

@Entity(tableName = "clips")
data class ClipEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackId: Long,
    val projectId: Long,
    val name: String,
    val uri: String = "",
    val startOffsetMs: Long = 0L,
    val durationMs: Long = 5000L,
    val sourceInMs: Long = 0L,
    val sourceOutMs: Long = 5000L,
    val speed: Float = 1.0f,
    val volume: Float = 1.0f,
    val filterName: String = "Normal", // Normal, Gemini Glow, Cloudy Mist, Teal Orange, Cyberpunk, Film 35mm
    val transitionType: String = "None", // None, Crossfade, Glitch, Flash, Zoom, Slide
    val textContent: String = "",
    val textColor: String = "#FFFFFF",
    val cropRatio: String = "Fit"
)

@Entity(tableName = "export_records")
data class ExportRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val projectTitle: String,
    val filePath: String,
    val resolution: String,
    val fps: Int,
    val fileSizeBytes: Long,
    val durationMs: Long,
    val exportedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cloud_snapshots")
data class CloudSnapshotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val projectTitle: String,
    val snapshotJson: String,
    val version: Int,
    val sizeBytes: Long,
    val syncedAt: Long = System.currentTimeMillis()
)
