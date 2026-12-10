package com.lifesync.app.ui

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lifesync.app.data.CalendarEventEntity
import com.lifesync.app.data.FastingSessionEntity
import com.lifesync.app.data.HabitEntity
import com.lifesync.app.data.HabitLogEntity
import com.lifesync.app.data.NoteEntity
import com.lifesync.app.data.PulseDayRepository
import com.lifesync.app.data.SavingsEntryEntity
import com.lifesync.app.data.UserSettingsEntity
import com.lifesync.app.data.WeightEntryEntity
import com.lifesync.app.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class FastingPhaseInfo(
    val title: String,
    val description: String,
    val rangeLabel: String
)

@Immutable
data class DailySavingsBar(
    val dateKey: String,
    val dayLabel: String,
    val amount: Double
)

@Immutable
data class HeatmapDayCell(
    val dateKey: String,
    val displayLabel: String,
    val level: Int, // 0..4 intensity (GitHub contribution style)
    val actionsCount: Int,
    val savedAmount: Double,
    val habitsDone: Int,
    val fasted: Boolean,
    val isToday: Boolean
)

@Immutable
data class PulseDayUiState(
    val todayKey: String = DateUtils.todayKey(),
    val notes: List<NoteEntity> = emptyList(),
    val events: List<CalendarEventEntity> = emptyList(),
    val todayEvents: List<CalendarEventEntity> = emptyList(),
    val savings: List<SavingsEntryEntity> = emptyList(),
    val todaySavedAmount: Double = 0.0,
    val totalSavedAmount: Double = 0.0,
    val savingsStreakDays: Int = 0,
    val last7DaysSavings: List<DailySavingsBar> = emptyList(),
    val heatmap90Days: List<HeatmapDayCell> = emptyList(),
    val heatmapActiveDaysCount: Int = 0,
    val fastingSessions: List<FastingSessionEntity> = emptyList(),
    val activeFast: FastingSessionEntity? = null,
    val weightEntries: List<WeightEntryEntity> = emptyList(),
    val latestWeight: WeightEntryEntity? = null,
    val weightChangeKg: Double? = null,
    val habits: List<HabitEntity> = emptyList(),
    val completedHabitIdsToday: Set<Long> = emptySet(),
    val habitStreaks: Map<Long, Int> = emptyMap(),
    val todayWaterMl: Int = 0,
    val settings: UserSettingsEntity = UserSettingsEntity()
) {
    fun habitStreak(habitId: Long): Int = habitStreaks[habitId] ?: 0
}

object FastingMetrics {
    fun elapsedMillis(activeFast: FastingSessionEntity?, nowMillis: Long): Long =
        activeFast?.let { (nowMillis - it.startTimeMillis).coerceAtLeast(0L) } ?: 0L

    fun targetMillis(activeFast: FastingSessionEntity?, fallbackHours: Int): Long =
        (activeFast?.targetHours ?: fallbackHours) * 3_600_000L

    fun progress(activeFast: FastingSessionEntity?, nowMillis: Long, fallbackHours: Int): Float {
        if (activeFast == null) return 0f
        val target = targetMillis(activeFast, fallbackHours)
        if (target <= 0L) return 0f
        return (elapsedMillis(activeFast, nowMillis).toFloat() / target.toFloat()).coerceIn(0f, 1f)
    }

