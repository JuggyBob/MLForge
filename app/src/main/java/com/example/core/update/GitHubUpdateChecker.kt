package com.example.core.update

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.UnknownHostException

data class HttpResponse(
    val code: Int,
    val body: String,
    val etag: String? = null,
    val rateLimitResetSec: Long? = null
)

interface UpdateHttpTransport {
    fun get(url: String, headers: Map<String, String>): HttpResponse
}

class UrlConnectionTransport(
    private val connectTimeoutMs: Int = 8_000,
    private val readTimeoutMs: Int = 10_000
) : UpdateHttpTransport {
    override fun get(url: String, headers: Map<String, String>): HttpResponse {
        require(AppLinks.isSafeExternalHttpsUrl(url)) { "Only HTTPS URLs are allowed" }
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            instanceFollowRedirects = true
            headers.forEach { (k, v) -> setRequestProperty(k, v) }
        }
        return try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            val etag = conn.getHeaderField("ETag")
            val reset = conn.getHeaderField("X-RateLimit-Reset")?.toLongOrNull()
            HttpResponse(code = code, body = body, etag = etag, rateLimitResetSec = reset)
        } finally {
            conn.disconnect()
        }
    }
}

data class UpdateCheckOutput(
    val state: UpdateCheckState,
    val updatedEtag: String? = null,
    val updatedReleaseJson: String? = null,
    val checkedAtMs: Long = System.currentTimeMillis()
)

/**
 * Checks GitHub Releases API unauthenticated with conditional ETag/304 caching.
 * Treats HTTP 404 or empty release lists cleanly as [UpdateCheckState.NoReleasesYet].
 */
