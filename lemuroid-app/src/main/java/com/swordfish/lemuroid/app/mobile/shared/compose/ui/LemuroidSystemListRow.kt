package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.shared.systems.MetaSystemInfo
import com.swordfish.lemuroid.common.graphics.ColorUtils
import com.swordfish.lemuroid.lib.library.MetaSystemID

@Composable
fun LemuroidSystemListRow(
    modifier: Modifier = Modifier,
    system: MetaSystemInfo,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit,
) {
    val top = if (isFirst) 28.dp else 4.dp
    val bottom = if (isLast) 28.dp else 4.dp

    Surface(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            leadingContent = { SystemLogo(system) },
            headlineContent = { Text(stringResource(system.metaSystem.titleResId)) },
            supportingContent = { Text(stringResource(R.string.system_grid_details, system.count.toString())) },
            trailingContent = {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            },
        )
    }
}

@Composable
private fun SystemLogo(system: MetaSystemInfo) {
    // Each console has its own hue, lighter on dark surfaces so the logo stays readable.
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val hue = system.metaSystem.ordinal.toFloat() / MetaSystemID.values().size
    // The name is next to the logo, so it needs no description of its own.
    Icon(
        modifier = Modifier.size(48.dp),
        painter = painterResource(id = system.metaSystem.imageResId),
        contentDescription = null,
        tint = Color(ColorUtils.color(hue, saturation = 0.7f, lightness = if (isDark) 0.7f else 0.38f)),
    )
}
