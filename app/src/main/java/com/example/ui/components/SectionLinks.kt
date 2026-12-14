package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

data class SectionLink(val label: String, val icon: ImageVector, val onClick: () -> Unit)

/**
 * Entry points to a tab's sub-pages (e.g. Progress -> Calendar, History), shown at the top of the
 * tab root so they're found without the old Tools hub.
 */
@Composable
fun SectionLinks(links: List<SectionLink>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        links.forEach { link ->
            AssistChip(
                onClick = link.onClick,
                label = { Text(link.label) },
                leadingIcon = { Icon(link.icon, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
        }
    }
}