class GitHubUpdateChecker(
    private val transport: UpdateHttpTransport = UrlConnectionTransport()
) {
    suspend fun checkForUpdates(
        installedVersionName: String,
        cachedEtag: String? = null,
        cachedReleaseJson: String? = null,
        nowMs: Long = System.currentTimeMillis()
    ): UpdateCheckOutput = withContext(Dispatchers.IO) {
        val headers = buildMap {
            put("Accept", "application/vnd.github+json")
            put("X-GitHub-Api-Version", "2022-11-28")
            put("User-Agent", "MLForge-Android/$installedVersionName")
            if (!cachedEtag.isNullOrBlank()) {
                put("If-None-Match", cachedEtag)
            }
        }

        val response = try {
            transport.get(AppLinks.LATEST_RELEASE_API_URL, headers)
        } catch (_: UnknownHostException) {
            return@withContext UpdateCheckOutput(UpdateCheckState.Offline, checkedAtMs = nowMs)
        } catch (_: IOException) {
            return@withContext UpdateCheckOutput(UpdateCheckState.Offline, checkedAtMs = nowMs)
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            return@withContext UpdateCheckOutput(
                UpdateCheckState.InvalidReleaseData(t.message ?: "Request failed"),
                checkedAtMs = nowMs
            )
        }

        when (response.code) {
            304 -> {
                if (cachedReleaseJson.isNullOrBlank()) {
                    return@withContext UpdateCheckOutput(
                        UpdateCheckState.NoReleasesYet(nowMs),
                        updatedEtag = cachedEtag,
                        checkedAtMs = nowMs
                    )
                }
                val parsed = parseReleaseObject(cachedReleaseJson)
                    ?: return@withContext UpdateCheckOutput(
                        UpdateCheckState.InvalidReleaseData("Cached release JSON invalid"),
                        checkedAtMs = nowMs
                    )
                val evaluated = evaluateRelease(parsed, installedVersionName, nowMs, fromCache = true)
                return@withContext UpdateCheckOutput(
                    state = evaluated,
                    updatedEtag = cachedEtag,
                    updatedReleaseJson = cachedReleaseJson,
                    checkedAtMs = nowMs
                )
            }
            200 -> {
                val parsed = parseReleaseObject(response.body)
                    ?: return@withContext UpdateCheckOutput(
                        UpdateCheckState.InvalidReleaseData("Malformed release response"),
                        checkedAtMs = nowMs
                    )
                val evaluated = evaluateRelease(parsed, installedVersionName, nowMs, fromCache = false)
                return@withContext UpdateCheckOutput(
                    state = evaluated,
                    updatedEtag = response.etag,
                    updatedReleaseJson = response.body,
                    checkedAtMs = nowMs
                )
            }
            404 -> {
                // Confirm whether the repo simply has no published releases yet
                val listRes = runCatching {
                    transport.get(
                        AppLinks.RELEASES_LIST_API_URL,
                        mapOf(
                            "Accept" to "application/vnd.github+json",
                            "X-GitHub-Api-Version" to "2022-11-28",
                            "User-Agent" to "MLForge-Android/$installedVersionName"
                        )
                    )
                }.getOrNull()
                if (listRes != null && listRes.code == 200) {
                    val arr = runCatching { JSONArray(listRes.body) }.getOrNull()
                    if (arr == null || arr.length() == 0) {
                        return@withContext UpdateCheckOutput(UpdateCheckState.NoReleasesYet(nowMs), checkedAtMs = nowMs)
                    }
                    // If only drafts/prereleases exist, latest stable is still none
                    return@withContext UpdateCheckOutput(UpdateCheckState.NoReleasesYet(nowMs), checkedAtMs = nowMs)
                }
                return@withContext UpdateCheckOutput(UpdateCheckState.NoReleasesYet(nowMs), checkedAtMs = nowMs)
            }
            403, 429 -> {
                return@withContext UpdateCheckOutput(
                    UpdateCheckState.RateLimited(response.rateLimitResetSec),
                    checkedAtMs = nowMs
                )
            }
            in 500..599 -> {
                return@withContext UpdateCheckOutput(
                    UpdateCheckState.ServerUnavailable(response.code),
                    checkedAtMs = nowMs
                )
            }
            else -> {
                return@withContext UpdateCheckOutput(
                    UpdateCheckState.ServerUnavailable(response.code),
                    checkedAtMs = nowMs
                )
            }
        }
    }

    fun evaluateRelease(
        release: GitHubRelease,
        installedVersionName: String,
        nowMs: Long = System.currentTimeMillis(),
        fromCache: Boolean = false
    ): UpdateCheckState {
        if (release.isDraft || release.isPrerelease) {
            return UpdateCheckState.NoReleasesYet(nowMs)
        }
        val remoteVer = release.parsedVersion
            ?: return UpdateCheckState.InvalidReleaseData("Unparseable tag: ${release.tagName}")
        val installedVer = SemVer.parse(installedVersionName)
            ?: return UpdateCheckState.InvalidReleaseData("Unparseable installed version: $installedVersionName")

        return if (remoteVer > installedVer) {
            val apk = ReleaseAssetSelector.selectApkAsset(release.assets)
            val checksum = ReleaseAssetSelector.selectChecksumAsset(release.assets, apk)
            UpdateCheckState.UpdateAvailable(
                release = release,
                latestVersion = remoteVer,
                installedVersion = installedVer,
                compatibleAsset = apk,
                checksumAsset = checksum,
                fromCache = fromCache
            )
        } else {
            UpdateCheckState.UpToDate(
                installedVersion = installedVersionName,
                latestTag = release.tagName,
                checkedAtMs = nowMs
            )
        }
    }

    companion object {
        fun parseReleaseObject(rawJson: String): GitHubRelease? = runCatching {
            val obj = JSONObject(rawJson)
            val tag = obj.optString("tag_name").trim()
            if (tag.isBlank()) return null
            val htmlUrl = obj.optString("html_url").trim().ifBlank { AppLinks.RELEASES_URL }
            val safeHtmlUrl = if (AppLinks.isSafeExternalHttpsUrl(htmlUrl)) htmlUrl else AppLinks.RELEASES_URL
            val assetsArr = obj.optJSONArray("assets") ?: JSONArray()
            val assets = buildList {
                for (i in 0 until assetsArr.length()) {
                    val a = assetsArr.optJSONObject(i) ?: continue
                    val name = a.optString("name").trim()
                    val dlUrl = a.optString("browser_download_url").trim()
                    if (name.isBlank() || !AppLinks.isSafeExternalHttpsUrl(dlUrl)) continue
                    add(
                        GitHubReleaseAsset(
                            name = name,
                            downloadUrl = dlUrl,
                            contentType = a.optString("content_type"),
                            sizeBytes = a.optLong("size", 0L),
                            digest = a.optString("digest").takeIf { it.isNotBlank() && it != "null" }
                        )
                    )
                }
            }
            GitHubRelease(
                tagName = tag,
                name = obj.optString("name", tag).trim(),
                bodyMarkdown = obj.optString("body", ""),
                htmlUrl = safeHtmlUrl,
                publishedAt = obj.optString("published_at", ""),
                isDraft = obj.optBoolean("draft", false),
                isPrerelease = obj.optBoolean("prerelease", false),
                assets = assets
            )
        }.getOrNull()
    }
}
