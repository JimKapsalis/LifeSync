package com.lifesync.app.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lifesync.app.R
import com.lifesync.app.data.UserSettingsEntity
import com.lifesync.app.notifications.ReminderScheduler
import com.lifesync.app.ui.HeatmapDayCell
import com.lifesync.app.ui.ReviewSummary
import com.lifesync.app.ui.theme.JetBrainsMonoFontFamily
import com.lifesync.app.ui.theme.LocalPulseDayAccents
import com.lifesync.app.util.DateUtils
import java.util.Locale

/**
 * Calm editorial Weekly & Monthly Review summary card with period toggle.
 */
@Composable
fun WeeklyMonthlyReviewCard(
    weekly: ReviewSummary,
    monthly: ReviewSummary,
    currencySymbol: String,
    useLbs: Boolean,
    modifier: Modifier = Modifier
) {
    val accents = LocalPulseDayAccents.current
    var showMonthly by remember { mutableStateOf(false) }
    val review = if (showMonthly) monthly else weekly

    val fastingLabel = remember(review.fastingHours) {
        if (review.fastingHours >= 10.0) {
            String.format(Locale.US, "%.0fh", review.fastingHours)
        } else {
            String.format(Locale.US, "%.1fh", review.fastingHours)
        }
    }

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("review_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Progress Review",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (showMonthly) "Last 30 days snapshot" else "Last 7 days snapshot",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Clean segmented pill switcher
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        ReviewTogglePill(
                            label = "Week",
                            selected = !showMonthly,
                            onClick = { showMonthly = false },
                            modifier = Modifier.testTag("review_tab_week")
                        )
                        ReviewTogglePill(
                            label = "30 Days",
                            selected = showMonthly,
                            onClick = { showMonthly = true },
                            modifier = Modifier.testTag("review_tab_month")
                        )
                    }
                }
            }

            // 2x2 KPI grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReviewMetricTile(
                    icon = Icons.Rounded.Savings,
                    label = "Saved",
                    value = DateUtils.formatCurrency(review.totalSaved, currencySymbol),
                    sublabel = review.periodLabel,
                    accent = accents.savings,
                    modifier = Modifier.weight(1f)
                )
                ReviewMetricTile(
                    icon = Icons.Rounded.TaskAlt,
                    label = "Habits",
                    value = "${review.habitsCompleted}",
                    sublabel = if (review.completedEvents > 0) "${review.completedEvents} tasks done" else "check-ins",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReviewMetricTile(
                    icon = Icons.Rounded.Timer,
                    label = "Fasting",
                    value = fastingLabel,
                    sublabel = "${review.completedFasts} fast${if (review.completedFasts == 1) "" else "s"} logged",
                    accent = accents.fasting,
                    modifier = Modifier.weight(1f)
                )
                ReviewMetricTile(
                    icon = Icons.Rounded.LocalFireDepartment,
                    label = "Active Days",
                    value = "${review.activeDays}/${review.totalDays}",
                    sublabel = if (review.bestStreakDays > 0) "Best ${review.bestStreakDays}d run" else "Build momentum",
                    accent = accents.hydration,
                    modifier = Modifier.weight(1f)
                )
            }

            // Optional weight delta & concise summary footer
            val weightDelta = review.weightDeltaKg
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = buildReviewSummaryLine(review),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (weightDelta != null) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accents.weight.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonitorWeight,
                                contentDescription = null,
                                tint = accents.weight,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = DateUtils.formatWeightDelta(weightDelta, useLbs),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = accents.weight
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewTogglePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun ReviewMetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    sublabel: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sublabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun buildReviewSummaryLine(review: ReviewSummary): String = when {
    review.activeDays == 0 -> "Log a saving, habit, or fast to populate your ${review.periodLabel.lowercase(Locale.US)} review."
    review.activeDays == review.totalDays -> "Perfect ${review.totalDays}-for-${review.totalDays} consistency in ${review.periodLabel.lowercase(Locale.US)}."
    review.activeDays >= (review.totalDays * 0.65).toInt() -> "Strong rhythm — active on ${review.activeDays} of ${review.totalDays} days."
    else -> "Steady progress across ${review.activeDays} active day${if (review.activeDays == 1) "" else "s"}."
}

/**
 * GitHub-style 90-day (13-week x 7-day) Consistency Heatmap card.
 * Tapping any square reveals that day's breakdown (savings, habits, fasting) and optionally selects the date.
 */
