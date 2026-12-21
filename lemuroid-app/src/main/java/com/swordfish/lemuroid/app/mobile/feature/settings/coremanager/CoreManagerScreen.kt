package com.swordfish.lemuroid.app.mobile.feature.settings.coremanager

import android.text.format.Formatter
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidCardSettingsGroup
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsMenuLink
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsPage
import com.swordfish.lemuroid.lib.core.CoreInstallState

@Composable
fun CoreManagerScreen(
    modifier: Modifier = Modifier,
    viewModel: CoreManagerViewModel,
) {
    val cores = viewModel.cores.collectAsState().value
    val error = viewModel.error.collectAsState().value

    val anyMissing = cores.any { it.info.state == CoreInstallState.NOT_INSTALLED }
    val anyBusy = cores.any { it.busy }

    LemuroidSettingsPage(modifier = modifier.fillMaxWidth()) {
        ElevatedCard(
            colors =
                CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                ),
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp),
        ) {
            Text(
                modifier = Modifier.padding(16.dp),
                text = stringResource(R.string.settings_core_manager_info),
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        if (error != null) {
            ElevatedCard(
                colors =
                    CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                    ),
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp),
            ) {
                Text(
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp),
                    text = stringResource(R.string.settings_core_manager_error, error),
                    style = MaterialTheme.typography.bodyMedium,
                )
                TextButton(
                    modifier = Modifier.padding(start = 8.dp),
                    onClick = { viewModel.dismissError() },
                ) {
                    Text(text = stringResource(R.string.settings_core_manager_dismiss))
                }
            }
        }

        if (anyMissing) {
            Button(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp),
                enabled = !anyBusy,
                onClick = { viewModel.downloadAllMissing() },
            ) {
                Text(text = stringResource(R.string.settings_core_manager_download_all))
            }
        }

        LemuroidCardSettingsGroup {
            cores.forEach { item -> CoreRow(item, viewModel) }
        }
    }
}

@Composable
private fun CoreRow(
    item: CoreItem,
    viewModel: CoreManagerViewModel,
) {
    val context = LocalContext.current
    val info = item.info

    val status =
        when (info.state) {
            CoreInstallState.BUNDLED -> stringResource(R.string.settings_core_manager_state_bundled)
            CoreInstallState.INSTALLED -> stringResource(R.string.settings_core_manager_state_installed)
            CoreInstallState.NOT_INSTALLED -> stringResource(R.string.settings_core_manager_state_missing)
        }
    val size = info.sizeBytes?.let { " · " + Formatter.formatShortFileSize(context, it) } ?: ""
    val systems = item.systems.joinToString(", ") { context.getString(it.shortTitleResId) }

    LemuroidSettingsMenuLink(
        title = { Text(text = info.coreID.coreDisplayName) },
        subtitle = { Text(text = "$systems\n$status$size") },
        action = {
            when {
                item.busy -> CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                info.state == CoreInstallState.BUNDLED ->
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = stringResource(R.string.settings_core_manager_state_bundled),
                    )
                info.state == CoreInstallState.INSTALLED ->
                    IconButton(onClick = { viewModel.delete(info.coreID) }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.settings_core_manager_delete),
                        )
                    }
                else ->
                    IconButton(onClick = { viewModel.download(info.coreID) }) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = stringResource(R.string.settings_core_manager_download),
                        )
                    }
            }
        },
        onClick = {},
    )
}
