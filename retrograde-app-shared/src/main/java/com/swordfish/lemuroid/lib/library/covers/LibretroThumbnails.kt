package com.swordfish.lemuroid.lib.library.covers

import com.swordfish.lemuroid.lib.library.GameSystem
import com.swordfish.lemuroid.lib.library.SystemID

/**
 * Builds cover URLs for the libretro-thumbnails project. The legacy thumbnails.libretro.com host
 * does not serve images anymore, so covers are now fetched from the project's GitHub repositories.
 */
object LibretroThumbnails {
    private const val BASE_URL = "https://raw.githubusercontent.com/libretro-thumbnails"
    private const val BOXARTS_DIR = "Named_Boxarts"
    private const val TITLES_DIR = "Named_Titles"
    private const val SNAPS_DIR = "Named_Snaps"

    private val FILE_NAME_FORBIDDEN_CHARS = Regex("[&*/:`<>?\\\\|]")
    private val REPOSITORY_FORBIDDEN_CHARS = Regex("[&*/:`<>?\\\\| ]")
    private val LEGACY_URL = Regex("^https?://thumbnails\\.libretro\\.com/([^/]+)/$BOXARTS_DIR/(.+)$")
    private val THUMBNAIL_URL = Regex("^$BASE_URL/([^/]+)/master/(Named_[A-Za-z]+)/(.+)\\.png$")
    private val TRAILING_GROUP = Regex("\\s*[(\\[][^()\\[\\]]*[)\\]]\\s*$")
    private val REGION_GROUP = Regex("\\((USA|Europe|Japan|World|USA, Europe|Europe, Australia)\\)")
    private val REGION_ALTERNATIVES = listOf("USA", "Europe", "USA, Europe", "World", "Japan")

    fun boxArtUrl(
        systemName: String,
        gameName: String,
    ): String {
        return thumbnailUrl(systemName, BOXARTS_DIR, gameName)
    }

    /**
     * Best-effort cover for games the metadata database could not identify, using the title the
     * scanner derived from the file name. Returns null for systems with no libretro repository.
     */
    fun guessBoxArtUrl(
        systemId: String,
        title: String,
    ): String? {
        val system = runCatching { GameSystem.findById(systemId) }.getOrNull() ?: return null
        if (system.externalLauncher != null || title.isBlank()) return null

        val systemName =
            if (system.id == SystemID.MAME2003PLUS) "MAME" else system.libretroFullName
        return boxArtUrl(systemName, title)
    }

    fun isThumbnailUrl(url: String) = THUMBNAIL_URL.matches(url)

    /**
     * Alternatives to try when the exact box art does not exist, most likely first: the same name
     * without trailing revision/language tags, other regions, then title screens and snapshots.
     */
    fun fallbackUrls(url: String): List<String> {
        val match = THUMBNAIL_URL.matchEntire(url) ?: return emptyList()
        val (repository, directory, name) = match.destructured

        val names = trimmedNames(name)
        val result = LinkedHashSet<String>()

        fun add(
            dir: String,
            candidate: String,
        ) = result.add("$BASE_URL/$repository/master/$dir/$candidate.png")

        names.forEach { add(directory, it) }
        names.take(2).forEach { base -> regionVariants(base).forEach { add(directory, it) } }
        listOf(TITLES_DIR, SNAPS_DIR)
            .filter { it != directory }
            .forEach { dir -> names.take(2).forEach { add(dir, it) } }

        result.remove(url)
        return result.toList()
    }

    /** Games indexed before the move still store the legacy host: rewrite those on the fly. */
    fun normalize(url: String): String {
        val match = LEGACY_URL.matchEntire(url) ?: return url
        val (systemName, fileName) = match.destructured
        return "$BASE_URL/${repositoryName(systemName)}/master/$BOXARTS_DIR/$fileName"
    }

    private fun trimmedNames(name: String): List<String> {
        val names = mutableListOf(name)
        var current = name
        while (true) {
            val trimmed = current.replace(TRAILING_GROUP, "").trim()
            if (trimmed.isEmpty() || trimmed == current) break
            names.add(trimmed)
            current = trimmed
        }
        return names
    }

    private fun regionVariants(name: String): List<String> {
        val region = REGION_GROUP.find(name) ?: return emptyList()
        return REGION_ALTERNATIVES
            .map { name.replaceRange(region.range, "($it)") }
            .filter { it != name }
    }

    private fun thumbnailUrl(
        systemName: String,
        directory: String,
        gameName: String,
    ): String {
        val fileName = gameName.replace(FILE_NAME_FORBIDDEN_CHARS, "_")
        return "$BASE_URL/${repositoryName(systemName)}/master/$directory/$fileName.png"
    }

    private fun repositoryName(systemName: String) = systemName.replace(REPOSITORY_FORBIDDEN_CHARS, "_")
}
