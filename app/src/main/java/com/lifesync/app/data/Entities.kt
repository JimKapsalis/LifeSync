package com.lifesync.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val content: String,
    val tag: String = "Personal",
    val colorKey: String = "cream",
    val pinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String = "",
    val dateKey: String,
    val timeLabel: String = "All Day",
    val category: String = "Personal",
    val completed: Boolean = false
)

@Entity(tableName = "savings_entries")
data class SavingsEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dateKey: String,
    val amount: Double,
    val note: String = "",
    val category: String = "Daily",
    val timestamp: Long = System.currentTimeMillis(),
    val potId: Long? = null
)

@Entity(tableName = "savings_pots")
data class SavingsPotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val targetAmount: Double,
    val initialAmount: Double = 0.0,
    val iconKey: String = "savings",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "fasting_sessions")
data class FastingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val protocol: String = "16:8",
    val targetHours: Int = 16,
    val startTimeMillis: Long,
    val endTimeMillis: Long? = null,
    val note: String = ""
)

@Entity(tableName = "weight_entries")
data class WeightEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val weightKg: Double,
    val dateKey: String,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val iconKey: String = "check",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "habit_logs")
data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val habitId: Long,
    val dateKey: String
)

@Entity(tableName = "daily_water")
data class DailyWaterEntity(
    @PrimaryKey val dateKey: String,
    val amountMl: Int = 0
)

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val dailySavingsGoal: Double = 25.0,
    val currencySymbol: String = "$",
    val goalWeightKg: Double = 70.0,
    val useLbs: Boolean = false,
    val dailyWaterGoalMl: Int = 2500,
    val preferredFastProtocol: String = "16:8",
    val preferredFastHours: Int = 16,
    val remindersEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val fastingReminderEnabled: Boolean = false
)
