package com.lifesync.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PulseDayDao {

    // --- Notes ---
    @Query("SELECT * FROM notes ORDER BY pinned DESC, updatedAt DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: NoteEntity): Long

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNote(id: Long)

    @Query("UPDATE notes SET pinned = :pinned, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateNotePinned(id: Long, pinned: Boolean, updatedAt: Long = System.currentTimeMillis())

    // --- Calendar Events ---
    @Query("SELECT * FROM calendar_events ORDER BY dateKey ASC, timeLabel ASC, id ASC")
    fun observeEvents(): Flow<List<CalendarEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEvent(event: CalendarEventEntity): Long

    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun deleteEvent(id: Long)

    @Query("UPDATE calendar_events SET completed = :completed WHERE id = :id")
    suspend fun updateEventCompleted(id: Long, completed: Boolean)

    // --- Savings ---
    @Query("SELECT * FROM savings_entries ORDER BY dateKey DESC, timestamp DESC")
    fun observeSavings(): Flow<List<SavingsEntryEntity>>

    @Query("SELECT * FROM savings_entries ORDER BY dateKey DESC, timestamp DESC")
    suspend fun getAllSavingsOnce(): List<SavingsEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavings(entry: SavingsEntryEntity): Long

    @Query("DELETE FROM savings_entries WHERE id = :id")
    suspend fun deleteSavings(id: Long)

    // --- Savings Pots ---
    @Query("SELECT * FROM savings_pots ORDER BY createdAt ASC")
    fun observeSavingsPots(): Flow<List<SavingsPotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavingsPot(pot: SavingsPotEntity): Long

    @Query("UPDATE savings_entries SET potId = NULL WHERE potId = :potId")
    suspend fun unlinkSavingsEntriesFromPot(potId: Long)

    @Query("DELETE FROM savings_pots WHERE id = :potId")
    suspend fun deleteSavingsPot(potId: Long)

    @Transaction
    suspend fun deleteSavingsPotSafely(potId: Long) {
        unlinkSavingsEntriesFromPot(potId)
        deleteSavingsPot(potId)
    }

    // --- Fasting ---
    @Query("SELECT * FROM fasting_sessions ORDER BY startTimeMillis DESC")
    fun observeFastingSessions(): Flow<List<FastingSessionEntity>>

    @Query("SELECT * FROM fasting_sessions WHERE endTimeMillis IS NULL ORDER BY startTimeMillis DESC LIMIT 1")
    fun observeActiveFast(): Flow<FastingSessionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFast(session: FastingSessionEntity): Long

    @Query("UPDATE fasting_sessions SET endTimeMillis = :endTimeMillis WHERE id = :id")
    suspend fun endFast(id: Long, endTimeMillis: Long)

    @Query("DELETE FROM fasting_sessions WHERE id = :id")
    suspend fun deleteFast(id: Long)

    // --- Weight ---
    @Query("SELECT * FROM weight_entries ORDER BY dateKey DESC, timestamp DESC")
    fun observeWeightEntries(): Flow<List<WeightEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeight(entry: WeightEntryEntity): Long

    @Query("DELETE FROM weight_entries WHERE id = :id")
    suspend fun deleteWeight(id: Long)

    // --- Habits & Water ---
    @Query("SELECT * FROM habits ORDER BY createdAt ASC")
    fun observeHabits(): Flow<List<HabitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabit(id: Long)

    @Query("SELECT * FROM habit_logs WHERE dateKey = :dateKey")
    fun observeHabitLogsForDate(dateKey: String): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs")
    fun observeAllHabitLogs(): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND dateKey = :dateKey LIMIT 1")
    suspend fun findHabitLog(habitId: Long, dateKey: String): HabitLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabitLog(log: HabitLogEntity)

    @Delete
    suspend fun deleteHabitLog(log: HabitLogEntity)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId")
    suspend fun deleteLogsForHabit(habitId: Long)

    @Query("SELECT * FROM daily_water WHERE dateKey = :dateKey")
    fun observeWaterForDate(dateKey: String): Flow<DailyWaterEntity?>

    @Query("SELECT * FROM daily_water WHERE dateKey = :dateKey")
    suspend fun getWaterOnce(dateKey: String): DailyWaterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWater(water: DailyWaterEntity)

    @Transaction
    suspend fun adjustWaterDelta(dateKey: String, deltaMl: Int) {
        val current = getWaterOnce(dateKey)?.amountMl ?: 0
        val next = (current + deltaMl).coerceIn(0, 10_000)
        upsertWater(DailyWaterEntity(dateKey = dateKey, amountMl = next))
    }

    // --- Settings ---
    @Query("SELECT * FROM user_settings WHERE id = 1")
    fun observeSettings(): Flow<UserSettingsEntity?>

    @Query("SELECT * FROM user_settings WHERE id = 1")
    suspend fun getSettingsOnce(): UserSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: UserSettingsEntity)
}
