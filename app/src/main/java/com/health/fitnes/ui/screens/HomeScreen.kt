package com.health.fitnes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.health.fitnes.data.model.DailySummary
import com.health.fitnes.data.model.UserProfile
import com.health.fitnes.data.model.WorkoutItem

@Composable
fun HomeScreen(
    summary: DailySummary,
    profile: UserProfile,
    workouts: List<WorkoutItem>,
    onAddWater: () -> Unit,
    onSubtractWater: () -> Unit,
    onOpenLogData: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth > 600.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                HeaderRow(
                    profile = profile,
                    onOpenProfile = onOpenProfile,
                    onOpenLogData = onOpenLogData
                )
            }

            item {
                DailyProgressCard(summary = summary, isWide = isWide)
            }

            item {
                WaterTrackerCard(
                    glasses = summary.waterGlasses,
                    goal = summary.waterGoalGlasses,
                    onAdd = onAddWater,
                    onSubtract = onSubtractWater
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Workouts 🔥",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    TextButton(onClick = onOpenLogData) {
                        Text("+ Log Activity")
                    }
                }
            }

            if (workouts.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No workouts logged today yet. Start a workout or log one!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(workouts) { workout ->
                    WorkoutRowItem(workout = workout)
                }
            }
        }
    }
}

@Composable
fun HeaderRow(
    profile: UserProfile,
    onOpenProfile: () -> Unit,
    onOpenLogData: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val avatarIcon: ImageVector = when (profile.avatarResName) {
                "avatar_1" -> Icons.Default.DirectionsRun
                "avatar_2" -> Icons.Default.DirectionsRun
                "avatar_3" -> Icons.Default.SelfImprovement
                "avatar_4" -> Icons.Default.Pool
                else -> Icons.Default.Person
            }

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    .clickable { onOpenProfile() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = avatarIcon,
                    contentDescription = "Profile Avatar",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column {
                Text(
                    text = "Welcome back, ${profile.name.split(" ").firstOrNull() ?: profile.name}! 👋",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Daily Target: ${profile.bmiCategory} BMI (${String.format("%.1f", profile.bmi)})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        FilledTonalButton(
            onClick = onOpenLogData,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Log", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Log")
        }
    }
}

@Composable
fun DailyProgressCard(summary: DailySummary, isWide: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "Today's Activity Summary 🏃‍♂️",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            MetricProgressItem(
                                icon = Icons.Default.DirectionsWalk,
                                label = "Steps",
                                current = "${summary.steps} / ${summary.stepGoal}",
                                progress = (summary.steps.toFloat() / summary.stepGoal).coerceIn(0f, 1f)
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            MetricProgressItem(
                                icon = Icons.Default.LocalFireDepartment,
                                label = "Calories Burned",
                                current = "${summary.caloriesBurned} / ${summary.calorieGoal} kcal",
                                progress = (summary.caloriesBurned.toFloat() / summary.calorieGoal).coerceIn(0f, 1f)
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            MetricProgressItem(
                                icon = Icons.Default.DirectionsRun,
                                label = "Active Minutes",
                                current = "${summary.activeMinutes} / ${summary.activeMinuteGoal} mins",
                                progress = (summary.activeMinutes.toFloat() / summary.activeMinuteGoal).coerceIn(0f, 1f)
                            )
                        }
                    }
                } else {
                    MetricProgressItem(
                        icon = Icons.Default.DirectionsWalk,
                        label = "Steps",
                        current = "${summary.steps} / ${summary.stepGoal}",
                        progress = (summary.steps.toFloat() / summary.stepGoal).coerceIn(0f, 1f)
                    )
                    MetricProgressItem(
                        icon = Icons.Default.LocalFireDepartment,
                        label = "Calories Burned",
                        current = "${summary.caloriesBurned} / ${summary.calorieGoal} kcal",
                        progress = (summary.caloriesBurned.toFloat() / summary.calorieGoal).coerceIn(0f, 1f)
                    )
                    MetricProgressItem(
                        icon = Icons.Default.DirectionsRun,
                        label = "Active Minutes",
                        current = "${summary.activeMinutes} / ${summary.activeMinuteGoal} mins",
                        progress = (summary.activeMinutes.toFloat() / summary.activeMinuteGoal).coerceIn(0f, 1f)
                    )
                }
            }
        }
    }
}

@Composable
fun MetricProgressItem(
    icon: ImageVector,
    label: String,
    current: String,
    progress: Float
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                text = current,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f),
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

@Composable
fun WaterTrackerCard(
    glasses: Int,
    goal: Int,
    onAdd: () -> Unit,
    onSubtract: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = "Water",
                            tint = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "Water Intake 💧",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "$glasses / $goal Glasses (${String.format("%.1f", glasses * 0.25)} L)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onSubtract,
                    enabled = glasses > 0,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Icon(imageVector = Icons.Default.Remove, contentDescription = "Subtract Water")
                }

                IconButton(
                    onClick = onAdd,
                    enabled = glasses < goal,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Water")
                }
            }
        }
    }
}

@Composable
fun WorkoutRowItem(workout: WorkoutItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = workout.title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "${workout.durationMinutes} mins • ${workout.caloriesBurned} kcal" +
                            if (workout.distanceKm != null) " • ${workout.distanceKm} km" else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = workout.timestamp,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
