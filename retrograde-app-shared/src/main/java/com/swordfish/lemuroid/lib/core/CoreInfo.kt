package com.swordfish.lemuroid.lib.core

import com.swordfish.lemuroid.lib.library.CoreID

enum class CoreInstallState {
    /** The core ships with the app and cannot be removed. */
    BUNDLED,

    /** The core was downloaded and can be removed. */
    INSTALLED,

    /** The core must be downloaded before it can be used. */
    NOT_INSTALLED,
}

data class CoreInfo(
    val coreID: CoreID,
    val state: CoreInstallState,
    /** Size on disk, when the platform can tell it. */
    val sizeBytes: Long? = null,
)
