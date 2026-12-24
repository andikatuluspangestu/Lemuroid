package com.swordfish.lemuroid.app.mobile.feature.settings.general

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Vibration
import com.swordfish.lemuroid.app.utils.android.settings.SettingsIcon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.documentfile.provider.DocumentFile
import androidx.navigation.NavController
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.feature.main.MainRoute
import com.swordfish.lemuroid.app.mobile.feature.main.navigateToRoute
import com.swordfish.lemuroid.app.shared.library.LibraryIndexScheduler
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidCardSettingsGroup
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsList
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsMenuLink
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsPage
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsSlider
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsSwitch
import com.swordfish.lemuroid.app.utils.android.settings.booleanPreferenceState
import com.swordfish.lemuroid.app.utils.android.settings.indexPreferenceState
import com.swordfish.lemuroid.app.utils.android.settings.intPreferenceState
import com.swordfish.lemuroid.app.utils.android.stringListResource

/** Main settings page: one row per category, so the whole list fits on one screen. */
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
) {
    LemuroidSettingsPage(modifier = modifier) {
        LemuroidCardSettingsGroup {
            CategoryLink(navController, MainRoute.SETTINGS_LIBRARY, Icons.Outlined.Folder, R.string.settings_description_library)
            CategoryLink(navController, MainRoute.SETTINGS_DISPLAY, Icons.Outlined.DarkMode, R.string.settings_description_display)
            CategoryLink(navController, MainRoute.SETTINGS_CONTROLS, Icons.Outlined.SportsEsports, R.string.settings_description_controls)
            CategoryLink(navController, MainRoute.SETTINGS_SYSTEM, Icons.Outlined.Save, R.string.settings_description_system)
        }
        LemuroidCardSettingsGroup {
            CategoryLink(navController, MainRoute.SETTINGS_ABOUT, Icons.Outlined.Info, R.string.settings_description_about)
            CategoryLink(navController, MainRoute.SETTINGS_LICENSES, Icons.Outlined.Description, R.string.settings_description_licenses)
        }
    }
}

@Composable
private fun CategoryLink(
    navController: NavController,
    route: MainRoute,
    icon: ImageVector,
    descriptionId: Int,
) {
    LemuroidSettingsMenuLink(
        icon = { SettingsIcon(icon) },
        title = { Text(text = stringResource(id = route.titleId)) },
        subtitle = { Text(text = stringResource(id = descriptionId)) },
        onClick = { navController.navigateToRoute(route) },
    )
}

@Composable
fun SettingsLibraryScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel,
    navController: NavController,
) {
    val state =
        viewModel.uiState
            .collectAsState(SettingsViewModel.State())
            .value

    val scanInProgress =
        viewModel.directoryScanInProgress
            .collectAsState(false)
            .value

    val indexingInProgress =
        viewModel.indexingInProgress
            .collectAsState(false)
            .value

    LemuroidSettingsPage(modifier = modifier) {
        RomsSettings(
            state = state,
            onChangeFolder = { viewModel.changeLocalStorageFolder() },
            indexingInProgress = indexingInProgress,
            scanInProgress = scanInProgress,
        )
        CoreSettings(indexingInProgress = indexingInProgress, navController = navController)
    }
}

@Composable
fun SettingsDisplayScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
) {
    LemuroidSettingsPage(modifier = modifier) {
        AppearanceSettings(navController = navController)
        ScreenSettings()
    }
}

@Composable
fun SettingsControlsScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
) {
    LemuroidSettingsPage(modifier = modifier) {
        InputSettings(navController = navController)
    }
}

@Composable
fun SettingsSystemScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel,
    navController: NavController,
) {
    val state =
        viewModel.uiState
            .collectAsState(SettingsViewModel.State())
            .value

    LemuroidSettingsPage(modifier = modifier) {
        SaveSettings(isSaveSyncSupported = state.isSaveSyncSupported, navController = navController)
    }
}

