package com.swordfish.lemuroid.app.shared.game

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.common.displayToast
import com.swordfish.lemuroid.lib.library.ExternalLauncher
import com.swordfish.lemuroid.lib.library.db.entity.Game
import timber.log.Timber

/** Hands games of systems without a libretro core (i.e. J2ME) over to a third party app. */
object ExternalGameLauncher {
    /** Returns true if the external app was started. */
    fun launch(
        activity: Activity,
        launcher: ExternalLauncher,
        game: Game,
    ): Boolean {
        if (!isInstalled(activity, launcher.packageName)) {
            activity.runOnUiThread {
                activity.displayToast(
                    activity.getString(R.string.external_launcher_missing_app, launcher.appName),
                )
                openStorePage(activity, launcher)
            }
            return false
        }

        val intent =
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(Uri.parse(game.fileUri), launcher.mimeType)
                .setPackage(launcher.packageName)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

        return try {
            activity.startActivity(intent)
            true
        } catch (e: ActivityNotFoundException) {
            Timber.e(e, "${launcher.appName} cannot open ${game.fileName}")
            activity.runOnUiThread {
                activity.displayToast(
                    activity.getString(R.string.external_launcher_cannot_open, launcher.appName),
                )
            }
            false
        } catch (e: SecurityException) {
            Timber.e(e, "Cannot share ${game.fileName} with ${launcher.appName}")
            activity.runOnUiThread {
                activity.displayToast(
                    activity.getString(R.string.external_launcher_cannot_open, launcher.appName),
                )
            }
            false
        }
    }

    private fun isInstalled(
        activity: Activity,
        packageName: String,
    ): Boolean {
        return runCatching {
            activity.packageManager.getPackageInfo(packageName, 0)
        }.isSuccess
    }

    private fun openStorePage(
        activity: Activity,
        launcher: ExternalLauncher,
    ) {
        runCatching {
            activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(launcher.storeUrl)))
        }
    }
}
