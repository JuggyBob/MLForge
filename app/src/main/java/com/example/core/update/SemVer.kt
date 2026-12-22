package com.example.core.update

/**
 * Semantic Version (SemVer 2.0.0) parser and comparator.
 * Supports optional leading `v`/`V`, two-part versions (`3.2` -> `3.2.0`),
 * prerelease identifiers (`1.0.0-alpha.1`, `1.0.0-rc.2`), and build metadata (`+build.5`).
 */
data class SemVer(
    val major: Int,
    val minor: Int,
    val patch: Int,
    val preRelease: List<String> = emptyList(),
    val buildMetadata: String = ""
) : Comparable<SemVer> {

    val isPreRelease: Boolean get() = preRelease.isNotEmpty()

    override fun compareTo(other: SemVer): Int {
        if (major != other.major) return major.compareTo(other.major)
        if (minor != other.minor) return minor.compareTo(other.minor)
        if (patch != other.patch) return patch.compareTo(other.patch)

        // Stable release > prerelease
        if (preRelease.isEmpty() && other.preRelease.isNotEmpty()) return 1
        if (preRelease.isNotEmpty() && other.preRelease.isEmpty()) return -1
        if (preRelease.isEmpty() && other.preRelease.isEmpty()) return 0

        val minLen = minOf(preRelease.size, other.preRelease.size)
        for (i in 0 until minLen) {
            val a = preRelease[i]
            val b = other.preRelease[i]
            if (a == b) continue
            val aNum = a.toLongOrNull()
            val bNum = b.toLongOrNull()
            return when {
                aNum != null && bNum != null -> aNum.compareTo(bNum)
                aNum != null -> -1 // numeric identifiers always have lower precedence than non-numeric
                bNum != null -> 1
                else -> a.compareTo(b)
            }
        }
        return preRelease.size.compareTo(other.preRelease.size)
    }

    override fun toString(): String {
        val core = "$major.$minor.$patch"
        val pre = if (preRelease.isEmpty()) "" else "-${preRelease.joinToString(".")}"
        val build = if (buildMetadata.isEmpty()) "" else "+$buildMetadata"
        return "$core$pre$build"
    }

    companion object {
        private val SEMVER_REGEX = Regex(
            pattern = "^[vV]?(\\d+)\\.(\\d+)(?:\\.(\\d+))?(?:-([0-9A-Za-z-]+(?:\\.[0-9A-Za-z-]+)*))?(?:\\+([0-9A-Za-z.-]+))?$"
        )

        /** Parses a SemVer string, returning null for malformed or non-numeric tags. */
        fun parse(raw: String?): SemVer? {
            if (raw.isNullOrBlank()) return null
            val trimmed = raw.trim()
            val match = SEMVER_REGEX.matchEntire(trimmed) ?: return null
            val major = match.groupValues[1].toIntOrNull() ?: return null
            val minor = match.groupValues[2].toIntOrNull() ?: return null
            val patch = match.groupValues[3].ifEmpty { "0" }.toIntOrNull() ?: return null
            val pre = match.groupValues[4].takeIf { it.isNotEmpty() }?.split('.') ?: emptyList()
            val build = match.groupValues[5]
            return SemVer(major, minor, patch, pre, build)
        }

        /** Returns true strictly when [remoteTag] represents a newer version than [installedTag]. */
        fun isNewer(remoteTag: String, installedTag: String, includePreRelease: Boolean = false): Boolean {
            val remote = parse(remoteTag) ?: return false
            val installed = parse(installedTag) ?: return false
            if (!includePreRelease && remote.isPreRelease) return false
            return remote > installed
        }
    }
}
