package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableChipColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * The ONE selected style (Figma: Components > Chip / Choice card / Segment):
 * primaryContainer fill + 2dp primary border + check icon + onPrimaryContainer text.
 * v46 had five different selected treatments; use these helpers for anything selectable.
 */
object VitalSelection {
    val SelectedBorderWidth = 2.dp

    @Composable
    fun containerColor(selected: Boolean): Color =
        if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface

    @Composable
    fun contentColor(selected: Boolean): Color =
        if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface

    @Composable
    fun border(selected: Boolean): BorderStroke =
        if (selected) BorderStroke(SelectedBorderWidth, MaterialTheme.colorScheme.primary)
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
}

/**
 * Drop-in replacement for Material3 FilterChip that always uses the system selected style.
 * [colors] and [shape] are accepted for source compatibility but ignored on purpose, so screens
 * can't drift back to their own selected colours. A caller's [leadingIcon] shows only when unselected;
 * selected chips always show the check so state isn't conveyed by colour alone (WCAG 1.4.1).
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun VitalFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    shape: Shape? = null,
    colors: SelectableChipColors? = null
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = label,
        modifier = modifier,
        enabled = enabled,
        leadingIcon = if (selected) {
            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
        } else leadingIcon,
        trailingIcon = trailingIcon,
        shape = MaterialTheme.shapes.extraLarge,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurface,
            iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = enabled,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outline,
            selectedBorderColor = MaterialTheme.colorScheme.primary,
            borderWidth = 1.dp,
            selectedBorderWidth = VitalSelection.SelectedBorderWidth
        )
    )
}
