package com.vavy.util

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    const val DAY_IN_MILLIS = 24 * 60 * 60 * 1000L
    private val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())
    private val fullDateFormat = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
    private val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    private val dayFormat = SimpleDateFormat("d", Locale.getDefault())
    private val weekdayFormat = SimpleDateFormat("EEE", Locale.getDefault())

    fun getStartOfDay(timeMillis: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timeMillis
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    fun formatDate(timeMillis: Long): String = dateFormat.format(Date(timeMillis))

    fun formatFullDate(timeMillis: Long): String = fullDateFormat.format(Date(timeMillis))

    fun formatMonthYear(timeMillis: Long): String = monthYearFormat.format(Date(timeMillis))

    fun formatDay(timeMillis: Long): String = dayFormat.format(Date(timeMillis))

    fun formatWeekday(timeMillis: Long): String = weekdayFormat.format(Date(timeMillis))

    fun getDaysBetween(startDate: Long, endDate: Long): Int {
        return ((getStartOfDay(endDate) - getStartOfDay(startDate)) / DAY_IN_MILLIS).toInt()
    }

    fun addDays(date: Long, days: Int): Long {
        return date + (days * DAY_IN_MILLIS)
    }

    fun getStartOfMonth(timeMillis: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timeMillis
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        return getStartOfDay(calendar.timeInMillis)
    }

    fun getEndOfMonth(timeMillis: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timeMillis
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        return getStartOfDay(calendar.timeInMillis)
    }

    fun getDaysInMonth(timeMillis: Long): Int {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timeMillis
        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun getFirstDayOfWeekInMonth(timeMillis: Long): Int {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = getStartOfMonth(timeMillis)
        return calendar.get(Calendar.DAY_OF_WEEK)
    }

    fun isSameDay(date1: Long, date2: Long): Boolean {
        return getStartOfDay(date1) == getStartOfDay(date2)
    }

    fun isToday(timeMillis: Long): Boolean {
        return isSameDay(timeMillis, System.currentTimeMillis())
    }

    fun isFuture(timeMillis: Long): Boolean {
        return getStartOfDay(timeMillis) > getStartOfDay(System.currentTimeMillis())
    }
}
