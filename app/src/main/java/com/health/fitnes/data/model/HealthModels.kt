package com.health.fitnes.data.model

data class UserProfile(
    val name: String = "Alex Johnson",
    val email: String = "alex.johnson@fitness.com",
    val age: Int = 28,
    val heightCm: Int = 175,
    val weightKg: Double = 68.5,
    val avatarResName: String = "avatar_1", // Built-in preset avatars: "avatar_1", "avatar_2", "avatar_3", "avatar_4"
    val customAvatarUri: String? = null
) {
    val bmi: Double
        get() {
            val heightM = heightCm / 100.0
            return if (heightM > 0) weightKg / (heightM * heightM) else 0.0
        }

    val bmiCategory: String
        get() = when {
            bmi < 18.5 -> "Underweight"
            bmi < 25.0 -> "Healthy"
            bmi < 30.0 -> "Overweight"
            else -> "Obese"
        }
}

data class DailySummary(
    val steps: Int = 7420,
    val stepGoal: Int = 10000,
    val caloriesBurned: Int = 480,
    val calorieGoal: Int = 650,
    val activeMinutes: Int = 42,
    val activeMinuteGoal: Int = 60,
    val waterGlasses: Int = 5,
    val waterGoalGlasses: Int = 8
)

data class WorkoutItem(
    val id: String,
    val title: String,
    val category: String,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val distanceKm: Double? = null,
    val timestamp: String
)

data class HealthMetric(
    val id: String,
    val title: String,
    val value: String,
    val unit: String,
    val subtitle: String,
    val category: String,
    val timestamp: String = "Just now"
)

data class ActiveWorkoutState(
    val isTracking: Boolean = false,
    val categoryName: String = "Running",
    val elapsedSeconds: Long = 0L,
    val caloriesBurned: Int = 0,
    val distanceKm: Double = 0.0,
    val isPaused: Boolean = false
) {
    val formattedTime: String
        get() {
            val minutes = elapsedSeconds / 60
            val seconds = elapsedSeconds % 60
            return String.format("%02d:%02d", minutes, seconds)
        }
}

data class HealthConnectState(
    val isConnected: Boolean = false,
    val isSyncing: Boolean = false,
    val lastSynced: String = "Not synced yet",
    val syncedSteps: Int = 0,
    val syncedSleep: String = "--",
    val syncedHeartRate: String = "--"
)