    fun phaseFor(activeFast: FastingSessionEntity?, nowMillis: Long): FastingPhaseInfo {
        if (activeFast == null) {
            return FastingPhaseInfo(
                title = "Eating Window",
                description = "Nourish well and start your next fast when ready.",
                rangeLabel = "Ready"
            )
        }
        val hours = elapsedMillis(activeFast, nowMillis) / 3_600_000.0
        return when {
            hours < 4.0 -> FastingPhaseInfo(
                title = "Blood Sugar Settling",
                description = "Digestion is wrapping up and insulin begins to fall.",
                rangeLabel = "0–4h"
            )
            hours < 12.0 -> FastingPhaseInfo(
                title = "Glycogen Drawdown",
                description = "Your body taps stored glucose and transitions to fat fuel.",
                rangeLabel = "4–12h"
            )
            hours < 16.0 -> FastingPhaseInfo(
                title = "Fat-Burning Zone",
                description = "Fat oxidation ramps up and early ketones begin rising.",
                rangeLabel = "12–16h"
            )
            hours < 20.0 -> FastingPhaseInfo(
                title = "Metabolic Ketosis",
                description = "Clean ketone energy and cellular renewal accelerate.",
                rangeLabel = "16–20h"
            )
            else -> FastingPhaseInfo(
                title = "Deep Autophagy",
                description = "Peak cellular cleanup and deep metabolic resilience.",
                rangeLabel = "20h+"
            )
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PulseDayViewModel(
    private val repository: PulseDayRepository
) : ViewModel() {

    private val todayKeyFlow = MutableStateFlow(DateUtils.todayKey())

    init {
        // Low-frequency midnight rollover check (never triggers 1-Hz UI recompositions)
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                val latestDay = DateUtils.todayKey()
                if (todayKeyFlow.value != latestDay) {
                    todayKeyFlow.value = latestDay
                }
            }
        }
    }

    /**
     * Dedicated 1-second clock stream that ONLY ticks while a fast is active.
     * Observed exclusively inside the fasting timer cards to keep all other screens at 0 wasted recompositions.
     */
    val fastingNowMillis: StateFlow<Long> = repository.activeFast
        .map { it != null }
        .distinctUntilChanged()
        .flatMapLatest { isActive ->
            if (!isActive) {
                flowOf(System.currentTimeMillis())
            } else {
                flow {
                    while (true) {
                        emit(System.currentTimeMillis())
                        delay(1000L)
                    }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = System.currentTimeMillis()
        )

    private val coreDataFlow = combine(
        repository.notes,
        repository.events,
        repository.savings,
        repository.fastingSessions,
        repository.activeFast
    ) { notes, events, savings, fasts, activeFast ->
        CoreBundle(notes, events, savings, fasts, activeFast)
    }

    private val todayWaterFlow: Flow<Int> = todayKeyFlow.flatMapLatest { dayKey ->
        repository.observeWaterForDate(dayKey)
    }

    private val wellnessAndSettingsFlow = combine(
        repository.weightEntries,
        repository.habits,
        repository.allHabitLogs,
        todayWaterFlow,
        repository.settings
    ) { weights, habits, logs, water, settings ->
        WellnessBundle(weights, habits, logs, water, settings)
    }

    val uiState: StateFlow<PulseDayUiState> = combine(
        todayKeyFlow,
        coreDataFlow,
        wellnessAndSettingsFlow
    ) { today, core, wellness ->
        val todayEvents = core.events.filter { it.dateKey == today }
        val savingsByDate = core.savings.groupBy { it.dateKey }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
        val todaySaved = savingsByDate[today] ?: 0.0
        val totalSaved = core.savings.sumOf { it.amount }

        val savedDates = savingsByDate.filterValues { it > 0.0 }.keys
        var savingsStreak = 0
        var offset = if (savedDates.contains(today)) 0 else -1
        while (savedDates.contains(DateUtils.keyForOffsetDays(offset))) {
            savingsStreak++
            offset--
        }

        val last7Days = (-6..0).map { d ->
            val key = DateUtils.keyForOffsetDays(d)
            val short = DateUtils.formatShortDate(key).split(" ").lastOrNull() ?: key.takeLast(2)
            DailySavingsBar(
                dateKey = key,
                dayLabel = if (d == 0) "Today" else short,
                amount = savingsByDate[key] ?: 0.0
            )
        }

        val completedToday = wellness.habitLogs
            .asSequence()
            .filter { it.dateKey == today }
            .map { it.habitId }
            .toSet()

        val logsByHabit = wellness.habitLogs.groupBy { it.habitId }
        val habitStreaks = wellness.habits.associate { habit ->
            val dates = logsByHabit[habit.id]?.map { it.dateKey }?.toSet() ?: emptySet()
            var streak = 0
            var d = if (dates.contains(today)) 0 else -1
            while (dates.contains(DateUtils.keyForOffsetDays(d))) {
                streak++
                d--
            }
            habit.id to streak
        }

        val latestWeight = wellness.weightEntries.firstOrNull()
        val weightDelta = if (wellness.weightEntries.size >= 2) {
            wellness.weightEntries.first().weightKg - wellness.weightEntries.last().weightKg
        } else null

        // Pre-group activity by dateKey for the 91-day (13-week) GitHub-style Consistency Heatmap
        val habitsByDate = wellness.habitLogs.groupBy { it.dateKey }
            .mapValues { (_, list) -> list.size }
        val completedEventsByDate = core.events.filter { it.completed }
            .groupBy { it.dateKey }
            .mapValues { (_, list) -> list.size }
        val fastDates = core.fastingSessions.map { session ->
            DateUtils.formatTimestampToDateKey(session.startTimeMillis)
        }.toSet()
        val weightDates = wellness.weightEntries.map { it.dateKey }.toSet()
        val savingsGoal = wellness.settings.dailySavingsGoal.coerceAtLeast(1.0)

        val heatmapCells = (-90..0).map { d ->
            val key = DateUtils.keyForOffsetDays(d)
            val savedOnDay = savingsByDate[key] ?: 0.0
            val habitsDone = habitsByDate[key] ?: 0
            val eventsDone = completedEventsByDate[key] ?: 0
            val didFast = fastDates.contains(key)
            val loggedWeight = weightDates.contains(key)
            val waterMet = (d == 0 && wellness.todayWaterMl >= wellness.settings.dailyWaterGoalMl)

            var points = 0
            if (savedOnDay > 0.0) points += 1
            if (savedOnDay >= savingsGoal) points += 1
            points += habitsDone.coerceAtMost(2)
            if (didFast) points += 1
            if (eventsDone > 0) points += 1
            if (loggedWeight) points += 1
            if (waterMet) points += 1

            val actionsCount = (if (savedOnDay > 0.0) 1 else 0) +
                habitsDone +
                eventsDone +
                (if (didFast) 1 else 0) +
                (if (loggedWeight) 1 else 0)

            val level = when {
                points <= 0 -> 0
                points == 1 -> 1
                points == 2 -> 2
                points == 3 -> 3
                else -> 4
            }

            HeatmapDayCell(
                dateKey = key,
                displayLabel = DateUtils.formatShortDate(key),
                level = level,
                actionsCount = actionsCount,
                savedAmount = savedOnDay,
                habitsDone = habitsDone,
                fasted = didFast,
                isToday = d == 0
            )
        }
        val activeHeatmapDays = heatmapCells.count { it.level > 0 }

        PulseDayUiState(
            todayKey = today,
            notes = core.notes,
            events = core.events,
            todayEvents = todayEvents,
            savings = core.savings,
            todaySavedAmount = todaySaved,
            totalSavedAmount = totalSaved,
            savingsStreakDays = savingsStreak,
            last7DaysSavings = last7Days,
            heatmap90Days = heatmapCells,
            heatmapActiveDaysCount = activeHeatmapDays,
            fastingSessions = core.fastingSessions,
            activeFast = core.activeFast,
            weightEntries = wellness.weightEntries,
            latestWeight = latestWeight,
            weightChangeKg = weightDelta,
            habits = wellness.habits,
            completedHabitIdsToday = completedToday,
            habitStreaks = habitStreaks,
            todayWaterMl = wellness.todayWaterMl,
            settings = wellness.settings
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = PulseDayUiState()
        )

    // --- Notes ---
    fun saveNote(
        id: Long = 0L,
        title: String,
        content: String,
        tag: String,
        colorKey: String,
        pinned: Boolean = false
    ) {
        if (title.isBlank() && content.isBlank()) return
        viewModelScope.launch {
            repository.saveNote(
                NoteEntity(
                    id = id,
                    title = title.trim().ifBlank { "Untitled Note" },
                    content = content.trim(),
                    tag = tag,
                    colorKey = colorKey,
                    pinned = pinned
                )
            )
        }
    }

    fun deleteNote(id: Long) = viewModelScope.launch { repository.deleteNote(id) }

    fun toggleNotePin(note: NoteEntity) = viewModelScope.launch { repository.toggleNotePin(note) }

    // --- Calendar ---
    fun saveEvent(
        id: Long = 0L,
        title: String,
        description: String,
        dateKey: String,
        timeLabel: String,
        category: String,
        completed: Boolean = false
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.saveEvent(
                CalendarEventEntity(
                    id = id,
                    title = title.trim(),
                    description = description.trim(),
                    dateKey = dateKey,
                    timeLabel = timeLabel.trim().ifBlank { "All Day" },
                    category = category,
                    completed = completed
                )
            )
        }
    }

    fun deleteEvent(id: Long) = viewModelScope.launch { repository.deleteEvent(id) }

    fun toggleEventCompleted(event: CalendarEventEntity) =
        viewModelScope.launch { repository.toggleEventCompleted(event) }

    // --- Savings ---
    fun addSavings(
        amount: Double,
        note: String,
        category: String,
        dateKey: String = uiState.value.todayKey
    ) {
        if (amount <= 0.0) return
        viewModelScope.launch {
            repository.addSavings(
                SavingsEntryEntity(
                    dateKey = dateKey,
                    amount = amount,
                    note = note.trim().ifBlank { category },
                    category = category
                )
            )
        }
    }

    fun deleteSavings(id: Long) = viewModelScope.launch { repository.deleteSavings(id) }

    // --- Fasting ---
    fun startFast(protocol: String, targetHours: Int) {
        viewModelScope.launch {
            val active = uiState.value.activeFast
            if (active != null) {
                repository.endFast(active.id)
            }
            repository.startFast(protocol, targetHours)
            val current = uiState.value.settings
            if (current.preferredFastProtocol != protocol || current.preferredFastHours != targetHours) {
                repository.saveSettings(
                    current.copy(
                        preferredFastProtocol = protocol,
                        preferredFastHours = targetHours
                    )
                )
            }
        }
    }

    fun endActiveFast() {
        val active = uiState.value.activeFast ?: return
        viewModelScope.launch { repository.endFast(active.id) }
    }

    fun deleteFastSession(id: Long) = viewModelScope.launch { repository.deleteFast(id) }

    // --- Weight ---
    fun addWeightEntry(displayValue: Double, dateKey: String = uiState.value.todayKey, note: String = "") {
        if (displayValue <= 0.0) return
        val weightKg = DateUtils.displayToKg(displayValue, uiState.value.settings.useLbs)
        viewModelScope.launch {
            repository.addWeight(weightKg, dateKey, note)
        }
    }

    fun deleteWeightEntry(id: Long) = viewModelScope.launch { repository.deleteWeight(id) }

    // --- Habits & Water ---
    fun addHabit(name: String, iconKey: String) {
        if (name.isBlank()) return
        viewModelScope.launch { repository.addHabit(name, iconKey) }
    }

    fun deleteHabit(habitId: Long) = viewModelScope.launch { repository.deleteHabit(habitId) }

    fun toggleHabitToday(habitId: Long) {
        val today = uiState.value.todayKey
        viewModelScope.launch { repository.toggleHabitForDate(habitId, today) }
    }

    fun adjustWater(deltaMl: Int) {
        val today = uiState.value.todayKey
        val next = (uiState.value.todayWaterMl + deltaMl).coerceIn(0, 10000)
        viewModelScope.launch { repository.updateWater(today, next) }
    }

    // --- Settings ---
    fun updateSettings(
        dailySavingsGoal: Double,
        currencySymbol: String,
        goalWeightDisplay: Double,
        useLbs: Boolean,
        dailyWaterGoalMl: Int,
        remindersEnabled: Boolean = uiState.value.settings.remindersEnabled,
        reminderHour: Int = uiState.value.settings.reminderHour,
        fastingReminderEnabled: Boolean = uiState.value.settings.fastingReminderEnabled
    ) {
        val current = uiState.value.settings
        val goalWeightKg = DateUtils.displayToKg(goalWeightDisplay.coerceAtLeast(20.0), useLbs)
        viewModelScope.launch {
            repository.saveSettings(
                current.copy(
                    dailySavingsGoal = dailySavingsGoal.coerceAtLeast(1.0),
                    currencySymbol = currencySymbol.trim().ifBlank { "$" }.take(3),
                    goalWeightKg = goalWeightKg,
                    useLbs = useLbs,
                    dailyWaterGoalMl = dailyWaterGoalMl.coerceIn(500, 6000),
                    remindersEnabled = remindersEnabled,
                    reminderHour = reminderHour.coerceIn(0, 23),
                    fastingReminderEnabled = fastingReminderEnabled
                )
            )
        }
    }

    private data class CoreBundle(
        val notes: List<NoteEntity>,
        val events: List<CalendarEventEntity>,
        val savings: List<SavingsEntryEntity>,
        val fastingSessions: List<FastingSessionEntity>,
        val activeFast: FastingSessionEntity?
    )

    private data class WellnessBundle(
        val weightEntries: List<WeightEntryEntity>,
        val habits: List<HabitEntity>,
        val habitLogs: List<HabitLogEntity>,
        val todayWaterMl: Int,
        val settings: UserSettingsEntity
    )

    class Factory(private val repository: PulseDayRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PulseDayViewModel(repository) as T
        }
    }
}
