package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        NoteEntity::class,
        CalendarEventEntity::class,
        SavingsEntryEntity::class,
        FastingSessionEntity::class,
        WeightEntryEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        DailyWaterEntity::class,
        UserSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PulseDayDatabase : RoomDatabase() {
    abstract fun pulseDayDao(): PulseDayDao

    companion object {
        @Volatile
        private var INSTANCE: PulseDayDatabase? = null

        fun getInstance(context: Context): PulseDayDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PulseDayDatabase::class.java,
                    "pulseday_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
