package com.lifesync.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lifesync.app.R
import com.lifesync.app.data.CalendarEventEntity
import com.lifesync.app.ui.PulseDayUiState
import com.lifesync.app.ui.components.ConsistencyHeatmapCard
import com.lifesync.app.ui.components.EmptyStateCard
import com.lifesync.app.ui.components.RollingMetricText
import com.lifesync.app.ui.components.StaggeredEntrance
import com.lifesync.app.ui.theme.LocalPulseDayAccents
import com.lifesync.app.util.DateUtils

@Composable
fun CalendarScreen(
    uiState: PulseDayUiState,
    bottomNavPadding: Dp,
    onSaveEvent: (id: Long, title: String, description: String, dateKey: String, timeLabel: String, category: String, completed: Boolean) -> Unit,
    onDeleteEvent: (Long) -> Unit,
    onToggleEvent: (CalendarEventEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalPulseDayAccents.current
    val initialYearMonth = remember { DateUtils.currentYearMonth() }
    var displayedYear by remember { mutableStateOf(initialYearMonth.first) }
    var displayedMonth by remember { mutableStateOf(initialYearMonth.second) }
    var selectedDateKey by remember { mutableStateOf(uiState.todayKey) }
    var editingEvent by remember { mutableStateOf<CalendarEventEntity?>(null) }
    var showEventDialog by remember { mutableStateOf(false) }

    val eventDates = remember(uiState.events) { uiState.events.map { it.dateKey }.toSet() }
    val savingsDates = remember(uiState.savings) { uiState.savings.map { it.dateKey }.toSet() }
    val selectedDayEvents = remember(uiState.events, selectedDateKey) {
        uiState.events.filter { it.dateKey == selectedDateKey }
    }
    val selectedDaySaved = remember(uiState.savings, selectedDateKey) {
        uiState.savings.filter { it.dateKey == selectedDateKey }.sumOf { it.amount }
    }

    if (showEventDialog) {
        EventEditorDialog(
            initial = editingEvent,
            defaultDateKey = selectedDateKey,
            onDismiss = {
                showEventDialog = false
                editingEvent = null
            },
            onSave = { id, title, desc, time, category, completed ->
                onSaveEvent(id, title, desc, selectedDateKey, time, category, completed)
                showEventDialog = false
                editingEvent = null
            }
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomNavPadding + 88.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Calendar",
                        style = MaterialTheme.typography.displayMedium
                    )
                    TextButton(
                        onClick = {
                            val (y, m) = DateUtils.currentYearMonth()
                            displayedYear = y
                            displayedMonth = m
                            selectedDateKey = uiState.todayKey
                        },
                        modifier = Modifier.testTag("calendar_jump_today")
                    ) {
                        Text("Today")
                    }
                }
            }

            // Month Card
            item {
                MonthCalendarCard(
                    year = displayedYear,
                    month = displayedMonth,
                    selectedDateKey = selectedDateKey,
                    todayKey = uiState.todayKey,
                    eventDates = eventDates,
                    savingsDates = savingsDates,
                    onPrevMonth = {
                        val (y, m) = DateUtils.shiftMonth(displayedYear, displayedMonth, -1)
                        displayedYear = y
                        displayedMonth = m
                    },
                    onNextMonth = {
                        val (y, m) = DateUtils.shiftMonth(displayedYear, displayedMonth, 1)
                        displayedYear = y
                        displayedMonth = m
                    },
                    onSelectDate = { selectedDateKey = it }
                )
            }

            // 90-Day Consistency Heatmap (tapping a square selects that day on the calendar)
            item {
                ConsistencyHeatmapCard(
                    cells = uiState.heatmap90Days,
                    activeDaysCount = uiState.heatmapActiveDaysCount,
                    currencySymbol = uiState.settings.currencySymbol,
                    onSelectDateKey = { dateKey ->
                        selectedDateKey = dateKey
                        val parts = dateKey.split("-")
                        val y = parts.getOrNull(0)?.toIntOrNull()
                        val m = parts.getOrNull(1)?.toIntOrNull()
                        if (y != null && m != null) {
                            displayedYear = y
                            displayedMonth = (m - 1).coerceIn(0, 11)
                        }
                    }
                )
            }

            // Selected Day Summary Banner
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        RollingMetricText(
                            text = DateUtils.formatDateKeyForHeader(selectedDateKey),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (selectedDaySaved > 0.0) {
                            Text(
                                text = "Saved ${DateUtils.formatCurrency(selectedDaySaved, uiState.settings.currencySymbol)} on this day",
                                style = MaterialTheme.typography.bodySmall,
                                color = accents.savings
                            )
                        }
                    }
                    Text(
                        text = "${selectedDayEvents.size} ${if (selectedDayEvents.size == 1) "event" else "events"}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (selectedDayEvents.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.AutoMirrored.Rounded.EventNote,
                        title = stringResource(R.string.empty_events_title),
                        subtitle = stringResource(R.string.empty_events_subtitle),
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        actionLabel = "Add Event",
                        onActionClick = {
                            editingEvent = null
                            showEventDialog = true
                        }
                    )
                }
            } else {
                items(selectedDayEvents, key = { "cal_ev_${it.id}" }) { event ->
                    CalendarEventCard(
                        event = event,
                        onToggle = { onToggleEvent(event) },
                        onEdit = {
                            editingEvent = event
                            showEventDialog = true
                        },
                        onDelete = { onDeleteEvent(event.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingEvent = null
                showEventDialog = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = bottomNavPadding + 16.dp)
                .testTag("calendar_add_event_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add calendar event")
        }
    }
}

@Composable
private fun MonthCalendarCard(
    year: Int,
    month: Int,
    selectedDateKey: String,
    todayKey: String,
    eventDates: Set<String>,
    savingsDates: Set<String>,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (String) -> Unit
) {
    val accents = LocalPulseDayAccents.current
    val grid = remember(year, month) { DateUtils.buildMonthGrid(year, month) }
    val dayNames = listOf("S", "M", "T", "W", "T", "F", "S")

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrevMonth, modifier = Modifier.testTag("calendar_prev_month")) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month")
                }
                Text(
                    text = DateUtils.formatMonthYear(year, month),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onNextMonth, modifier = Modifier.testTag("calendar_next_month")) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month")
                }
            }

            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                dayNames.forEach { d ->
                    Text(
                        text = d,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            AnimatedContent(
                targetState = year * 12 + month,
                transitionSpec = {
                    val dir = if (targetState > initialState) 1 else -1
                    (slideInHorizontally(tween(220)) { it / 5 * dir } + fadeIn(tween(180))) togetherWith
                        (slideOutHorizontally(tween(180)) { -it / 5 * dir } + fadeOut(tween(150)))
                },
                label = "calendar_month_grid"
            ) { monthOrdinal ->
                val y = monthOrdinal / 12
                val m = monthOrdinal % 12
                val monthGrid = remember(y, m) { DateUtils.buildMonthGrid(y, m) }
                Column {
                    monthGrid.chunked(7).forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            week.forEach { day ->
                                if (day == null) {
                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val key = DateUtils.dateKey(y, m, day)
                                    val isSelected = key == selectedDateKey
                                    val isToday = key == todayKey
                                    val hasEvent = eventDates.contains(key)
                                    val hasSaving = savingsDates.contains(key)

                                    val tileScale by animateFloatAsState(
                                        targetValue = if (isSelected) 1.06f else 1f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        ),
                                        label = "day_tile_scale"
                                    )

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .padding(2.dp)
                                            .graphicsLayer {
                                                scaleX = tileScale
                                                scaleY = tileScale
                                            }
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                when {
                                                    isSelected -> MaterialTheme.colorScheme.primary
                                                    isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .clickable { onSelectDate(key) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = day.toString(),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                color = when {
                                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                                    isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                modifier = Modifier.height(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (hasEvent) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                                else MaterialTheme.colorScheme.secondary
                                                            )
                                                    )
                                                }
                                                if (hasSaving) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f)
                                                                else accents.savings
                                                            )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarEventCard(
    event: CalendarEventEntity,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryColor = when (event.category) {
        "Health" -> LocalPulseDayAccents.current.fasting
        "Finance" -> LocalPulseDayAccents.current.savings
        "Work" -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onEdit)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        if (event.completed) categoryColor
                        else categoryColor.copy(alpha = 0.14f)
                    )
                    .clickable(onClick = onToggle),
                contentAlignment = Alignment.Center
            ) {
                if (event.completed) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Mark incomplete",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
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
                if (event.description.isNotBlank()) {
                    Text(
                        text = event.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = event.timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = categoryColor,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "• ${event.category}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete event",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EventEditorDialog(
    initial: CalendarEventEntity?,
    defaultDateKey: String,
    onDismiss: () -> Unit,
    onSave: (id: Long, title: String, desc: String, timeLabel: String, category: String, completed: Boolean) -> Unit
) {
    var title by remember(initial) { mutableStateOf(initial?.title ?: "") }
    var desc by remember(initial) { mutableStateOf(initial?.description ?: "") }
    var timeLabel by remember(initial) { mutableStateOf(initial?.timeLabel ?: "09:00 AM") }
    var category by remember(initial) { mutableStateOf(initial?.category ?: "Personal") }
    val categories = listOf("Personal", "Work", "Health", "Finance")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "New Event (${DateUtils.formatShortDate(defaultDateKey)})" else "Edit Event",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Event title") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("event_title_input")
                )
                OutlinedTextField(
                    value = timeLabel,
                    onValueChange = { timeLabel = it },
                    label = { Text("Time") },
                    placeholder = { Text("e.g., 10:30 AM or All Day") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("event_time_input")
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Details (optional)") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("event_desc_input")
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial?.id ?: 0L,
                        title,
                        desc,
                        timeLabel,
                        category,
                        initial?.completed ?: false
                    )
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("event_save_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
