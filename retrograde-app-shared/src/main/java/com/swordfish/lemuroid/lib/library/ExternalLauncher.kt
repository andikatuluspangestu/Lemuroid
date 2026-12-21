package com.swordfish.lemuroid.lib.library

/**
 * Describes a system which is not emulated by a libretro core, but handed over to another app.
 * Games of such systems are still scanned and listed in the library like any other game.
 */
data class ExternalLauncher(
    val packageName: String,
    val appName: String,
    val mimeType: String,
    val storeUrl: String,
)
