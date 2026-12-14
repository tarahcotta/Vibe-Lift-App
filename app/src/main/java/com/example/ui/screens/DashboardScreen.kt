package com.example.ui.screens

import android.widget.Toast
import com.example.ui.components.VitalFilterChip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.example.ui.theme.BoneDensityGold
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Info
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoCamera
import coil.compose.AsyncImage
import java.io.File
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LoggedSetEntity
import com.example.data.LoggedWorkoutSessionEntity
import com.example.data.UserProfileEntity
import com.example.data.WorkoutRoutineEntity
import com.example.ui.VitalViewModel
import com.example.ui.components.AIRecommendationsCard
import com.example.ui.components.CustomFlowRow
import com.example.ui.components.AuthSyncCard
import com.example.ui.components.FirstWorkoutOnboardingCard
import com.example.ui.components.ProgressiveOverloadHighlightCard
import com.example.ui.components.ProgressiveOverloadInfo
import com.example.ui.components.ScreenSkeletonLoader
import com.example.ui.components.WeightProgressionVicoChartCard
import com.example.ui.components.WomensStrengthLogoIcon
import com.example.ui.components.WorkoutCalendarSummaryCard
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Calendar
import java.util.Locale
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.filled.Refresh
import com.example.ui.components.LoadBearingVolumeChart

import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

/**
 * Data model representing calculated weekly strength training habit frequency from Room database.
 */
data class WeeklyFrequencyDataPoint(
    val weekLabel: String,
    val weekNumber: Int,
    val year: Int,
    val sessionCount: Float,
    val targetCount: Float,
    val totalVolume: Float,
    val totalSets: Int,
    val isCurrentWeek: Boolean
)

/**
 * Data model representing calculated osteogenic bone density stimulus progress from Room database.
 */
data class BoneDensityTrendDataPoint(
    val dateTimestamp: Long,
    val dateFormatted: String,
    val routineTitle: String,
    val osteogenicScore: Float, // Calculated load index combining axial load, intensity, and volume
    val axialVolumeLbs: Float,
    val compoundSets: Int,
    val avgRpe: Float,
    val densityTier: String // "Optimal Remodeling", "Active Stimulus", "Maintenance"
)

