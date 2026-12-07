package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.FastingSessionEntity
import com.example.data.WeightEntryEntity
import com.example.ui.FastingMetrics
import com.example.ui.PulseDayUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.RollingMetricText
import com.example.ui.components.SectionHeader
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalPulseDayAccents
import com.example.util.DateUtils
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WellnessScreen(
    uiState: PulseDayUiState,
    fastingNowMillisFlow: StateFlow<Long>,
    bottomNavPadding: Dp,
    onStartFast: (protocol: String, targetHours: Int) -> Unit,
    onEndFast: () -> Unit,
    onDeleteFast: (Long) -> Unit,
    onAddWeight: (displayValue: Double, note: String) -> Unit,
    onDeleteWeight: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showWeightDialog by remember { mutableStateOf(false) }

    if (showWeightDialog) {
        AddWeightDialog(
            useLbs = uiState.settings.useLbs,
            onDismiss = { showWeightDialog = false },
            onSave = { value, note ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onAddWeight(value, note)
                showWeightDialog = false
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Wellness", style = MaterialTheme.typography.displayMedium)
            TextButton(onClick = onOpenSettings) {
                Text("Goals")
            }
        }
        Spacer(Modifier.height(12.dp))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = selectedTab == 0,
                onClick = {
                    if (selectedTab != 0) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedTab = 0
                    }
                },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                icon = { Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("wellness_tab_fasting")
            ) {
                Text("Fasting")
            }
            SegmentedButton(
                selected = selectedTab == 1,
                onClick = {
                    if (selectedTab != 1) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedTab = 1
                    }
                },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                icon = { Icon(Icons.Rounded.MonitorWeight, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("wellness_tab_weight")
            ) {
                Text("Weight")
            }
        }
        Spacer(Modifier.height(12.dp))

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                (slideInHorizontally(tween(240)) { it / 5 * direction } + fadeIn(tween(200))) togetherWith
                    (slideOutHorizontally(tween(190)) { -it / 5 * direction } + fadeOut(tween(160)))
            },
            label = "wellness_tab_transition",
            modifier = Modifier.weight(1f)
        ) { tab ->
            if (tab == 0) {
                val completedFasts = remember(uiState.fastingSessions) {
                    uiState.fastingSessions.filter { it.endTimeMillis != null }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = bottomNavPadding + 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "fasting_timer") {
                        StaggeredEntrance(index = 0) {
                            FastingTimerSection(
                                activeFast = uiState.activeFast,
                                preferredProtocol = uiState.settings.preferredFastProtocol,
                                preferredHours = uiState.settings.preferredFastHours,
                                fastingNowMillisFlow = fastingNowMillisFlow,
                                onStartFast = { protocol, hours ->
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onStartFast(protocol, hours)
                                },
                                onEndFast = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onEndFast()
                                }
                            )
                        }
                    }
                    item(key = "completed_header") {
                        StaggeredEntrance(index = 1) {
                            SectionHeader(title = "Completed Fasts (${completedFasts.size})")
                        }
                    }
                    if (completedFasts.isEmpty()) {
                        item(key = "completed_empty") {
                            EmptyStateCard(
                                icon = Icons.Rounded.Timer,
                                title = "No completed fasts yet",
                                subtitle = "Choose a protocol above and start your first fasting window.",
                                accentColor = LocalPulseDayAccents.current.fasting
                            )
                        }
                    } else {
                        items(completedFasts, key = { "fast_${it.id}" }) { session ->
                            FastingHistoryRow(
                                session = session,
                                onDelete = { onDeleteFast(session.id) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = bottomNavPadding + 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "weight_hero") {
                        StaggeredEntrance(index = 0) {
                            WeightHeroSection(
                                uiState = uiState,
                                onLogWeightClick = { showWeightDialog = true }
                            )
                        }
                    }
                    if (uiState.weightEntries.size >= 2) {
                        item(key = "weight_chart") {
                            StaggeredEntrance(index = 1) {
                                WeightTrendChartCard(
                                    entries = uiState.weightEntries.reversed(),
                                    goalWeightKg = uiState.settings.goalWeightKg,
                                    useLbs = uiState.settings.useLbs
                                )
                            }
                        }
                    }
                    item(key = "weight_header") {
                        SectionHeader(
                            title = "Weight Log",
                            actionLabel = "+ Weigh In",
                            onActionClick = { showWeightDialog = true }
                        )
                    }
                    if (uiState.weightEntries.isEmpty()) {
                        item(key = "weight_empty") {
                            EmptyStateCard(
                                icon = Icons.Rounded.MonitorWeight,
                                title = stringResource(R.string.empty_weight_title),
                                subtitle = stringResource(R.string.empty_weight_subtitle),
                                accentColor = LocalPulseDayAccents.current.weight,
                                actionLabel = "Log Weight",
                                onActionClick = { showWeightDialog = true }
                            )
                        }
                    } else {
                        items(uiState.weightEntries, key = { "wt_${it.id}" }) { entry ->
                            WeightEntryRow(
                                entry = entry,
                                useLbs = uiState.settings.useLbs,
                                onDelete = { onDeleteWeight(entry.id) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FastingTimerSection(
    activeFast: FastingSessionEntity?,
    preferredProtocol: String,
    preferredHours: Int,
    fastingNowMillisFlow: StateFlow<Long>,
    onStartFast: (String, Int) -> Unit,
    onEndFast: () -> Unit
) {
    val accents = LocalPulseDayAccents.current
    val nowMillis by fastingNowMillisFlow.collectAsStateWithLifecycle()
    val protocols = remember {
        listOf(
            "14:10" to 14,
            "16:8" to 16,
            "18:6" to 18,
            "20:4" to 20,
            "OMAD" to 23
        )
    }
    var selectedProtocol by remember(preferredProtocol) { mutableStateOf(preferredProtocol) }
    var selectedHours by remember(preferredHours) { mutableIntStateOf(preferredHours) }

    val isActive = activeFast != null
    val elapsed = FastingMetrics.elapsedMillis(activeFast, nowMillis)
    val targetMillis = FastingMetrics.targetMillis(activeFast, preferredHours)
    val rawProgress = FastingMetrics.progress(activeFast, nowMillis, preferredHours)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "fasting_arc_progress"
    )
    val phase = FastingMetrics.phaseFor(activeFast, nowMillis)

    // Subtle liquid breathing aura while fasting is active
    val infiniteTransition = rememberInfiniteTransition(label = "fasting_aura")
    val pulseFactor by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fasting_aura_alpha"
    )

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(protocols) { (label, hours) ->
                    FilterChip(
                        selected = (activeFast?.protocol ?: selectedProtocol) == label,
                        enabled = !isActive,
                        onClick = {
                            selectedProtocol = label
                            selectedHours = hours
                        },
                        label = { Text("$label (${hours}h)") }
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Box(
                modifier = Modifier.size(228.dp),
                contentAlignment = Alignment.Center
            ) {
                val accent = accents.fasting
                val secondary = MaterialTheme.colorScheme.primary
                val track = accent.copy(alpha = 0.14f)
                val surfaceDot = MaterialTheme.colorScheme.surface

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 16.dp.toPx()
                    val padding = 10.dp.toPx()
                    val inset = stroke / 2f + padding
                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                    val radius = arcSize.width / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    if (isActive) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accent.copy(alpha = pulseFactor),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = size.minDimension / 2f
                            ),
                            radius = size.minDimension / 2f,
                            center = center
                        )
                    }

                    drawArc(
                        color = track,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )

                    val sweep = (360f * animatedProgress).coerceAtLeast(if (isActive) 4f else 0f)
                    if (sweep > 0f) {
                        drawArc(
                            brush = Brush.sweepGradient(listOf(accent, secondary, accent)),
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        // Glowing orb at tip of arc
                        val angleRad = (-90.0 + sweep) * (PI / 180.0)
                        val orbX = center.x + radius * cos(angleRad).toFloat()
                        val orbY = center.y + radius * sin(angleRad).toFloat()
                        drawCircle(
                            color = accent.copy(alpha = 0.35f),
                            radius = 12.dp.toPx(),
                            center = Offset(orbX, orbY)
                        )
                        drawCircle(
                            color = surfaceDot,
                            radius = 5.dp.toPx(),
                            center = Offset(orbX, orbY)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isActive) "ELAPSED (${activeFast.protocol})" else "TARGET ${selectedHours}H",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isActive) DateUtils.formatDurationHms(elapsed) else "00:00:00",
                        style = MaterialTheme.typography.displayMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = if (isActive) accents.fasting else MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    if (isActive) {
                        val remaining = (targetMillis - elapsed).coerceAtLeast(0L)
                        Text(
                            text = if (remaining == 0L) "Goal reached!" else "${DateUtils.formatDurationCompact(remaining)} left",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text(
                            text = "Tap Start when ready",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            AnimatedContent(
                targetState = phase,
                transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
                label = "metabolic_phase"
            ) { currentPhase ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = accents.fasting.copy(alpha = 0.10f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = accents.fasting,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currentPhase.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = accents.fasting
                                )
                                Text(
                                    text = currentPhase.rangeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = currentPhase.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    if (isActive) onEndFast() else onStartFast(selectedProtocol, selectedHours)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isActive) MaterialTheme.colorScheme.error else accents.fasting
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("wellness_fast_action_button")
            ) {
                Icon(
                    imageVector = if (isActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isActive) "End Fasting Window" else "Start $selectedProtocol Fast",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
private fun FastingHistoryRow(
    session: FastingSessionEntity,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalPulseDayAccents.current
    val durationMillis = ((session.endTimeMillis ?: session.startTimeMillis) - session.startTimeMillis).coerceAtLeast(0L)
    val goalReached = durationMillis >= session.targetHours * 3_600_000L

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
                    .background(accents.fasting.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = session.protocol,
                    style = MaterialTheme.typography.labelSmall,
                    color = accents.fasting,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = DateUtils.formatDurationCompact(durationMillis),
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily)
                )
                Text(
                    text = "${DateUtils.formatTimestamp(session.startTimeMillis)}${if (goalReached) " • Goal met" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (goalReached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete fasting log",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun WeightHeroSection(
    uiState: PulseDayUiState,
    onLogWeightClick: () -> Unit
) {
    val accents = LocalPulseDayAccents.current
    val latest = uiState.latestWeight
    val useLbs = uiState.settings.useLbs
    val goalKg = uiState.settings.goalWeightKg
    val toGoalKg = latest?.let { it.weightKg - goalKg }

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "Current Weight",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    RollingMetricText(
                        text = latest?.let { DateUtils.formatWeight(it.weightKg, useLbs) } ?: "--",
                        style = MaterialTheme.typography.displayMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = accents.weight
                    )
                }
                Button(
                    onClick = onLogWeightClick,
                    colors = ButtonDefaults.buttonColors(containerColor = accents.weight),
                    modifier = Modifier.testTag("weight_log_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Log")
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricCol(
                    label = "Target Goal",
                    value = DateUtils.formatWeight(goalKg, useLbs)
                )
                MetricCol(
                    label = "Overall Change",
                    value = uiState.weightChangeKg?.let { DateUtils.formatWeightDelta(it, useLbs) } ?: "--"
                )
                MetricCol(
                    label = "To Goal",
                    value = toGoalKg?.let { DateUtils.formatWeightDelta(it, useLbs) } ?: "--"
                )
            }
        }
    }
}

@Composable
private fun MetricCol(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily)
        )
    }
}

@Composable
private fun WeightTrendChartCard(
    entries: List<WeightEntryEntity>,
    goalWeightKg: Double,
    useLbs: Boolean
) {
    val accents = LocalPulseDayAccents.current
    val recent = remember(entries) { entries.takeLast(14) }
    val values = remember(recent, useLbs) { recent.map { DateUtils.kgToDisplay(it.weightKg, useLbs) } }
    val goalVal = DateUtils.kgToDisplay(goalWeightKg, useLbs)
    val minVal = (values.minOrNull() ?: goalVal).coerceAtMost(goalVal) - 1.5
    val maxVal = (values.maxOrNull() ?: goalVal).coerceAtLeast(goalVal) + 1.5
    val range = (maxVal - minVal).coerceAtLeast(1.0)

    val reveal = remember(recent.size) { Animatable(0f) }
    LaunchedEffect(recent.size) {
        reveal.animateTo(1f, animationSpec = tween(550, easing = FastOutSlowInEasing))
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
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Weight Trend", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${recent.size} entries",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(14.dp))

            val lineColor = accents.weight
            val goalColor = MaterialTheme.colorScheme.primary
            val pointSurface = MaterialTheme.colorScheme.surface

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
            ) {
                val padX = 10.dp.toPx()
                val padY = 12.dp.toPx()
                val usableW = (size.width - padX * 2).coerceAtLeast(1f)
                val usableH = (size.height - padY * 2).coerceAtLeast(1f)

                fun yFor(v: Double): Float {
                    val norm = ((v - minVal) / range).toFloat().coerceIn(0f, 1f)
                    val baseY = padY + usableH * (1f - norm)
                    // Smooth vertical rise animation
                    return size.height - (size.height - baseY) * reveal.value
                }

                val goalNorm = ((goalVal - minVal) / range).toFloat().coerceIn(0f, 1f)
                val goalY = padY + usableH * (1f - goalNorm)
                drawLine(
                    color = goalColor.copy(alpha = 0.55f),
                    start = Offset(0f, goalY),
                    end = Offset(size.width, goalY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                )

                val points = values.mapIndexed { i, v ->
                    val x = if (values.size == 1) size.width / 2f
                    else padX + usableW * (i.toFloat() / (values.size - 1).toFloat())
                    Offset(x, yFor(v))
                }

                val linePath = Path().apply {
                    points.forEachIndexed { idx, pt ->
                        if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(points.last().x, size.height)
                    lineTo(points.first().x, size.height)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.24f * reveal.value), Color.Transparent)
                    )
                )

                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )

                points.forEach { pt ->
                    drawCircle(color = lineColor, radius = 5.dp.toPx() * reveal.value, center = pt)
                    drawCircle(color = pointSurface, radius = 2.5.dp.toPx() * reveal.value, center = pt)
                }
            }
        }
    }
}

@Composable
private fun WeightEntryRow(
    entry: WeightEntryEntity,
    useLbs: Boolean,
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
                    .background(accents.weight.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MonitorWeight,
                    contentDescription = null,
                    tint = accents.weight,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = DateUtils.formatWeight(entry.weightKg, useLbs),
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily)
                )
                Text(
                    text = buildString {
                        append(DateUtils.formatShortDate(entry.dateKey))
                        if (entry.note.isNotBlank()) {
                            append(" • ")
                            append(entry.note)
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete weight entry",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AddWeightDialog(
    useLbs: Boolean,
    onDismiss: () -> Unit,
    onSave: (displayValue: Double, note: String) -> Unit
) {
    var weightText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val unit = if (useLbs) "lb" else "kg"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Log Weight ($unit)", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Weight ($unit)") },
                    placeholder = { Text(if (useLbs) "e.g., 154.5" else "e.g., 70.2") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weight_value_input")
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    placeholder = { Text("e.g., Morning fasted") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weight_note_input")
                )
            }
        },
        confirmButton = {
            val parsed = weightText.toDoubleOrNull()
            Button(
                onClick = { if (parsed != null && parsed > 0) onSave(parsed, note) },
                enabled = parsed != null && parsed > 0,
                modifier = Modifier.testTag("weight_save_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
