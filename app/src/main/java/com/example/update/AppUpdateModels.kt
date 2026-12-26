package com.example.update

/**
 * GitHub repository configuration for in-app update checks.
 *
 * Defaults to [DEFAULT_GITHUB_REPO] (`dd1848631-source/chatlife`), and can also be overridden
 * at runtime from Settings → App Updates. Accepts `owner/repo` or a full GitHub URL.
 */
object AppUpdateConfig {
    const val DEFAULT_GITHUB_REPO: String = "dd1848631-source/chatlife"
    const val GITHUB_API_BASE: String = "https://api.github.com/repos"
    const val USER_AGENT: String = "ChatVibe-Android-Updater"
}

data class GitHubReleaseInfo(
    val tagName: String,
    val title: String,
    val releaseNotes: String,
    val htmlUrl: String,
    val publishedAt: String,
    val apkAssetName: String,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long
)

sealed interface AppUpdateUiState {
    data object Idle : AppUpdateUiState
    data object Checking : AppUpdateUiState
    data object RepoNotConfigured : AppUpdateUiState
    data class UpToDate(val currentVersion: String, val checkedTag: String?) : AppUpdateUiState
    data class UpdateAvailable(
        val release: GitHubReleaseInfo,
        val currentVersion: String
    ) : AppUpdateUiState

    data class Downloading(
        val release: GitHubReleaseInfo,
        val progress: Float,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : AppUpdateUiState

    data class NeedsInstallPermission(
        val release: GitHubReleaseInfo,
        val apkPath: String
    ) : AppUpdateUiState

    data class Installing(
        val release: GitHubReleaseInfo
    ) : AppUpdateUiState

    data class InstallLaunched(
        val release: GitHubReleaseInfo
    ) : AppUpdateUiState

    data class Error(
        val message: String,
        val release: GitHubReleaseInfo? = null,
        val cachedApkPath: String? = null
    ) : AppUpdateUiState
}

/**
 * Normalizes user input such as:
 * - "owner/repo"
 * - "https://github.com/owner/repo"
 * - "https://github.com/owner/repo/releases"
 * - "https://api.github.com/repos/owner/repo/releases/latest"
 * into `"owner/repo"`, or null if invalid.
 */
fun parseGitHubRepoSlug(rawInput: String): String? {
    val trimmed = rawInput.trim().trimEnd('/')
    if (trimmed.isEmpty()) return null

    val withoutPrefix = trimmed
        .removePrefix("https://api.github.com/repos/")
        .removePrefix("http://api.github.com/repos/")
        .removePrefix("https://github.com/")
        .removePrefix("http://github.com/")
        .removePrefix("github.com/")
        .removeSuffix(".git")
        .trim('/')

    val parts = withoutPrefix.split('/').filter { it.isNotBlank() }
    if (parts.size < 2) return null

    val owner = parts[0]
    val repo = parts[1]
    val validPattern = Regex("^[A-Za-z0-9._-]+$")
    return if (validPattern.matches(owner) && validPattern.matches(repo)) {
        "$owner/$repo"
    } else {
        null
    }
}

/**
 * Determines whether [remoteTag] represents a newer release than the installed app.
 *
 * Supports:
 * 1. SemVer tags: `v1.0.1`, `1.2.0`, `2.0` (compared against [currentVersionName]).
 * 2. GitHub Actions tags from `.github/workflows/build-apk.yml`:
 *    `debug-apk-build-<runNumber>-<runAttempt>` (compared against [currentVersionCode]
 *    and [lastSkippedOrInstalledTag]).
 * 3. Any non-matching tag that differs from [currentVersionName] and `v$currentVersionName`
 *    if not equal to [lastSkippedOrInstalledTag].
 */
fun isRemoteTagNewer(
    remoteTag: String,
    currentVersionName: String,
    currentVersionCode: Int,
    lastKnownTag: String? = null
): Boolean {
    val cleanRemote = remoteTag.trim()
    if (cleanRemote.isEmpty()) return false
    if (!lastKnownTag.isNullOrBlank() && cleanRemote.equals(lastKnownTag.trim(), ignoreCase = true)) {
        return false
    }

    // Case 1: Workflow build tag `debug-apk-build-<run>-<attempt>`
    val workflowRegex = Regex("""^debug-apk-build-(\d+)(?:-(\d+))?$""", RegexOption.IGNORE_CASE)
    val remoteWorkflow = workflowRegex.matchEntire(cleanRemote)
    if (remoteWorkflow != null) {
        val remoteRun = remoteWorkflow.groupValues[1].toIntOrNull() ?: return false
        val remoteAttempt = remoteWorkflow.groupValues[2].toIntOrNull() ?: 1
        val knownWorkflow = lastKnownTag?.trim()?.let { workflowRegex.matchEntire(it) }
        if (knownWorkflow != null) {
            val knownRun = knownWorkflow.groupValues[1].toIntOrNull() ?: 0
            val knownAttempt = knownWorkflow.groupValues[2].toIntOrNull() ?: 0
            return remoteRun > knownRun || (remoteRun == knownRun && remoteAttempt > knownAttempt)
        }
        return remoteRun > currentVersionCode || (remoteRun == currentVersionCode && remoteAttempt > 1)
    }

    // Case 2: Standard SemVer-like numeric comparison
    val remoteParts = extractVersionParts(cleanRemote)
    val localParts = extractVersionParts(currentVersionName)
    if (remoteParts != null && localParts != null) {
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r != l) return r > l
        }
        return false
    }

    // Case 3: Fallback — different tag name
    val strippedRemote = cleanRemote.removePrefix("v").removePrefix("V")
    val strippedLocal = currentVersionName.trim().removePrefix("v").removePrefix("V")
    return !strippedRemote.equals(strippedLocal, ignoreCase = true)
}

private fun extractVersionParts(tag: String): List<Int>? {
    val cleaned = tag.trim()
        .removePrefix("v")
        .removePrefix("V")
        .substringBefore('-')
        .substringBefore('+')
    if (cleaned.isEmpty()) return null
    val segments = cleaned.split('.')
    if (segments.isEmpty()) return null
    val nums = segments.map { it.toIntOrNull() ?: return null }
    return nums
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    return when {
        mb >= 1.0 -> String.format(java.util.Locale.US, "%.1f MB", mb)
        kb >= 1.0 -> String.format(java.util.Locale.US, "%.0f KB", kb)
        else -> "$bytes B"
    }
}