@Composable
private fun CoreSettings(
    indexingInProgress: Boolean,
    navController: NavController,
) {
    LemuroidCardSettingsGroup(
        title = { Text(text = stringResource(id = R.string.settings_category_cores)) },
    ) {
        LemuroidSettingsMenuLink(
            icon = { SettingsIcon(Icons.Outlined.Download) },
            title = { Text(text = stringResource(id = R.string.settings_title_core_manager)) },
            subtitle = {
                Text(text = stringResource(id = R.string.settings_description_core_manager))
            },
            onClick = { navController.navigateToRoute(MainRoute.SETTINGS_CORE_MANAGER) },
        )
        LemuroidSettingsMenuLink(
            icon = { SettingsIcon(Icons.Outlined.Storage) },
            title = { Text(text = stringResource(id = R.string.settings_title_display_bios_info)) },
            subtitle = {
                Text(text = stringResource(id = R.string.settings_description_display_bios_info))
            },
            enabled = !indexingInProgress,
            onClick = { navController.navigateToRoute(MainRoute.SETTINGS_BIOS) },
        )
    }
}

@Composable
private fun SaveSettings(
    isSaveSyncSupported: Boolean,
    navController: NavController,
) {
    LemuroidCardSettingsGroup {
        LemuroidSettingsSwitch(
            state = booleanPreferenceState(R.string.pref_key_autosave, true),
            icon = { SettingsIcon(Icons.Outlined.Save) },
            title = { Text(text = stringResource(id = R.string.settings_title_enable_autosave)) },
            subtitle = { Text(text = stringResource(id = R.string.settings_description_enable_autosave)) },
        )
        if (isSaveSyncSupported) {
            LemuroidSettingsMenuLink(
                icon = { SettingsIcon(Icons.Outlined.CloudSync) },
                title = { Text(text = stringResource(id = R.string.settings_title_save_sync)) },
                subtitle = {
                    Text(text = stringResource(id = R.string.settings_description_save_sync))
                },
                onClick = { navController.navigateToRoute(MainRoute.SETTINGS_SAVE_SYNC) },
            )
        }
        LemuroidSettingsMenuLink(
            icon = { SettingsIcon(Icons.Outlined.Build) },
            title = { Text(text = stringResource(id = R.string.settings_title_advanced_settings)) },
            subtitle = {
                Text(text = stringResource(id = R.string.settings_description_advanced_settings))
            },
            onClick = { navController.navigateToRoute(MainRoute.SETTINGS_ADVANCED) },
        )
    }
}

@Composable
private fun InputSettings(navController: NavController) {
    LemuroidCardSettingsGroup(
        title = { Text(text = stringResource(id = R.string.settings_category_input)) },
    ) {
        LemuroidSettingsList(
            state =
                indexPreferenceState(
                    R.string.pref_key_haptic_feedback_mode,
                    "press",
                    stringListResource(R.array.pref_key_haptic_feedback_mode_values),
                ),
            icon = { SettingsIcon(Icons.Outlined.Vibration) },
            title = {
                Text(text = stringResource(id = R.string.settings_title_enable_touch_feedback))
            },
            items = stringListResource(R.array.pref_key_haptic_feedback_mode_display_names),
        )
        LemuroidSettingsMenuLink(
            icon = { SettingsIcon(Icons.Outlined.SportsEsports) },
            title = { Text(text = stringResource(id = R.string.settings_title_gamepad_settings)) },
            subtitle = {
                Text(text = stringResource(id = R.string.settings_description_gamepad_settings))
            },
            onClick = { navController.navigateToRoute(MainRoute.SETTINGS_INPUT_DEVICES) },
        )
    }
}

@Composable
private fun AppearanceSettings(navController: NavController) {
    LemuroidCardSettingsGroup(
        title = { Text(text = stringResource(id = R.string.settings_category_theme)) },
    ) {
        LemuroidSettingsList(
            state =
                indexPreferenceState(
                    R.string.pref_key_theme_mode,
                    "system",
                    stringListResource(R.array.pref_key_theme_mode_values).toList(),
                ),
            icon = { SettingsIcon(Icons.Outlined.DarkMode) },
            title = { Text(text = stringResource(id = R.string.settings_title_theme)) },
            items = stringListResource(R.array.pref_key_theme_mode_display_names),
        )
        LemuroidSettingsMenuLink(
            icon = { SettingsIcon(Icons.Outlined.Palette) },
            title = { Text(text = stringResource(id = R.string.settings_title_shell_skins)) },
            subtitle = { Text(text = stringResource(id = R.string.settings_description_shell_skins)) },
            onClick = { navController.navigateToRoute(MainRoute.SETTINGS_SHELL_SKINS) },
        )
    }
}

