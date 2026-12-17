package com.checkin.app.model

import java.io.Serializable

enum class Frequency {
    DAILY, WEEKLY, MONTHLY
}

enum class GroupType {
    ALIPAY, TAOBAO, OTHER, CUSTOM
}

data class CheckinTask(
    val id: Long = System.currentTimeMillis(),
    val name: String,
    val note: String = "",
    val frequency: Frequency = Frequency.DAILY,
    val weekdays: Set<Int> = emptySet(),
    val monthDays: Set<Int> = emptySet(),
    val timeOfDay: String = "09:00",
    val group: GroupType = GroupType.OTHER,
    val customUrl: String = "",
    val imagePath: String = "",
    val doneDates: MutableSet<String> = mutableSetOf()
) : Serializable {

    fun isDoneToday(date: String): Boolean = doneDates.contains(date)

    companion object {
        private const val serialVersionUID: Long = 1L
    }
}
