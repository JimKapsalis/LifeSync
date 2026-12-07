package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserSettingsEntity
import com.example.util.DateUtils
import java.util.Locale

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onActionClick != null) {
                Spacer(Modifier.height(16.dp))
                Button(onClick = onActionClick) {
                    Text(actionLabel)
                }
            }
        }
    }
}

fun habitIconForKey(key: String): ImageVector = when (key) {
    "walk" -> Icons.Rounded.DirectionsWalk
    "sleep" -> Icons.Rounded.Bedtime
    "read" -> Icons.Rounded.AutoStories
    "meditate" -> Icons.Rounded.SelfImprovement
    "workout" -> Icons.Rounded.FitnessCenter
    "vitamins" -> Icons.Rounded.Medication
    "mindful" -> Icons.Rounded.Spa
    else -> Icons.Rounded.CheckCircle
}

@Composable
fun SettingsDialog(
    settings: UserSettingsEntity,
    onDismiss: () -> Unit,
    onSave: (
        dailySavingsGoal: Double,
        currencySymbol: String,
        goalWeightDisplay: Double,
        useLbs: Boolean,
        dailyWaterGoalMl: Int
    ) -> Unit
) {
    var savingsGoalText by remember(settings) {
        mutableStateOf(String.format(Locale.US, "%.0f", settings.dailySavingsGoal))
    }
    var currencyText by remember(settings) { mutableStateOf(settings.currencySymbol) }
    var useLbs by remember(settings) { mutableStateOf(settings.useLbs) }
    var goalWeightText by remember(settings) {
        mutableStateOf(
            String.format(
                Locale.US,
                "%.1f",
                DateUtils.kgToDisplay(settings.goalWeightKg, settings.useLbs)
            )
        )
    }
    var waterGoalText by remember(settings) { mutableStateOf(settings.dailyWaterGoalMl.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Storage status info card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.cloud_sync_notice_title),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.cloud_sync_notice_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = savingsGoalText,
                        onValueChange = { savingsGoalText = it },
                        label = { Text("Daily Savings Goal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("settings_savings_goal_input")
                    )
                    OutlinedTextField(
                        value = currencyText,
                        onValueChange = { if (it.length <= 3) currencyText = it },
                        label = { Text("Currency") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(0.8f)
                            .testTag("settings_currency_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Use pounds (lb)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = if (useLbs) "Displaying weight in lb" else "Displaying weight in kg",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = useLbs,
                        onCheckedChange = { newLbs ->
                            val parsed = goalWeightText.toDoubleOrNull()
                            if (parsed != null) {
                                val kg = DateUtils.displayToKg(parsed, useLbs)
                                goalWeightText = String.format(
                                    Locale.US,
                                    "%.1f",
                                    DateUtils.kgToDisplay(kg, newLbs)
                                )
                            }
                            useLbs = newLbs
                        },
                        modifier = Modifier.testTag("settings_weight_unit_switch")
                    )
                }

                OutlinedTextField(
                    value = goalWeightText,
                    onValueChange = { goalWeightText = it },
                    label = { Text(if (useLbs) "Goal Weight (lb)" else "Goal Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_goal_weight_input")
                )

                OutlinedTextField(
                    value = waterGoalText,
                    onValueChange = { waterGoalText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Daily Hydration Goal (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_water_goal_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val goalSavings = savingsGoalText.toDoubleOrNull() ?: settings.dailySavingsGoal
                    val goalWeight = goalWeightText.toDoubleOrNull()
                        ?: DateUtils.kgToDisplay(settings.goalWeightKg, useLbs)
                    val waterGoal = waterGoalText.toIntOrNull() ?: settings.dailyWaterGoalMl
                    onSave(goalSavings, currencyText, goalWeight, useLbs, waterGoal)
                    onDismiss()
                },
                modifier = Modifier.testTag("settings_save_button")
            ) {
                Text("Save Goals")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AddHabitDialog(
    onDismiss: () -> Unit,
    onAddHabit: (name: String, iconKey: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("walk") }
    val suggestions = listOf(
        "Morning Walk" to "walk",
        "Read 20 mins" to "read",
        "Sleep 8 hours" to "sleep",
        "Meditate" to "meditate",
        "Workout" to "workout",
        "Take Vitamins" to "vitamins"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "New Daily Habit",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Habit name") },
                    placeholder = { Text("e.g., 10-min stretch") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("habit_name_input")
                )
                Text(
                    text = "Quick suggestions",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    suggestions.chunked(2).forEach { rowItems ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowItems.forEach { (label, iconKey) ->
                                FilterChip(
                                    selected = name == label && selectedIcon == iconKey,
                                    onClick = {
                                        name = label
                                        selectedIcon = iconKey
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = habitIconForKey(iconKey),
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAddHabit(name, selectedIcon)
                        onDismiss()
                    }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("habit_save_button")
            ) {
                Text("Add Habit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
