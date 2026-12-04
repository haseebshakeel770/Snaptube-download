package com.pro.videodownloader.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * ============================================================
 * DownloadDao — Room DAO
 * ============================================================
 *
 * All database queries for download records.
 * Returns Flow where live updates are needed (UI screens).
 */
@Dao
interface DownloadDao {

    // ============================================================
    // INSERT / UPDATE
    // ============================================================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(download: DownloadEntity): Long

    @Update
    suspend fun update(download: DownloadEntity)

    @Delete
    suspend fun delete(download: DownloadEntity)

    // ============================================================
    // QUERIES
    // ============================================================

    @Query("SELECT * FROM downloads ORDER BY createdAt DESC")
    fun getAllDownloads(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE status = :status ORDER BY createdAt DESC")
    fun getDownloadsByStatus(status: String): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE isAudioOnly = :isAudio ORDER BY createdAt DESC")
    fun getDownloadsByType(isAudio: Boolean): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE status = 'COMPLETED' ORDER BY completedAt DESC")
    fun getCompletedDownloads(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE status IN ('DOWNLOADING','PENDING','PAUSED') ORDER BY createdAt DESC")
    fun getActiveDownloads(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE id = :id LIMIT 1")
    suspend fun getDownloadById(id: Long): DownloadEntity?

    @Query("SELECT * FROM downloads WHERE id = :id LIMIT 1")
    fun observeDownloadById(id: Long): Flow<DownloadEntity?>

    @Query("SELECT * FROM downloads ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentDownloads(limit: Int): Flow<List<DownloadEntity>>

    // ============================================================
    // DELETE / CLEAR
    // ============================================================

    @Query("DELETE FROM downloads WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM downloads WHERE status = 'COMPLETED'")
    suspend fun clearCompleted()

    @Query("DELETE FROM downloads")
    suspend fun clearAll()

    // ============================================================
    // PROGRESS UPDATES (lightweight, called often)
    // ============================================================

    @Query("UPDATE downloads SET fileSizeDownloaded = :downloaded, progress = :progress, updatedAt = :timestamp WHERE id = :id")
    suspend fun updateProgress(id: Long, downloaded: Long, progress: Int, timestamp: Long)

    @Query("UPDATE downloads SET status = :status, updatedAt = :timestamp WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, timestamp: Long)

    @Query("UPDATE downloads SET status = :status, filePath = :path, completedAt = :completedAt, updatedAt = :completedAt WHERE id = :id")
    suspend fun markCompleted(id: Long, status: String, path: String, completedAt: Long)

    @Query("UPDATE downloads SET status = :status, errorMessage = :error, retryCount = retryCount + 1, updatedAt = :timestamp WHERE id = :id")
    suspend fun markFailed(id: Long, status: String, error: String, timestamp: Long)
}
