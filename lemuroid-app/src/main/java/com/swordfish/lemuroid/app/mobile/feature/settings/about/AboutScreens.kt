package com.swordfish.lemuroid.app.mobile.feature.settings.about

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.navigation.NavController
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.feature.main.MainRoute
import com.swordfish.lemuroid.app.mobile.feature.main.navigateToRoute
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidCardSettingsGroup
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsMenuLink
import com.swordfish.lemuroid.app.utils.android.settings.LemuroidSettingsPage
import com.swordfish.lemuroid.app.utils.android.settings.SettingsIcon

private const val FORK_URL = "https://github.com/andikatuluspangestu/yale-emulator"
private const val UPSTREAM_URL = "https://github.com/Swordfish90/Lemuroid"

@Composable
fun AboutScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
) {
    val context = LocalContext.current
    val versionName =
        remember {
            runCatching {
                context.packageManager.getPackageInfo(context.packageName, 0).versionName
            }.getOrNull().orEmpty()
        }
    val appIcon =
        remember {
            runCatching {
                context.packageManager.getApplicationIcon(context.packageName)
                    .toBitmap(192, 192)
                    .asImageBitmap()
            }.getOrNull()
        }

    fun openUrl(url: String) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    LemuroidSettingsPage(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (appIcon != null) {
                Image(
                    bitmap = appIcon,
                    contentDescription = null,
                    modifier = Modifier.size(96.dp).clip(RoundedCornerShape(28.dp)),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.lemuroid_name),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(R.string.about_version, versionName),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.about_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        LemuroidCardSettingsGroup {
            LemuroidSettingsMenuLink(
                icon = { SettingsIcon(Icons.Outlined.Code) },
                title = { Text(text = stringResource(R.string.about_source_code)) },
                subtitle = { Text(text = stringResource(R.string.about_source_code_description)) },
                onClick = { openUrl(FORK_URL) },
            )
            LemuroidSettingsMenuLink(
                icon = { SettingsIcon(Icons.Outlined.Favorite) },
                title = { Text(text = stringResource(R.string.about_upstream)) },
                subtitle = { Text(text = stringResource(R.string.about_upstream_description)) },
                onClick = { openUrl(UPSTREAM_URL) },
            )
            LemuroidSettingsMenuLink(
                icon = { SettingsIcon(Icons.Outlined.Description) },
                title = { Text(text = stringResource(R.string.settings_title_licenses)) },
                subtitle = { Text(text = stringResource(R.string.settings_description_licenses)) },
                onClick = { navController.navigateToRoute(MainRoute.SETTINGS_LICENSES) },
            )
        }

        Text(
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 20.dp),
            text = stringResource(R.string.about_credits),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun LicensesScreen(modifier: Modifier = Modifier) {
    val entries =
        listOf(
            R.string.licenses_lemuroid_title to R.string.licenses_lemuroid_body,
            R.string.licenses_cores_title to R.string.licenses_cores_body,
            R.string.licenses_covers_title to R.string.licenses_covers_body,
            R.string.licenses_logos_title to R.string.licenses_logos_body,
            R.string.licenses_libraries_title to R.string.licenses_libraries_body,
        )

    LemuroidSettingsPage(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            entries.forEach { (title, body) ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = stringResource(title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
