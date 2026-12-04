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

class DownloadManager(
    private val context: Context,
    private val repository: DownloadRepository,
    private val notificationHelper: DownloadNotificationHelper
) {

    companion object {
        private const val TAG = "DownloadManager"
        private const val MAX_CONCURRENT_DOWNLOADS = 3
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val jobs = ConcurrentHashMap<Long, Job>()
    private val pausedIds = ConcurrentHashMap.newKeySet<Long>()
    private val cancelledIds = ConcurrentHashMap.newKeySet<Long>()

    private val _activeIds = MutableStateFlow<Set<Long>>(emptySet())
    val activeIds: StateFlow<Set<Long>> = _activeIds.asStateFlow()

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(Constants.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(Constants.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .retryOnConnectionFailure(true)
        .build()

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

        if (_activeIds.value.size < MAX_CONCURRENT_DOWNLOADS) {
            start(id)
        }
        return id
    }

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

    fun pause(id: Long) {
        pausedIds.add(id)
        jobs[id]?.cancel()
        jobs.remove(id)
        scope.launch {
            repository.updateStatus(id, DownloadEntity.STATUS_PAUSED)
        }
        Log.d(TAG, "Paused #$id")
    }

    fun cancel(id: Long) {
        cancelledIds.add(id)
        jobs[id]?.cancel()
        jobs.remove(id)
        scope.launch {
            repository.updateStatus(id, DownloadEntity.STATUS_CANCELLED)
        }
        Log.d(TAG, "Cancelled #$id")
    }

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

    private suspend fun runDownload(id: Long) {
        val entity = repository.getById(id) ?: return
        if (entity.status == DownloadEntity.STATUS_COMPLETED) return

        repository.updateStatus(id, DownloadEntity.STATUS_DOWNLOADING)

        val targetDir = pickDirectory(entity.isAudioOnly)
        val finalFile = File(targetDir, entity.fileName)
        val partialFile = File(targetDir, "${entity.fileName}.part")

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
            
            // ✅ FIX: Added else branch for safety
            val totalSize = if (contentLength > 0) {
                resumeFrom + contentLength
            } else {
                0L 
            }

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

                        val elapsed = (now - lastSpeedCalc).coerceAtLeast(1L)
                        val speed = ((downloaded - lastBytes) * 1000L) / elapsed
                        lastBytes = downloaded
                        lastSpeedCalc = now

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

            if (cancelledIds.contains(id)) {
                partialFile.delete()
                return
            }

            if (pausedIds.contains(id)) {
                Log.d(TAG, "Paused at $downloaded bytes (kept .part file)")
                return
            }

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

    private fun pickDirectory(isAudio: Boolean): File {
        return if (isAudio) getMusicDirectory() else getMoviesDirectory()
    }

    private suspend fun scheduleNext() {
        if (_activeIds.value.size >= MAX_CONCURRENT_DOWNLOADS) return
        delay(200L) 
    }
}