@Composable
fun DashboardScreen(
    profile: UserProfileEntity? = null,
    routines: List<WorkoutRoutineEntity> = emptyList(),
    sessions: List<LoggedWorkoutSessionEntity> = emptyList(),
    overloadList: List<ProgressiveOverloadInfo> = emptyList(),
    isSessionActive: Boolean = false,
    viewModel: VitalViewModel? = null,
    onOpenAuthDialog: () -> Unit = {},
    onSelectRoutine: (WorkoutRoutineEntity) -> Unit = {},
    onNavigateToAssessment: () -> Unit = {},
    onNavigateToLogger: () -> Unit = {},
    onNavigateToGuide: () -> Unit = {},
    onNavigateToActivity: (() -> Unit)? = null,
    onNavigateToProgress: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val isLoading by (viewModel?.isDataLoading?.collectAsState() ?: remember { mutableStateOf(false) })
    val allLoggedSets by (viewModel?.allLoggedSets?.collectAsState() ?: remember { mutableStateOf(emptyList()) })

    if (isLoading && sessions.isEmpty() && routines.isEmpty() && profile == null) {
        ScreenSkeletonLoader(modifier = modifier)
        return
    }

    // Weekly Target from Room user profile (defaults to 3 days/week)
    val targetDaysPerWeek = profile?.scheduleDaysPerWeek ?: 3

    // 1. Process Weekly Frequency Data from Room database
    val weeklyFrequencyList = remember(sessions, targetDaysPerWeek) {
        calculateWeeklyFrequencyData(sessions, targetDaysPerWeek)
    }


    // Aggregate Summary Metrics
    val totalSessionsLogged = sessions.size
    val totalVolumeAllTime = sessions.sumOf { it.totalVolumeLbs.toDouble() }.toInt()

    // Current Week Adherence
    val currentWeekSessionCount = weeklyFrequencyList.lastOrNull()?.sessionCount?.toInt() ?: 0
    val adherencePercent = if (targetDaysPerWeek > 0) {
        ((currentWeekSessionCount.toFloat() / targetDaysPerWeek.toFloat()) * 100).toInt().coerceAtMost(100)
    } else 100

    val coroutineScope = rememberCoroutineScope()
    var metricDetailExplanation by remember { mutableStateOf<Pair<String, String>?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
        // Active Session Resume Banner (Immediate Priority if Workout Running)
        if (isSessionActive) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .clickable { onNavigateToLogger() }
                    .testTag("active_session_resume_banner"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Workout in Progress",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Tap to resume your current session",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Hero Dashboard Header Card - High-Impact Primary Action (Directly Above Fold)
        // Next workout = the plan day after the one you logged last (was always day 1).
        val lastLoggedTitle = sessions.maxByOrNull { it.dateTimestamp }?.routineDayTitle
        val lastIndex = routines.indexOfFirst { it.dayName == lastLoggedTitle }
        val nextRoutine = if (lastIndex >= 0) routines[(lastIndex + 1) % routines.size] else routines.firstOrNull()
        val nextRoutineTitle = nextRoutine?.dayName ?: "Your first workout"

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dashboard_hero_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "NEXT WORKOUT",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.sp
                        )
                        val displayTitle = when {
                            nextRoutineTitle.contains("Heavy Axial Load", ignoreCase = true) || nextRoutineTitle.contains("Axial Loading", ignoreCase = true) -> "Day 1: Spine & Hip Strength"
                            nextRoutineTitle.contains("Posterior Chain", ignoreCase = true) -> "Day 2: Hips, Hamstrings & Mobility"
                            nextRoutineTitle.contains("Unilateral", ignoreCase = true) || nextRoutineTitle.contains("Balance", ignoreCase = true) -> "Day 3: Balance, Stability & Carries"
                            else -> nextRoutineTitle
                        }
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Primary Start Workout Button (Dominant Hero Action)
                Button(
                    onClick = {
                        nextRoutine?.let(onSelectRoutine)
                        onNavigateToLogger()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("start_workout_cta"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Icon(imageVector = if (isSessionActive) Icons.Default.Refresh else Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isSessionActive) "Resume workout" else "Start workout",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }

                Text(
                    text = "$currentWeekSessionCount of $targetDaysPerWeek workouts done this week",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Spacer(modifier = Modifier.height(16.dp))

        if (totalSessionsLogged == 0) {
            // First run: no zero-value stats. Explain what the first session does, in plain words.
            Card(
                modifier = Modifier.fillMaxWidth().testTag("dashboard_first_run_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "New here?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Your first workout sets your starting weights. Pick a weight you could lift a few more times than asked. The app adjusts from there.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = onNavigateToAssessment, contentPadding = PaddingValues(0.dp)) {
                        Text("Set joints, equipment and schedule first")
                    }
                }
            }
        } else {
            // This week at a glance; details live on the Progress tab.
            Card(
                modifier = Modifier.fillMaxWidth().testTag("dashboard_week_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        DashboardHeaderMetric(
                            label = "This week",
                            value = "$currentWeekSessionCount/$targetDaysPerWeek",
                            subtext = "workouts",
                            statusColor = MaterialTheme.colorScheme.primary,
                            progress = (currentWeekSessionCount.toFloat() / targetDaysPerWeek.toFloat()).coerceAtMost(1f),
                            onClick = {
                                metricDetailExplanation = Pair(
                                    "Workouts this week",
                                    "Your goal is $targetDaysPerWeek workouts a week. Change it in Training preferences."
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                        DashboardHeaderMetric(
                            label = "All time",
                            value = "$totalSessionsLogged",
                            subtext = "workouts",
                            statusColor = MaterialTheme.colorScheme.onSurface,
                            onClick = {
                                metricDetailExplanation = Pair(
                                    "Workouts logged",
                                    "You've finished $totalSessionsLogged workouts since you started."
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                        DashboardHeaderMetric(
                            label = "Lifted",
                            value = formatPounds(totalVolumeAllTime),
                            subtext = "lb total",
                            statusColor = MaterialTheme.colorScheme.onSurface,
                            onClick = {
                                metricDetailExplanation = Pair(
                                    "Total weight lifted",
                                    "Weight × reps, added up across every completed set: ${"%,d".format(totalVolumeAllTime)} lb."
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (onNavigateToProgress != null) {
                        TextButton(onClick = onNavigateToProgress, modifier = Modifier.align(Alignment.End)) {
                            Text("See progress")
                        }
                    }
                }
            }

            // Ask to sign in only once there's something worth backing up.
            val firebaseReady = viewModel?.isFirebaseConfigured?.collectAsState()?.value ?: false
            if (viewModel != null && firebaseReady) {
                Spacer(modifier = Modifier.height(16.dp))
                AuthSyncCard(
                    viewModel = viewModel,
                    onOpenAuthDialog = onOpenAuthDialog
                )
            }
        }

        Spacer(modifier = Modifier.height(120.dp))
        }
    }

    // Educational Metric Explanation Dialog (Clear Clinical Guidance)
    if (metricDetailExplanation != null) {
        val (title, explanation) = metricDetailExplanation!!
        AlertDialog(
            onDismissRequest = { metricDetailExplanation = null },
            icon = {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(text = title, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(text = explanation, style = MaterialTheme.typography.bodyMedium)
            },
            confirmButton = {
                Button(onClick = { metricDetailExplanation = null }) {
                    Text("Got It")
                }
            }
        )
    }
}

// =============================================================================
// VICO CHART 1: STRENGTH TRAINING FREQUENCY & HABIT CONSISTENCY
// =============================================================================

@Composable
fun StrengthTrainingFrequencyVicoChartCard(
    weeklyFrequencyList: List<WeeklyFrequencyDataPoint>,
    targetDaysPerWeek: Int,
    totalSessionsLogged: Int,
    onStartWorkout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedRange by remember { mutableStateOf("Last 6 Weeks") }

    val filteredWeeks = remember(weeklyFrequencyList, selectedRange) {
        when (selectedRange) {
            "Last 4 Weeks" -> weeklyFrequencyList.takeLast(4)
            "Last 6 Weeks" -> weeklyFrequencyList.takeLast(6)
            else -> weeklyFrequencyList.takeLast(10)
        }
    }

    val modelProducer = remember { CartesianChartModelProducer() }
    val counts = remember(filteredWeeks) { filteredWeeks.map { it.sessionCount } }

    LaunchedEffect(counts) {
        modelProducer.runTransaction {
            lineSeries {
                series(counts)
            }
        }
    }

    // Adherence Stats Calculation
    val totalWeeksTracked = filteredWeeks.size
    val weeksMeetingGoal = filteredWeeks.count { it.sessionCount >= targetDaysPerWeek }
    val averageWorkoutsPerWeek = if (totalWeeksTracked > 0) {
        String.format(Locale.getDefault(), "%.1f", filteredWeeks.map { it.sessionCount }.average())
    } else "0.0"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("strength_frequency_vico_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Frequency",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Weekly Training Consistency",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Completed sessions vs $targetDaysPerWeek-day weekly target",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Consistency",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Timeframe Selector Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Last 4 Weeks", "Last 6 Weeks", "All Time").forEach { range ->
                    VitalFilterChip(
                        selected = (selectedRange == range),
                        onClick = { selectedRange = range },
                        label = { Text(range, fontSize = 12.sp) },
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Key Statistics Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Target",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$targetDaysPerWeek days/wk",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Average",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$averageWorkoutsPerWeek sessions",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Goal Adherence",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$weeksMeetingGoal of $totalWeeksTracked wks",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (weeksMeetingGoal >= totalWeeksTracked / 2) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (totalSessionsLogged == 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ShowChart,
                            contentDescription = "No Data",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No workouts logged yet.\nComplete your first session to track frequency trends!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onStartWorkout,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Log First Session")
                        }
                    }
                }
            } else {
                // Vico Frequency Line/Curve Chart
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .padding(vertical = 4.dp)
                ) {
                    CartesianChartHost(
                        chart = rememberCartesianChart(
                            rememberLineCartesianLayer(),
                            startAxis = VerticalAxis.rememberStart(),
                            bottomAxis = HorizontalAxis.rememberBottom(),
                        ),
                        modelProducer = modelProducer,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Weekly Breakdown Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filteredWeeks.forEach { week ->
                        val metGoal = week.sessionCount >= targetDaysPerWeek
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (metGoal) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (metGoal) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Goal Met",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = "${week.weekLabel}: ${week.sessionCount.toInt()}/${targetDaysPerWeek} sessions",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (week.isCurrentWeek) FontWeight.Bold else FontWeight.Normal,
                                    color = if (metGoal) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// VICO CHART 2: BONE DENSITY IMPROVEMENT TRENDS
// =============================================================================

@Composable
fun BoneDensityTrendsVicoChartCard(
    boneDensityTrends: List<BoneDensityTrendDataPoint>,
    onNavigateToGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val modelProducer = remember { CartesianChartModelProducer() }
    val scores = remember(boneDensityTrends) {
        if (boneDensityTrends.isNotEmpty()) {
            boneDensityTrends.map { it.osteogenicScore }
        } else {
            listOf(0f)
        }
    }

    LaunchedEffect(scores) {
        if (scores.isNotEmpty() && scores.first() > 0f) {
            modelProducer.runTransaction {
                lineSeries {
                    series(scores)
                }
            }
        }
    }

    val latestPoint = boneDensityTrends.lastOrNull()
    val peakScore = boneDensityTrends.maxOfOrNull { it.osteogenicScore } ?: 0f
    val initialScore = boneDensityTrends.firstOrNull()?.osteogenicScore ?: 0f
    val netGain = peakScore - initialScore

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bone_density_trends_vico_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // 1. Top Badges & Context Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "LOAD SCORE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "Bone Health",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Main Title Row with ample room to prevent awkward text wrapping
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Bone Density",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hip & Spine Load",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "How much load each workout put through your hips and spine",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Educational Score Explanation Callout Box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Information",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(top = 1.dp)
                    )
                    Text(
                        text = "Load score = weight × reps on squats, hinges and carries, adjusted for effort. It tracks training, not bone density, which only a DXA scan can measure.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (boneDensityTrends.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoGraph,
                                contentDescription = "Ghost Benchmark",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Prospective Stimulus Projection",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "Sample Target Preview",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Ghost Benchmark Trajectory Visual (Week 1 -> Week 6)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Baseline (Wk 1)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "1,200 pts",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Progression arrow",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Active Overload",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "2,400 pts",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Progression arrow",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Remodeling Zone",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "3,200+ pts",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = BoneDensityGold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Compound lifts like squats, deadlifts, and overhead presses place healthy compressive force on your spine and hips, signaling your body to deposit new bone tissue and build lasting density.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onNavigateToGuide) {
                            Text("Read Bone Science Guide →")
                        }
                    }
                }
            } else {
                // 4. Structured Metric Cards with Clear Visual Hierarchy & Spacing
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Current Score Card
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "LATEST SCORE",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${latestPoint?.osteogenicScore?.toInt() ?: 0}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Peak Stimulus Card
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "BEST SESSION",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${peakScore.toInt()}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = BoneDensityGold
                            )
                        }
                    }

                    // Stimulus Gain Card
                    val isPositiveGain = netGain >= 0
                    val gainColor = if (isPositiveGain) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = gainColor.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, gainColor.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "TOTAL GAIN",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                                color = gainColor
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (isPositiveGain) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                        contentDescription = null,
                                        tint = gainColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                }
                                Text(
                                    text = if (isPositiveGain) "+${netGain.toInt()}" else "${netGain.toInt()}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Black,
                                    color = gainColor
                                )
                            }
                            Text(
                                text = "pts",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 5. Dedicated Chart Canvas with Header, Legend, & Breathing Room
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "STRENGTH OVER TIME",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                Text(
                                    text = "Score per Workout",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .padding(vertical = 4.dp)
                        ) {
                            CartesianChartHost(
                                chart = rememberCartesianChart(
                                    rememberLineCartesianLayer(),
                                    startAxis = VerticalAxis.rememberStart(),
                                    bottomAxis = HorizontalAxis.rememberBottom(),
                                ),
                                modelProducer = modelProducer,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 6. Latest Session Stimulus Highlight
                if (latestPoint != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Latest: ${latestPoint.routineTitle} • ${latestPoint.dateFormatted}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Axial Volume: ${latestPoint.axialVolumeLbs.toInt()} lbs • ${latestPoint.compoundSets} compound sets @ RPE ${String.format(Locale.getDefault(), "%.1f", latestPoint.avgRpe)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                            ) {
                                Text(
                                    text = latestPoint.densityTier,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// BONE MINERAL DENSITY GOAL PROGRESS CARD
// =============================================================================

@Composable
fun BoneDensityGoalProgressCard(
    profile: UserProfileEntity?,
    sessions: List<LoggedWorkoutSessionEntity>,
    latestBmdScore: Int,
    weeklyAdherence: Int,
    onNavigateToGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bone_density_goals_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with Icon, Title, and Guide Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AccessibilityNew,
                                contentDescription = "BMD Goals",
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Bone Strength Goals",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Targets to protect bone density and strengthen joints",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    onClick = onNavigateToGuide,
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.height(34.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Guide",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Goal 1: Axial Loading Intensity (Target 3,000 BDSS)
            val axialTarget = 3000f
            val axialProgress = (latestBmdScore.toFloat() / axialTarget).coerceIn(0f, 1f)
            BmdGoalProgressItem(
                title = "Bone-Building Stimulus (Spine & Hip)",
                currentText = "$latestBmdScore / 3,000 pts",
                progress = axialProgress,
                statusText = if (axialProgress >= 1f) "Optimal Zone" else "${(axialProgress * 100).toInt()}% Target"
            )

            // Goal 2: Weekly Habit Adherence
            val habitProgress = (weeklyAdherence.toFloat() / 100f).coerceIn(0f, 1f)
            BmdGoalProgressItem(
                title = "Weekly Workout Goal",
                currentText = "$weeklyAdherence% of ${profile?.scheduleDaysPerWeek ?: 3} days target",
                progress = habitProgress,
                statusText = if (weeklyAdherence >= 100) "Goal Met" else "$weeklyAdherence%"
            )

            // Goal 3: Progressive Overload & RPE Target
            val totalSessions = sessions.size
            val consistencyProgress = (totalSessions.toFloat() / 12f).coerceIn(0f, 1f)
            BmdGoalProgressItem(
                title = "12-Week Bone-Building Cycle",
                currentText = "$totalSessions / 12 sessions completed",
                progress = consistencyProgress,
                statusText = if (totalSessions >= 12) "Cycle Finished" else "Week ${(totalSessions / 3) + 1}"
            )
        }
    }
}

@Composable
fun BmdGoalProgressItem(
    title: String,
    currentText: String,
    progress: Float,
    statusText: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (progress >= 1f) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, if (progress >= 1f) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (progress >= 1f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = if (progress >= 1f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = currentText,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun DashboardHeaderMetric(
    label: String,
    value: String,
    subtext: String,
    statusColor: Color = Color.Unspecified,
    progress: Float? = null,
    clickMessage: String? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Surface(
        modifier = modifier
            .padding(4.dp)
            .clip(RoundedCornerShape(14.dp))
            .let { 
                if (onClick != null) {
                    it.clickable { onClick() }
                } else if (clickMessage != null) {
                    it.clickable { Toast.makeText(context, clickMessage, Toast.LENGTH_SHORT).show() }
                } else {
                    it
                }
            },
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.5.sp
                )
                if (onClick != null) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Explain $label",
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                color = if (statusColor != Color.Unspecified) statusColor else MaterialTheme.colorScheme.primary
            )
            
            if (progress != null) {
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(100.dp)),
                    color = if (statusColor != Color.Unspecified) statusColor else MaterialTheme.colorScheme.primary,
                    trackColor = (if (statusColor != Color.Unspecified) statusColor else MaterialTheme.colorScheme.primary).copy(alpha = 0.15f)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtext,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
        }
    }
}

// =============================================================================
// CALCULATION HELPERS: ROOM DATABASE TRANSFORMATIONS
// =============================================================================

/**
 * Calculates weekly workout session frequency grouped by ISO week from Room sessions.
 */
fun calculateWeeklyFrequencyData(
    sessions: List<LoggedWorkoutSessionEntity>,
    targetDaysPerWeek: Int
): List<WeeklyFrequencyDataPoint> {
    val cal = Calendar.getInstance()
    val currentWeek = cal.get(Calendar.WEEK_OF_YEAR)
    val currentYear = cal.get(Calendar.YEAR)

    // Group sessions by "YEAR-WEEK"
    val grouped = sessions.groupBy { session ->
        val sCal = Calendar.getInstance().apply { timeInMillis = session.dateTimestamp }
        Pair(sCal.get(Calendar.YEAR), sCal.get(Calendar.WEEK_OF_YEAR))
    }

    val result = mutableListOf<WeeklyFrequencyDataPoint>()

    // Up to 8 calendar weeks including the current one, but never weeks before the user's first
    // logged session: weeks before they started are not "missed" weeks.
    val firstSessionMillis = sessions.minOfOrNull { it.dateTimestamp }
    val weeksSinceStart = if (firstSessionMillis == null) 0 else {
        val startCal = Calendar.getInstance().apply {
            timeInMillis = firstSessionMillis
            set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        ((System.currentTimeMillis() - startCal.timeInMillis) / (7L * 24 * 60 * 60 * 1000)).toInt()
    }
    for (i in minOf(7, weeksSinceStart) downTo 0) {
        val weekCal = Calendar.getInstance().apply {
            add(Calendar.WEEK_OF_YEAR, -i)
        }
        val yr = weekCal.get(Calendar.YEAR)
        val wk = weekCal.get(Calendar.WEEK_OF_YEAR)
        val weekSessions = grouped[Pair(yr, wk)] ?: emptyList()

        val label = if (i == 0) "This Wk" else "Wk $wk"
        val totalVolume = weekSessions.sumOf { it.totalVolumeLbs.toDouble() }.toFloat()
        val totalSets = weekSessions.sumOf { it.totalSetsCompleted }

        result.add(
            WeeklyFrequencyDataPoint(
                weekLabel = label,
                weekNumber = wk,
                year = yr,
                sessionCount = weekSessions.size.toFloat(),
                targetCount = targetDaysPerWeek.toFloat(),
                totalVolume = totalVolume,
                totalSets = totalSets,
                isCurrentWeek = (i == 0)
            )
        )
    }

    return result
}

/**
 * Calculates bone mineral density osteogenic load scores from Room sessions and logged sets.
 */
fun calculateBoneDensityTrends(
    sessions: List<LoggedWorkoutSessionEntity>,
    allLoggedSets: List<LoggedSetEntity>
): List<BoneDensityTrendDataPoint> {
    if (sessions.isEmpty()) return emptyList()

    val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())
    val setsBySession = allLoggedSets.groupBy { it.sessionId }

    return sessions.map { session ->
        val sets = setsBySession[session.id] ?: emptyList()

        var axialVolume = 0f
        var compoundSetCount = 0
        var totalRpe = 0
        var ratedCount = 0

        for (set in sets) {
            val name = set.exerciseName.lowercase()
            val isAxialCompound = name.contains("squat") || name.contains("deadlift") ||
                    name.contains("press") || name.contains("lunge") ||
                    name.contains("hip thrust") || name.contains("carry") ||
                    name.contains("row") || name.contains("clean")

            val weightFactor = if (isAxialCompound) 1.5f else 1.0f
            val setVolume = com.example.data.StrengthMath.setVolume(set) * weightFactor
            axialVolume += setVolume
            if (isAxialCompound) compoundSetCount++
            if (set.rpeActual > 0) { totalRpe += set.rpeActual; ratedCount++ }
        }

        val avgRpe = if (ratedCount > 0) totalRpe.toFloat() / ratedCount.toFloat() else 7.5f

        // Osteogenic stimulus score combines axial tonnage and intensity factor (RPE / 8.0)
        val rpeMultiplier = (avgRpe / 7.5f).coerceIn(0.8f, 1.4f)
        val baseVolume = if (axialVolume > 0f) axialVolume else session.totalVolumeLbs
        val osteogenicScore = (baseVolume * 0.85f * rpeMultiplier)

        val tier = when {
            osteogenicScore >= 3500f -> "High load"
            osteogenicScore >= 2000f -> "Moderate load"
            else -> "Light load"
        }

        BoneDensityTrendDataPoint(
            dateTimestamp = session.dateTimestamp,
            dateFormatted = dateFormat.format(Date(session.dateTimestamp)),
            routineTitle = session.routineDayTitle,
            osteogenicScore = osteogenicScore,
            axialVolumeLbs = if (axialVolume > 0f) axialVolume else session.totalVolumeLbs,
            compoundSets = if (compoundSetCount > 0) compoundSetCount else session.totalSetsCompleted,
            avgRpe = avgRpe,
            densityTier = tier
        )
    }.sortedBy { it.dateTimestamp }
}

@Composable
fun LocalProgressPhotosMilestoneCard(
    viewModel: VitalViewModel,
    onNavigateToPhotos: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allPhotos by viewModel.allProgressPhotos.collectAsState()
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onNavigateToPhotos() }
            .testTag("local_progress_photos_milestone_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Visual Progress",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = "Visual Progress & Posture",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (allPhotos.isNotEmpty()) "${allPhotos.size} local checkpoints logged" else "Track posture and muscular changes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = "Offline",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Offline",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (allPhotos.isEmpty()) {
                Text(
                    text = "Capture baseline photos to visually evaluate thoracic alignment, posture improvements, and body composition changes safely offline.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onNavigateToPhotos,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = "Camera", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Capture Baseline Photo")
                }
            } else {
                val latestPhoto = allPhotos.firstOrNull()
                val baselinePhoto = allPhotos.lastOrNull()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (baselinePhoto != null) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Baseline (${dateFormat.format(Date(baselinePhoto.dateTimestamp))})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black)
                            ) {
                                AsyncImage(
                                    model = File(baselinePhoto.filePath),
                                    contentDescription = "Baseline Photo",
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }

                    if (latestPhoto != null && latestPhoto.id != baselinePhoto?.id) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Latest (${dateFormat.format(Date(latestPhoto.dateTimestamp))})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black)
                            ) {
                                AsyncImage(
                                    model = File(latestPhoto.filePath),
                                    contentDescription = "Latest Photo",
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "100% on-device storage guarantee",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    TextButton(
                        onClick = onNavigateToPhotos,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Compare & View All", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}


@Composable
fun DashboardEmptyState(onStartWorkoutClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_empty_state_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 40.dp, horizontal = 24.dp).fillMaxWidth()
        ) {
            Surface(
                modifier = Modifier.size(80.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "Ready for Your First Workout?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "Start with your personalized Day 1 routine. We'll guide you step-by-step through each exercise and track your progress automatically.",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onStartWorkoutClick,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(56.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "START FIRST WORKOUT",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TodayRoutineFocusCard(
    routine: WorkoutRoutineEntity?,
    onStartWorkout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "TODAY'S WORKOUT",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = routine?.title ?: "Recovery & Mobility Flow",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "Targeted resistance designed to build muscle, protect your spine and hips, and improve joint stability.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Tap Start Workout above whenever you're ready.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ClinicalInsightPill(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** 950 -> "950", 12_400 -> "12.4k", 0 -> "0". The old "${v / 1000}k" showed "0k" for anything under 1,000. */
internal fun formatPounds(value: Int): String = when {
    value < 1000 -> "%,d".format(value)
    value < 100_000 -> "%.1fk".format(value / 1000f).replace(".0k", "k")
    else -> "${value / 1000}k"
}
