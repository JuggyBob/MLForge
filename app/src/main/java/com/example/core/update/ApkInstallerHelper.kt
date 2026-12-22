package com.example.core.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Handles secure HTTPS APK download, optional SHA-256 verification,
 * package ID integrity validation, and handoff to the Android system package installer
 * via FileProvider content URI. Never claims install succeeded before Android finishes.
 */
object ApkInstallerHelper {
    private const val UPDATES_DIR = "updates"
    private const val MAX_REDIRECTS = 5
    private const val MAX_APK_BYTES = 250L * 1024L * 1024L

    fun updatesDir(context: Context): File =
        File(context.cacheDir, UPDATES_DIR).apply { mkdirs() }

    fun cleanOldApks(context: Context) {
        runCatching {
            updatesDir(context).listFiles()?.forEach { f ->
                if (f.isFile && f.name.endsWith(".apk")) f.delete()
            }
        }
    }

    /** Downloads [asset] with HTTPS-only redirect validation and verifies SHA-256 + package ID. */
    suspend fun downloadAndVerifyApk(
        context: Context,
        asset: GitHubReleaseAsset,
        checksumAsset: GitHubReleaseAsset?,
        fallbackReleaseUrl: String,
        onProgress: (DownloadState) -> Unit
    ): DownloadState = withContext(Dispatchers.IO) {
        if (!AppLinks.isSafeExternalHttpsUrl(asset.downloadUrl)) {
            return@withContext DownloadState.Failed("Invalid download URL.", fallbackReleaseUrl)
        }
        val dir = updatesDir(context)
        val safeName = asset.name.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val destFile = File(dir, safeName)
        if (destFile.exists()) destFile.delete()

        val dlResult = runCatching {
            val conn = openHttpsWithRedirects(asset.downloadUrl)
            try {
                if (conn.responseCode !in 200..299) {
                    error("Server returned HTTP ${conn.responseCode}")
                }
                val total = conn.contentLengthLong.takeIf { it > 0L } ?: asset.sizeBytes
                if (total > MAX_APK_BYTES) {
                    error("File exceeds maximum allowed size.")
                }
                var downloaded = 0L
                val buf = ByteArray(16 * 1024)
                var lastReportMs = 0L
                conn.inputStream.use { input ->
                    FileOutputStream(destFile).use { output ->
                        while (true) {
                            val n = input.read(buf)
                            if (n <= 0) break
                            downloaded += n
                            if (downloaded > MAX_APK_BYTES) {
                                error("Download exceeded maximum allowed size.")
                            }
                            output.write(buf, 0, n)
                            val now = System.currentTimeMillis()
                            if (now - lastReportMs >= 80L || downloaded == total) {
                                lastReportMs = now
                                onProgress(DownloadState.Downloading(downloaded, total))
                            }
                        }
                    }
                }
            } finally {
                conn.disconnect()
            }
        }

        if (dlResult.isFailure) {
            destFile.delete()
            return@withContext DownloadState.Failed(
                dlResult.exceptionOrNull()?.message ?: "Download failed.",
                fallbackReleaseUrl
            )
        }

        onProgress(DownloadState.Verifying)

        // Verify SHA-256 when provided on the asset digest or companion checksum file
        val expectedHash = asset.sha256Hex ?: checksumAsset?.let { fetchExpectedSha256(it, asset.name) }
        var verifiedSha = false
        if (expectedHash != null) {
            val actualHash = computeSha256(destFile)
            if (!actualHash.equals(expectedHash, ignoreCase = true)) {
                destFile.delete()
                return@withContext DownloadState.Failed(
                    "Checksum mismatch (file integrity verification failed).",
                    fallbackReleaseUrl
                )
            }
            verifiedSha = true
        }

        // Verify the downloaded file is a valid APK for this exact package ID
        val archiveInfo = runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageArchiveInfo(destFile.absolutePath, PackageManager.GET_ACTIVITIES)
        }.getOrNull()
        if (archiveInfo == null) {
            destFile.delete()
            return@withContext DownloadState.Failed(
                "Downloaded file is not a valid Android package.",
                fallbackReleaseUrl
            )
        }
        if (archiveInfo.packageName != context.packageName) {
            destFile.delete()
            return@withContext DownloadState.Failed(
                "Package ID mismatch (${archiveInfo.packageName}).",
                fallbackReleaseUrl
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            return@withContext DownloadState.NeedsUnknownSourcesPermission(destFile, verifiedSha)
        }
        DownloadState.ReadyToInstall(destFile, verifiedSha)
    }

    /** Hands the verified APK off to the Android system package installer via FileProvider. */
    fun launchSystemInstaller(context: Context, apkFile: File): Result<Unit> = runCatching {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openInstallUnknownAppsSettings(context: Context): Boolean = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } else {
            false
        }
    }.getOrDefault(false)

    internal fun computeSha256(file: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(16 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n <= 0) break
                md.update(buf, 0, n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    internal fun parseSha256FromChecksumFile(content: String, targetFileName: String): String? {
        val hexRegex = Regex("([0-9a-fA-F]{64})")
        val lines = content.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val matchingLine = lines.firstOrNull { it.contains(targetFileName, ignoreCase = true) }
        if (matchingLine != null) {
            hexRegex.find(matchingLine)?.groupValues?.get(1)?.lowercase()?.let { return it }
        }
        if (lines.size == 1) {
            return hexRegex.find(lines.first())?.groupValues?.get(1)?.lowercase()
        }
        return null
    }

    private fun fetchExpectedSha256(checksumAsset: GitHubReleaseAsset, apkName: String): String? = runCatching {
        val conn = openHttpsWithRedirects(checksumAsset.downloadUrl)
        try {
            if (conn.responseCode !in 200..299) return@runCatching null
            val text = conn.inputStream.bufferedReader().use { it.readText().take(32_000) }
            parseSha256FromChecksumFile(text, apkName)
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    private fun openHttpsWithRedirects(initialUrl: String): HttpURLConnection {
        var current = initialUrl
        repeat(MAX_REDIRECTS) {
            require(AppLinks.isSafeExternalHttpsUrl(current)) { "Redirect blocked: non-HTTPS URL" }
            val conn = (URL(current).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 30_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "MLForge-Android")
            }
            val code = conn.responseCode
            if (code in listOf(301, 302, 303, 307, 308)) {
                val loc = conn.getHeaderField("Location").orEmpty()
                conn.disconnect()
                if (loc.isBlank()) error("Empty redirect location")
                current = URL(URL(current), loc).toString()
            } else {
                return conn
            }
        }
        error("Too many redirects")
    }
}
