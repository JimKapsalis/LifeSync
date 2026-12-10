package com.lifesync.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.lifesync.app.MainActivity
import com.lifesync.app.R
import com.lifesync.app.data.PulseDayDatabase
import com.lifesync.app.data.SavingsEntryEntity
import com.lifesync.app.data.UserSettingsEntity
import com.lifesync.app.util.DateUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class SavingsWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        if (appWidgetIds.isEmpty()) return
        val pendingResult = goAsync()
        widgetScope.launch {
            try {
                updateWidgetInstances(context.applicationContext, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_QUICK_ADD_SAVINGS) {
            val amount = intent.getDoubleExtra(EXTRA_AMOUNT, 0.0)
            if (amount <= 0.0) return
            val pendingResult = goAsync()
            widgetScope.launch {
                try {
                    val appContext = context.applicationContext
                    val dao = PulseDayDatabase.getInstance(appContext).pulseDayDao()
                    dao.insertSavings(
                        SavingsEntryEntity(
                            dateKey = DateUtils.todayKey(),
                            amount = amount,
                            note = "Widget quick save",
                            category = "Daily"
                        )
                    )
                    val manager = AppWidgetManager.getInstance(appContext)
                    val ids = manager.getAppWidgetIds(
                        ComponentName(appContext, SavingsWidgetProvider::class.java)
                    )
                    if (ids.isNotEmpty()) {
                        updateWidgetInstances(appContext, manager, ids)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        const val ACTION_QUICK_ADD_SAVINGS = "com.lifesync.app.widget.ACTION_QUICK_ADD_SAVINGS"
        const val EXTRA_AMOUNT = "extra_savings_amount"
        private const val REQUEST_CODE_OPEN = 1001
        private const val REQUEST_CODE_ADD_5 = 1005
        private const val REQUEST_CODE_ADD_10 = 1010

        private val widgetScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        /**
         * Refreshes all pinned PulseDay Daily Savings widgets immediately from Room.
         */
        fun refreshAll(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(
                ComponentName(appContext, SavingsWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            widgetScope.launch {
                updateWidgetInstances(appContext, manager, ids)
            }
        }

        /**
         * Requests the launcher to pin the Daily Savings widget directly to the home screen (API 26+).
         * Returns true if the system pin dialog was launched, false if unsupported by the launcher.
         */
        fun requestPinWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val appWidgetManager = AppWidgetManager.getInstance(context)
            if (!appWidgetManager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, SavingsWidgetProvider::class.java)
            return appWidgetManager.requestPinAppWidget(provider, null, null)
        }

        private suspend fun updateWidgetInstances(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val dao = PulseDayDatabase.getInstance(context).pulseDayDao()
            val allSavings = dao.getAllSavingsOnce()
            val settings = dao.getSettingsOnce() ?: UserSettingsEntity()

            val todayKey = DateUtils.todayKey()
            val savingsByDate = allSavings.groupBy { it.dateKey }
                .mapValues { (_, list) -> list.sumOf { it.amount } }
            val todaySaved = savingsByDate[todayKey] ?: 0.0
            val totalSaved = allSavings.sumOf { it.amount }

            val savedDates = savingsByDate.filterValues { it > 0.0 }.keys
            var streak = 0
            var offset = if (savedDates.contains(todayKey)) 0 else -1
            while (savedDates.contains(DateUtils.keyForOffsetDays(offset))) {
                streak++
                offset--
            }

            val goal = settings.dailySavingsGoal.coerceAtLeast(1.0)
            val sym = settings.currencySymbol.ifBlank { "$" }
            val percent = ((todaySaved / goal) * 100.0).roundToInt().coerceIn(0, 100)

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_OPEN_TAB, "savings")
            }
            val openPendingIntent = PendingIntent.getActivity(
                context,
                REQUEST_CODE_OPEN,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val add5Intent = Intent(context, SavingsWidgetProvider::class.java).apply {
                action = ACTION_QUICK_ADD_SAVINGS
                putExtra(EXTRA_AMOUNT, 5.0)
            }
            val add5PendingIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_ADD_5,
                add5Intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val add10Intent = Intent(context, SavingsWidgetProvider::class.java).apply {
                action = ACTION_QUICK_ADD_SAVINGS
                putExtra(EXTRA_AMOUNT, 10.0)
            }
            val add10PendingIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_ADD_10,
                add10Intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = RemoteViews(context.packageName, R.layout.widget_savings).apply {
                setTextViewText(R.id.widget_today_amount, DateUtils.formatCurrency(todaySaved, sym))
                setTextViewText(
                    R.id.widget_goal_subtitle,
                    "$percent% of $sym${goal.toInt()} goal"
                )
                setTextViewText(R.id.widget_total_amount, DateUtils.formatCurrency(totalSaved, sym))
                setTextViewText(R.id.widget_streak_badge, "${streak}d streak")
                setProgressBar(R.id.widget_progress_bar, 100, percent, false)
                setTextViewText(R.id.widget_btn_add_5, "+${sym}5")
                setTextViewText(R.id.widget_btn_add_10, "+${sym}10")

                setOnClickPendingIntent(R.id.widget_root, openPendingIntent)
                setOnClickPendingIntent(R.id.widget_btn_open, openPendingIntent)
                setOnClickPendingIntent(R.id.widget_btn_add_5, add5PendingIntent)
                setOnClickPendingIntent(R.id.widget_btn_add_10, add10PendingIntent)
            }

            appWidgetIds.forEach { appWidgetId ->
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
    }
}
