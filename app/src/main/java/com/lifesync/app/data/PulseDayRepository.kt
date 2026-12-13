package com.lifesync.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PulseDayRepository(
    private val dao: PulseDayDao,
    private val onSavingsChanged: (() -> Unit)? = null
) {

    val notes: Flow<List<NoteEntity>> = dao.observeNotes()
    val events: Flow<List<CalendarEventEntity>> = dao.observeEvents()
    val savings: Flow<List<SavingsEntryEntity>> = dao.observeSavings()
    val savingsPots: Flow<List<SavingsPotEntity>> = dao.observeSavingsPots()
    val fastingSessions: Flow<List<FastingSessionEntity>> = dao.observeFastingSessions()
    val activeFast: Flow<FastingSessionEntity?> = dao.observeActiveFast()
    val weightEntries: Flow<List<WeightEntryEntity>> = dao.observeWeightEntries()
    val habits: Flow<List<HabitEntity>> = dao.observeHabits()
    val allHabitLogs: Flow<List<HabitLogEntity>> = dao.observeAllHabitLogs()
    val settings: Flow<UserSettingsEntity> = dao.observeSettings().map { it ?: UserSettingsEntity() }

    fun observeWaterForDate(dateKey: String): Flow<Int> =
        dao.observeWaterForDate(dateKey).map { it?.amountMl ?: 0 }

    // Notes
    suspend fun saveNote(note: NoteEntity) {
        dao.upsertNote(note.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteNote(id: Long) = dao.deleteNote(id)

    suspend fun toggleNotePin(note: NoteEntity) {
        dao.updateNotePinned(note.id, !note.pinned)
    }

    // Calendar
    suspend fun saveEvent(event: CalendarEventEntity) {
        dao.upsertEvent(event)
    }

    suspend fun deleteEvent(id: Long) = dao.deleteEvent(id)

    suspend fun toggleEventCompleted(event: CalendarEventEntity) {
        dao.updateEventCompleted(event.id, !event.completed)
    }

    // Savings
    suspend fun addSavings(entry: SavingsEntryEntity) {
        dao.insertSavings(entry)
        onSavingsChanged?.invoke()
    }

    suspend fun deleteSavings(id: Long) {
        dao.deleteSavings(id)
        onSavingsChanged?.invoke()
    }

    // Savings Pots
    suspend fun saveSavingsPot(pot: SavingsPotEntity) {
        dao.upsertSavingsPot(pot)
    }

    suspend fun deleteSavingsPot(potId: Long) {
        dao.deleteSavingsPotSafely(potId)
    }

    // Fasting
    suspend fun startFast(protocol: String, targetHours: Int, startTimeMillis: Long = System.currentTimeMillis()) {
        dao.upsertFast(
            FastingSessionEntity(
                protocol = protocol,
                targetHours = targetHours,
                startTimeMillis = startTimeMillis,
                endTimeMillis = null
            )
        )
    }

    suspend fun endFast(sessionId: Long, endTimeMillis: Long = System.currentTimeMillis()) {
        dao.endFast(sessionId, endTimeMillis)
    }

    suspend fun deleteFast(sessionId: Long) = dao.deleteFast(sessionId)

    // Weight
    suspend fun addWeight(weightKg: Double, dateKey: String, note: String) {
        dao.insertWeight(
            WeightEntryEntity(
                weightKg = weightKg,
                dateKey = dateKey,
                note = note.trim()
            )
        )
    }

    suspend fun deleteWeight(id: Long) = dao.deleteWeight(id)

    // Habits
    suspend fun addHabit(name: String, iconKey: String) {
        dao.insertHabit(HabitEntity(name = name.trim(), iconKey = iconKey))
    }

    suspend fun deleteHabit(habitId: Long) {
        dao.deleteLogsForHabit(habitId)
        dao.deleteHabit(habitId)
    }

    suspend fun toggleHabitForDate(habitId: Long, dateKey: String) {
        val existing = dao.findHabitLog(habitId, dateKey)
        if (existing != null) {
            dao.deleteHabitLog(existing)
        } else {
            dao.insertHabitLog(HabitLogEntity(habitId = habitId, dateKey = dateKey))
        }
    }

    // Water
    suspend fun updateWater(dateKey: String, newAmountMl: Int) {
        dao.upsertWater(DailyWaterEntity(dateKey = dateKey, amountMl = newAmountMl.coerceAtLeast(0)))
    }

    suspend fun adjustWaterDelta(dateKey: String, deltaMl: Int) {
        dao.adjustWaterDelta(dateKey, deltaMl)
    }

    // Settings
    suspend fun saveSettings(settings: UserSettingsEntity) {
        dao.upsertSettings(settings.copy(id = 1))
        onSavingsChanged?.invoke()
    }
}
