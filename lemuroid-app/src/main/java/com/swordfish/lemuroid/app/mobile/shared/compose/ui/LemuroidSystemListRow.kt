package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.shared.systems.MetaSystemInfo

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
            leadingContent = { SystemTile(system) },
            headlineContent = { Text(stringResource(system.metaSystem.titleResId)) },
            supportingContent = { Text(stringResource(R.string.system_grid_details, system.count.toString())) },
            trailingContent = {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            },
        )
    }
}

@Composable
private fun SystemTile(system: MetaSystemInfo) {
    Box(
        modifier =
            Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(system.metaSystem.color())),
        contentAlignment = Alignment.Center,
    ) {
        // The name is next to the tile, so the logo needs no description of its own.
        Image(
            modifier = Modifier.fillMaxSize(0.75f),
            painter = painterResource(id = system.metaSystem.imageResId),
            contentDescription = null,
        )
    }
}
