package com.lifesync.app.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.StickyNote2
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifesync.app.R
import com.lifesync.app.data.CalendarEventEntity
import com.lifesync.app.data.FastingSessionEntity
import com.lifesync.app.data.HabitEntity
import com.lifesync.app.data.NoteEntity
import com.lifesync.app.ui.FastingMetrics
import com.lifesync.app.ui.PulseDayUiState
import com.lifesync.app.ui.components.AddHabitDialog
import com.lifesync.app.ui.components.BentoLeafCorner
import com.lifesync.app.ui.components.ConsistencyHeatmapCard
import com.lifesync.app.ui.components.DottedProgressRing
import com.lifesync.app.ui.components.EmptyStateCard
import com.lifesync.app.ui.components.RollingMetricText
import com.lifesync.app.ui.components.SectionHeader
import com.lifesync.app.ui.components.SegmentedCapsuleProgressBar
import com.lifesync.app.ui.components.StaggeredEntrance
import com.lifesync.app.ui.components.asymmetricBentoShape
import com.lifesync.app.ui.components.bouncyPressScale
import com.lifesync.app.ui.components.habitIconForKey
import com.lifesync.app.ui.theme.JetBrainsMonoFontFamily
import com.lifesync.app.ui.theme.LocalPulseDayAccents
import com.lifesync.app.util.DateUtils
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.roundToInt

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
            bottom = bottomNavPadding + 22.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Original Botanical Time-of-Day Greeting Banner ("Good morning" / "Good afternoon" / "Good evening" / "Peaceful night")
        item(key = "hero_greeting", contentType = "hero_greeting") {
            StaggeredEntrance(index = 0) {
                HeroGreetingCard(
                    dateHeader = remember(uiState.todayKey) { DateUtils.formatDateKeyForHeader(uiState.todayKey) },
                    greeting = remember(uiState.todayKey) { DateUtils.greetingForHour() },
                    hourOfDay = remember(uiState.todayKey) { DateUtils.hourOfDay() },
                    eventsCount = uiState.todayEvents.count { !it.completed },
                    savingsStreak = uiState.savingsStreakDays,
                    onOpenSettings = onOpenSettings,
                    onScheduleClick = { onNavigateToTab("calendar") }
                )
            }
        }

        // 2. RippleFiles-Style Bento Summary Card (Dotted circular gauge + primary metric + pill badge + segmented progress bar)
        item(key = "bento_hero", contentType = "bento_hero") {
            StaggeredEntrance(index = 1) {
                PulseBentoHeroCard(
                    uiState = uiState,
                    fastingNowMillisFlow = fastingNowMillisFlow,
                    onClick = { onNavigateToTab("savings") }
                )
            }
        }

        // 3. Row 1: Two large 2-column Asymmetric Bento Tiles (Fasting + Daily Savings)
        item(key = "bento_primary_row", contentType = "bento_primary_row") {
            StaggeredEntrance(index = 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FastingBentoTile(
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
                    SavingsBentoTile(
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

        // 4. Row 2: Four compact vertical Asymmetric Bento Pill Tiles (Water, Weight, Agenda, Notes)
        item(key = "bento_quad_row", contentType = "bento_quad_row") {
            StaggeredEntrance(index = 3) {
                val pendingEvents = uiState.todayEvents.count { !it.completed }
                val latestWeightLabel = uiState.latestWeight?.let {
                    DateUtils.formatWeight(it.weightKg, uiState.settings.useLbs)
                } ?: "Log now"

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactBentoQuadTile(
                        icon = Icons.Rounded.WaterDrop,
                        title = "Water",
                        subtitle = "${uiState.todayWaterMl} ml",
                        containerColor = accents.hydration.copy(alpha = 0.22f),
                        accentColor = accents.hydration,
                        leafCorner = BentoLeafCorner.BottomStart,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAdjustWater(250)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("water_plus_button")
                    )
                    CompactBentoQuadTile(
                        icon = Icons.Rounded.MonitorWeight,
                        title = "Weight",
                        subtitle = latestWeightLabel,
                        containerColor = accents.weight.copy(alpha = 0.22f),
                        accentColor = accents.weight,
                        leafCorner = BentoLeafCorner.BottomEnd,
                        onClick = { onNavigateToTab("wellness") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("today_weight_card")
                    )
                    CompactBentoQuadTile(
                        icon = Icons.Rounded.CalendarMonth,
                        title = "Agenda",
                        subtitle = if (pendingEvents == 0) "Clear" else "$pendingEvents today",
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
                        accentColor = MaterialTheme.colorScheme.primary,
                        leafCorner = BentoLeafCorner.BottomStart,
                        onClick = { onNavigateToTab("calendar") },
                        modifier = Modifier.weight(1f)
                    )
                    CompactBentoQuadTile(
                        icon = Icons.AutoMirrored.Rounded.StickyNote2,
                        title = "Notes",
                        subtitle = "${uiState.notes.size} saved",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
                        accentColor = MaterialTheme.colorScheme.secondary,
                        leafCorner = BentoLeafCorner.BottomEnd,
                        onClick = { onNavigateToTab("notes") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 5. Row 3: Two wide horizontal Bento Pill Cards (Hydration Controls + Habits Summary)
        item(key = "bento_wide_row", contentType = "bento_wide_row") {
            StaggeredEntrance(index = 4) {
                val doneHabits = uiState.completedHabitIdsToday.size
                val totalHabits = uiState.habits.size
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WideHydrationBentoPill(
                        waterMl = uiState.todayWaterMl,
                        goalMl = uiState.settings.dailyWaterGoalMl,
                        onMinus = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAdjustWater(-250)
                        },
                        onPlus = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAdjustWater(250)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    WideHabitsBentoPill(
                        doneCount = doneHabits,
                        totalCount = totalHabits,
                        onClick = { showAddHabitDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 6. GitHub-Style 90-Day Consistency Heatmap Card
        item(key = "consistency_heatmap", contentType = "consistency_heatmap") {
            StaggeredEntrance(index = 5) {
                ConsistencyHeatmapCard(
                    cells = uiState.heatmap90Days,
                    activeDaysCount = uiState.heatmapActiveDaysCount,
                    currencySymbol = uiState.settings.currencySymbol
                )
            }
        }

        // 7. Daily Habits Checklist Section
        item(key = "habits_header", contentType = "header") {
            StaggeredEntrance(index = 6) {
                SectionHeader(
                    title = "Daily Habits",
                    actionLabel = "+ Add Habit",
                    onActionClick = { showAddHabitDialog = true }
                )
            }
        }

        if (uiState.habits.isEmpty()) {
            item(key = "habits_empty", contentType = "empty") {
                EmptyStateCard(
                    icon = Icons.Rounded.LocalFireDepartment,
                    title = stringResource(R.string.empty_habits_title),
                    subtitle = stringResource(R.string.empty_habits_subtitle),
                    accentColor = accents.fasting,
                    actionLabel = "Add First Habit",
                    onActionClick = { showAddHabitDialog = true }
                )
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

        // 8. Today's Schedule Section
        if (uiState.todayEvents.isNotEmpty()) {
            item(key = "agenda_header", contentType = "header") {
                SectionHeader(
                    title = "Today's Schedule",
                    actionLabel = "Calendar",
                    onActionClick = { onNavigateToTab("calendar") }
                )
            }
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

        // 9. Pinned & Recent Notes Strip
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
    hourOfDay: Int,
    eventsCount: Int,
    savingsStreak: Int,
    onOpenSettings: () -> Unit,
    onScheduleClick: () -> Unit
) {
    val settingsInteraction = remember { MutableInteractionSource() }
    val timeIcon = when (hourOfDay) {
        in 5..11 -> Icons.Rounded.WbSunny
        in 12..16 -> Icons.Rounded.WbSunny
        in 17..20 -> Icons.Rounded.WbTwilight
        else -> Icons.Rounded.NightsStay
    }
    val gradientColors = when (hourOfDay) {
        in 5..11 -> listOf(
            Color(0xEB143D31),
            Color(0xB81B5E4A),
            Color(0x281B5E4A)
        )
        in 12..16 -> listOf(
            Color(0xEB124336),
            Color(0xB8216E56),
            Color(0x33216E56)
        )
        in 17..20 -> listOf(
            Color(0xEB3B1E14),
            Color(0xC46B2D16),
            Color(0x381B5E4A)
        )
        else -> listOf(
            Color(0xF20D1916),
            Color(0xD6132928),
            Color(0x55183630)
        )
    }

    val heroShape = asymmetricBentoShape(
        leafCorner = BentoLeafCorner.BottomEnd,
        outerRadius = 30.dp,
        leafRadius = 48.dp
    )

    Surface(
        shape = heroShape,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(178.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_morning),
                contentDescription = "Sunlit botanical horizon",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(colors = gradientColors))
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = timeIcon,
                                contentDescription = null,
                                tint = Color(0xFFD9F3E7),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = dateHeader.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFD9F3E7)
                            )
                        }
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
                        text = if (eventsCount == 0) "Open schedule" else "$eventsCount pending today",
                        onClick = onScheduleClick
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
private fun HeroPill(
    text: String,
    onClick: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.22f),
        modifier = if (onClick != null) {
            Modifier
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onClick)
        } else Modifier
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
private fun PulseBentoHeroCard(
    uiState: PulseDayUiState,
    fastingNowMillisFlow: StateFlow<Long>,
    onClick: () -> Unit
) {
    val accents = LocalPulseDayAccents.current
    val interaction = remember { MutableInteractionSource() }
    val nowMillis by fastingNowMillisFlow.collectAsStateWithLifecycle()

    val sym = uiState.settings.currencySymbol
    val savingsGoal = uiState.settings.dailySavingsGoal.coerceAtLeast(1.0)
    val savingsProgress = (uiState.todaySavedAmount / savingsGoal).toFloat().coerceIn(0f, 1f)
    val fastProgress = FastingMetrics.progress(
        uiState.activeFast,
        nowMillis,
        uiState.settings.preferredFastHours
    )
    val waterProgress = (uiState.todayWaterMl.toFloat() / uiState.settings.dailyWaterGoalMl.coerceAtLeast(1)).coerceIn(0f, 1f)
    val habitProgress = if (uiState.habits.isEmpty()) 0f
    else (uiState.completedHabitIdsToday.size.toFloat() / uiState.habits.size.toFloat()).coerceIn(0f, 1f)

    // Overall daily pulse score across active pillars
    val activePillars = buildList {
        add(savingsProgress to accents.savings)
        add(fastProgress to accents.fasting)
        add(waterProgress to accents.hydration)
        add(habitProgress to accents.weight)
    }
    val overallProgress = activePillars.map { it.first }.average().toFloat().coerceIn(0f, 1f)
    val ringProgress = if (savingsProgress > 0f) savingsProgress else overallProgress
    val ringPercent = (ringProgress * 100f).roundToInt().coerceIn(0, 100)

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .bouncyPressScale(interaction)
            .clip(RoundedCornerShape(30.dp))
            .clickable(interactionSource = interaction, indication = ripple(), onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left rounded square container with 24-dot circular progress ring
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = accents.savings.copy(alpha = 0.22f),
                modifier = Modifier.size(106.dp)
            ) {
                DottedProgressRing(
                    progress = ringProgress,
                    activeColor = accents.savings,
                    inactiveColor = accents.savings.copy(alpha = 0.26f),
                    dotCount = 24,
                    dotRadius = 3.2.dp,
                    ringInset = 14.dp,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = "$ringPercent%",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Center metric + pill badge + subtitle + multi-pill segmented bar
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RollingMetricText(
                        text = DateUtils.formatCurrency(uiState.todaySavedAmount, sym),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accents.savings
                    ) {
                        Text(
                            text = if (uiState.savingsStreakDays > 0) "${uiState.savingsStreakDays}d streak" else "saved today",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF062E22),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = "Daily goal $sym${savingsGoal.toInt()} • All-time ${DateUtils.formatCurrency(uiState.totalSavedAmount, sym)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(2.dp))

                SegmentedCapsuleProgressBar(
                    segments = activePillars,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            // Right rounded square chevron button
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Open savings details",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FastingBentoTile(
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
    val phase = FastingMetrics.phaseFor(activeFast, nowMillis)
    val shape = asymmetricBentoShape(
        leafCorner = BentoLeafCorner.TopEnd,
        outerRadius = 28.dp,
        leafRadius = 46.dp
    )

    Surface(
        modifier = modifier
            .height(172.dp)
            .bouncyPressScale(interaction)
            .clip(shape)
            .clickable(interactionSource = interaction, indication = ripple(), onClick = onCardClick)
            .testTag("today_fasting_card"),
        shape = shape,
        color = accents.fasting.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, accents.fasting.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Dark squircle icon badge (RippleFiles aesthetic)
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.78f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = accents.fasting,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Quick start/end capsule button
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onQuickToggle)
                        .testTag("today_fast_toggle_button")
                ) {
                    Text(
                        text = if (isActive) "End" else "Start ${activeFast?.protocol ?: preferredProtocol}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accents.fasting,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                    )
                }
            }

            Column {
                Text(
                    text = if (isActive) DateUtils.formatDurationHms(elapsed) else "Fasting",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = if (isActive) JetBrainsMonoFontFamily else MaterialTheme.typography.titleLarge.fontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (isActive) "${activeFast?.protocol} • ${phase.title}" else "${preferredProtocol} (${preferredHours}h) • ${phase.title}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SavingsBentoTile(
    uiState: PulseDayUiState,
    onCardClick: () -> Unit,
    onQuickSave: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalPulseDayAccents.current
    val interaction = remember { MutableInteractionSource() }
    val sym = uiState.settings.currencySymbol
    val goal = uiState.settings.dailySavingsGoal.coerceAtLeast(1.0)
    val shape = asymmetricBentoShape(
        leafCorner = BentoLeafCorner.TopStart,
        outerRadius = 28.dp,
        leafRadius = 46.dp
    )

    Surface(
        modifier = modifier
            .height(172.dp)
            .bouncyPressScale(interaction)
            .clip(shape)
            .clickable(interactionSource = interaction, indication = ripple(), onClick = onCardClick)
            .testTag("today_savings_card"),
        shape = shape,
        color = accents.savings.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, accents.savings.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.78f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Savings,
                        contentDescription = null,
                        tint = accents.savings,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onQuickSave(5.0) }
                            .testTag("today_quick_save_5")
                    ) {
                        Text(
                            text = "+${sym}5",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = accents.savings,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onQuickSave(10.0) }
                            .testTag("today_quick_save_10")
                    ) {
                        Text(
                            text = "+${sym}10",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = accents.savings,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Column {
                Text(
                    text = "Savings",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                RollingMetricText(
                    text = "${DateUtils.formatCurrency(uiState.todaySavedAmount, sym)} / $sym${goal.toInt()}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CompactBentoQuadTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    containerColor: Color,
    accentColor: Color,
    leafCorner: BentoLeafCorner,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = asymmetricBentoShape(
        leafCorner = leafCorner,
        outerRadius = 22.dp,
        leafRadius = 34.dp
    )

    Surface(
        modifier = modifier
            .height(114.dp)
            .bouncyPressScale(interaction)
            .clip(shape)
            .clickable(interactionSource = interaction, indication = ripple(), onClick = onClick),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.30f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(24.dp)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun WideHydrationBentoPill(
    waterMl: Int,
    goalMl: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalPulseDayAccents.current
    val interaction = remember { MutableInteractionSource() }
    val shape = asymmetricBentoShape(
        leafCorner = BentoLeafCorner.TopEnd,
        outerRadius = 24.dp,
        leafRadius = 36.dp
    )

    Surface(
        modifier = modifier
            .height(84.dp)
            .bouncyPressScale(interaction)
            .clip(shape)
            .clickable(interactionSource = interaction, indication = ripple(), onClick = onPlus),
        shape = shape,
        color = accents.hydration.copy(alpha = 0.20f),
        border = BorderStroke(1.dp, accents.hydration.copy(alpha = 0.32f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.78f))
                    .clickable(onClick = onMinus)
                    .testTag("water_minus_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (waterMl > 0) Icons.Rounded.Remove else Icons.Rounded.LocalDrink,
                    contentDescription = "Adjust hydration",
                    tint = accents.hydration,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Hydration",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                RollingMetricText(
                    text = "$waterMl / $goalMl ml",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun WideHabitsBentoPill(
    doneCount: Int,
    totalCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalPulseDayAccents.current
    val interaction = remember { MutableInteractionSource() }
    val shape = asymmetricBentoShape(
        leafCorner = BentoLeafCorner.TopStart,
        outerRadius = 24.dp,
        leafRadius = 36.dp
    )

    Surface(
        modifier = modifier
            .height(84.dp)
            .bouncyPressScale(interaction)
            .clip(shape)
            .clickable(interactionSource = interaction, indication = ripple(), onClick = onClick),
        shape = shape,
        color = accents.fasting.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, accents.fasting.copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.78f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (totalCount == 0) Icons.Rounded.Add else Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = accents.fasting,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Rituals",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = if (totalCount == 0) "Tap to add" else "$doneCount of $totalCount done",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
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
        targetValue = if (completedToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "habit_badge_bg"
    )
    val badgeScale by animateFloatAsState(
        targetValue = if (completedToday) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "habit_badge_scale"
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        border = BorderStroke(
            1.dp,
            if (completedToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .bouncyPressScale(interaction)
            .clip(RoundedCornerShape(22.dp))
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
                    .size(40.dp)
                    .graphicsLayer {
                        scaleX = badgeScale
                        scaleY = badgeScale
                    }
                    .clip(RoundedCornerShape(13.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (completedToday) Icons.Rounded.Check else habitIconForKey(habit.iconKey),
                    contentDescription = null,
                    tint = if (completedToday) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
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
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .bouncyPressScale(interaction)
            .clip(RoundedCornerShape(22.dp))
            .clickable(interactionSource = interaction, indication = ripple(), onClick = onToggle)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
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
                        modifier = Modifier.size(15.dp)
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
    val shape = asymmetricBentoShape(
        leafCorner = BentoLeafCorner.BottomEnd,
        outerRadius = 22.dp,
        leafRadius = 34.dp
    )
    Surface(
        modifier = modifier
            .width(176.dp)
            .bouncyPressScale(interaction)
            .clip(shape)
            .clickable(interactionSource = interaction, indication = ripple(), onClick = onClick),
        shape = shape,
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
