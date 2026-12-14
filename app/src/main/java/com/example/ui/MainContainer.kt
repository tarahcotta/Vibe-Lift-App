package com.example.ui

import com.example.ui.screens.CalendarScreen
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.outlined.CalendarMonth


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PhotoLibrary
import com.example.ui.components.AuthDialog
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import com.example.ui.theme.ThemeMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.WorkoutRoutineEntity
import com.example.ui.components.WomensStrengthLogoIcon
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.MenuBook
import com.example.ui.screens.ActiveLoggerScreen
import com.example.ui.screens.AssessmentScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExerciseLibraryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LongevityGuideScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PlateCalculatorScreen
import com.example.ui.screens.ProfileSetupScreen
import com.example.ui.screens.ProgressAnalyticsScreen
import com.example.ui.screens.RecentActivitySummaryScreen
import com.example.ui.screens.RoutineTableScreen

import com.example.ui.screens.ToolsScreen
import com.example.ui.screens.ProgressPhotosScreen

enum class NavDestination(
    val route: String,
    val title: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
) {
    HOME("home", "Dashboard", Icons.Filled.Home, Icons.Outlined.Home),
    CALENDAR("calendar", "Calendar", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    LIBRARY("library", "Exercises", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    ACTIVITY("activity", "Activity", Icons.Filled.History, Icons.Outlined.History),
    TABLE("table", "Plan", Icons.Filled.EventNote, Icons.Outlined.EventNote),
    LOGGER("logger", "Workout", Icons.Filled.PlayCircleFilled, Icons.Outlined.PlayCircle),
    PROGRESS("progress", "Analytics", Icons.Filled.Timeline, Icons.Outlined.Timeline),
    PLATE_CALC("plate_calc", "Plate Calc", Icons.Filled.Calculate, Icons.Outlined.Calculate),
    GUIDE("guide", "Science Guide", Icons.Filled.HealthAndSafety, Icons.Outlined.HealthAndSafety),
    PHOTOS("photos", "Photos", Icons.Filled.PhotoLibrary, Icons.Filled.PhotoLibrary),
    TOOLS("tools", "Tools", Icons.Filled.Build, Icons.Outlined.Build),
    ASSESSMENT("assessment", "Training preferences", Icons.AutoMirrored.Filled.Assignment, Icons.AutoMirrored.Outlined.Assignment),
    PROFILE_SETUP("profile_setup", "Profile", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle)
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainer(
    viewModel: VitalViewModel,
    modifier: Modifier = Modifier
) {
    var isSessionActive by remember { mutableStateOf(false) }
    var currentDestination by remember { mutableStateOf(NavDestination.HOME) }
    var customExercisesForSession by remember { mutableStateOf<List<com.example.data.WorkoutExerciseEntity>>(emptyList()) }
    var showThemeMenu by remember { mutableStateOf(false) }
    var showAuthDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val themeMode by viewModel.themeMode.collectAsState()
    val weightUnit by viewModel.weightUnit.collectAsState()
    val hasCompletedOnboarding by viewModel.hasCompletedOnboarding.collectAsState()
    val profile by viewModel.userProfile.collectAsState()
    val routines by viewModel.activeRoutines.collectAsState()
    val sessions by viewModel.allSessions.collectAsState()
    val selectedRoutine by viewModel.selectedRoutine.collectAsState()
    val exercises by viewModel.selectedRoutineExercises.collectAsState()
    val personalBests by viewModel.personalBests.collectAsState()
    val overloadList by viewModel.progressiveOverloadList.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()

    LaunchedEffect(isOnline) {
        if (!isOnline) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("You are currently offline.", duration = androidx.compose.material3.SnackbarDuration.Short)
            }
        }
    }

    if (!hasCompletedOnboarding) {
        OnboardingScreen(
            viewModel = viewModel,
            onCompleteOnboarding = { viewModel.completeOnboarding() },
            modifier = modifier
        )
        return
    }

    val navItems = listOf(
        NavDestination.HOME,
        NavDestination.CALENDAR,
        NavDestination.TABLE,
        NavDestination.TOOLS
    )

    // Wayfinding: every sub-page belongs to one bottom-bar tab. That tab stays selected while the
    // sub-page is open, and Back returns to it. Top-level tabs get no back arrow.
    fun parentTab(destination: NavDestination): NavDestination = when (destination) {
        NavDestination.HOME, NavDestination.CALENDAR, NavDestination.TABLE, NavDestination.TOOLS -> destination
        NavDestination.ACTIVITY, NavDestination.PROGRESS, NavDestination.LOGGER -> NavDestination.HOME
        NavDestination.LIBRARY, NavDestination.PLATE_CALC, NavDestination.GUIDE, NavDestination.PHOTOS,
        NavDestination.ASSESSMENT, NavDestination.PROFILE_SETUP -> NavDestination.TOOLS
    }
    val isTopLevel = currentDestination in navItems
    val parent = parentTab(currentDestination)

    androidx.activity.compose.BackHandler(enabled = currentDestination != NavDestination.HOME && currentDestination != NavDestination.LOGGER) {
        currentDestination = if (isTopLevel) NavDestination.HOME else parent
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                navigationIcon = {
                    if (!isTopLevel && currentDestination != NavDestination.LOGGER) {
                        IconButton(
                            onClick = { currentDestination = parent },
                            modifier = Modifier.testTag("top_bar_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to ${parent.title}",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                title = {
                    androidx.compose.foundation.layout.Row(
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        if (currentDestination == NavDestination.LOGGER) {
                            Icon(
                                imageVector = Icons.Default.FitnessCenter,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 8.dp))
                        } else if (currentDestination == NavDestination.HOME) {
                            WomensStrengthLogoIcon(size = 28.dp)
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(start = 10.dp))
                        }
                        Text(
                            text = when (currentDestination) {
                                NavDestination.HOME -> "Vital Strength"
                                NavDestination.CALENDAR -> "Training Calendar"
                                NavDestination.LIBRARY -> "Exercise Library"
                                NavDestination.ACTIVITY -> "Workout History"
                                NavDestination.TABLE -> "Workout Plan"
                                NavDestination.LOGGER -> "Active Workout"
                                NavDestination.PROGRESS -> "Progress & Analytics"
                                NavDestination.PLATE_CALC -> "Plate Calculator"
                                NavDestination.GUIDE -> "Bone Science Guide"
                                NavDestination.TOOLS -> "Tools"
                                NavDestination.PHOTOS -> "Progress Photos"
                                NavDestination.ASSESSMENT -> "Training preferences"
                                NavDestination.PROFILE_SETUP -> "My Profile"
                            },
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.semantics { heading() }
                        )
                    }
                },
                actions = {
                    if (currentDestination != NavDestination.LOGGER) {
                        IconButton(
                            onClick = { viewModel.replayOnboarding() },
                            modifier = Modifier.testTag("onboarding_replay_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                contentDescription = "Replay Welcome Guide",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        Box {
                            IconButton(
                                onClick = { showThemeMenu = true },
                                modifier = Modifier.testTag("theme_toggle_button")
                            ) {
                                Icon(
                                    imageVector = when (themeMode) {
                                        ThemeMode.LIGHT -> Icons.Default.LightMode
                                        ThemeMode.DARK -> Icons.Default.DarkMode
                                        ThemeMode.SYSTEM -> Icons.Default.SettingsBrightness
                                    },
                                    contentDescription = "Toggle Theme Mode"
                                )
                            }

                            DropdownMenu(
                                expanded = showThemeMenu,
                                onDismissRequest = { showThemeMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Light Mode") },
                                    onClick = {
                                        viewModel.setThemeMode(ThemeMode.LIGHT)
                                        showThemeMenu = false
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.LightMode, contentDescription = null)
                                    },
                                    modifier = Modifier.testTag("theme_option_light")
                                )
                                DropdownMenuItem(
                                    text = { Text("Dark Mode") },
                                    onClick = {
                                        viewModel.setThemeMode(ThemeMode.DARK)
                                        showThemeMenu = false
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.DarkMode, contentDescription = null)
                                    },
                                    modifier = Modifier.testTag("theme_option_dark")
                                )
                                DropdownMenuItem(
                                    text = { Text("System Default") },
                                    onClick = {
                                        viewModel.setThemeMode(ThemeMode.SYSTEM)
                                        showThemeMenu = false
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.SettingsBrightness, contentDescription = null)
                                    },
                                    modifier = Modifier.testTag("theme_option_system")
                                )
                            }
                        }
                    } else {
                        // Special Actions for Logger (e.g. Plate Calc shortcut)
                        IconButton(onClick = { currentDestination = NavDestination.PLATE_CALC }) {
                            Icon(Icons.Default.Calculate, contentDescription = "Quick Plate Calculator", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            if (currentDestination != NavDestination.LOGGER && currentDestination != NavDestination.ASSESSMENT) {
                NavigationBar(
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    navItems.forEach { item ->
                        val isSelected = parent == item
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentDestination = item },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title
                                )
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_item_${item.route}")
                        )
                    }
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        if (showAuthDialog) {
            AuthDialog(
                viewModel = viewModel,
                onDismiss = { showAuthDialog = false }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentDestination) {
                NavDestination.CALENDAR -> {
                    CalendarScreen(
                        sessions = sessions,
                        routines = routines,
                        onStartWorkout = { routine ->
                            if (routine != null) {
                                viewModel.selectRoutine(routine)
                            } else if (routines.isNotEmpty()) {
                                viewModel.selectRoutine(routines.first())
                            }
                            currentDestination = NavDestination.LOGGER
                        }
                    )
                }

                NavDestination.HOME -> {
                    DashboardScreen(
                        profile = profile,
                        routines = routines,
                        sessions = sessions,
                        overloadList = overloadList,
                        isSessionActive = isSessionActive,
                        viewModel = viewModel,
                        onOpenAuthDialog = { showAuthDialog = true },
                        onSelectRoutine = { routine ->
                            viewModel.selectRoutine(routine)
                            currentDestination = NavDestination.TABLE
                        },
                        onNavigateToAssessment = { currentDestination = NavDestination.ASSESSMENT },
                        onNavigateToLogger = { 
                            isSessionActive = true
                            currentDestination = NavDestination.LOGGER 
                        },
                        onNavigateToGuide = { currentDestination = NavDestination.GUIDE },
                        onNavigateToActivity = { currentDestination = NavDestination.ACTIVITY },
                        onNavigateToProgress = { currentDestination = NavDestination.PROGRESS }
                    )
                }

                NavDestination.LIBRARY -> {
                    ExerciseLibraryScreen(
                        viewModel = viewModel,
                        onSelectExerciseForWorkout = { exercise ->
                            isSessionActive = true
                            if (routines.isNotEmpty() && selectedRoutine == null) {
                                viewModel.selectRoutine(routines.first())
                            }
                            val newEx = com.example.data.WorkoutExerciseEntity(
                                id = 0,
                                routineId = selectedRoutine?.id ?: routines.firstOrNull()?.id ?: 0L,
                                exerciseName = exercise.name,
                                primaryGoal = exercise.healthFocusCategory.displayName,
                                sets = 3,
                                repRange = "8-12",
                                restPeriod = "90-120s",
                                rpe = "RPE 7-8",
                                coachingCues = exercise.proFormTips.firstOrNull() ?: "",
                                orderIndex = exercises.size + customExercisesForSession.size
                            )
                            customExercisesForSession = customExercisesForSession + newEx
                            currentDestination = NavDestination.LOGGER
                        }
                    )
                }

                NavDestination.ACTIVITY -> {
                    RecentActivitySummaryScreen(
                        viewModel = viewModel,
                        sessions = sessions,
                        onDeleteSession = { sessionId ->
                            viewModel.deleteSession(sessionId)
                        },
                        onStartNewWorkout = {
                            if (routines.isNotEmpty()) {
                                viewModel.selectRoutine(routines.first())
                            }
                            currentDestination = NavDestination.LOGGER
                        }
                    )
                }

                NavDestination.TABLE -> {
                    RoutineTableScreen(
                        routines = routines,
                        selectedRoutine = selectedRoutine ?: routines.firstOrNull(),
                        exercises = exercises,
                        personalBests = personalBests,
                        onSelectRoutine = { viewModel.selectRoutine(it) },
                        onStartLogging = { routine ->
                            isSessionActive = true
                            viewModel.selectRoutine(routine)
                            currentDestination = NavDestination.LOGGER
                        },
                        onRegenerateProgram = {
                            viewModel.regenerateRoutines()
                        },
                        onUpdateNotes = { exerciseId, notes ->
                            viewModel.updateExerciseNotes(exerciseId, notes)
                        }
                    )
                }

                NavDestination.LOGGER -> {
                    ActiveLoggerScreen(
                        routine = selectedRoutine ?: routines.firstOrNull(),
                        exercises = exercises + customExercisesForSession,
                        personalBests = personalBests,
                        userProfile = profile,
                        viewModel = viewModel,
                        onSaveSession = { title, loggedSets, feel, notes, durationSec ->
                            isSessionActive = false
                            viewModel.logWorkoutSession(title, loggedSets, feel, notes, durationSec)
                            customExercisesForSession = emptyList()
                            
                            var nextRoutine: WorkoutRoutineEntity? = null
                            var nextDestination = NavDestination.HOME

                            if (title.contains("Day 1", ignoreCase = true)) {
                                nextRoutine = routines.find { it.dayName.contains("Day 2", ignoreCase = true) }
                            } else if (title.contains("Day 2", ignoreCase = true)) {
                                nextRoutine = routines.find { it.dayName.contains("Day 3", ignoreCase = true) }
                            }

                            if (nextRoutine != null) {
                                viewModel.selectRoutine(nextRoutine)
                                nextDestination = NavDestination.TABLE
                            }

                            coroutineScope.launch {
                                val message = if (nextRoutine != null) {
                                    "$title recorded. Preparing ${nextRoutine.dayName}..."
                                } else {
                                    "$title recorded!"
                                }
                                snackbarHostState.showSnackbar(message)
                                currentDestination = nextDestination
                            }
                        },
                        onCancel = { 
                            isSessionActive = false
                            currentDestination = NavDestination.HOME
                            customExercisesForSession = emptyList()
                        }
                    )
                }

                NavDestination.PROGRESS -> {
                    ProgressAnalyticsScreen(
                        viewModel = viewModel,
                        sessions = sessions,
                        onDeleteSession = { sessionId ->
                            viewModel.deleteSession(sessionId)
                        },
                        onStartWorkout = { routine ->
                            if (routine != null) {
                                viewModel.selectRoutine(routine)
                            }
                            currentDestination = NavDestination.LOGGER
                        }
                    )
                }

                NavDestination.TOOLS -> {
                    ToolsScreen(
                        onNavigateToLibrary = { currentDestination = NavDestination.LIBRARY },
                        onNavigateToPlateCalc = { currentDestination = NavDestination.PLATE_CALC },
                        onNavigateToGuide = { currentDestination = NavDestination.GUIDE },
                        onNavigateToPhotos = { currentDestination = NavDestination.PHOTOS },
                        onNavigateToProfile = { currentDestination = NavDestination.PROFILE_SETUP },
                        onNavigateToAssessment = { currentDestination = NavDestination.ASSESSMENT }
                    )
                }

                NavDestination.PLATE_CALC -> {
                    PlateCalculatorScreen(
                        onNavigateBack = { currentDestination = NavDestination.TOOLS }
                    )
                }
                
                NavDestination.GUIDE -> {
                    LongevityGuideScreen()
                }
                
                NavDestination.PHOTOS -> {
                    ProgressPhotosScreen(
                        viewModel = viewModel
                    )
                }

                NavDestination.ASSESSMENT -> {
                    AssessmentScreen(
                        currentProfile = profile,
                        themeMode = themeMode,
                        onThemeModeChange = { viewModel.setThemeMode(it) },
                        weightUnit = weightUnit,
                        onWeightUnitChange = { viewModel.setWeightUnit(it) },
                        onSaveProfile = { newProfile ->
                            viewModel.saveUserProfile(newProfile)
                        },
                        onNavigateToRoutines = {
                            currentDestination = NavDestination.TABLE
                        }
                    )
                }

                NavDestination.PROFILE_SETUP -> {
                    ProfileSetupScreen(
                        viewModel = viewModel,
                        onOpenAuthDialog = { showAuthDialog = true },
                        onNavigateBack = { currentDestination = NavDestination.TOOLS },
                        onNavigateToAssessment = { currentDestination = NavDestination.ASSESSMENT }
                    )
                }
            }
        }
    }
}
