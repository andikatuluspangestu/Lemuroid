package com.swordfish.lemuroid.app.mobile.feature.settings.skins

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.feature.game.rememberShellSkinSelection
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidCardSettingsGroup
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsPage
import com.swordfish.lemuroid.lib.library.GameSystem
import com.swordfish.lemuroid.lib.library.SystemID
import com.swordfish.lemuroid.lib.preferences.SharedPreferencesHelper
import com.swordfish.touchinput.radial.layouts.GbcShell
import com.swordfish.touchinput.radial.layouts.GbcShellPreview
import com.swordfish.touchinput.radial.layouts.ShellSkin
import com.swordfish.touchinput.radial.settings.TouchControllerID

private fun skinNameRes(skinId: String): Int =
    when (skinId) {
        "dmg" -> R.string.shell_skin_dmg
        "pocket" -> R.string.shell_skin_pocket
        "yellow" -> R.string.shell_skin_yellow
        "grape" -> R.string.shell_skin_grape
        "kiwi" -> R.string.shell_skin_kiwi
        "teal" -> R.string.shell_skin_teal
        "atomic" -> R.string.shell_skin_atomic
        "onyx" -> R.string.shell_skin_onyx
        else -> R.string.shell_skin_dmg
    }

private fun consoleTitleRes(controller: TouchControllerID): Int {
    val systemId =
        when (controller) {
            TouchControllerID.GB -> SystemID.GB
            TouchControllerID.MELONDS, TouchControllerID.DESMUME -> SystemID.NDS
            else -> SystemID.GBC
        }
    return GameSystem.findById(systemId.dbname).titleResId
}

/** Settings page listing every console that has shell skins. */
@Composable
fun ShellSkinsScreen(modifier: Modifier = Modifier) {
    LemuroidSettingsPage(modifier = modifier) {
        GbcShell.controllersWithShell().forEach { controller ->
            LemuroidCardSettingsGroup(
                title = { Text(text = stringResource(consoleTitleRes(controller))) },
            ) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                    ShellSkinPicker(
                        controller = controller,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                }
            }
        }
    }
}

/** A scrolling row of skin previews for [controller]. Choosing one saves it at once. */
@Composable
fun ShellSkinPicker(
    controller: TouchControllerID,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val preferences = remember { SharedPreferencesHelper.getSharedPreferences(context) }
    val selected = rememberShellSkinSelection(controller)

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        GbcShell.skinsFor(controller).forEach { skin ->
            ShellSkinCard(
                skin = skin,
                selected = skin.id == selected?.id,
                onSelect = {
                    preferences.edit().putString(GbcShell.preferenceKey(controller), skin.id).apply()
                },
            )
        }
    }
}

@Composable
private fun ShellSkinCard(
    skin: ShellSkin,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    val borderColor =
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    Surface(
        modifier =
            Modifier
                .width(128.dp)
                .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        border = BorderStroke(if (selected) 3.dp else 1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GbcShellPreview(skin = skin, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(skinNameRes(skin.id)),
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (selected) {
                    Box(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(18.dp),
                    )
                }
            }
        }
    }
}
