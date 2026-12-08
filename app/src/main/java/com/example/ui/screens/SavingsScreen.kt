package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SavingsEntryEntity
import com.example.ui.DailySavingsBar
import com.example.ui.PulseDayUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.RollingMetricText
import com.example.ui.components.SectionHeader
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalPulseDayAccents
import com.example.util.DateUtils

@Composable
fun SavingsScreen(
    uiState: PulseDayUiState,
    bottomNavPadding: Dp,
    onAddSavings: (amount: Double, note: String, category: String) -> Unit,
    onDeleteSavings: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    onPinSavingsWidget: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val accents = LocalPulseDayAccents.current
    val haptic = LocalHapticFeedback.current
    val sym = uiState.settings.currencySymbol
    val goal = uiState.settings.dailySavingsGoal.coerceAtLeast(1.0)
    val rawProgress = (uiState.todaySavedAmount / goal).toFloat().coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "savings_ring_progress"
    )
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        AddSavingsDialog(
            currencySymbol = sym,
            onDismiss = { showAddDialog = false },
            onSave = { amount, note, category ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onAddSavings(amount, note, category)
                showAddDialog = false
            }
        )
    }

    val quickPresets = remember {
        listOf(
            Triple(5.0, "Skipped coffee", "Dining"),
            Triple(12.0, "Packed lunch", "Dining"),
            Triple(10.0, "Transit / Walked", "Transport"),
            Triple(25.0, "Daily Transfer", "Daily")
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomNavPadding + 88.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daily Savings",
                        style = MaterialTheme.typography.displayMedium
                    )
                    TextButton(onClick = onOpenSettings) {
                        Text("Goal: $sym${goal.toInt()}/day")
                    }
                }
            }

            // Hero Progress Ring + Total Stats Card
            item(key = "hero_ring") {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(124.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val ringColor = accents.savings
                            val trackColor = accents.savings.copy(alpha = 0.14f)
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 12.dp.toPx()
                                val inset = stroke / 2f
                                val arcSize = Size(size.width - stroke, size.height - stroke)
                                drawArc(
                                    color = trackColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = ringColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * animatedProgress,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${(animatedProgress * 100).toInt()}%",
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = accents.savings
                                )
                                Text(
                                    text = "of goal",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Saved Today",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                RollingMetricText(
                                    text = DateUtils.formatCurrency(uiState.todaySavedAmount, sym),
                                    style = MaterialTheme.typography.headlineLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = accents.savings
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Column {
                                    Text(
                                        text = "All-Time Total",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    RollingMetricText(
                                        text = DateUtils.formatCurrency(uiState.totalSavedAmount, sym),
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Streak",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = accents.fasting,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(2.dp))
                                        Text(
                                            text = "${uiState.savingsStreakDays}d",
                                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Log Chips + Home Widget Pin Action
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Quick Add Today",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        AssistChip(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onPinSavingsWidget()
                            },
                            label = { Text(stringResource(R.string.pin_widget_button)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Widgets,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = accents.savings
                                )
                            },
                            modifier = Modifier.testTag("pin_savings_widget_button")
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickPresets) { (amount, label, cat) ->
                            AssistChip(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onAddSavings(amount, label, cat)
                                },
                                label = {
                                    Text("+$sym${amount.toInt()} $label")
                                },
                                modifier = Modifier.testTag("quick_savings_${amount.toInt()}")
                            )
                        }
                    }
                }
            }

            // 7-Day Bar Chart
            item {
                Savings7DayChartCard(
                    bars = uiState.last7DaysSavings,
                    dailyGoal = goal,
                    currencySymbol = sym
                )
            }

            item {
                SectionHeader(title = "Recent Entries")
            }

            if (uiState.savings.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Savings,
                        title = stringResource(R.string.empty_savings_title),
                        subtitle = stringResource(R.string.empty_savings_subtitle),
                        accentColor = accents.savings,
                        actionLabel = "Log First Savings",
                        onActionClick = { showAddDialog = true }
                    )
                }
            } else {
                items(uiState.savings, key = { "sav_${it.id}" }) { entry ->
                    SavingsEntryRow(
                        entry = entry,
                        currencySymbol = sym,
                        onDelete = { onDeleteSavings(entry.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = accents.savings,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = bottomNavPadding + 16.dp)
                .testTag("savings_add_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Log daily savings")
        }
    }
}

@Composable
private fun Savings7DayChartCard(
    bars: List<DailySavingsBar>,
    dailyGoal: Double,
    currencySymbol: String
) {
    val accents = LocalPulseDayAccents.current
    val maxVal = (bars.maxOfOrNull { it.amount } ?: 0.0).coerceAtLeast(dailyGoal)

    val barActive = accents.savings
    val barInactive = accents.savings.copy(alpha = 0.25f)
    val goalLineColor = MaterialTheme.colorScheme.outline
    val chartRise = remember { Animatable(0f) }
    LaunchedEffect(bars) {
        chartRise.animateTo(1f, animationSpec = tween(480, easing = FastOutSlowInEasing))
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Last 7 Days", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "7d total: ${DateUtils.formatCurrency(bars.sumOf { it.amount }, currencySymbol)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = accents.savings
                )
            }
            Spacer(Modifier.height(14.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                val count = bars.size.coerceAtLeast(1)
                val slotWidth = size.width / count
                val barWidth = (slotWidth * 0.48f).coerceAtMost(36.dp.toPx())
                val chartHeight = size.height

                val goalY = chartHeight * (1f - (dailyGoal / maxVal).toFloat().coerceIn(0f, 1f))
                drawLine(
                    color = goalLineColor.copy(alpha = 0.6f),
                    start = Offset(0f, goalY),
                    end = Offset(size.width, goalY),
                    strokeWidth = 1.5.dp.toPx()
                )

                bars.forEachIndexed { idx, bar ->
                    val frac = (bar.amount / maxVal).toFloat().coerceIn(0f, 1f) * chartRise.value
                    val h = (chartHeight * frac).coerceAtLeast(if (bar.amount > 0) 6.dp.toPx() else 3.dp.toPx())
                    val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                    val top = chartHeight - h
                    drawRoundRect(
                        color = if (bar.amount >= dailyGoal) barActive else barInactive,
                        topLeft = Offset(left, top),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                bars.forEach { bar ->
                    Text(
                        text = bar.dayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SavingsEntryRow(
    entry: SavingsEntryEntity,
    currencySymbol: String,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalPulseDayAccents.current
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accents.savings.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Savings,
                    contentDescription = null,
                    tint = accents.savings,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = entry.note, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "${DateUtils.formatShortDate(entry.dateKey)} • ${entry.category}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "+${DateUtils.formatCurrency(entry.amount, currencySymbol)}",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = accents.savings,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete savings entry",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AddSavingsDialog(
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (amount: Double, note: String, category: String) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Daily") }
    val categories = listOf("Daily", "Dining", "Transport", "Shopping", "Bonus")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Log Savings", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount ($currencySymbol)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("savings_amount_input")
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("What did you save on?") },
                    placeholder = { Text("e.g., Made coffee at home") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("savings_note_input")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            val parsed = amountText.toDoubleOrNull()
            Button(
                onClick = { if (parsed != null && parsed > 0) onSave(parsed, note, category) },
                enabled = parsed != null && parsed > 0,
                modifier = Modifier.testTag("savings_save_button")
            ) {
                Text("Add Savings")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
