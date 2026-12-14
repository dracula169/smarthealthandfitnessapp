package com.health.fitnes.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.health.fitnes.data.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

class HealthViewModel : ViewModel() {

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _dailySummary = MutableStateFlow(DailySummary())
    val dailySummary: StateFlow<DailySummary> = _dailySummary.asStateFlow()

    private val _workoutList = MutableStateFlow(
        listOf(
            WorkoutItem("1", "Morning Jog", "Running", 30, 240, 4.2, "Today, 7:30 AM"),
            WorkoutItem("2", "Evening Walk", "Walking", 25, 110, 2.1, "Yesterday, 6:15 PM"),
            WorkoutItem("3", "HIIT Workout", "Gym", 45, 380, null, "2 days ago")
        )
    )
    val workoutList: StateFlow<List<WorkoutItem>> = _workoutList.asStateFlow()

    private val _healthMetrics = MutableStateFlow(
        listOf(
            HealthMetric("1", "Heart Rate", "72", "bpm", "Resting: 64 bpm • Normal", "Cardio"),
            HealthMetric("2", "Sleep Quality", "7.5", "hrs", "Deep: 2.1 hrs • Optimal", "Rest"),
            HealthMetric("3", "Body Weight", "68.5", "kg", "BMI: 22.4 • Healthy", "Body"),
            HealthMetric("4", "Blood Oxygen", "98", "%", "SpO2 Level • Normal", "Cardio")
        )
    )
    val healthMetrics: StateFlow<List<HealthMetric>> = _healthMetrics.asStateFlow()

    private val _activeWorkout = MutableStateFlow(ActiveWorkoutState())
    val activeWorkout: StateFlow<ActiveWorkoutState> = _activeWorkout.asStateFlow()

    private val _healthConnectState = MutableStateFlow(HealthConnectState())
    val healthConnectState: StateFlow<HealthConnectState> = _healthConnectState.asStateFlow()

    private var workoutTimerJob: Job? = null

    // Profile Management
    fun updateUserProfile(
        name: String,
        email: String,
        age: Int,
        heightCm: Int,
        weightKg: Double,
        avatarResName: String,
        customAvatarUri: String? = null
    ) {
        _userProfile.update {
            it.copy(
                name = name,
                email = email,
                age = age,
                heightCm = heightCm,
                weightKg = weightKg,
                avatarResName = avatarResName,
                customAvatarUri = customAvatarUri
            )
        }
    }

    // Daily Summary Inputs
    fun addSteps(steps: Int) {
        _dailySummary.update {
            val newSteps = it.steps + steps
            it.copy(steps = newSteps)
        }
    }

    fun addCalories(calories: Int) {
        _dailySummary.update {
            val newCalories = it.caloriesBurned + calories
            it.copy(caloriesBurned = newCalories)
        }
    }

    fun addWaterGlass() {
        _dailySummary.update {
            if (it.waterGlasses < it.waterGoalGlasses) {
                it.copy(waterGlasses = it.waterGlasses + 1)
            } else it
        }
    }

    fun subtractWaterGlass() {
        _dailySummary.update {
            if (it.waterGlasses > 0) {
                it.copy(waterGlasses = it.waterGlasses - 1)
            } else it
        }
    }

    fun updateGoals(stepGoal: Int, calorieGoal: Int, waterGoal: Int) {
        _dailySummary.update {
            it.copy(
                stepGoal = stepGoal,
                calorieGoal = calorieGoal,
                waterGoalGlasses = waterGoal
            )
        }
    }

    // Health Metric Logging
    fun logMetric(title: String, value: String, unit: String, subtitle: String, category: String) {
        val newMetric = HealthMetric(
            id = System.currentTimeMillis().toString(),
            title = title,
            value = value,
            unit = unit,
            subtitle = subtitle,
            category = category,
            timestamp = "Just now"
        )
        _healthMetrics.update { current ->
            val updated = current.filter { it.title != title }.toMutableList()
            updated.add(0, newMetric)
            updated
        }
        if (title == "Body Weight") {
            value.toDoubleOrNull()?.let { newWeight ->
                _userProfile.update { it.copy(weightKg = newWeight) }
            }
        }
    }

    // Active Workout Timer Logic
    fun startWorkout(category: String) {
        workoutTimerJob?.cancel()
        _activeWorkout.value = ActiveWorkoutState(
            isTracking = true,
            categoryName = category,
            elapsedSeconds = 0L,
            caloriesBurned = 0,
            distanceKm = 0.0,
            isPaused = false
        )

        workoutTimerJob = viewModelScope.launch {
            while (_activeWorkout.value.isTracking) {
                delay(1000L)
                if (!_activeWorkout.value.isPaused) {
                    _activeWorkout.update { state ->
                        val newSeconds = state.elapsedSeconds + 1
                        // Estimate calories & distance
                        val calPerSec = when (category) {
                            "Running" -> 0.18
                            "Cycling" -> 0.14
                            "Gym" -> 0.12
                            "Swimming" -> 0.16
                            else -> 0.08
                        }
                        val speedKmH = when (category) {
                            "Running" -> 9.0
                            "Cycling" -> 18.0
                            "Walking" -> 4.5
                            else -> 0.0
                        }
                        val newCalories = (newSeconds * calPerSec).toInt()
                        val newDistance = (newSeconds * (speedKmH / 3600.0))
                        state.copy(
                            elapsedSeconds = newSeconds,
                            caloriesBurned = newCalories,
                            distanceKm = String.format(Locale.US, "%.2f", newDistance).toDouble()
                        )
                    }
                }
            }
        }
    }

    fun pauseWorkout() {
        _activeWorkout.update { it.copy(isPaused = true) }
    }

    fun resumeWorkout() {
        _activeWorkout.update { it.copy(isPaused = false) }
    }

    fun stopAndSaveWorkout() {
        val current = _activeWorkout.value
        if (current.elapsedSeconds > 0) {
            val mins = (current.elapsedSeconds / 60).toInt().coerceAtLeast(1)
            val newWorkout = WorkoutItem(
                id = System.currentTimeMillis().toString(),
                title = "${current.categoryName} Session",
                category = current.categoryName,
                durationMinutes = mins,
                caloriesBurned = current.caloriesBurned,
                distanceKm = if (current.distanceKm > 0) current.distanceKm else null,
                timestamp = "Just now"
            )
            _workoutList.update { listOf(newWorkout) + it }
            addCalories(current.caloriesBurned)
            _dailySummary.update { it.copy(activeMinutes = it.activeMinutes + mins) }
        }
        workoutTimerJob?.cancel()
        _activeWorkout.value = ActiveWorkoutState(isTracking = false)
    }

    fun cancelWorkout() {
        workoutTimerJob?.cancel()
        _activeWorkout.value = ActiveWorkoutState(isTracking = false)
    }

    // Health Connect Sync Integration
    fun syncHealthConnect() {
        viewModelScope.launch {
            _healthConnectState.update { it.copy(isSyncing = true) }
            delay(1500L) // Simulate sync with Health Connect API
            _healthConnectState.update {
                it.copy(
                    isConnected = true,
                    isSyncing = false,
                    lastSynced = "Just now",
                    syncedSteps = 8420,
                    syncedSleep = "7.8 hrs",
                    syncedHeartRate = "68 bpm"
                )
            }
            // Auto update steps from Health Connect
            addSteps(1000)
        }
    }
}
