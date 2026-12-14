package com.health.fitnes.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.health.fitnes.ui.components.ActiveWorkoutOverlay
import com.health.fitnes.ui.components.AvatarSelectorSheet
import com.health.fitnes.ui.components.HealthConnectSheet
import com.health.fitnes.ui.components.LogDataDialog
import com.health.fitnes.ui.components.LogDataType
import com.health.fitnes.ui.navigation.Screen
import com.health.fitnes.ui.screens.HomeScreen
import com.health.fitnes.ui.screens.MetricsScreen
import com.health.fitnes.ui.screens.ProfileScreen
import com.health.fitnes.ui.screens.WorkoutsScreen
import com.health.fitnes.ui.viewmodel.HealthViewModel

@Composable
fun MainScreen(viewModel: HealthViewModel = viewModel()) {
    var selectedScreen by remember { mutableStateOf<Screen>(Screen.Home) }

    val profile by viewModel.userProfile.collectAsState()
    val summary by viewModel.dailySummary.collectAsState()
    val workouts by viewModel.workoutList.collectAsState()
    val metrics by viewModel.healthMetrics.collectAsState()
    val activeWorkout by viewModel.activeWorkout.collectAsState()
    val healthConnectState by viewModel.healthConnectState.collectAsState()

    var showAvatarSheet by remember { mutableStateOf(false) }
    var showLogDataDialog by remember { mutableStateOf(false) }
    var showHealthConnectSheet by remember { mutableStateOf(false) }

    val items = listOf(
        Screen.Home,
        Screen.Workouts,
        Screen.Metrics,
        Screen.Profile
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = selectedScreen == screen,
                        onClick = { selectedScreen = screen }
                    )
                }
            }
        }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (selectedScreen) {
            Screen.Home -> HomeScreen(
                summary = summary,
                profile = profile,
                workouts = workouts,
                onAddWater = { viewModel.addWaterGlass() },
                onSubtractWater = { viewModel.subtractWaterGlass() },
                onOpenLogData = { showLogDataDialog = true },
                onOpenProfile = { selectedScreen = Screen.Profile },
                modifier = modifier
            )
            Screen.Workouts -> WorkoutsScreen(
                workoutHistory = workouts,
                onStartWorkout = { category -> viewModel.startWorkout(category) },
                modifier = modifier
            )
            Screen.Metrics -> MetricsScreen(
                metrics = metrics,
                healthConnectState = healthConnectState,
                onOpenHealthConnect = { showHealthConnectSheet = true },
                onOpenLogMetric = { showLogDataDialog = true },
                modifier = modifier
            )
            Screen.Profile -> ProfileScreen(
                profile = profile,
                summary = summary,
                onOpenAvatarSelector = { showAvatarSheet = true },
                onSaveProfile = { name, email, age, height, weight ->
                    viewModel.updateUserProfile(
                        name = name,
                        email = email,
                        age = age,
                        heightCm = height,
                        weightKg = weight,
                        avatarResName = profile.avatarResName,
                        customAvatarUri = profile.customAvatarUri
                    )
                },
                onSaveGoals = { stepGoal, calorieGoal, waterGoal ->
                    viewModel.updateGoals(stepGoal, calorieGoal, waterGoal)
                },
                modifier = modifier
            )
        }
    }

    // Modal Dialogs & Sheets
    if (showAvatarSheet) {
        AvatarSelectorSheet(
            currentAvatarId = profile.avatarResName,
            onAvatarSelected = { avatarId ->
                viewModel.updateUserProfile(
                    name = profile.name,
                    email = profile.email,
                    age = profile.age,
                    heightCm = profile.heightCm,
                    weightKg = profile.weightKg,
                    avatarResName = avatarId,
                    customAvatarUri = profile.customAvatarUri
                )
            },
            onDismiss = { showAvatarSheet = false }
        )
    }

    if (showLogDataDialog) {
        LogDataDialog(
            onLogSubmitted = { type, value ->
                when (type) {
                    LogDataType.STEPS -> viewModel.addSteps(value.toInt())
                    LogDataType.CALORIES -> viewModel.addCalories(value.toInt())
                    LogDataType.WEIGHT -> viewModel.logMetric("Body Weight", value.toString(), "kg", "BMI Updated • Custom Entry", "Body")
                    LogDataType.HEART_RATE -> viewModel.logMetric("Heart Rate", value.toInt().toString(), "bpm", "Measured • Custom Entry", "Cardio")
                }
            },
            onDismiss = { showLogDataDialog = false }
        )
    }

    if (showHealthConnectSheet) {
        HealthConnectSheet(
            state = healthConnectState,
            onSyncClick = { viewModel.syncHealthConnect() },
            onDismiss = { showHealthConnectSheet = false }
        )
    }

    // Live Workout Tracking Overlay
    ActiveWorkoutOverlay(
        activeWorkout = activeWorkout,
        onPause = { viewModel.pauseWorkout() },
        onResume = { viewModel.resumeWorkout() },
        onFinish = { viewModel.stopAndSaveWorkout() },
        onCancel = { viewModel.cancelWorkout() }
    )
}
