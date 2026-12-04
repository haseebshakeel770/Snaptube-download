package com.pro.videodownloader.data.download

import android.content.Context
import android.util.Log
import com.pro.videodownloader.data.local.DownloadEntity
import com.pro.videodownloader.data.repository.DownloadRepository
import com.pro.videodownloader.utils.Constants
import com.pro.videodownloader.utils.computePercent
import com.pro.videodownloader.utils.getDownloadsDirectory
import com.pro.videodownloader.utils.getMoviesDirectory
import com.pro.videodownloader.utils.getMusicDirectory
import com.pro.videodownloader.utils.sanitizeFileName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * ============================================================
 * DownloadManager — The heart of the download engine
 * ============================================================
 *
 * Responsibilities:
 *  - Queue + start downloads
 *  - Stream bytes to disk with progress callbacks
 *  - Pause / resume / cancel
 *  - Update Room DB (progress + status)
 *  - Show notifications via DownloadNotificationHelper
 *  - Resume partial downloads using HTTP Range headers
 *
 * Design notes:
 *  - Uses OkHttp for streaming (works with any direct media URL)
 *  - One coroutine Job per download (tracked in `jobs` map)
 *  - Concurrency: up to 3 parallel downloads (configurable)
 *  - All DB access is offloaded to Dispatchers.IO
 */
