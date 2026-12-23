package com.swordfish.lemuroid.j2me

import android.content.Context
import android.content.Intent
import android.net.Uri

object J2meLauncher {
    /** Starts the MIDlet jar at [jarUri] in its own process. */
    fun start(
        context: Context,
        jarUri: String,
    ) {
        val intent =
            Intent(context, J2meActivity::class.java)
                .setData(Uri.parse(jarUri))
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
