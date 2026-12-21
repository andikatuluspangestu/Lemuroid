package com.swordfish.lemuroid.app.mobile.feature.game

import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.swordfish.lemuroid.lib.library.SystemID
import com.swordfish.lemuroid.lib.preferences.SharedPreferencesHelper
import com.swordfish.touchinput.radial.layouts.GbcShell
import com.swordfish.touchinput.radial.layouts.ShellSkin
import com.swordfish.touchinput.radial.settings.TouchControllerID

/** The touch layout whose shell skins apply to games of [systemId], or null if it has none. */
fun shellControllerFor(systemId: String): TouchControllerID? =
    when (systemId) {
        SystemID.GB.dbname -> TouchControllerID.GB
        SystemID.GBC.dbname -> TouchControllerID.GBC
        SystemID.NDS.dbname -> TouchControllerID.MELONDS
        else -> null
    }

/**
 * The skin chosen for [controller] in Settings or the game menu. It follows later changes, so the
 * game screen repaints when the choice is made from the menu on top of it.
 */
@Composable
fun rememberShellSkinSelection(controller: TouchControllerID?): ShellSkin? {
    if (controller == null) return null
    val context = LocalContext.current
    val key = GbcShell.preferenceKey(controller)
    val preferences = remember { SharedPreferencesHelper.getSharedPreferences(context) }
    var selectedId by remember(key) { mutableStateOf(preferences.getString(key, null)) }

    DisposableEffect(preferences, key) {
        val listener =
            SharedPreferences.OnSharedPreferenceChangeListener { changed, changedKey ->
                if (changedKey == key) selectedId = changed.getString(key, null)
            }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    return GbcShell.skinFor(controller, selectedId)
}
