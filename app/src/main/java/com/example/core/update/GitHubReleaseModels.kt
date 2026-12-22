package com.example.core.update

import java.io.File

data class GitHubReleaseAsset(
    val name: String,
    val downloadUrl: String,
    val contentType: String,
    val sizeBytes: Long,
    val digest: String? = null // GitHub API format: "sha256:<hex>"
) {
    /** Extracts normalized lowercase 64-char SHA-256 hex digest if present on the asset. */
    val sha256Hex: String?
        get() = digest
            ?.trim()
            ?.removePrefix("sha256:")
            ?.lowercase()
            ?.takeIf { it.length == 64 && it.all { c -> c in '0'..'9' || c in 'a'..'f' } }
}

data class GitHubRelease(
    val tagName: String,
    val name: String,
    val bodyMarkdown: String,
    val htmlUrl: String,
    val publishedAt: String,
    val isDraft: Boolean = false,
    val isPrerelease: Boolean = false,
    val assets: List<GitHubReleaseAsset> = emptyList()
) {
    val parsedVersion: SemVer? get() = SemVer.parse(tagName)

    val displayTitle: String
        get() = name.ifBlank { tagName }

    val formattedDate: String
        get() = publishedAt.take(10).takeIf { it.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) } ?: publishedAt

    val summaryLine: String
        get() = bodyMarkdown
            .lines()
            .map { it.trim() }
            .firstOrNull { line ->
                line.isNotEmpty() &&
                    !line.startsWith("#") &&
                    !line.startsWith("```") &&
                    !line.startsWith("|") &&
                    !line.startsWith("---") &&
                    !line.startsWith("<!--")
            }
            ?.removePrefix("- ")
            ?.removePrefix("* ")
            ?.replace(Regex("\\*\\*|__|`|~~"), "")
            ?.take(140)
            .orEmpty()
}

sealed interface UpdateCheckState {
    data object Idle : UpdateCheckState
    data object Checking : UpdateCheckState
    data class UpdateAvailable(
        val release: GitHubRelease,
        val latestVersion: SemVer,
        val installedVersion: SemVer,
        val compatibleAsset: GitHubReleaseAsset?,
        val checksumAsset: GitHubReleaseAsset?,
        val fromCache: Boolean = false
    ) : UpdateCheckState
    data class UpToDate(
        val installedVersion: String,
        val latestTag: String,
        val checkedAtMs: Long
    ) : UpdateCheckState
    data class NoReleasesYet(val checkedAtMs: Long) : UpdateCheckState
    data object Offline : UpdateCheckState
    data class RateLimited(val resetEpochSec: Long?) : UpdateCheckState
    data class ServerUnavailable(val httpCode: Int) : UpdateCheckState
    data class InvalidReleaseData(val reason: String) : UpdateCheckState
}

sealed interface DownloadState {
    data object Idle : DownloadState
    data class Downloading(val bytesDownloaded: Long, val totalBytes: Long) : DownloadState {
        val fraction: Float
            get() = if (totalBytes > 0L) (bytesDownloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else -1f
    }
    data object Verifying : DownloadState
    data class ReadyToInstall(val apkFile: File, val verifiedSha256: Boolean) : DownloadState
    data class NeedsUnknownSourcesPermission(val apkFile: File, val verifiedSha256: Boolean) : DownloadState
    data class Failed(val reason: String, val fallbackReleaseUrl: String) : DownloadState
}

/** Selects the best installable Android APK asset (rejects unsigned, test, and non-APK assets). */
object ReleaseAssetSelector {
    fun selectApkAsset(assets: List<GitHubReleaseAsset>): GitHubReleaseAsset? {
        val candidates = assets.filter { asset ->
            val lower = asset.name.lowercase()
            lower.endsWith(".apk") &&
                !lower.contains("androidtest") &&
                !lower.contains("unsigned") &&
                !lower.contains("debug") &&
                AppLinks.isSafeExternalHttpsUrl(asset.downloadUrl)
        }
        if (candidates.isEmpty()) return null
        return candidates.sortedByDescending { asset ->
            val lower = asset.name.lowercase()
            var score = 0
            if (lower.contains("mlforge") || lower.contains("ml-forge")) score += 4
            if (lower.contains("release")) score += 3
            if (lower.contains("universal") || lower.contains("arm64")) score += 1
            score
        }.firstOrNull()
    }

    fun selectChecksumAsset(assets: List<GitHubReleaseAsset>, apkAsset: GitHubReleaseAsset?): GitHubReleaseAsset? {
        if (apkAsset != null) {
            val exact = assets.firstOrNull {
                it.name.equals("${apkAsset.name}.sha256", ignoreCase = true) &&
                    AppLinks.isSafeExternalHttpsUrl(it.downloadUrl)
            }
            if (exact != null) return exact
        }
        return assets.firstOrNull {
            val lower = it.name.lowercase()
            (lower == "sha256sums" || lower == "sha256sums.txt" || lower.endsWith(".sha256")) &&
                AppLinks.isSafeExternalHttpsUrl(it.downloadUrl)
        }
    }
}
