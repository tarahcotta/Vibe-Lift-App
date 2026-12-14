package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LoggedWorkoutSessionEntity
import com.example.data.WorkoutRoutineEntity
import com.example.ui.components.WorkoutCalendarSummaryCard

@Composable
fun CalendarScreen(
    sessions: List<LoggedWorkoutSessionEntity>,
    routines: List<WorkoutRoutineEntity>,
    onStartWorkout: (WorkoutRoutineEntity?) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title lives in the top bar; month totals live in the calendar card header.
        // Main Calendar Card
        WorkoutCalendarSummaryCard(
            sessions = sessions,
            routines = routines,
            onStartWorkout = onStartWorkout,
            modifier = Modifier.testTag("full_calendar_view_card")
        )

        CalendarLegend()

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalendarLegend() {
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
    ) {
        LegendItem("Workout done") {
            androidx.compose.foundation.layout.Box(
                Modifier.size(14.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
                    .background(com.example.ui.theme.BoneDensityGold.copy(alpha = 0.85f))
            )
        }
        LegendItem("Today") {
            androidx.compose.foundation.layout.Box(
                Modifier.size(14.dp).border(1.5.dp, MaterialTheme.colorScheme.primary, androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
            )
        }
        LegendItem("Planned") {
            androidx.compose.foundation.layout.Box(
                Modifier.size(6.dp).clip(androidx.compose.foundation.shape.CircleShape).background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}

@Composable
private fun LegendItem(label: String, swatch: @Composable () -> Unit) {
    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        swatch()
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
