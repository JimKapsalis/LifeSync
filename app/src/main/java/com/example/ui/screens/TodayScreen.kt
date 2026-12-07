package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.CalendarEventEntity
import com.example.data.FastingSessionEntity
import com.example.data.HabitEntity
import com.example.data.NoteEntity
import com.example.ui.FastingMetrics
import com.example.ui.PulseDayUiState
import com.example.ui.components.AddHabitDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.RollingMetricText
import com.example.ui.components.SectionHeader
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.bouncyPressScale
import com.example.ui.components.habitIconForKey
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalPulseDayAccents
import com.example.util.DateUtils
import kotlinx.coroutines.flow.StateFlow

@Composable
fun TodayScreen(
    uiState: PulseDayUiState,
    fastingNowMillisFlow: StateFlow<Long>,
    bottomNavPadding: Dp,
    onOpenSettings: () -> Unit,
    onNavigateToTab: (String) -> Unit,
    onQuickAddSavings: (Double, String) -> Unit,
    onStartOrEndFast: () -> Unit,
    onAdjustWater: (Int) -> Unit,
    onAddHabit: (String, String) -> Unit,
    onToggleHabit: (Long) -> Unit,
    onDeleteHabit: (Long) -> Unit,
    onToggleEvent: (CalendarEventEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalPulseDayAccents.current
    val haptic = LocalHapticFeedback.current
    var showAddHabitDialog by remember { mutableStateOf(false) }

    if (showAddHabitDialog) {
        AddHabitDialog(
            onDismiss = { showAddHabitDialog = false },
            onAddHabit = onAddHabit
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomNavPadding + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "hero", contentType = "hero") {
            StaggeredEntrance(index = 0) {
                HeroGreetingCard(
                    dateHeader = remember(uiState.todayKey) { DateUtils.formatDateKeyForHeader(uiState.todayKey) },
                    greeting = remember(uiState.todayKey) { DateUtils.greetingForHour() },
                    eventsCount = uiState.todayEvents.count { !it.completed },
                    savingsStreak = uiState.savingsStreakDays,
                    onOpenSettings = onOpenSettings
                )
            }
        }

        item(key = "snapshot_row", contentType = "snapshot_row") {
            StaggeredEntrance(index = 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FastingSnapshotCard(
                        activeFast = uiState.activeFast,
                        preferredProtocol = uiState.settings.preferredFastProtocol,
                        preferredHours = uiState.settings.preferredFastHours,
                        fastingNowMillisFlow = fastingNowMillisFlow,
                        onCardClick = { onNavigateToTab("wellness") },
                        onQuickToggle = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onStartOrEndFast()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SavingsSnapshotCard(
                        uiState = uiState,
                        onCardClick = { onNavigateToTab("savings") },
                        onQuickSave = { amount ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onQuickAddSavings(amount, "Quick Save")
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item(key = "wellness_strip", contentType = "wellness_strip") {
            StaggeredEntrance(index = 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HydrationQuickCard(
                        waterMl = uiState.todayWaterMl,
                        goalMl = uiState.settings.dailyWaterGoalMl,
                        onAdjustWater = { delta ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAdjustWater(delta)
                        },
                        modifier = Modifier.weight(1.25f)
                    )
                    WeightSnapshotCard(
                        uiState = uiState,
                        onClick = { onNavigateToTab("wellness") },
                        modifier = Modifier.weight(0.95f)
                    )
                }
            }
        }

        item(key = "habits_header", contentType = "header") {
            StaggeredEntrance(index = 3) {
                SectionHeader(
                    title = "Daily Habits",
                    actionLabel = "+ Add Habit",
                    onActionClick = { showAddHabitDialog = true }
                )
            }
        }

        if (uiState.habits.isEmpty()) {
            item(key = "habits_empty", contentType = "empty") {
                StaggeredEntrance(index = 4) {
                    EmptyStateCard(
                        icon = Icons.Rounded.LocalFireDepartment,
                        title = stringResource(R.string.empty_habits_title),
                        subtitle = stringResource(R.string.empty_habits_subtitle),
                        accentColor = accents.fasting,
                        actionLabel = "Add First Habit",
                        onActionClick = { showAddHabitDialog = true }
                    )
                }
            }
        } else {
            items(uiState.habits, key = { "habit_${it.id}" }, contentType = { "habit" }) { habit ->
                val isDone = uiState.completedHabitIdsToday.contains(habit.id)
                HabitRowCard(
                    habit = habit,
                    completedToday = isDone,
                    streakDays = uiState.habitStreak(habit.id),
                    onToggle = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleHabit(habit.id)
                    },
                    onDelete = { onDeleteHabit(habit.id) },
                    modifier = Modifier.animateItem()
                )
            }
        }

        item(key = "agenda_header", contentType = "header") {
            SectionHeader(
                title = "Today's Schedule",
                actionLabel = "Calendar",
                onActionClick = { onNavigateToTab("calendar") }
            )
        }

        if (uiState.todayEvents.isEmpty()) {
            item(key = "agenda_empty", contentType = "empty") {
                val interaction = remember { MutableInteractionSource() }
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .bouncyPressScale(interaction)
                        .clip(MaterialTheme.shapes.medium)
                        .clickable(interactionSource = interaction, indication = ripple()) {
                            onNavigateToTab("calendar")
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "No events scheduled for today. Tap to plan your day.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(uiState.todayEvents.take(3), key = { "today_ev_${it.id}" }, contentType = { "event" }) { event ->
                TodayAgendaRow(
                    event = event,
                    onToggle = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleEvent(event)
                    },
                    modifier = Modifier.animateItem()
                )
            }
        }

        val featuredNotes = uiState.notes.take(4)
        if (featuredNotes.isNotEmpty()) {
            item(key = "notes_header", contentType = "header") {
                SectionHeader(
                    title = "Pinned & Recent Notes",
                    actionLabel = "All Notes",
                    onActionClick = { onNavigateToTab("notes") }
                )
            }
            item(key = "notes_strip", contentType = "notes_strip") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(featuredNotes, key = { "today_note_${it.id}" }) { note ->
                        MiniNoteCard(
                            note = note,
                            onClick = { onNavigateToTab("notes") },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroGreetingCard(
    dateHeader: String,
    greeting: String,
    eventsCount: Int,
    savingsStreak: Int,
    onOpenSettings: () -> Unit
) {
    val settingsInteraction = remember { MutableInteractionSource() }
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(184.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_morning_1796575962633),
                contentDescription = "Sunlit botanical morning horizon",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xEB143D31),
                                Color(0xB81B5E4A),
                                Color(0x281B5E4A)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = dateHeader.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFD9F3E7)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.22f),
                        modifier = Modifier
                            .size(48.dp)
                            .bouncyPressScale(settingsInteraction, pressedScale = 0.90f)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = settingsInteraction,
                                indication = ripple(),
                                onClick = onOpenSettings
                            )
                            .testTag("today_settings_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Open goals and settings",
                                tint = Color.White
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeroPill(
                        text = if (eventsCount == 0) "Open schedule" else "$eventsCount pending today"
                    )
                    if (savingsStreak > 0) {
                        HeroPill(text = "$savingsStreak-day savings streak")
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroPill(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.2f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun FastingSnapshotCard(
    activeFast: FastingSessionEntity?,
    preferredProtocol: String,
    preferredHours: Int,
    fastingNowMillisFlow: StateFlow<Long>,
    onCardClick: () -> Unit,
    onQuickToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalPulseDayAccents.current
    val interaction = remember { MutableInteractionSource() }
    val nowMillis by fastingNowMillisFlow.collectAsStateWithLifecycle()
    val isActive = activeFast != null
    val elapsed = FastingMetrics.elapsedMillis(activeFast, nowMillis)
    val rawProgress = FastingMetrics.progress(activeFast, nowMillis, preferredHours)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "today_fast_progress"
    )
    val phase = FastingMetrics.phaseFor(activeFast, nowMillis)

    Surface(
        modifier = modifier
            .bouncyPressScale(interaction)
            .clip(MaterialTheme.shapes.large)
            .clickable(interactionSource = interaction, indication = ripple(), onClick = onCardClick)
            .testTag("today_fasting_card"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accents.fasting.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = accents.fasting,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = activeFast?.protocol ?: preferredProtocol,
                    style = MaterialTheme.typography.labelMedium,
                    color = accents.fasting,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (isActive) DateUtils.formatDurationHms(elapsed) else "Not Fasting",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = if (isActive) JetBrainsMonoFontFamily else MaterialTheme.typography.titleLarge.fontFamily
                ),
                maxLines = 1
            )
            Text(
                text = phase.title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = accents.fasting,
                trackColor = accents.fasting.copy(alpha = 0.15f),
                strokeCap = StrokeCap.Round
            )
            Spacer(Modifier.height(10.dp))
            FilledTonalButton(
                onClick = onQuickToggle,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .testTag("today_fast_toggle_button")
            ) {
                Text(
                    text = if (isActive) "End Fast" else "Start Fast",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun SavingsSnapshotCard(
    uiState: PulseDayUiState,
    onCardClick: () -> Unit,
    onQuickSave: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalPulseDayAccents.current
    val interaction = remember { MutableInteractionSource() }
    val goal = uiState.settings.dailySavingsGoal.coerceAtLeast(1.0)
    val rawProgress = (uiState.todaySavedAmount / goal).toFloat().coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "today_savings_progress"
    )
    val sym = uiState.settings.currencySymbol

    Surface(
        modifier = modifier
            .bouncyPressScale(interaction)
            .clip(MaterialTheme.shapes.large)
            .clickable(interactionSource = interaction, indication = ripple(), onClick = onCardClick)
            .testTag("today_savings_card"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accents.savings.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Savings,
                        contentDescription = null,
                        tint = accents.savings,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "Goal $sym${goal.toInt()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            RollingMetricText(
                text = DateUtils.formatCurrency(uiState.todaySavedAmount, sym),
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                color = accents.savings
            )
            Text(
                text = "Saved today",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = accents.savings,
                trackColor = accents.savings.copy(alpha = 0.15f),
                strokeCap = StrokeCap.Round
            )
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilledTonalButton(
                    onClick = { onQuickSave(5.0) },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .testTag("today_quick_save_5")
                ) {
                    Text("+${sym}5", style = MaterialTheme.typography.labelMedium)
                }
                FilledTonalButton(
                    onClick = { onQuickSave(10.0) },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .testTag("today_quick_save_10")
                ) {
                    Text("+${sym}10", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun HydrationQuickCard(
    waterMl: Int,
    goalMl: Int,
    onAdjustWater: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalPulseDayAccents.current
    val rawProgress = (waterMl.toFloat() / goalMl.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "hydration_progress"
    )
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.WaterDrop,
                    contentDescription = null,
                    tint = accents.hydration,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Hydration",
                    style = MaterialTheme.typography.titleSmall
                )
            }
            Spacer(Modifier.height(6.dp))
            RollingMetricText(
                text = "$waterMl / $goalMl ml",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = accents.hydration
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = accents.hydration,
                trackColor = accents.hydration.copy(alpha = 0.16f),
                strokeCap = StrokeCap.Round
            )
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = { onAdjustWater(-250) },
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("water_minus_button")
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Remove 250 ml water", modifier = Modifier.size(18.dp))
                }
                FilledTonalButton(
                    onClick = { onAdjustWater(250) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .testTag("water_plus_button")
                ) {
                    Icon(Icons.Rounded.LocalDrink, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("+250ml", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun WeightSnapshotCard(
    uiState: PulseDayUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalPulseDayAccents.current
    val interaction = remember { MutableInteractionSource() }
    val latest = uiState.latestWeight
    Surface(
        modifier = modifier
            .bouncyPressScale(interaction)
            .clip(MaterialTheme.shapes.large)
            .clickable(interactionSource = interaction, indication = ripple(), onClick = onClick)
            .testTag("today_weight_card"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.MonitorWeight,
                    contentDescription = null,
                    tint = accents.weight,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Weight",
                    style = MaterialTheme.typography.titleSmall
                )
            }
            Spacer(Modifier.height(10.dp))
            RollingMetricText(
                text = latest?.let {
                    DateUtils.formatWeight(it.weightKg, uiState.settings.useLbs)
                } ?: "--",
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                color = accents.weight
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = uiState.weightChangeKg?.let { delta ->
                    "Trend ${DateUtils.formatWeightDelta(delta, uiState.settings.useLbs)}"
                } ?: "Goal ${DateUtils.formatWeight(uiState.settings.goalWeightKg, uiState.settings.useLbs)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (latest == null) "Tap to log" else DateUtils.formatShortDate(latest.dateKey),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun HabitRowCard(
    habit: HabitEntity,
    completedToday: Boolean,
    streakDays: Int,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val bgColor by animateColorAsState(
        targetValue = if (completedToday) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "habit_bg"
    )
    val badgeBg by animateColorAsState(
        targetValue = if (completedToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "habit_badge_bg"
    )
    val badgeScale by animateFloatAsState(
        targetValue = if (completedToday) 1.1f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "habit_badge_scale"
    )

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = bgColor,
        border = BorderStroke(
            1.dp,
            if (completedToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .bouncyPressScale(interaction)
            .clip(MaterialTheme.shapes.medium)
            .clickable(interactionSource = interaction, indication = ripple(), onClick = onToggle)
            .testTag("habit_row_${habit.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .graphicsLayer {
                        scaleX = badgeScale
                        scaleY = badgeScale
                    }
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (completedToday) Icons.Rounded.Check else habitIconForKey(habit.iconKey),
                    contentDescription = null,
                    tint = if (completedToday) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (completedToday) TextDecoration.LineThrough else TextDecoration.None
                )
                if (streakDays > 0) {
                    Text(
                        text = "$streakDays-day streak",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete habit",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TodayAgendaRow(
    event: CalendarEventEntity,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .bouncyPressScale(interaction)
            .clip(MaterialTheme.shapes.medium)
            .clickable(interactionSource = interaction, indication = ripple(), onClick = onToggle)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(
                        if (event.completed) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (event.completed) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Completed",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (event.completed) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = "${event.timeLabel} • ${event.category}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MiniNoteCard(
    note: NoteEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalPulseDayAccents.current
    val interaction = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .width(172.dp)
            .bouncyPressScale(interaction)
            .clip(MaterialTheme.shapes.large)
            .clickable(interactionSource = interaction, indication = ripple(), onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = accents.noteTint(note.colorKey),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = note.tag,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                if (note.pinned) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = "Pinned",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = note.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = note.content.ifBlank { "No details" },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
