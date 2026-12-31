package com.example.data.reels

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

/**
 * Lightweight LRU disk cache & background prefetcher for Reels MP4 streams.
 *
 * Ensures at least 2–3 upcoming reels play instantly with ZERO network usage
 * even when the user goes offline or turns off mobile data.
 */
object ReelVideoCacheManager {

    private const val CACHE_DIR_NAME = "video_cache"
    private const val MIN_VALID_BYTES = 32L * 1024L // 32 KB minimum for a valid video file
    private const val MAX_SINGLE_FILE_BYTES = 9L * 1024L * 1024L // 9 MB cap per reel clip
    private const val MAX_CACHE_BYTES_NORMAL = 85L * 1024L * 1024L // 85 MB LRU cap
    private const val MAX_CACHE_BYTES_SAVER = 36L * 1024L * 1024L // 36 MB cap in Data Saver mode

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val downloadSemaphore = Semaphore(1) // Single worker keeps slow networks responsive
    private val inFlightUrls = ConcurrentHashMap.newKeySet<String>()

    @Volatile
    private var cacheDir: File? = null

    @Volatile
    var isDataSaverEnabled: Boolean = false

    private val _cacheVersion = MutableStateFlow(0)
    val cacheVersion: StateFlow<Int> = _cacheVersion.asStateFlow()

    private val _cacheSizeBytes = MutableStateFlow(0L)
    val cacheSizeBytes: StateFlow<Long> = _cacheSizeBytes.asStateFlow()

    fun init(context: Context) {
        val dir = File(context.applicationContext.cacheDir, CACHE_DIR_NAME).apply { mkdirs() }
        cacheDir = dir
        scope.launch {
            cleanupTempFiles()
            enforceMaxSize()
            refreshCacheSize()
        }
    }

    fun isRemoteUrl(url: String): Boolean {
        val lower = url.trim().lowercase()
        return lower.startsWith("http://") || lower.startsWith("https://")
    }

    fun getCachedFile(url: String): File? {
        val dir = cacheDir ?: return null
        if (!isRemoteUrl(url)) return null
        val file = fileForUrl(dir, url)
        return if (file.exists() && file.length() >= MIN_VALID_BYTES) {
            runCatching { file.setLastModified(System.currentTimeMillis()) }
            file
        } else {
            null
        }
    }

    fun isCached(url: String): Boolean {
        val dir = cacheDir ?: return false
        if (!isRemoteUrl(url)) return File(url).exists()
        val file = fileForUrl(dir, url)
        return file.exists() && file.length() >= MIN_VALID_BYTES
    }

    fun ensureCached(url: String) {
        if (!isRemoteUrl(url) || isCached(url)) return
        enqueueDownload(url)
    }

    /**
     * Prefetches up to [maxCount] upcoming reel video URLs sequentially in the background
     * so 2–3 reels are always ready for instant playback even if network drops.
     */
    fun prefetch(urls: List<String>, maxCount: Int = 3) {
        val targetCount = if (isDataSaverEnabled) maxCount.coerceAtMost(2) else maxCount.coerceAtLeast(1)
        val candidates = urls
            .asSequence()
            .filter { isRemoteUrl(it) }
            .distinct()
            .take(targetCount)
            .toList()
        candidates.forEach { url ->
            if (!isCached(url)) {
                enqueueDownload(url)
            }
        }
    }

    fun clearCache() {
        val dir = cacheDir ?: return
        scope.launch {
            dir.listFiles()?.forEach { f ->
                if (f.isFile) runCatching { f.delete() }
            }
            refreshCacheSize()
            _cacheVersion.value += 1
        }
    }

    fun formatBytes(bytes: Long): String {
        return when {
            bytes < 1024L -> "$bytes B"
            bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
            else -> "%.1f MB".format(bytes / (1024.0 * 1024.0))
        }
    }

    private fun enqueueDownload(url: String) {
        val dir = cacheDir ?: return
        if (!inFlightUrls.add(url)) return
        scope.launch {
            try {
                downloadSemaphore.withPermit {
                    val target = fileForUrl(dir, url)
                    if (target.exists() && target.length() >= MIN_VALID_BYTES) return@withPermit
                    val tmp = File(dir, "${target.name}.tmp")
                    val success = downloadToTempFile(url, tmp)
                    if (success && tmp.exists() && tmp.length() >= MIN_VALID_BYTES) {
                        if (target.exists()) runCatching { target.delete() }
                        val renamed = tmp.renameTo(target)
                        if (renamed) {
                            runCatching { target.setLastModified(System.currentTimeMillis()) }
                            enforceMaxSize()
                            refreshCacheSize()
                            _cacheVersion.value += 1
                        } else {
                            runCatching { tmp.delete() }
                        }
                    } else {
                        runCatching { tmp.delete() }
                    }
                }
            } finally {
                inFlightUrls.remove(url)
            }
        }
    }

    private fun downloadToTempFile(urlStr: String, tmpFile: File): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 9_000
                readTimeout = 16_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "ChatVibe/1.0")
            }
            val code = conn.responseCode
            if (code !in 200..299) return false

            val contentLength = conn.contentLengthLong
            if (contentLength > MAX_SINGLE_FILE_BYTES) {
                return false
            }

            var totalRead = 0L
            val buffer = ByteArray(16 * 1024)
            conn.inputStream.use { input ->
                tmpFile.outputStream().use { output ->
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        totalRead += read
                        if (totalRead > MAX_SINGLE_FILE_BYTES) {
                            return false
                        }
                        output.write(buffer, 0, read)
                    }
                }
            }
            totalRead >= MIN_VALID_BYTES
        } catch (_: Exception) {
            false
        } finally {
            runCatching { conn?.disconnect() }
        }
    }

    private fun cleanupTempFiles() {
        val dir = cacheDir ?: return
        dir.listFiles()?.forEach { f ->
            if (f.isFile && f.name.endsWith(".tmp")) runCatching { f.delete() }
        }
    }

    private fun enforceMaxSize() {
        val dir = cacheDir ?: return
        val maxBytes = if (isDataSaverEnabled) MAX_CACHE_BYTES_SAVER else MAX_CACHE_BYTES_NORMAL
        val files = dir.listFiles()?.filter { it.isFile && it.name.endsWith(".mp4") }.orEmpty()
        var total = files.sumOf { it.length() }
        if (total <= maxBytes) return

        val oldestFirst = files.sortedBy { it.lastModified() }
        for (file in oldestFirst) {
            if (total <= maxBytes) break
            val len = file.length()
            if (runCatching { file.delete() }.getOrDefault(false)) {
                total -= len
            }
        }
    }

    private fun refreshCacheSize() {
        val dir = cacheDir ?: return
        val total = dir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".mp4") }
            ?.sumOf { it.length() }
            ?: 0L
        _cacheSizeBytes.value = total
    }

    private fun fileForUrl(dir: File, url: String): File {
        val digest = MessageDigest.getInstance("SHA-256").digest(url.toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }.take(32)
        return File(dir, "$hex.mp4")
    }
}
