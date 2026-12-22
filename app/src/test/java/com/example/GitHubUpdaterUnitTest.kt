package com.example

import com.example.core.update.ApkInstallerHelper
import com.example.core.update.AppLinks
import com.example.core.update.GitHubReleaseAsset
import com.example.core.update.GitHubUpdateChecker
import com.example.core.update.HttpResponse
import com.example.core.update.ReleaseAssetSelector
import com.example.core.update.SemVer
import com.example.core.update.UpdateCheckState
import com.example.core.update.UpdateHttpTransport
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GitHubUpdaterUnitTest {

    @Test
    fun semVerParsesAndComparesProperly() {
        assertTrue(SemVer.isNewer("v3.10.0", "3.2.0"))
        assertTrue(SemVer.isNewer("3.2.1", "3.2.0"))
        assertFalse(SemVer.isNewer("3.2.0", "3.2.0"))
        assertFalse(SemVer.isNewer("3.1.9", "3.2.0"))
        // Prereleases excluded by default
        assertFalse(SemVer.isNewer("v4.0.0-rc.1", "3.2.0"))
        assertTrue(SemVer.isNewer("v4.0.0-rc.1", "3.2.0", includePreRelease = true))
        // Stable > prerelease
        assertTrue(SemVer.parse("4.0.0")!! > SemVer.parse("4.0.0-rc.2")!!)
        assertTrue(SemVer.parse("4.0.0-alpha.10")!! > SemVer.parse("4.0.0-alpha.2")!!)
        assertNull(SemVer.parse("latest-build"))
    }

    @Test
    fun httpsValidatorBlocksUnsafeSchemes() {
        assertTrue(AppLinks.isSafeExternalHttpsUrl("https://github.com/JuggyBob/MLForge"))
        assertFalse(AppLinks.isSafeExternalHttpsUrl("http://github.com/JuggyBob/MLForge"))
        assertFalse(AppLinks.isSafeExternalHttpsUrl("javascript:alert(1)"))
        assertFalse(AppLinks.isSafeExternalHttpsUrl("file:///sdcard/evil.apk"))
        assertFalse(AppLinks.isSafeExternalHttpsUrl("intent://foo"))
    }

    @Test
    fun assetSelectorPrefersSignedReleaseApkAndPairsChecksum() {
        val assets = listOf(
            GitHubReleaseAsset("app-debug.apk", "https://github.com/a/b/app-debug.apk", "application/vnd.android.package-archive", 10_000),
            GitHubReleaseAsset("app-release-unsigned.apk", "https://github.com/a/b/app-release-unsigned.apk", "application/vnd.android.package-archive", 10_000),
            GitHubReleaseAsset("MLForge-v3.3.0.apk", "https://github.com/a/b/MLForge-v3.3.0.apk", "application/vnd.android.package-archive", 25_000_000, digest = "sha256:${"a".repeat(64)}"),
            GitHubReleaseAsset("MLForge-v3.3.0.apk.sha256", "https://github.com/a/b/MLForge-v3.3.0.apk.sha256", "text/plain", 96)
        )
        val picked = ReleaseAssetSelector.selectApkAsset(assets)
        assertEquals("MLForge-v3.3.0.apk", picked?.name)
        assertEquals("a".repeat(64), picked?.sha256Hex)
        assertEquals("MLForge-v3.3.0.apk.sha256", ReleaseAssetSelector.selectChecksumAsset(assets, picked)?.name)

        val hashContent = "${"b".repeat(64)}  MLForge-v3.3.0.apk\n${"c".repeat(64)}  other.apk"
        assertEquals("b".repeat(64), ApkInstallerHelper.parseSha256FromChecksumFile(hashContent, "MLForge-v3.3.0.apk"))
    }

    @Test
    fun updateCheckerHandles200Update304Cache404Empty403RateLimit500OfflineAndMalformed() = runBlocking {
        val sampleJson = """
            {
              "tag_name": "v3.3.0",
              "name": "ML Forge 3.3.0",
              "body": "## Highlights\n- Improved NumPy lab",
              "html_url": "https://github.com/JuggyBob/MLForge/releases/tag/v3.3.0",
              "published_at": "2026-12-22T12:00:00Z",
              "draft": false,
              "prerelease": false,
              "assets": [
                {
                  "name": "MLForge-v3.3.0.apk",
                  "browser_download_url": "https://github.com/JuggyBob/MLForge/releases/download/v3.3.0/MLForge-v3.3.0.apk",
                  "content_type": "application/vnd.android.package-archive",
                  "size": 12345678
                }
              ]
            }
        """.trimIndent()

        // 1. Update available (200)
        val checker200 = GitHubUpdateChecker(object : UpdateHttpTransport {
            override fun get(url: String, headers: Map<String, String>) =
                HttpResponse(200, sampleJson, etag = "\"etag-1\"")
        })
        val out200 = checker200.checkForUpdates("3.2.0")
        assertTrue(out200.state is UpdateCheckState.UpdateAvailable)
        assertEquals("\"etag-1\"", out200.updatedEtag)
        assertNotNull((out200.state as UpdateCheckState.UpdateAvailable).compatibleAsset)

        // 2. Up to date (200)
        val outSame = checker200.checkForUpdates("3.3.0")
        assertTrue(outSame.state is UpdateCheckState.UpToDate)

        // 3. ETag 304 cache hit
        var sentIfNoneMatch: String? = null
        val checker304 = GitHubUpdateChecker(object : UpdateHttpTransport {
            override fun get(url: String, headers: Map<String, String>): HttpResponse {
                sentIfNoneMatch = headers["If-None-Match"]
                return HttpResponse(304, "", etag = "\"etag-1\"")
            }
        })
        val out304 = checker304.checkForUpdates("3.2.0", cachedEtag = "\"etag-1\"", cachedReleaseJson = sampleJson)
        assertEquals("\"etag-1\"", sentIfNoneMatch)
        assertTrue((out304.state as? UpdateCheckState.UpdateAvailable)?.fromCache == true)

        // 4. 404 / No releases published yet (normal empty repo)
        val checker404 = GitHubUpdateChecker(object : UpdateHttpTransport {
            override fun get(url: String, headers: Map<String, String>) =
                if (url.contains("/releases/latest")) HttpResponse(404, """{"message":"Not Found"}""")
                else HttpResponse(200, "[]")
        })
        assertTrue(checker404.checkForUpdates("3.2.0").state is UpdateCheckState.NoReleasesYet)

        // 5. Rate limited (403 / 429)
        val checker403 = GitHubUpdateChecker(object : UpdateHttpTransport {
            override fun get(url: String, headers: Map<String, String>) = HttpResponse(403, "", rateLimitResetSec = 1790000000L)
        })
        assertTrue(checker403.checkForUpdates("3.2.0").state is UpdateCheckState.RateLimited)

        // 6. Server unavailable (503)
        val checker503 = GitHubUpdateChecker(object : UpdateHttpTransport {
            override fun get(url: String, headers: Map<String, String>) = HttpResponse(503, "")
        })
        assertTrue(checker503.checkForUpdates("3.2.0").state is UpdateCheckState.ServerUnavailable)

        // 7. Offline (IOException)
        val checkerOffline = GitHubUpdateChecker(object : UpdateHttpTransport {
            override fun get(url: String, headers: Map<String, String>) = throw IOException("No network")
        })
        assertTrue(checkerOffline.checkForUpdates("3.2.0").state is UpdateCheckState.Offline)

        // 8. Malformed JSON
        val checkerBad = GitHubUpdateChecker(object : UpdateHttpTransport {
            override fun get(url: String, headers: Map<String, String>) = HttpResponse(200, "{broken")
        })
        assertTrue(checkerBad.checkForUpdates("3.2.0").state is UpdateCheckState.InvalidReleaseData)
    }
}