@Composable
private fun ScreenSettings() {
    val hdMode = booleanPreferenceState(R.string.pref_key_hd_mode, false)
    val immersiveMode = booleanPreferenceState(R.string.pref_key_enable_immersive_mode, false)

    LemuroidCardSettingsGroup(
        title = { Text(text = stringResource(id = R.string.settings_category_screen)) },
    ) {
        LemuroidSettingsSwitch(
            state = immersiveMode,
            icon = { SettingsIcon(Icons.Outlined.Fullscreen) },
            title = { Text(text = stringResource(id = R.string.settings_title_immersive_mode)) },
            subtitle = { Text(text = stringResource(id = R.string.settings_description_immersive_mode)) },
        )
        LemuroidSettingsSwitch(
            state = hdMode,
            icon = { SettingsIcon(Icons.Outlined.HighQuality) },
            title = { Text(text = stringResource(id = R.string.settings_title_hd_mode)) },
            subtitle = { Text(text = stringResource(id = R.string.settings_description_hd_mode)) },
        )
        LemuroidSettingsSlider(
            enabled = hdMode.value,
            state =
                intPreferenceState(
                    key = stringResource(id = R.string.pref_key_hd_mode_quality),
                    default = 2,
                ),
            steps = 1,
            valueRange = 0f..2f,
            icon = { SettingsIcon(Icons.Outlined.HighQuality) },
            title = { Text(text = stringResource(R.string.settings_title_hd_quality)) },
            subtitle = { Text(text = stringResource(id = R.string.settings_description_hd_quality)) },
        )
        LemuroidSettingsList(
            enabled = !hdMode.value,
            state =
                indexPreferenceState(
                    R.string.pref_key_shader_filter,
                    "auto",
                    stringListResource(R.array.pref_key_shader_filter_values).toList(),
                ),
            icon = { SettingsIcon(Icons.Outlined.Tune) },
            title = { Text(text = stringResource(id = R.string.display_filter)) },
            items = stringListResource(R.array.pref_key_shader_filter_display_names),
        )
        LemuroidSettingsList(
            state =
                indexPreferenceState(
                    R.string.pref_key_viewport_alignment,
                    "center",
                    stringListResource(R.array.pref_key_viewport_alignment_values).toList(),
                ),
            icon = { SettingsIcon(Icons.Outlined.AspectRatio) },
            title = { Text(text = stringResource(id = R.string.settings_title_viewport_alignment)) },
            items = stringListResource(R.array.pref_key_viewport_alignment_display_names),
        )
    }
}

@Composable
private fun RomsSettings(
    state: SettingsViewModel.State,
    onChangeFolder: () -> Unit,
    indexingInProgress: Boolean,
    scanInProgress: Boolean,
) {
    val context = LocalContext.current

    val currentDirectory = state.currentDirectory
    val emptyDirectory = stringResource(R.string.none)

    val currentDirectoryName =
        remember(state.currentDirectory) {
            runCatching {
                DocumentFile.fromTreeUri(context, Uri.parse(currentDirectory))?.name
            }.getOrNull() ?: emptyDirectory
        }

    LemuroidCardSettingsGroup(title = { Text(text = stringResource(id = R.string.roms)) }) {
        LemuroidSettingsMenuLink(
            icon = { SettingsIcon(Icons.Outlined.Folder) },
            title = { Text(text = stringResource(id = R.string.directory)) },
            subtitle = { Text(text = currentDirectoryName) },
            onClick = { onChangeFolder() },
            enabled = !indexingInProgress,
        )
        if (scanInProgress) {
            LemuroidSettingsMenuLink(
                icon = { SettingsIcon(Icons.Outlined.Stop) },
                title = { Text(text = stringResource(id = R.string.stop)) },
                onClick = { LibraryIndexScheduler.cancelLibrarySync(context) },
            )
        } else {
            LemuroidSettingsMenuLink(
                icon = { SettingsIcon(Icons.Outlined.Sync) },
                title = { Text(text = stringResource(id = R.string.rescan)) },
                onClick = { LibraryIndexScheduler.scheduleLibrarySync(context) },
                enabled = !indexingInProgress,
            )
        }
    }
}
