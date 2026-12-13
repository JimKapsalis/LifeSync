package com.lifesync.app.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lifesync.app.R
import com.lifesync.app.data.SavingsEntryEntity
import com.lifesync.app.data.SavingsPotEntity
import com.lifesync.app.ui.DailySavingsBar
import com.lifesync.app.ui.PulseDayUiState
import com.lifesync.app.ui.SavingsPotUi
import com.lifesync.app.ui.components.EmptyStateCard
import com.lifesync.app.ui.components.RollingMetricText
import com.lifesync.app.ui.components.SectionHeader
import com.lifesync.app.ui.theme.JetBrainsMonoFontFamily
import com.lifesync.app.ui.theme.LocalPulseDayAccents
import com.lifesync.app.util.DateUtils

@Composable
fun SavingsScreen(
    uiState: PulseDayUiState,
    bottomNavPadding: Dp,
    onAddSavings: (amount: Double, note: String, category: String, potId: Long?) -> Unit,
    onDeleteSavings: (Long) -> Unit,
    onCreatePot: (name: String, targetAmount: Double, initialAmount: Double, iconKey: String) -> Unit,
    onContributeToPot: (SavingsPotEntity, Double) -> Unit,
    onDeletePot: (Long) -> Unit,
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
    var showAddPotDialog by remember { mutableStateOf(false) }

    val potNamesById = remember(uiState.savingsPots) {
        uiState.savingsPots.associate { it.pot.id to it.pot.name }
    }

    if (showAddDialog) {
        AddSavingsDialog(
            currencySymbol = sym,
            pots = uiState.savingsPots,
            onDismiss = { showAddDialog = false },
            onSave = { amount, note, category, potId ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onAddSavings(amount, note, category, potId)
                showAddDialog = false
            }
        )
    }

    if (showAddPotDialog) {
        AddSavingsPotDialog(
            currencySymbol = sym,
            onDismiss = { showAddPotDialog = false },
            onSave = { name, target, initial, iconKey ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCreatePot(name, target, initial, iconKey)
                showAddPotDialog = false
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

            // Smooth Arc Circular Goal Ring + Summary Card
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
                        val ringAccent = accents.savings
                        val ringTrack = accents.savings.copy(alpha = 0.16f)

                        Box(
                            modifier = Modifier.size(128.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokePx = 14.dp.toPx()
                                val inset = strokePx / 2f
                                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                                drawArc(
                                    color = ringTrack,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                                if (animatedProgress > 0f) {
                                    drawArc(
                                        color = ringAccent,
                                        startAngle = -90f,
                                        sweepAngle = 360f * animatedProgress,
                                        useCenter = false,
                                        topLeft = Offset(inset, inset),
                                        size = arcSize,
                                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${(animatedProgress * 100).toInt()}%",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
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
                                Spacer(Modifier.height(2.dp))
                                RollingMetricText(
                                    text = DateUtils.formatCurrency(uiState.todaySavedAmount, sym),
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = accents.savings
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                Column {
                                    Text(
                                        text = "All-Time Total",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = DateUtils.formatCurrency(uiState.totalSavedAmount, sym),
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Streak",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = accents.fasting,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${uiState.savingsStreakDays}d",
                                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Log Chips + Home Widget Pin Action
            item(key = "quick_add") {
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
                                    onAddSavings(amount, label, cat, null)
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

            // Customizable Savings Goals & Pots Section
            item(key = "pots_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Savings Pots",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(
                        onClick = { showAddPotDialog = true },
                        modifier = Modifier.testTag("add_pot_button")
                    ) {
                        Text(
                            text = "+ New Pot",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (uiState.savingsPots.isEmpty()) {
                item(key = "pots_empty") {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(accents.savings.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Flag,
                                    contentDescription = null,
                                    tint = accents.savings,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Save toward a real goal",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Create named pots like Emergency Fund, Summer Trip, or New Phone.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(
                                onClick = { showAddPotDialog = true },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("empty_add_pot_button")
                            ) {
                                Text("Create")
                            }
                        }
                    }
                }
            } else {
                items(uiState.savingsPots, key = { "pot_${it.pot.id}" }) { potUi ->
                    SavingsPotCard(
                        potUi = potUi,
                        currencySymbol = sym,
                        onContribute = { amount ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onContributeToPot(potUi.pot, amount)
                        },
                        onDelete = { onDeletePot(potUi.pot.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }

            // 7-Day Bar Chart
            item(key = "chart_7d") {
                Savings7DayChartCard(
                    bars = uiState.last7DaysSavings,
                    dailyGoal = goal,
                    currencySymbol = sym
                )
            }

            item(key = "entries_header") {
                SectionHeader(title = "Recent Entries")
            }

            if (uiState.savings.isEmpty()) {
                item(key = "entries_empty") {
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
                        potName = entry.potId?.let { potNamesById[it] },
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

private fun potIconForKey(key: String): ImageVector = when (key) {
    "emergency" -> Icons.Rounded.HealthAndSafety
    "travel" -> Icons.Rounded.FlightTakeoff
    "tech" -> Icons.Rounded.Devices
    "home" -> Icons.Rounded.Home
    "goal" -> Icons.Rounded.Flag
    else -> Icons.Rounded.Savings
}

@Composable
private fun SavingsPotCard(
    potUi: SavingsPotUi,
    currencySymbol: String,
    onContribute: (Double) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalPulseDayAccents.current
    val pot = potUi.pot
    val animatedProgress by animateFloatAsState(
        targetValue = potUi.progress,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "pot_progress_${pot.id}"
    )
    val percent = (potUi.progress * 100f).toInt()
    val goalReached = potUi.remainingAmount <= 0.01

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (goalReached) accents.savings.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("pot_card_${pot.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(accents.savings.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = potIconForKey(pot.iconKey),
                        contentDescription = null,
                        tint = accents.savings,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pot.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${DateUtils.formatCurrency(potUi.savedAmount, currencySymbol)} of ${DateUtils.formatCurrency(pot.targetAmount, currencySymbol)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accents.savings.copy(alpha = if (goalReached) 0.24f else 0.14f)
                ) {
                    Text(
                        text = if (goalReached) "100% ✓" else "$percent%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = accents.savings,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("pot_delete_${pot.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete ${pot.name} pot",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                color = accents.savings,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (goalReached) {
                        "Goal reached!"
                    } else {
                        "${DateUtils.formatCurrency(potUi.remainingAmount, currencySymbol)} to go"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (goalReached) accents.savings else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = { onContribute(10.0) },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("pot_quick_add_10_${pot.id}")
                    ) {
                        Text("+${currencySymbol}10", style = MaterialTheme.typography.labelMedium)
                    }
                    FilledTonalButton(
                        onClick = { onContribute(25.0) },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("pot_quick_add_25_${pot.id}")
                    ) {
                        Text("+${currencySymbol}25", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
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
    potName: String?,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalPulseDayAccents.current
    val subtitle = buildString {
        append(DateUtils.formatShortDate(entry.dateKey))
        append(" • ")
        append(entry.category)
        if (!potName.isNullOrBlank()) {
            append(" • ")
            append(potName)
        }
    }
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
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
    pots: List<SavingsPotUi>,
    onDismiss: () -> Unit,
    onSave: (amount: Double, note: String, category: String, potId: Long?) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Daily") }
    var selectedPotId by remember { mutableStateOf<Long?>(null) }
    val categories = listOf("Daily", "Dining", "Transport", "Shopping", "Bonus")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Log Savings", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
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
                if (pots.isNotEmpty()) {
                    Text(
                        text = "Assign to Pot (optional)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedPotId == null,
                                onClick = { selectedPotId = null },
                                label = { Text("General") }
                            )
                        }
                        items(pots, key = { it.pot.id }) { potUi ->
                            FilterChip(
                                selected = selectedPotId == potUi.pot.id,
                                onClick = { selectedPotId = potUi.pot.id },
                                label = { Text(potUi.pot.name) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            val parsed = amountText.toDoubleOrNull()
            Button(
                onClick = { if (parsed != null && parsed > 0) onSave(parsed, note, category, selectedPotId) },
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

@Composable
private fun AddSavingsPotDialog(
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (name: String, targetAmount: Double, initialAmount: Double, iconKey: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("") }
    var initialText by remember { mutableStateOf("") }
    var iconKey by remember { mutableStateOf("emergency") }

    val iconOptions = remember {
        listOf(
            "emergency" to "Emergency",
            "travel" to "Travel",
            "tech" to "Tech",
            "home" to "Home",
            "goal" to "Goal"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "New Savings Pot", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Goal name") },
                    placeholder = { Text("e.g., Emergency Fund, Summer Trip") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pot_name_input")
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it },
                    label = { Text("Target amount ($currencySymbol)") },
                    placeholder = { Text("500") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pot_target_input")
                )
                OutlinedTextField(
                    value = initialText,
                    onValueChange = { initialText = it },
                    label = { Text("Starting balance ($currencySymbol, optional)") },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pot_initial_input")
                )
                Text(
                    text = "Icon",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(iconOptions) { (key, label) ->
                        FilterChip(
                            selected = iconKey == key,
                            onClick = { iconKey = key },
                            leadingIcon = {
                                Icon(
                                    imageVector = potIconForKey(key),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            val target = targetText.toDoubleOrNull()
            val initial = initialText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            val valid = name.isNotBlank() && target != null && target > 0.0
            Button(
                onClick = {
                    if (target != null && name.isNotBlank() && target > 0.0) {
                        onSave(name, target, initial, iconKey)
                    }
                },
                enabled = valid,
                modifier = Modifier.testTag("pot_save_button")
            ) {
                Text("Create Pot")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
