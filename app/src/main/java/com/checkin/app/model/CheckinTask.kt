package com.checkin.app.model

import java.io.Serializable

enum class Frequency {
    DAILY, WEEKLY, MONTHLY;

    val label: String
        get() = when (this) {
            DAILY -> "每天"
            WEEKLY -> "每周"
            MONTHLY -> "每月"
        }
}

enum class RewardType {
    CASH, POINTS, COUPON, ENERGY, JINGDOU, FERTILIZER, OTHER;

    companion object {
        val LABELS = mapOf(
            CASH to "现金", POINTS to "积分", COUPON to "优惠券", ENERGY to "能量",
            JINGDOU to "京豆", FERTILIZER to "肥料", OTHER to "其他"
        )
    }

    val label: String get() = LABELS.getValue(this)
}

enum class LaunchStrategy { DEEPLINK_FIRST, PACKAGE_FIRST, CLIPBOARD_FIRST }

enum class IconType { PRESET, COLOR, EMOJI, IMAGE }

enum class TimeMode { FREE, FIX }

data class CheckinTask(
    val id: Long = System.currentTimeMillis(),
    val name: String = "",
    val platform: String = "",
    val iconType: IconType = IconType.PRESET,
    val iconVal: String = "淘宝",
    val imagePath: String = "",
    val reward: RewardType = RewardType.CASH,
    val frequency: Frequency = Frequency.DAILY,
    val weekdays: Set<Int> = emptySet(),
    val monthDays: Set<Int> = emptySet(),
    val timeMode: TimeMode = TimeMode.FREE,
    val timeOfDay: String = "09:00",
    val strategy: LaunchStrategy = LaunchStrategy.DEEPLINK_FIRST,
    val link: String = "",
    val backupUrl: String = "",
    val packageName: String = "",
    val note: String = "",
    val doneDates: MutableSet<String> = mutableSetOf()
) : Serializable {

    fun isDoneToday(date: String): Boolean = doneDates.contains(date)

    val scheduleLabel: String
        get() {
            val base = when (frequency) {
                Frequency.DAILY -> "每天"
                Frequency.WEEKLY -> if (weekdays.isEmpty()) "每周" else
                    "每周" + weekdays.sorted().joinToString("、") { WEEK_LABELS[it] ?: "" }
                Frequency.MONTHLY -> if (monthDays.isEmpty()) "每月" else
                    "每月" + monthDays.sorted().joinToString("、") + "号"
            }
            return if (timeMode == TimeMode.FIX && timeOfDay.isNotBlank()) "$base $timeOfDay" else base
        }

    companion object {
        private const val serialVersionUID: Long = 1L
        val WEEK_LABELS = mapOf(1 to "一", 2 to "二", 3 to "三", 4 to "四", 5 to "五", 6 to "六", 7 to "日")
    }
}