@Composable
fun ConsistencyHeatmapCard(
    cells: List<HeatmapDayCell>,
    activeDaysCount: Int,
    currencySymbol: String,
    modifier: Modifier = Modifier,
    onSelectDateKey: ((String) -> Unit)? = null
) {
    val accents = LocalPulseDayAccents.current
    val baseColor = accents.savings
    val emptyCellColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
    var inspectedCell by remember(cells) {
        mutableStateOf(cells.lastOrNull())
    }

    fun colorForLevel(level: Int): Color = when (level) {
        0 -> emptyCellColor
        1 -> baseColor.copy(alpha = 0.28f)
        2 -> baseColor.copy(alpha = 0.52f)
        3 -> baseColor.copy(alpha = 0.76f)
        else -> baseColor
    }

    val weeks = remember(cells) {
        if (cells.isEmpty()) emptyList() else cells.chunked(7)
    }

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("consistency_heatmap_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "90-Day Consistency",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Savings, fasting & daily rituals",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = baseColor.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, baseColor.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "$activeDaysCount active days",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = baseColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // 13 columns (weeks) x 7 rows (days) GitHub contribution matrix
            if (weeks.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    weeks.forEach { weekCells ->
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            weekCells.forEach { cell ->
                                val isInspected = inspectedCell?.dateKey == cell.dateKey
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(colorForLevel(cell.level))
                                        .then(
                                            if (isInspected || cell.isToday) {
                                                Modifier.border(
                                                    width = 1.5.dp,
                                                    color = if (isInspected) MaterialTheme.colorScheme.onSurface else baseColor,
                                                    shape = RoundedCornerShape(4.dp)
                                                )
                                            } else Modifier
                                        )
                                        .clickable {
                                            inspectedCell = cell
                                            onSelectDateKey?.invoke(cell.dateKey)
                                        }
                                )
                            }
                        }
                    }
                }
            }

            // Bottom legend + inspected day pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val activeCell = inspectedCell
                Text(
                    text = if (activeCell == null) {
                        "Tap any square to inspect day"
                    } else {
                        buildString {
                            append(if (activeCell.isToday) "Today (${activeCell.displayLabel})" else activeCell.displayLabel)
                            append(": ")
                            val parts = mutableListOf<String>()
                            if (activeCell.savedAmount > 0.0) {
                                parts.add("Saved ${DateUtils.formatCurrency(activeCell.savedAmount, currencySymbol)}")
                            }
                            if (activeCell.habitsDone > 0) {
                                parts.add("${activeCell.habitsDone} habit${if (activeCell.habitsDone > 1) "s" else ""}")
                            }
                            if (activeCell.fasted) {
                                parts.add("Fasted")
                            }
                            if (parts.isEmpty()) {
                                append(if (activeCell.actionsCount > 0) "${activeCell.actionsCount} check-in" else "Rest day")
                            } else {
                                append(parts.joinToString(" • "))
                            }
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Less",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    (0..4).forEach { lvl ->
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(colorForLevel(lvl))
                        )
                    }
                    Text(
                        text = "More",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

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
    "walk" -> Icons.AutoMirrored.Rounded.DirectionsWalk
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
        dailyWaterGoalMl: Int,
        remindersEnabled: Boolean,
        reminderHour: Int,
        fastingReminderEnabled: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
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
    var remindersEnabled by remember(settings) { mutableStateOf(settings.remindersEnabled) }
    var reminderHour by remember(settings) { mutableStateOf(settings.reminderHour) }
    var fastingReminderEnabled by remember(settings) { mutableStateOf(settings.fastingReminderEnabled) }
    var permissionDeniedNotice by remember { mutableStateOf(false) }
    var pendingTarget by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNotice = false
            when (pendingTarget) {
                "daily" -> remindersEnabled = true
                "fasting" -> fastingReminderEnabled = true
            }
        } else {
            permissionDeniedNotice = true
        }
        pendingTarget = null
    }

    fun requestToggleReminder(target: String, enable: Boolean) {
        if (!enable) {
            if (target == "daily") remindersEnabled = false else fastingReminderEnabled = false
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !ReminderScheduler.hasNotificationPermission(context)
        ) {
            pendingTarget = target
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            permissionDeniedNotice = false
            if (target == "daily") remindersEnabled = true else fastingReminderEnabled = true
        }
    }

    val reminderHours = remember {
        listOf(8 to "8 AM", 12 to "12 PM", 18 to "6 PM", 20 to "8 PM", 21 to "9 PM")
    }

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

                // Local Reminders Section with clear explanation
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.reminders_section_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = stringResource(R.string.reminders_explanation),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.reminders_daily_toggle),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = remindersEnabled,
                                onCheckedChange = { requestToggleReminder("daily", it) },
                                modifier = Modifier.testTag("settings_daily_reminder_switch")
                            )
                        }

                        if (remindersEnabled) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(reminderHours) { (hour, label) ->
                                    FilterChip(
                                        selected = reminderHour == hour,
                                        onClick = { reminderHour = hour },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.reminders_fasting_toggle),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = stringResource(R.string.reminders_fasting_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = fastingReminderEnabled,
                                onCheckedChange = { requestToggleReminder("fasting", it) },
                                modifier = Modifier.testTag("settings_fasting_reminder_switch")
                            )
                        }

                        if (permissionDeniedNotice) {
                            Text(
                                text = stringResource(R.string.reminders_permission_denied),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (remindersEnabled || fastingReminderEnabled) {
                            OutlinedButton(
                                onClick = { ReminderScheduler.sendTestReminder(context) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_test_reminder_button")
                            ) {
                                Text(stringResource(R.string.reminders_test_button))
                            }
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
                    onSave(
                        goalSavings,
                        currencyText,
                        goalWeight,
                        useLbs,
                        waterGoal,
                        remindersEnabled,
                        reminderHour,
                        fastingReminderEnabled
                    )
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
