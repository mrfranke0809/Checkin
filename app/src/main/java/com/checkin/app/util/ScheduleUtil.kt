package com.checkin.app.util

import com.checkin.app.model.CheckinTask
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object ScheduleUtil {

    private const val DAY_FORMAT = "yyyy-MM-dd"
    private const val MONTH_FORMAT = "yyyy-MM"

    fun today(): String = SimpleDateFormat(DAY_FORMAT, Locale.US).format(Date())

    fun thisMonth(): String = SimpleDateFormat(MONTH_FORMAT, Locale.US).format(Date())

    /** 1 = Monday, 2 = Tuesday, ..., 7 = Sunday. */
    fun dayOfWeek(): Int {
        val raw = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        return if (raw == Calendar.SUNDAY) 7 else raw - 1
    }

    fun dayOfMonth(): Int = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)

    fun shouldShowToday(task: CheckinTask): Boolean = when (task.frequency) {
        com.checkin.app.model.Frequency.DAILY -> true
        com.checkin.app.model.Frequency.WEEKLY -> task.weekdays.contains(dayOfWeek())
        com.checkin.app.model.Frequency.MONTHLY -> task.monthDays.contains(dayOfMonth())
    }

    fun isDoneThisMonth(task: CheckinTask): Boolean {
        val prefix = thisMonth()
        return task.doneDates.any { it.startsWith(prefix) }
    }

    fun markDone(task: CheckinTask) {
        task.doneDates.add(today())
    }
}