class DownloadManager(
    private val context: Context,
    private val repository: DownloadRepository,
    private val notificationHelper: DownloadNotificationHelper
) {

    companion object {
        private const val TAG = "DownloadManager"
        private const val MAX_CONCURRENT_DOWNLOADS = 3
    }

    // ============================================================
    // STATE
    // ============================================================

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val jobs = ConcurrentHashMap<Long, Job>()
    private val pausedIds = ConcurrentHashMap.newKeySet<Long>()
    private val cancelledIds = ConcurrentHashMap.newKeySet<Long>()

    /** Live set of active download IDs — used by UI for badges. */
    private val _activeIds = MutableStateFlow<Set<Long>>(emptySet())
    val activeIds: StateFlow<Set<Long>> = _activeIds.asStateFlow()

    /** OkHttpClient — shared for connection pooling. */
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(Constants.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(Constants.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .retryOnConnectionFailure(true)
        .build()

    // ============================================================
    // PUBLIC API
    // ============================================================

    /**
     * Enqueue a new download and (if capacity allows) start it immediately.
     * Returns the DB row ID.
     */
    suspend fun enqueue(
        url: String,
        fileName: String,
        mimeType: String,
        isAudioOnly: Boolean,
        title: String? = null,
        thumbnailUrl: String? = null,
        quality: String? = null,
        durationMs: Long = 0L
    ): Long {
        val sanitized = fileName.sanitizeFileName()
        val entity = DownloadEntity(
            url = url,
            fileName = sanitized,
            filePath = null,
            mimeType = mimeType,
            status = DownloadEntity.STATUS_PENDING,
            isAudioOnly = isAudioOnly,
            title = title,
            thumbnailUrl = thumbnailUrl,
            quality = quality,
            durationMs = durationMs
        )
        val id = repository.insert(entity)
        Log.d(TAG, "Enqueued download #$id: $sanitized")

        // Respect concurrency limit
        if (_activeIds.value.size < MAX_CONCURRENT_DOWNLOADS) {
            start(id)
        }
        return id
    }

    /**
     * Start (or resume) a download.
     */
    fun start(id: Long) {
        if (jobs[id]?.isActive == true) return
        pausedIds.remove(id)
        cancelledIds.remove(id)

        val job = scope.launch {
            try {
                runDownload(id)
            } catch (t: Throwable) {
                Log.e(TAG, "Download #$id crashed", t)
                repository.markFailed(id, t.message ?: "Unknown error")
            } finally {
                jobs.remove(id)
                _activeIds.update { it - id }
                scheduleNext()
            }
        }
        jobs[id] = job
        _activeIds.update { it + id }
    }

    /**
     * Pause an active download. The partial file is kept for resume.
     */
    fun pause(id: Long) {
        pausedIds.add(id)
        jobs[id]?.cancel()
        jobs.remove(id)
        scope.launch {
            repository.updateStatus(id, DownloadEntity.STATUS_PAUSED)
        }
        Log.d(TAG, "Paused #$id")
    }

    /**
     * Cancel a download — deletes partial file and DB row.
     */
    fun cancel(id: Long) {
        cancelledIds.add(id)
        jobs[id]?.cancel()
        jobs.remove(id)
        scope.launch {
            repository.updateStatus(id, DownloadEntity.STATUS_CANCELLED)
        }
        Log.d(TAG, "Cancelled #$id")
    }

    /**
     * Retry a failed download — resets error and starts fresh.
     */
    suspend fun retry(id: Long) {
        val existing = repository.getById(id) ?: return
        val reset = existing.copy(
            status = DownloadEntity.STATUS_PENDING,
            progress = 0,
            fileSizeDownloaded = 0L,
            errorMessage = null,
            updatedAt = System.currentTimeMillis()
        )
        repository.update(reset)
        start(id)
    }

    /**
     * Delete a download — cancels if active, deletes file + DB row.
     */
    suspend fun delete(id: Long) {
        cancel(id)
        val entity = repository.getById(id) ?: return
        entity.filePath?.let { path ->
            try {
                val f = File(path)
                if (f.exists()) f.delete()
            } catch (e: Exception) {
                Log.w(TAG, "Could not delete file: $path", e)
            }
        }
        repository.deleteById(id)
    }

    // ============================================================
    // CORE DOWNLOAD LOOP
    // ============================================================

    private suspend fun runDownload(id: Long) {
        val entity = repository.getById(id) ?: return
        if (entity.status == DownloadEntity.STATUS_COMPLETED) return

        repository.updateStatus(id, DownloadEntity.STATUS_DOWNLOADING)

        val targetDir = pickDirectory(entity.isAudioOnly)
        val finalFile = File(targetDir, entity.fileName)
        val partialFile = File(targetDir, "${entity.fileName}.part")

        // If a partial file exists, resume from its size
        val resumeFrom = if (partialFile.exists()) partialFile.length() else 0L

        val requestBuilder = Request.Builder()
            .url(entity.url)
            .header("User-Agent", "Mozilla/5.0 (VideoDownloader/1.0)")

        if (resumeFrom > 0L) {
            requestBuilder.header("Range", "bytes=$resumeFrom-")
        }

        val response = try {
            httpClient.newCall(requestBuilder.build()).execute()
        } catch (t: Throwable) {
            repository.markFailed(id, t.message ?: "Connection failed")
            notificationHelper.showFailedNotification(entity, t.message)
            return
        }

        response.use { resp ->
            if (!resp.isSuccessful) {
                val err = "HTTP ${resp.code}"
                repository.markFailed(id, err)
                notificationHelper.showFailedNotification(entity, err)
                return
            }

            val body = resp.body ?: run {
                repository.markFailed(id, "Empty response body")
                return
            }

            val contentLength = body.contentLength()
            val totalSize = if (contentLength > 0) resumeFrom + contentLength else 0L

            // Update DB with total size
            repository.update(
                entity.copy(
                    fileSizeTotal = totalSize,
                    fileSizeDownloaded = resumeFrom,
                    status = DownloadEntity.STATUS_DOWNLOADING
                )
            )

            var downloaded = resumeFrom
            var lastUpdate = System.currentTimeMillis()
            var lastBytes = downloaded
            var lastSpeedCalc = lastUpdate

            // Open output stream in append mode if resuming
            val fos = FileOutputStream(partialFile, resumeFrom > 0L)
            val input: InputStream = body.byteStream()

            try {
                val buffer = ByteArray(Constants.DEFAULT_BUFFER_SIZE)
                var bytesRead: Int

                while (scope.isActive && !cancelledIds.contains(id) && !pausedIds.contains(id)) {
                    bytesRead = input.read(buffer)
                    if (bytesRead == -1) break

                    fos.write(buffer, 0, bytesRead)
                    downloaded += bytesRead

                    val now = System.currentTimeMillis()
                    if (now - lastUpdate >= Constants.DEFAULT_PROGRESS_UPDATE_INTERVAL) {
                        val progress = computePercent(downloaded, totalSize)
                        repository.updateProgress(id, downloaded, progress)

                        // Compute speed
                        val elapsed = (now - lastSpeedCalc).coerceAtLeast(1L)
                        val speed = ((downloaded - lastBytes) * 1000L) / elapsed
                        lastBytes = downloaded
                        lastSpeedCalc = now

                        // Update notification
                        notificationHelper.showProgressNotification(
                            entity.copy(
                                fileSizeDownloaded = downloaded,
                                fileSizeTotal = totalSize,
                                progress = progress,
                                status = DownloadEntity.STATUS_DOWNLOADING
                            ),
                            speed
                        )

                        lastUpdate = now
                    }
                }
            } finally {
                try { fos.flush() } catch (_: Exception) {}
                try { fos.close() } catch (_: Exception) {}
                try { input.close() } catch (_: Exception) {}
            }

            // ============ HANDLE RESULT ============

            if (cancelledIds.contains(id)) {
                partialFile.delete()
                return
            }

            if (pausedIds.contains(id)) {
                Log.d(TAG, "Paused at $downloaded bytes (kept .part file)")
                return
            }

            // Completed! Rename .part → final
            if (partialFile.exists()) {
                if (finalFile.exists()) finalFile.delete()
                val renamed = partialFile.renameTo(finalFile)
                if (!renamed) {
                    repository.markFailed(id, "Could not finalize file")
                    return
                }
            }

            repository.markCompleted(id, finalFile.absolutePath)
            val finished = entity.copy(
                filePath = finalFile.absolutePath,
                fileSizeTotal = downloaded,
                fileSizeDownloaded = downloaded,
                progress = 100,
                status = DownloadEntity.STATUS_COMPLETED
            )
            notificationHelper.showCompletedNotification(finished)
            Log.d(TAG, "Completed #$id → ${finalFile.absolutePath}")
        }
    }

    // ============================================================
    // HELPERS
    // ============================================================

    private fun pickDirectory(isAudio: Boolean): File {
        return if (isAudio) getMusicDirectory() else getMoviesDirectory()
    }

    private suspend fun scheduleNext() {
        // Start any PENDING downloads if capacity frees up
        if (_activeIds.value.size >= MAX_CONCURRENT_DOWNLOADS) return
        delay(200L) // small delay to let jobs map settle
        // Optional: query PENDING from DB and start automatically
        // Left as extension point for future queuing UI.
    }
}
