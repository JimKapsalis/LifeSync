package com.lifesync.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
    version = 2,
    exportSchema = false
)
abstract class PulseDayDatabase : RoomDatabase() {
    abstract fun pulseDayDao(): PulseDayDao

    companion object {
        @Volatile
        private var INSTANCE: PulseDayDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_settings ADD COLUMN remindersEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_settings ADD COLUMN reminderHour INTEGER NOT NULL DEFAULT 20")
                db.execSQL("ALTER TABLE user_settings ADD COLUMN fastingReminderEnabled INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): PulseDayDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PulseDayDatabase::class.java,
                    "lifesync_local.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
