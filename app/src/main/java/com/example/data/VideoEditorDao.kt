package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ClipEntity
import com.example.data.model.CloudSnapshotEntity
import com.example.data.model.ExportRecordEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.TrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoEditorDao {

    // --- Projects ---
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :projectId LIMIT 1")
    suspend fun getProjectById(projectId: Long): ProjectEntity?

    @Query("SELECT * FROM projects WHERE id = :projectId LIMIT 1")
    fun observeProjectById(projectId: Long): Flow<ProjectEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Query("DELETE FROM projects WHERE id = :projectId")
    suspend fun deleteProject(projectId: Long)

    // --- Tracks ---
    @Query("SELECT * FROM tracks WHERE projectId = :projectId ORDER BY trackIndex ASC")
    fun getTracksForProject(projectId: Long): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE projectId = :projectId ORDER BY trackIndex ASC")
    suspend fun getTracksForProjectSync(projectId: Long): List<TrackEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrack(track: TrackEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTracks(tracks: List<TrackEntity>): List<Long>

    @Update
    suspend fun updateTrack(track: TrackEntity)

    @Query("DELETE FROM tracks WHERE projectId = :projectId")
    suspend fun deleteTracksForProject(projectId: Long)

    // --- Clips ---
    @Query("SELECT * FROM clips WHERE projectId = :projectId ORDER BY startOffsetMs ASC")
    fun getClipsForProject(projectId: Long): Flow<List<ClipEntity>>

    @Query("SELECT * FROM clips WHERE trackId = :trackId ORDER BY startOffsetMs ASC")
    suspend fun getClipsForTrack(trackId: Long): List<ClipEntity>

    @Query("SELECT * FROM clips WHERE id = :clipId LIMIT 1")
    suspend fun getClipById(clipId: Long): ClipEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClip(clip: ClipEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClips(clips: List<ClipEntity>): List<Long>

    @Update
    suspend fun updateClip(clip: ClipEntity)

    @Query("DELETE FROM clips WHERE id = :clipId")
    suspend fun deleteClip(clipId: Long)

    @Query("DELETE FROM clips WHERE projectId = :projectId")
    suspend fun deleteClipsForProject(projectId: Long)

    // --- Export Records ---
    @Query("SELECT * FROM export_records ORDER BY exportedAt DESC")
    fun getAllExportRecords(): Flow<List<ExportRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExportRecord(record: ExportRecordEntity): Long

    @Query("DELETE FROM export_records WHERE id = :id")
    suspend fun deleteExportRecord(id: Long)

    // --- Cloud Snapshots ---
    @Query("SELECT * FROM cloud_snapshots ORDER BY syncedAt DESC")
    fun getAllCloudSnapshots(): Flow<List<CloudSnapshotEntity>>

    @Query("SELECT * FROM cloud_snapshots WHERE projectId = :projectId ORDER BY version DESC")
    fun getSnapshotsForProject(projectId: Long): Flow<List<CloudSnapshotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCloudSnapshot(snapshot: CloudSnapshotEntity): Long

    @Query("DELETE FROM cloud_snapshots WHERE id = :id")
    suspend fun deleteCloudSnapshot(id: Long)
}
