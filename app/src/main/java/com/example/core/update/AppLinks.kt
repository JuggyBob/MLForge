package com.example.core.update

import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Centralized external links and URL safety validators for ML Forge.
 * All links are strictly HTTPS and opened via Android's external browser/app chooser.
 */
object AppLinks {
    const val GITHUB_OWNER = "JuggyBob"
    const val GITHUB_REPO = "MLForge"

    const val REPO_URL = "https://github.com/JuggyBob/MLForge"
    const val RELEASES_URL = "https://github.com/JuggyBob/MLForge/releases"
    const val LATEST_RELEASE_API_URL = "https://api.github.com/repos/JuggyBob/MLForge/releases/latest"
    const val RELEASES_LIST_API_URL = "https://api.github.com/repos/JuggyBob/MLForge/releases?per_page=1"
    const val DISCUSSIONS_URL = "https://github.com/JuggyBob/MLForge/discussions"
    const val ISSUES_URL = "https://github.com/JuggyBob/MLForge/issues"
    const val SECURITY_URL = "https://github.com/JuggyBob/MLForge/security"

    const val GITHUB_PROFILE_URL = "https://github.com/JuggyBob"
    const val YOUTUBE_JUGGYCODE_URL = "https://www.youtube.com/@JuggyCode"
    const val YOUTUBE_JUGGYBOB_URL = "https://www.youtube.com/@JuggyBob"

    const val STAR_HISTORY_SVG_URL = "https://api.star-history.com/svg?repos=JuggyBob/MLForge&type=Date"
    const val STAR_HISTORY_PAGE_URL = "https://star-history.com/#JuggyBob/MLForge&Date"

    /** Only permits well-formed HTTPS URLs (rejects http, javascript, data, file, intent, etc.). */
    fun isSafeExternalHttpsUrl(raw: String): Boolean {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("https://", ignoreCase = true)) return false
        return runCatching {
            val uri = java.net.URI(trimmed)
            uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
        }.getOrDefault(false)
    }

    /** Safely launches an external HTTPS URL with browser fallback. Returns true if dispatched. */
    fun openExternalUrl(context: Context, url: String): Boolean {
        if (!isSafeExternalHttpsUrl(url)) return false
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url.trim())).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
