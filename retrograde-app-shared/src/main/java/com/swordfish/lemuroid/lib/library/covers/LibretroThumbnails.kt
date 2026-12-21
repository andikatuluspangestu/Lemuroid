package com.swordfish.lemuroid.lib.library.covers

/**
 * Builds cover URLs for the libretro-thumbnails project. The legacy thumbnails.libretro.com host
 * does not serve images anymore, so covers are now fetched from the project's GitHub repositories.
 */
object LibretroThumbnails {
    private const val BASE_URL = "https://raw.githubusercontent.com/libretro-thumbnails"
    private const val BOXARTS_DIR = "Named_Boxarts"

    private val FILE_NAME_FORBIDDEN_CHARS = Regex("[&*/:`<>?\\\\|]")
    private val REPOSITORY_FORBIDDEN_CHARS = Regex("[&*/:`<>?\\\\| ]")
    private val LEGACY_URL = Regex("^https?://thumbnails\\.libretro\\.com/([^/]+)/$BOXARTS_DIR/(.+)$")

    fun boxArtUrl(
        systemName: String,
        gameName: String,
    ): String {
        val fileName = gameName.replace(FILE_NAME_FORBIDDEN_CHARS, "_")
        return "$BASE_URL/${repositoryName(systemName)}/master/$BOXARTS_DIR/$fileName.png"
    }

    /** Games indexed before the move still store the legacy host: rewrite those on the fly. */
    fun normalize(url: String): String {
        val match = LEGACY_URL.matchEntire(url) ?: return url
        val (systemName, fileName) = match.destructured
        return "$BASE_URL/${repositoryName(systemName)}/master/$BOXARTS_DIR/$fileName"
    }

    private fun repositoryName(systemName: String) = systemName.replace(REPOSITORY_FORBIDDEN_CHARS, "_")
}
