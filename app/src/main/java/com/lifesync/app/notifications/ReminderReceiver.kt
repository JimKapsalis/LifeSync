package com.lifesync.app.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.lifesync.app.MainActivity
import com.lifesync.app.R
import java.util.Calendar

object ReminderScheduler {
    const val CHANNEL_ID = "lifesync_reminders"
    const val EXTRA_TYPE = "extra_reminder_type"
    const val EXTRA_PROTOCOL = "extra_fast_protocol"
    const val EXTRA_HOUR = "extra_reminder_hour"

    const val TYPE_DAILY = "daily"
    const val TYPE_FASTING_DONE = "fasting_done"

    private const val REQ_DAILY = 2101
    private const val REQ_FASTING = 2102
    private const val NOTIF_ID_DAILY = 3101
    private const val NOTIF_ID_FASTING = 3102
    private const val NOTIF_ID_TEST = 3103

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.reminders_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.reminders_channel_desc)
            }
            val nm = context.getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(channel)
        }
    }

    fun scheduleDailyReminder(context: Context, hourOfDay: Int) {
        val appContext = context.applicationContext
        ensureChannel(appContext)
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val clampedHour = hourOfDay.coerceIn(0, 23)
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, clampedHour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(appContext, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, TYPE_DAILY)
            putExtra(EXTRA_HOUR, clampedHour)
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            REQ_DAILY,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Use Doze-friendly inexact scheduling for daily check-in nudges to preserve battery
        alarmManager.set(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
    }

    fun cancelDailyReminder(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(appContext, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, TYPE_DAILY)
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            REQ_DAILY,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
    }

    fun scheduleFastingGoalReminder(context: Context, triggerAtMillis: Long, protocol: String) {
        val appContext = context.applicationContext
        if (triggerAtMillis <= System.currentTimeMillis()) return
        ensureChannel(appContext)
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val intent = Intent(appContext, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, TYPE_FASTING_DONE)
            putExtra(EXTRA_PROTOCOL, protocol)
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            REQ_FASTING,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
    }

    fun cancelFastingGoalReminder(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(appContext, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, TYPE_FASTING_DONE)
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            REQ_FASTING,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
    }

    fun sendTestReminder(context: Context) {
        showNotification(
            context = context,
            notificationId = NOTIF_ID_TEST,
            title = "LifeSync reminders are active",
            body = "You'll get gentle offline nudges for your habits, daily savings, and fasting goals.",
            targetTab = "today"
        )
    }

    internal fun showNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        targetTab: String
    ) {
        val appContext = context.applicationContext
        if (!hasNotificationPermission(appContext)) return
        ensureChannel(appContext)

        val openIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_TAB, targetTab)
        }
        val contentIntent = PendingIntent.getActivity(
            appContext,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_widget_savings)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(appContext).notify(notificationId, notification)
        }
    }

    internal fun dailyNotifId() = NOTIF_ID_DAILY
    internal fun fastingNotifId() = NOTIF_ID_FASTING
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.getStringExtra(ReminderScheduler.EXTRA_TYPE)) {
            ReminderScheduler.TYPE_DAILY -> {
                ReminderScheduler.showNotification(
                    context = context,
                    notificationId = ReminderScheduler.dailyNotifId(),
                    title = "Evening LifeSync check-in",
                    body = "Log today's savings win and check off your remaining daily habits to keep your streak alive.",
                    targetTab = "today"
                )
                if (ReminderScheduler.hasNotificationPermission(context)) {
                    val hour = intent.getIntExtra(ReminderScheduler.EXTRA_HOUR, 20)
                    ReminderScheduler.scheduleDailyReminder(context, hour)
                }
            }
            ReminderScheduler.TYPE_FASTING_DONE -> {
                val protocol = intent.getStringExtra(ReminderScheduler.EXTRA_PROTOCOL) ?: "fasting"
                ReminderScheduler.showNotification(
                    context = context,
                    notificationId = ReminderScheduler.fastingNotifId(),
                    title = "$protocol fasting goal reached!",
                    body = "Amazing discipline—your fasting window target is complete. Tap to open Wellness.",
                    targetTab = "wellness"
                )
            }
        }
    }
}
