package com.pro.videodownloader.data.repository

import com.pro.videodownloader.data.local.DownloadDao
import com.pro.videodownloader.data.local.DownloadEntity
import kotlinx.coroutines.flow.Flow

/**
 * ============================================================
 * DownloadRepository — Bridge between Room and ViewModels
 * ============================================================
 *
 * Exposes all DAO operations as suspend functions or Flows.
 * UI layer never touches DAO directly — always goes through this repo.
 */
class DownloadRepository(private val dao: DownloadDao) {

    // ============================================================
    // LIVE STREAMS (for UI)
    // ============================================================

    fun observeAll(): Flow<List<DownloadEntity>> = dao.getAllDownloads()

    fun observeActive(): Flow<List<DownloadEntity>> = dao.getActiveDownloads()

    fun observeCompleted(): Flow<List<DownloadEntity>> = dao.getCompletedDownloads()

    fun observeByStatus(status: String): Flow<List<DownloadEntity>> = dao.getDownloadsByStatus(status)

    fun observeByType(isAudio: Boolean): Flow<List<DownloadEntity>> = dao.getDownloadsByType(isAudio)

    fun observeRecent(limit: Int = 5): Flow<List<DownloadEntity>> = dao.getRecentDownloads(limit)

    fun observeById(id: Long): Flow<DownloadEntity?> = dao.observeDownloadById(id)

    // ============================================================
    // ONE-OFF READS
    // ============================================================

    suspend fun getById(id: Long): DownloadEntity? = dao.getDownloadById(id)

    // ============================================================
    // WRITE OPERATIONS
    // ============================================================

    suspend fun insert(download: DownloadEntity): Long = dao.insert(download)

    suspend fun update(download: DownloadEntity) = dao.update(download)

    suspend fun updateProgress(id: Long, downloaded: Long, progress: Int) {
        dao.updateProgress(id, downloaded, progress, System.currentTimeMillis())
    }

    suspend fun updateStatus(id: Long, status: String) {
        dao.updateStatus(id, status, System.currentTimeMillis())
    }

    suspend fun markCompleted(id: Long, path: String) {
        dao.markCompleted(
            id = id,
            status = DownloadEntity.STATUS_COMPLETED,
            path = path,
            completedAt = System.currentTimeMillis()
        )
    }

    suspend fun markFailed(id: Long, error: String) {
        dao.markFailed(
            id = id,
            status = DownloadEntity.STATUS_FAILED,
            error = error,
            timestamp = System.currentTimeMillis()
        )
    }

    // ============================================================
    // DELETE / CLEAR
    // ============================================================

    suspend fun delete(download: DownloadEntity) = dao.delete(download)

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun clearCompleted() = dao.clearCompleted()

    suspend fun clearAll() = dao.clearAll()
}
