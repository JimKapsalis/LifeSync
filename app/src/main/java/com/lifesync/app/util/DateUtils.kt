package com.lifesync.app.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object DateUtils {
    private val keyFormat get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val displayDayFormat get() = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
    private val shortDateFormat get() = SimpleDateFormat("MMM d", Locale.getDefault())
    private val monthYearFormat get() = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    private val timeFormat get() = SimpleDateFormat("h:mm a", Locale.getDefault())
    private val dateTimeFormat get() = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())

    fun todayKey(): String = keyFormat.format(Date())

    fun keyForOffsetDays(offsetDays: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        return keyFormat.format(cal.time)
    }

    fun formatDateKeyForHeader(dateKey: String): String {
        val parsed = parseDateKey(dateKey) ?: return dateKey
        return displayDayFormat.format(parsed)
    }

    fun formatShortDate(dateKey: String): String {
        val parsed = parseDateKey(dateKey) ?: return dateKey
        return shortDateFormat.format(parsed)
    }

    fun formatMonthYear(year: Int, monthZeroBased: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return monthYearFormat.format(cal.time)
    }

    fun formatTimestamp(millis: Long): String = dateTimeFormat.format(Date(millis))

    fun formatTimestampToDateKey(millis: Long): String = keyFormat.format(Date(millis))

    fun formatTime(millis: Long): String = timeFormat.format(Date(millis))

    fun dateKey(year: Int, monthZeroBased: Int, dayOfMonth: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
        }
        return keyFormat.format(cal.time)
    }

    fun parseDateKey(dateKey: String): Date? = runCatching { keyFormat.parse(dateKey) }.getOrNull()

    fun currentYearMonth(): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }

    fun shiftMonth(year: Int, monthZeroBased: Int, deltaMonths: Int): Pair<Int, Int> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, deltaMonths)
        }
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }

    /**
     * Returns a list of nullable day-of-month numbers padded with leading nulls so Sunday = index 0.
     */
    fun buildMonthGrid(year: Int, monthZeroBased: Int): List<Int?> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY // 0..6
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val cells = mutableListOf<Int?>()
        repeat(firstDayOfWeek) { cells.add(null) }
        for (day in 1..daysInMonth) cells.add(day)
        while (cells.size % 7 != 0) cells.add(null)
        return cells
    }

    fun hourOfDay(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    fun greetingForHour(hour: Int): String = when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..20 -> "Good evening"
        else -> "Peaceful night"
    }

    fun greetingForHour(): String = greetingForHour(hourOfDay())

    fun formatDurationHms(millis: Long): String {
        val totalSeconds = (millis.coerceAtLeast(0L) / 1000L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun formatDurationCompact(millis: Long): String {
        val totalMinutes = (millis.coerceAtLeast(0L) / 60000L)
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
    }

    fun formatCurrency(amount: Double, symbol: String): String {
        val sign = if (amount < 0) "-" else ""
        return "$sign$symbol${String.format(Locale.US, "%.2f", abs(amount))}"
    }

    fun kgToDisplay(kg: Double, useLbs: Boolean): Double =
        if (useLbs) kg * 2.20462262 else kg

    fun displayToKg(value: Double, useLbs: Boolean): Double =
        if (useLbs) value / 2.20462262 else value

    fun formatWeight(kg: Double, useLbs: Boolean): String {
        val unit = if (useLbs) "lb" else "kg"
        return String.format(Locale.US, "%.1f %s", kgToDisplay(kg, useLbs), unit)
    }

    fun formatWeightDelta(deltaKg: Double, useLbs: Boolean): String {
        val converted = kgToDisplay(deltaKg, useLbs)
        val unit = if (useLbs) "lb" else "kg"
        val prefix = if (converted > 0.04) "+" else ""
        return String.format(Locale.US, "%s%.1f %s", prefix, converted, unit)
    }
}
