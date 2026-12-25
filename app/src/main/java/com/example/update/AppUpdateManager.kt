package com.example.update

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Checks GitHub Releases API for newer APK builds, streams the latest `.apk` asset
 * into `cacheDir/updates/`, and launches installation via Android [PackageInstaller].
 */
class AppUpdateManager(
    private val context: Context
) {
    private val appContext: Context = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _uiState = MutableStateFlow<AppUpdateUiState>(AppUpdateUiState.Idle)
    val uiState: StateFlow<AppUpdateUiState> = _uiState.asStateFlow()

    private val _showDialog = MutableStateFlow(false)
    val showDialog: StateFlow<Boolean> = _showDialog.asStateFlow()

    private var downloadJob: Job? = null
    private var lastDownloadedFile: File? = null
    private var pendingPermissionRelease: GitHubReleaseInfo? = null

    init {
        scope.launch {
            UpdateInstallEventBus.events.collect { event ->
                val currentRelease = when (val s = _uiState.value) {
                    is AppUpdateUiState.Installing -> s.release
                    is AppUpdateUiState.InstallLaunched -> s.release
                    is AppUpdateUiState.NeedsInstallPermission -> s.release
                    else -> null
                }
                when (event) {
                    is InstallResultEvent.UserActionLaunched -> {
                        if (currentRelease != null) {
                            _uiState.value = AppUpdateUiState.InstallLaunched(currentRelease)
                        }
                    }

                    is InstallResultEvent.Success -> {
                        cleanupCachedApks()
                        _showDialog.value = false
                        _uiState.value = AppUpdateUiState.UpToDate(
                            currentVersion = BuildConfig.VERSION_NAME,
                            checkedTag = currentRelease?.tagName
                        )
                    }

                    is InstallResultEvent.Failed -> {
                        _uiState.value = AppUpdateUiState.Error(
                            message = event.message,
                            release = currentRelease,
                            cachedApkPath = lastDownloadedFile?.takeIf { it.exists() }?.absolutePath
                        )
                        _showDialog.value = true
                    }
                }
            }
        }
    }

    fun checkForUpdate(
        repoInput: String,
        lastKnownTag: String? = null,
        showDialogIfUpToDateOrError: Boolean = false
    ) {
        val repoSlug = parseGitHubRepoSlug(repoInput.ifBlank { AppUpdateConfig.DEFAULT_GITHUB_REPO })
        if (repoSlug == null) {
            _uiState.value = AppUpdateUiState.RepoNotConfigured
            return
        }

        _uiState.value = AppUpdateUiState.Checking
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                fetchLatestRelease(repoSlug)
            }
            result.fold(
                onSuccess = { release ->
                    val newer = isRemoteTagNewer(
                        remoteTag = release.tagName,
                        currentVersionName = BuildConfig.VERSION_NAME,
                        currentVersionCode = BuildConfig.VERSION_CODE,
                        lastKnownTag = lastKnownTag
                    )
                    if (newer) {
                        _uiState.value = AppUpdateUiState.UpdateAvailable(
                            release = release,
                            currentVersion = BuildConfig.VERSION_NAME
                        )
                        _showDialog.value = true
                    } else {
                        _uiState.value = AppUpdateUiState.UpToDate(
                            currentVersion = BuildConfig.VERSION_NAME,
                            checkedTag = release.tagName
                        )
                        if (!showDialogIfUpToDateOrError) {
                            _showDialog.value = false
                        }
                    }
                },
                onFailure = { error ->
                    val message = error.localizedMessage ?: "Unable to check GitHub Releases."
                    _uiState.value = AppUpdateUiState.Error(message = message)
                    if (showDialogIfUpToDateOrError) {
                        _showDialog.value = true
                    }
                }
            )
        }
    }

    fun startDownloadAndInstall(release: GitHubReleaseInfo) {
        if (downloadJob?.isActive == true) return
        _showDialog.value = true

        downloadJob = scope.launch {
            try {
                _uiState.value = AppUpdateUiState.Downloading(
                    release = release,
                    progress = 0f,
                    downloadedBytes = 0L,
                    totalBytes = release.apkSizeBytes
                )

                val apkFile = withContext(Dispatchers.IO) {
                    downloadApk(release) { downloaded, total ->
                        val ratio = if (total > 0L) (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
                        _uiState.value = AppUpdateUiState.Downloading(
                            release = release,
                            progress = ratio,
                            downloadedBytes = downloaded,
                            totalBytes = total
                        )
                    }
                }
                lastDownloadedFile = apkFile
                proceedToInstall(release, apkFile)
            } catch (_: CancellationException) {
                _uiState.value = AppUpdateUiState.UpdateAvailable(
                    release = release,
                    currentVersion = BuildConfig.VERSION_NAME
                )
            } catch (e: Exception) {
                _uiState.value = AppUpdateUiState.Error(
                    message = e.localizedMessage ?: "Failed to download APK update.",
                    release = release
                )
            }
        }
    }

    fun retryInstallCachedOrDownload(release: GitHubReleaseInfo, cachedApkPath: String?) {
        val existing = cachedApkPath?.let { File(it) }?.takeIf { it.exists() && it.length() > 0L }
            ?: lastDownloadedFile?.takeIf { it.exists() && it.length() > 0L }
        if (existing != null) {
            proceedToInstall(release, existing)
        } else {
            startDownloadAndInstall(release)
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
    }

    fun dismissDialog() {
        if (_uiState.value is AppUpdateUiState.Downloading) return
        _showDialog.value = false
    }

    /**
     * Opens the Android system screen allowing this app to install unknown APKs (API 26+).
     */
    fun openInstallPermissionSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${appContext.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                appContext.startActivity(intent)
            } catch (_: Exception) {
                val fallback = Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { appContext.startActivity(fallback) }
            }
        }
    }

    /**
     * Called when the activity resumes so an update paused for install permission
     * automatically continues once the user enables "Allow from this source".
     */
    fun resumeInstallIfPermissionGranted() {
        val release = pendingPermissionRelease ?: return
        val apkFile = lastDownloadedFile ?: return
        if (!apkFile.exists()) return
        if (canRequestInstalls()) {
            pendingPermissionRelease = null
            proceedToInstall(release, apkFile)
        }
    }

    fun canRequestInstalls(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            appContext.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    private fun proceedToInstall(release: GitHubReleaseInfo, apkFile: File) {
        if (!canRequestInstalls()) {
            pendingPermissionRelease = release
            _uiState.value = AppUpdateUiState.NeedsInstallPermission(
                release = release,
                apkPath = apkFile.absolutePath
            )
            _showDialog.value = true
            return
        }

        _uiState.value = AppUpdateUiState.Installing(release)
        scope.launch {
            val sessionResult = withContext(Dispatchers.IO) {
                installWithPackageInstaller(apkFile)
            }
            sessionResult.onFailure {
                // Fallback to FileProvider VIEW intent if PackageInstaller session fails
                val fallbackResult = launchFileProviderInstaller(apkFile)
                fallbackResult.fold(
                    onSuccess = {
                        _uiState.value = AppUpdateUiState.InstallLaunched(release)
                    },
                    onFailure = { fallbackError ->
                        _uiState.value = AppUpdateUiState.Error(
                            message = fallbackError.localizedMessage
                                ?: it.localizedMessage
                                ?: "Could not start APK installer.",
                            release = release,
                            cachedApkPath = apkFile.absolutePath
                        )
                    }
                )
            }
        }
    }

    private fun installWithPackageInstaller(apkFile: File): Result<Unit> = runCatching {
        val installer = appContext.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setSize(apkFile.length())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_REQUIRED)
            }
        }

        val sessionId = installer.createSession(params)
        installer.openSession(sessionId).use { session ->
            session.openWrite("update_package", 0, apkFile.length()).use { out ->
                FileInputStream(apkFile).use { input ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        out.write(buffer, 0, read)
                    }
                    session.fsync(out)
                }
            }

            val callbackIntent = Intent(appContext, UpdateInstallReceiver::class.java).apply {
                action = UpdateInstallReceiver.ACTION_INSTALL_RESULT
            }
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            val pendingIntent = PendingIntent.getBroadcast(
                appContext,
                sessionId,
                callbackIntent,
                flags
            )
            session.commit(pendingIntent.intentSender)
        }
    }

    private fun launchFileProviderInstaller(apkFile: File): Result<Unit> = runCatching {
        val uri = FileProvider.getUriForFile(
            appContext,
            "${appContext.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        appContext.startActivity(intent)
    }

    private fun fetchLatestRelease(repoSlug: String): Result<GitHubReleaseInfo> = runCatching {
        val endpoint = "${AppUpdateConfig.GITHUB_API_BASE}/$repoSlug/releases/latest"
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 15_000
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", AppUpdateConfig.USER_AGENT)
        }
        try {
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                error("No published GitHub Release found for $repoSlug.")
            }
            if (code == HttpURLConnection.HTTP_FORBIDDEN) {
                error("GitHub API rate limit reached or repository is private (HTTP 403).")
            }
            if (code !in 200..299) {
                error("GitHub Releases API returned HTTP $code.")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)

            val tagName = json.optString("tag_name").trim()
            if (tagName.isEmpty()) error("Release tag_name is missing.")

            val title = json.optString("name").ifBlank { tagName }
            val notes = json.optString("body").trim()
            val htmlUrl = json.optString("html_url").trim()
            val publishedAt = json.optString("published_at").take(10)

            val assets = json.optJSONArray("assets")
                ?: error("This release does not contain any downloadable assets.")

            var apkName: String? = null
            var apkUrl: String? = null
            var apkSize = 0L
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name")
                val url = asset.optString("browser_download_url")
                if (name.endsWith(".apk", ignoreCase = true) && url.startsWith("https://")) {
                    apkName = name
                    apkUrl = url
                    apkSize = asset.optLong("size", 0L)
                    break
                }
            }

            if (apkName == null || apkUrl == null) {
                error("Release $tagName has no .apk asset attached.")
            }

            GitHubReleaseInfo(
                tagName = tagName,
                title = title,
                releaseNotes = notes,
                htmlUrl = htmlUrl,
                publishedAt = publishedAt,
                apkAssetName = apkName,
                apkDownloadUrl = apkUrl,
                apkSizeBytes = apkSize
            )
        } finally {
            conn.disconnect()
        }
    }

    private suspend fun downloadApk(
        release: GitHubReleaseInfo,
        onProgress: (downloaded: Long, total: Long) -> Unit
    ): File {
        val updatesDir = File(appContext.cacheDir, "updates").apply { mkdirs() }
        // Clean older APK downloads first
        updatesDir.listFiles()?.forEach { file ->
            if (file.isFile) runCatching { file.delete() }
        }

        val safeName = release.apkAssetName
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .let { if (it.endsWith(".apk", ignoreCase = true)) it else "$it.apk" }
        val targetFile = File(updatesDir, safeName)

        var currentUrl = release.apkDownloadUrl
        var redirects = 0
        while (redirects < 6) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 20_000
                readTimeout = 30_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/octet-stream")
                setRequestProperty("User-Agent", AppUpdateConfig.USER_AGENT)
            }

            val code = conn.responseCode
            if (code in 300..399) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank() || !location.startsWith("https://")) {
                    error("Unsafe or missing redirect while downloading APK.")
                }
                currentUrl = location
                redirects++
                continue
            }

            if (code !in 200..299) {
                conn.disconnect()
                error("APK download failed with HTTP $code.")
            }

            val totalBytes = conn.contentLengthLong.takeIf { it > 0L } ?: release.apkSizeBytes
            try {
                conn.inputStream.use { input ->
                    FileOutputStream(targetFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var downloaded = 0L
                        var lastEmitMs = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastEmitMs > 120L || downloaded == totalBytes) {
                                lastEmitMs = now
                                withContext(Dispatchers.Main.immediate) {
                                    onProgress(downloaded, totalBytes)
                                }
                            }
                        }
                        output.flush()
                    }
                }
            } finally {
                conn.disconnect()
            }

            if (!targetFile.exists() || targetFile.length() < 4L) {
                error("Downloaded APK file is empty.")
            }
            // Verify standard APK/ZIP signature ("PK\x03\x04")
            val header = ByteArray(4)
            FileInputStream(targetFile).use { it.read(header) }
            val isZip = header[0] == 0x50.toByte() &&
                header[1] == 0x4B.toByte() &&
                header[2] == 0x03.toByte() &&
                header[3] == 0x04.toByte()
            if (!isZip) {
                runCatching { targetFile.delete() }
                error("Downloaded file is not a valid APK package.")
            }
            return targetFile
        }
        error("Too many redirects while downloading APK.")
    }

    private fun cleanupCachedApks() {
        val updatesDir = File(appContext.cacheDir, "updates")
        updatesDir.listFiles()?.forEach { file ->
            if (file.isFile) runCatching { file.delete() }
        }
        lastDownloadedFile = null
    }
}
