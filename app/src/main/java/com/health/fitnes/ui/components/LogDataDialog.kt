package com.health.fitnes.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

enum class LogDataType(val title: String, val unit: String) {
    STEPS("Add Steps", "steps"),
    CALORIES("Add Calories", "kcal"),
    WEIGHT("Log Weight", "kg"),
    HEART_RATE("Log Heart Rate", "bpm")
}

@Composable
fun LogDataDialog(
    initialType: LogDataType = LogDataType.STEPS,
    onLogSubmitted: (type: LogDataType, value: Double) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedType by remember { mutableStateOf(initialType) }
    var inputValue by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Insert Fitness Data 📊",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ScrollableTabRow(
                    selectedTabIndex = LogDataType.entries.indexOf(selectedType),
                    edgePadding = 0.dp
                ) {
                    LogDataType.entries.forEach { type ->
                        Tab(
                            selected = selectedType == type,
                            onClick = {
                                selectedType = type
                                inputValue = ""
                                isError = false
                            },
                            text = { Text(type.title) }
                        )
                    }
                }

                OutlinedTextField(
                    value = inputValue,
                    onValueChange = {
                        inputValue = it
                        isError = false
                    },
                    label = { Text("Enter value (${selectedType.unit})") },
                    isError = isError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (isError) {
                    Text(
                        text = "Please enter a valid positive number",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = inputValue.toDoubleOrNull()
                    if (parsed != null && parsed > 0) {
                        onLogSubmitted(selectedType, parsed)
                        onDismiss()
                    } else {
                        isError = true
                    }
                }
            ) {
                Text("Save Entry")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}
