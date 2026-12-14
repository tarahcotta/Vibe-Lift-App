package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class RestTimerState { Idle, Running, Paused, Done }

/** Ring colour per state (Figma: Components > Rest timer). Amber only while running. */
@Composable
fun restTimerColor(state: RestTimerState): Color = when (state) {
    RestTimerState.Running -> MaterialTheme.colorScheme.tertiary
    RestTimerState.Paused -> MaterialTheme.colorScheme.outline
    RestTimerState.Done -> MaterialTheme.colorScheme.primary
    RestTimerState.Idle -> Color.Transparent
}

/**
 * The one rest-timer visual, shared by the full sheet/card (200dp) and the floating bar (40dp),
 * so both read as the same timer. [progress] is elapsed rest, 0..1.
 */
@Composable
fun RestTimerRing(
    progress: Float,
    state: RestTimerState,
    modifier: Modifier = Modifier,
    size: Dp = 200.dp,
    strokeWidth: Dp = 8.dp,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    val indicator = restTimerColor(state)
    val sweep = if (state == RestTimerState.Done) 1f else progress.coerceIn(0f, 1f)
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = androidx.compose.ui.geometry.Size(this.size.width - stroke, this.size.height - stroke)
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
            drawArc(track, 0f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
            if (sweep > 0f) {
                drawArc(indicator, -90f, 360f * sweep, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            }
        }
        content()
    }
}
