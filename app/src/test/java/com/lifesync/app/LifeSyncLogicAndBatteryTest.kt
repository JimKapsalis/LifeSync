package com.lifesync.app

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.test.core.app.ApplicationProvider
import com.lifesync.app.data.CalendarEventEntity
import com.lifesync.app.data.PulseDayDatabase
import com.lifesync.app.data.PulseDayRepository
import com.lifesync.app.data.SavingsEntryEntity
import com.lifesync.app.notifications.ReminderReceiver
import com.lifesync.app.notifications.ReminderScheduler
import com.lifesync.app.ui.FastingMetrics
import com.lifesync.app.ui.PulseDayViewModel
import com.lifesync.app.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LifeSyncLogicAndBatteryTest {

    private lateinit var context: Context
    private lateinit var database: PulseDayDatabase
    private lateinit var repository: PulseDayRepository
    private var savingsWidgetRefreshCount = 0

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setUp() {
        Dispatchers.setMain(Dispatchers.Unconfined)
        context = ApplicationProvider.getApplicationContext()
        savingsWidgetRefreshCount = 0
        database = Room.inMemoryDatabaseBuilder(context, PulseDayDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = PulseDayRepository(
            dao = database.pulseDayDao(),
            onSavingsChanged = { savingsWidgetRefreshCount++ }
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @After
    fun tearDown() {
        database.close()
        Dispatchers.resetMain()
    }

    // --- DateUtils & FastingMetrics ---

    @Test
    fun `DateUtils formatting, conversions, and month grid are accurate`() {
        assertEquals("00:00:00", DateUtils.formatDurationHms(0L))
        assertEquals("00:00:00", DateUtils.formatDurationHms(-5000L))
        assertEquals("02:05:09", DateUtils.formatDurationHms((2 * 3600 + 5 * 60 + 9) * 1000L))

        assertEquals("45m", DateUtils.formatDurationCompact(45 * 60_000L))
        assertEquals("16h 30m", DateUtils.formatDurationCompact((16 * 60 + 30) * 60_000L))

        assertEquals("$25.50", DateUtils.formatCurrency(25.5, "$"))
        assertEquals("-$5.00", DateUtils.formatCurrency(-5.0, "$"))

        // kg <-> lb round-trip
        val lbs = DateUtils.kgToDisplay(70.0, useLbs = true)
        assertEquals(70.0, DateUtils.displayToKg(lbs, useLbs = true), 0.001)
        assertEquals("70.0 kg", DateUtils.formatWeight(70.0, useLbs = false))
        assertEquals("+2.5 kg", DateUtils.formatWeightDelta(2.5, useLbs = false))
        assertEquals("-1.2 kg", DateUtils.formatWeightDelta(-1.2, useLbs = false))

        // Month grid: Feb 2024 (leap year = 29 days) & Feb 2026 (28 days)
        val febLeap = DateUtils.buildMonthGrid(2024, 1)
        assertEquals(0, febLeap.size % 7)
        assertEquals(29, febLeap.filterNotNull().size)

        val febRegular = DateUtils.buildMonthGrid(2026, 1)
        assertEquals(0, febRegular.size % 7)
        assertEquals(28, febRegular.filterNotNull().size)

        // Year boundary shift
        assertEquals(2027 to 0, DateUtils.shiftMonth(2026, 11, 1))
        assertEquals(2025 to 11, DateUtils.shiftMonth(2026, 0, -1))

        assertEquals("Good morning", DateUtils.greetingForHour(7))
        assertEquals("Good afternoon", DateUtils.greetingForHour(14))
        assertEquals("Good evening", DateUtils.greetingForHour(19))
        assertEquals("Peaceful night", DateUtils.greetingForHour(23))
        assertTrue(
            DateUtils.greetingForHour() in setOf(
                "Good morning",
                "Good afternoon",
                "Good evening",
                "Peaceful night"
            )
        )
    }

    @Test
    fun `FastingMetrics computes all metabolic phases and clamped progress`() {
        val now = 1_000_000_000L
        assertEquals("Eating Window", FastingMetrics.phaseFor(null, now).title)
        assertEquals(0f, FastingMetrics.progress(null, now, 16), 0.0001f)

        fun sessionAgo(hoursAgo: Double) = com.lifesync.app.data.FastingSessionEntity(
            protocol = "16:8",
            targetHours = 16,
            startTimeMillis = now - (hoursAgo * 3_600_000.0).toLong()
        )

        assertEquals("Blood Sugar Settling", FastingMetrics.phaseFor(sessionAgo(2.0), now).title)
        assertEquals("Glycogen Drawdown", FastingMetrics.phaseFor(sessionAgo(8.0), now).title)
        assertEquals("Fat-Burning Zone", FastingMetrics.phaseFor(sessionAgo(14.0), now).title)
        assertEquals("Metabolic Ketosis", FastingMetrics.phaseFor(sessionAgo(18.0), now).title)
        assertEquals("Deep Autophagy", FastingMetrics.phaseFor(sessionAgo(22.0), now).title)

        assertEquals(0.5f, FastingMetrics.progress(sessionAgo(8.0), now, 16), 0.01f)
        assertEquals(1.0f, FastingMetrics.progress(sessionAgo(24.0), now, 16), 0.001f)
    }

    // --- Full Repository + ViewModel End-to-End Persistence ---

    @Test
    fun `ViewModel persists savings, habits, water, notes, events, weight, fasting, settings, and heatmap`() = runBlocking {
        val vm = PulseDayViewModel(repository)
        val collector = launch { vm.uiState.collect {} }

        val today = DateUtils.todayKey()
        val yesterday = DateUtils.keyForOffsetDays(-1)

        // 1. Savings + streak + widget callback
        vm.addSavings(amount = 15.0, note = "Skipped coffee", category = "Daily", dateKey = yesterday)
        vm.addSavings(amount = 25.0, note = "Packed lunch", category = "Daily", dateKey = today)
        vm.addSavings(amount = -10.0, note = "Invalid negative", category = "Daily", dateKey = today)

        // 2. Habits + toggle + streak
        vm.addHabit("Morning Walk", "walk")

        // 3. Water clamping
        vm.adjustWater(500)
        vm.adjustWater(250)

        // 4. Calendar Event
        vm.saveEvent(
            title = "Dentist Checkup",
            description = "Downtown clinic",
            dateKey = today,
            timeLabel = "10:00 AM",
            category = "Health"
        )

        // 5. Note
        vm.saveNote(
            title = "Weekly Reflection",
            content = "Consistent savings and fasting this week",
            tag = "Personal",
            colorKey = "sage",
            pinned = true
        )

        // 6. Weight
        vm.addWeightEntry(72.4, dateKey = yesterday, note = "Day 1")
        vm.addWeightEntry(71.8, dateKey = today, note = "Day 2")

        // 7. Fasting
        vm.startFast("16:8", 16)

        // 8. Settings with reminders
        vm.updateSettings(
            dailySavingsGoal = 30.0,
            currencySymbol = "€",
            goalWeightDisplay = 68.0,
            useLbs = false,
            dailyWaterGoalMl = 2500,
            remindersEnabled = true,
            reminderHour = 19,
            fastingReminderEnabled = true
        )

        val state = withTimeout(5000L) {
            vm.uiState.first {
                it.savings.size == 2 &&
                    it.habits.size == 1 &&
                    it.todayWaterMl == 750 &&
                    it.events.size == 1 &&
                    it.notes.size == 1 &&
                    it.weightEntries.size == 2 &&
                    it.activeFast != null &&
                    it.settings.currencySymbol == "€"
            }
        }

        assertEquals(25.0, state.todaySavedAmount, 0.001)
        assertEquals(40.0, state.totalSavedAmount, 0.001)
        assertEquals(2, state.savingsStreakDays)
        assertEquals(7, state.last7DaysSavings.size)
        assertEquals(91, state.heatmap90Days.size)
        assertTrue(state.heatmapActiveDaysCount >= 2)
        assertTrue("Widget refresh should trigger on savings & settings updates", savingsWidgetRefreshCount >= 3)

        assertEquals("Dentist Checkup", state.todayEvents.first().title)
        assertEquals("Weekly Reflection", state.notes.first().title)
        assertTrue(state.notes.first().pinned)
        assertEquals(71.8, state.latestWeight!!.weightKg, 0.01)
        assertEquals(-0.6, state.weightChangeKg!!, 0.01)
        assertEquals("16:8", state.activeFast!!.protocol)
        assertTrue(state.settings.remindersEnabled)
        assertEquals(19, state.settings.reminderHour)
        assertTrue(state.settings.fastingReminderEnabled)

        // Toggle habit today and verify completion + streak
        val habitId = state.habits.first().id
        vm.toggleHabitToday(habitId)
        val afterHabit = withTimeout(5000L) {
            vm.uiState.first { it.completedHabitIdsToday.contains(habitId) }
        }
        assertEquals(1, afterHabit.habitStreak(habitId))

        // End fast and verify activeFast becomes null and completed session recorded
        vm.endActiveFast()
        val afterEndFast = withTimeout(5000L) {
            vm.uiState.first { it.activeFast == null && it.fastingSessions.any { s -> s.endTimeMillis != null } }
        }
        assertNull(afterEndFast.activeFast)

        // Toggle event completed & note unpin
        vm.toggleEventCompleted(state.events.first())
        vm.toggleNotePin(state.notes.first())
        val afterToggles = withTimeout(5000L) {
            vm.uiState.first { it.events.first().completed && !it.notes.first().pinned }
        }
        assertTrue(afterToggles.events.first().completed)
        assertFalse(afterToggles.notes.first().pinned)

        // Clean deletes
        vm.deleteHabit(habitId)
        vm.deleteEvent(state.events.first().id)
        vm.deleteNote(state.notes.first().id)
        val afterDeletes = withTimeout(5000L) {
            vm.uiState.first { it.habits.isEmpty() && it.events.isEmpty() && it.notes.isEmpty() }
        }
        assertTrue(afterDeletes.habits.isEmpty())

        collector.cancel()
    }

    // --- Room Migration 1 -> 2 ---

    @Test
    fun `Room MIGRATION_1_2 preserves existing settings and adds reminder columns`() {
        val dbFile = context.getDatabasePath("migration_test.db")
        if (dbFile.exists()) dbFile.delete()

        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbFile.name)
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `user_settings` (
                            `id` INTEGER NOT NULL,
                            `dailySavingsGoal` REAL NOT NULL,
                            `currencySymbol` TEXT NOT NULL,
                            `goalWeightKg` REAL NOT NULL,
                            `useLbs` INTEGER NOT NULL,
                            `dailyWaterGoalMl` INTEGER NOT NULL,
                            `preferredFastProtocol` TEXT NOT NULL,
                            `preferredFastHours` INTEGER NOT NULL,
                            PRIMARY KEY(`id`)
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        "INSERT INTO user_settings VALUES (1, 50.0, '£', 65.0, 1, 3000, '18:6', 18)"
                    )
                }

                override fun onUpgrade(
                    db: androidx.sqlite.db.SupportSQLiteDatabase,
                    oldVersion: Int,
                    newVersion: Int
                ) = Unit
            })
            .build()

        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        val db = helper.writableDatabase
        PulseDayDatabase.MIGRATION_1_2.migrate(db)

        db.query("SELECT dailySavingsGoal, currencySymbol, remindersEnabled, reminderHour, fastingReminderEnabled FROM user_settings WHERE id = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(50.0, cursor.getDouble(0), 0.001)
            assertEquals("£", cursor.getString(1))
            assertEquals(0, cursor.getInt(2))
            assertEquals(20, cursor.getInt(3))
            assertEquals(0, cursor.getInt(4))
        }
        helper.close()
        dbFile.delete()
    }

    @Test
    fun `Room MIGRATION_2_3 preserves savings entries and creates savings_pots table`() {
        val dbFile = context.getDatabasePath("migration_2_3_test.db")
        if (dbFile.exists()) dbFile.delete()

        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbFile.name)
            .callback(object : SupportSQLiteOpenHelper.Callback(2) {
                override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `savings_entries` (
                            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            `dateKey` TEXT NOT NULL,
                            `amount` REAL NOT NULL,
                            `note` TEXT NOT NULL,
                            `category` TEXT NOT NULL,
                            `createdAt` INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        "INSERT INTO savings_entries (dateKey, amount, note, category, createdAt) VALUES ('2026-12-10', 18.5, 'Coffee saved', 'Dining', 1000)"
                    )
                }

                override fun onUpgrade(
                    db: androidx.sqlite.db.SupportSQLiteDatabase,
                    oldVersion: Int,
                    newVersion: Int
                ) = Unit
            })
            .build()

        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        val db = helper.writableDatabase
        PulseDayDatabase.MIGRATION_2_3.migrate(db)

        db.query("SELECT amount, note, potId FROM savings_entries").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(18.5, cursor.getDouble(0), 0.001)
            assertEquals("Coffee saved", cursor.getString(1))
            assertTrue(cursor.isNull(2))
        }

        db.execSQL(
            "INSERT INTO savings_pots (name, targetAmount, initialAmount, iconKey, createdAt) VALUES ('Emergency Fund', 1000.0, 150.0, 'emergency', 2000)"
        )
        db.query("SELECT name, targetAmount, initialAmount, iconKey FROM savings_pots").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Emergency Fund", cursor.getString(0))
            assertEquals(1000.0, cursor.getDouble(1), 0.001)
            assertEquals(150.0, cursor.getDouble(2), 0.001)
            assertEquals("emergency", cursor.getString(3))
        }

        helper.close()
        dbFile.delete()
    }

    @Test
    fun `Savings Pots track progress, roll back on entry delete, and preserve history when pot deleted`() = runBlocking {
        val vm = PulseDayViewModel(repository)
        val collector = launch { vm.uiState.collect {} }

        vm.createSavingsPot(name = "Emergency Fund", targetAmount = 200.0, initialAmount = 50.0, iconKey = "emergency")
        val withPot = withTimeout(5000L) {
            vm.uiState.first { it.savingsPots.size == 1 }
        }
        val potUi = withPot.savingsPots.first()
        assertEquals("Emergency Fund", potUi.pot.name)
        assertEquals(50.0, potUi.savedAmount, 0.001)
        assertEquals(0.25f, potUi.progress, 0.001f)
        assertEquals(150.0, potUi.remainingAmount, 0.001)

        // Contribute +25 and +10 directly to the pot
        vm.contributeToPot(potUi.pot, 25.0)
        vm.contributeToPot(potUi.pot, 10.0)
        val afterContrib = withTimeout(5000L) {
            vm.uiState.first { it.savings.size == 2 && it.savingsPots.first().savedAmount >= 84.9 }
        }
        assertEquals(85.0, afterContrib.savingsPots.first().savedAmount, 0.001)
        assertEquals(115.0, afterContrib.savingsPots.first().remainingAmount, 0.001)
        assertEquals(35.0, afterContrib.totalSavedAmount, 0.001)

        // Deleting one linked savings entry rolls back pot savedAmount accurately
        val entryToDelete = afterContrib.savings.first { it.amount == 10.0 }
        vm.deleteSavings(entryToDelete.id)
        val afterEntryDelete = withTimeout(5000L) {
            vm.uiState.first { it.savings.size == 1 }
        }
        assertEquals(75.0, afterEntryDelete.savingsPots.first().savedAmount, 0.001)

        // Deleting the pot unlinks entries cleanly without losing totalSavedAmount history
        vm.deleteSavingsPot(potUi.pot.id)
        val afterPotDelete = withTimeout(5000L) {
            vm.uiState.first { it.savingsPots.isEmpty() && it.savings.all { entry -> entry.potId == null } }
        }
        assertEquals(1, afterPotDelete.savings.size)
        assertNull(afterPotDelete.savings.first().potId)
        assertEquals(25.0, afterPotDelete.totalSavedAmount, 0.001)

        collector.cancel()
    }

    @Test
    fun `Weekly and Monthly ReviewSummary computes accurate 7-day vs 30-day metrics`() = runBlocking {
        val vm = PulseDayViewModel(repository)
        val collector = launch { vm.uiState.collect {} }

        val today = DateUtils.todayKey()
        val twoDaysAgo = DateUtils.keyForOffsetDays(-2)
        val fifteenDaysAgo = DateUtils.keyForOffsetDays(-15)

        // Savings: $30 within 7 days, +$40 at 15 days ago (only in 30-day review)
        vm.addSavings(20.0, "Today save", "Daily", dateKey = today)
        vm.addSavings(10.0, "Two days ago", "Daily", dateKey = twoDaysAgo)
        vm.addSavings(40.0, "Older save", "Bonus", dateKey = fifteenDaysAgo)

        // Weight: 72.0 fifteen days ago, 71.0 two days ago, 70.5 today
        vm.addWeightEntry(72.0, dateKey = fifteenDaysAgo)
        vm.addWeightEntry(71.0, dateKey = twoDaysAgo)
        vm.addWeightEntry(70.5, dateKey = today)

        // Habit done today
        vm.addHabit("Read 20m", "read")
        val withHabit = withTimeout(5000L) { vm.uiState.first { it.habits.size == 1 } }
        vm.toggleHabitToday(withHabit.habits.first().id)

        // Completed 16h fast anchored strictly inside today's calendar day (02:00 -> 18:00)
        val fastStart = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 2)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis
        val fastEnd = fastStart + 16 * 3_600_000L
        database.pulseDayDao().upsertFast(
            com.lifesync.app.data.FastingSessionEntity(
                protocol = "16:8",
                targetHours = 16,
                startTimeMillis = fastStart,
                endTimeMillis = fastEnd
            )
        )

        val state = withTimeout(5000L) {
            vm.uiState.first {
                it.savings.size == 3 &&
                    it.weightEntries.size == 3 &&
                    it.completedHabitIdsToday.size == 1 &&
                    it.fastingSessions.size == 1
            }
        }

        // Weekly (7d): $30 saved, 1 habit, 16h fasted, 2 active days, weight delta -0.5 kg
        assertEquals(30.0, state.weeklyReview.totalSaved, 0.001)
        assertEquals(1, state.weeklyReview.habitsCompleted)
        assertEquals(16.0, state.weeklyReview.fastingHours, 0.05)
        assertEquals(1, state.weeklyReview.completedFasts)
        assertEquals(2, state.weeklyReview.activeDays)
        assertEquals(-0.5, state.weeklyReview.weightDeltaKg!!, 0.01)

        // Monthly (30d): $70 saved, 1 habit, 16h fasted, 3 active days, weight delta -1.5 kg
        assertEquals(70.0, state.monthlyReview.totalSaved, 0.001)
        assertEquals(1, state.monthlyReview.habitsCompleted)
        assertEquals(16.0, state.monthlyReview.fastingHours, 0.05)
        assertEquals(3, state.monthlyReview.activeDays)
        assertEquals(-1.5, state.monthlyReview.weightDeltaKg!!, 0.01)

        collector.cancel()
    }

    // --- Battery Efficiency & Offline Privacy Tests ---

    @Test
    fun `fastingNowMillis does NOT tick when idle (zero background CPU drain)`() = runBlocking {
        val vm = PulseDayViewModel(repository)
        var emissions = 0
        val job = launch {
            vm.fastingNowMillis.collect { emissions++ }
        }
        // Wait 1.6 seconds with NO active fast: should never start a 1-Hz loop
        delay(1600L)
        job.cancel()
        assertTrue("Expected at most 2 initial emissions when not fasting, got $emissions", emissions <= 2)
    }

    @Test
    fun `fastingNowMillis ticks ONLY while fasting is active and stops when ended`() = runBlocking {
        val vm = PulseDayViewModel(repository)
        val uiCollector = launch { vm.uiState.collect {} }

        vm.startFast("16:8", 16)
        withTimeout(3000L) { vm.uiState.first { it.activeFast != null } }

        val timestamps = mutableListOf<Long>()
        val tickJob = launch {
            vm.fastingNowMillis.collect { timestamps.add(it) }
        }
        delay(2300L)
        val activeTicks = timestamps.size
        assertTrue("Expected active fasting ticks >= 2, got $activeTicks", activeTicks >= 2)

        vm.endActiveFast()
        withTimeout(3000L) { vm.uiState.first { it.activeFast == null } }
        delay(300L)
        val countAfterEnd = timestamps.size
        delay(1500L)
        val countLater = timestamps.size
        tickJob.cancel()
        uiCollector.cancel()

        assertEquals("Fasting ticker must stop emitting once fast ends", countAfterEnd, countLater)
    }

    @Test
    fun `Savings widget disables periodic background polling to save battery`() {
        val parser = context.resources.getXml(R.xml.savings_widget_info)
        var updatePeriodMillis: String? = null
        while (parser.eventType != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == org.xmlpull.v1.XmlPullParser.START_TAG &&
                parser.name == "appwidget-provider"
            ) {
                updatePeriodMillis = parser.getAttributeValue(
                    "http://schemas.android.com/apk/res/android",
                    "updatePeriodMillis"
                )
            }
            parser.next()
        }
        assertEquals("Widget should use reactive updates with updatePeriodMillis=0", "0", updatePeriodMillis)
    }

    @Test
    fun `ReminderScheduler uses Doze-friendly alarms, respects permissions, and cancels cleanly`() {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarm = shadowOf(alarmManager)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadowNm = shadowOf(nm)

        // Schedule daily reminder -> should schedule 1 alarm
        ReminderScheduler.scheduleDailyReminder(context, 20)
        assertEquals(1, shadowAlarm.scheduledAlarms.size)
        assertTrue(shadowAlarm.scheduledAlarms.first().triggerAtMs > System.currentTimeMillis() - 1000L)

        // Cancel daily reminder -> 0 alarms left
        ReminderScheduler.cancelDailyReminder(context)
        assertEquals(0, shadowAlarm.scheduledAlarms.size)

        // Fasting reminder in the past should be ignored (no wasted alarm)
        ReminderScheduler.scheduleFastingGoalReminder(context, System.currentTimeMillis() - 10_000L, "16:8")
        assertEquals(0, shadowAlarm.scheduledAlarms.size)

        // Fasting reminder in the future schedules cleanly & cancels cleanly
        ReminderScheduler.scheduleFastingGoalReminder(context, System.currentTimeMillis() + 3_600_000L, "16:8")
        assertEquals(1, shadowAlarm.scheduledAlarms.size)
        ReminderScheduler.cancelFastingGoalReminder(context)
        assertEquals(0, shadowAlarm.scheduledAlarms.size)

        // Without POST_NOTIFICATIONS permission, receiver must NOT post or reschedule ghost alarms
        shadowOf(context as Application).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val receiver = ReminderReceiver()
        receiver.onReceive(
            context,
            Intent(context, ReminderReceiver::class.java).apply {
                putExtra(ReminderScheduler.EXTRA_TYPE, ReminderScheduler.TYPE_DAILY)
                putExtra(ReminderScheduler.EXTRA_HOUR, 20)
            }
        )
        assertEquals(0, shadowNm.allNotifications.size)
        assertEquals(0, shadowAlarm.scheduledAlarms.size)

        // With POST_NOTIFICATIONS permission granted, daily & fasting reminders fire cleanly
        shadowOf(context as Application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        receiver.onReceive(
            context,
            Intent(context, ReminderReceiver::class.java).apply {
                putExtra(ReminderScheduler.EXTRA_TYPE, ReminderScheduler.TYPE_DAILY)
                putExtra(ReminderScheduler.EXTRA_HOUR, 20)
            }
        )
        assertEquals(1, shadowNm.allNotifications.size)
        assertEquals(1, shadowAlarm.scheduledAlarms.size)
        assertNotNull(nm.getNotificationChannel(ReminderScheduler.CHANNEL_ID))

        receiver.onReceive(
            context,
            Intent(context, ReminderReceiver::class.java).apply {
                putExtra(ReminderScheduler.EXTRA_TYPE, ReminderScheduler.TYPE_FASTING_DONE)
                putExtra(ReminderScheduler.EXTRA_PROTOCOL, "16:8")
            }
        )
        assertEquals(2, shadowNm.allNotifications.size)
    }

    @Test
    fun `App stays strictly offline with zero INTERNET permission and only POST_NOTIFICATIONS`() {
        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val requested = pkgInfo.requestedPermissions?.toSet() ?: emptySet()
        assertFalse("LifeSync must NEVER request INTERNET permission", requested.contains(Manifest.permission.INTERNET))
        assertFalse("LifeSync must NEVER request WAKE_LOCK permission", requested.contains(Manifest.permission.WAKE_LOCK))
        assertTrue(requested.contains(Manifest.permission.POST_NOTIFICATIONS))
    }
}
