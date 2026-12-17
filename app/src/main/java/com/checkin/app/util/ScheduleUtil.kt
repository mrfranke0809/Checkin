package com.checkin.app.util

import com.checkin.app.model.CheckinTask
import com.checkin.app.model.Frequency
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
        Frequency.DAILY -> true
        Frequency.WEEKLY -> task.weekdays.contains(dayOfWeek())
        Frequency.MONTHLY -> task.monthDays.contains(dayOfMonth())
    }

    fun isDoneThisMonth(task: CheckinTask): Boolean {
        val prefix = thisMonth()
        return task.doneDates.any { it.startsWith(prefix) }
    }

    fun markDone(task: CheckinTask) {
        task.doneDates.add(today())
    }

    fun undoDone(task: CheckinTask) {
        task.doneDates.remove(today())
    }

    /** 今日日期文案：今日 12/18 */
    fun todayLabel(): String {
        val cal = Calendar.getInstance()
        return String.format(Locale.US, "%d/%d", cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
    }
}
