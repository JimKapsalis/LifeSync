package com.lifesync.app.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lifesync.app.R
import com.lifesync.app.data.UserSettingsEntity
import com.lifesync.app.notifications.ReminderScheduler
import com.lifesync.app.ui.HeatmapDayCell
import com.lifesync.app.ui.theme.JetBrainsMonoFontFamily
import com.lifesync.app.ui.theme.LocalPulseDayAccents
import com.lifesync.app.util.DateUtils
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class BentoLeafCorner {
    BottomEnd,
    BottomStart,
    TopEnd,
    TopStart
}

fun asymmetricBentoShape(
    leafCorner: BentoLeafCorner = BentoLeafCorner.BottomEnd,
    outerRadius: Dp = 28.dp,
    leafRadius: Dp = 44.dp
): RoundedCornerShape = when (leafCorner) {
    BentoLeafCorner.BottomEnd -> RoundedCornerShape(
        topStart = outerRadius,
        topEnd = outerRadius,
        bottomStart = outerRadius,
        bottomEnd = leafRadius
    )
    BentoLeafCorner.BottomStart -> RoundedCornerShape(
        topStart = outerRadius,
        topEnd = outerRadius,
        bottomStart = leafRadius,
        bottomEnd = outerRadius
    )
    BentoLeafCorner.TopEnd -> RoundedCornerShape(
        topStart = outerRadius,
        topEnd = leafRadius,
        bottomStart = outerRadius,
        bottomEnd = outerRadius
    )
    BentoLeafCorner.TopStart -> RoundedCornerShape(
        topStart = leafRadius,
        topEnd = outerRadius,
        bottomStart = outerRadius,
        bottomEnd = outerRadius
    )
}

/**
 * Circular dotted ring gauge inspired by modern bento dashboard widgets.
 */
@Composable
fun DottedProgressRing(
    progress: Float,
    activeColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier,
    dotCount: Int = 24,
    dotRadius: Dp = 3.2.dp,
    ringInset: Dp = 10.dp,
    centerContent: @Composable () -> Unit = {}
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "dotted_ring_progress"
    )
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = (size.minDimension / 2f) - ringInset.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseDotPx = dotRadius.toPx()
            val activeCount = (animatedProgress * dotCount).toInt()
            val partialFrac = (animatedProgress * dotCount) - activeCount

            for (i in 0 until dotCount) {
                val angleDeg = -90.0 + (360.0 * i / dotCount)
                val angleRad = angleDeg * (PI / 180.0)
                val x = center.x + radius * cos(angleRad).toFloat()
                val y = center.y + radius * sin(angleRad).toFloat()

                val isFilled = i < activeCount || (i == 0 && animatedProgress > 0.01f)
                val isPartial = i == activeCount && partialFrac > 0.15f

                val dotColor = when {
                    isFilled -> activeColor
                    isPartial -> activeColor.copy(alpha = 0.45f + 0.55f * partialFrac)
                    else -> inactiveColor
                }
                val r = when {
                    isFilled -> baseDotPx * 1.06f
                    isPartial -> baseDotPx
                    else -> baseDotPx * 0.90f
                }

                drawCircle(
                    color = dotColor,
                    radius = r,
                    center = Offset(x, y)
                )
            }
        }
        centerContent()
    }
}

/**
 * Multi-pill segmented progress bar with leading decorative capsule ticks and a rounded main track.
 */
@Composable
fun SegmentedCapsuleProgressBar(
    segments: List<Pair<Float, Color>>,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
    ) {
        val h = size.height
        val r = CornerRadius(h / 2f, h / 2f)

        // Leading decorative capsule ticks
        val tickWidth = 4.dp.toPx()
        val gap = 3.5.dp.toPx()
        var cursorX = 0f

        segments.take(4).forEach { (_, color) ->
            drawRoundRect(
                color = color,
                topLeft = Offset(cursorX, 0f),
                size = Size(tickWidth, h),
                cornerRadius = r
            )
            cursorX += tickWidth + gap
        }

        // Main capsule track
        val trackStart = cursorX + 2.dp.toPx()
        val trackWidth = (size.width - trackStart).coerceAtLeast(16.dp.toPx())
        drawRoundRect(
            color = trackColor,
            topLeft = Offset(trackStart, 0f),
            size = Size(trackWidth, h),
            cornerRadius = r
        )

        // Primary progress fill inside the main track
        val totalProgress = segments.map { it.first.coerceIn(0f, 1f) }.average().toFloat().coerceIn(0f, 1f)
        val primaryColor = segments.firstOrNull()?.second ?: Color.White
        if (totalProgress > 0.01f) {
            val fillW = (trackWidth * totalProgress).coerceAtLeast(h)
            drawRoundRect(
                color = primaryColor,
                topLeft = Offset(trackStart, 0f),
                size = Size(fillW.coerceAtMost(trackWidth), h),
                cornerRadius = r
            )
        }
    }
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

    val shape = asymmetricBentoShape(
        leafCorner = BentoLeafCorner.BottomEnd,
        outerRadius = 26.dp,
        leafRadius = 40.dp
    )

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
        shape = shape,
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
