package com.checkin.app.data

import android.content.Context
import com.checkin.app.model.CheckinTask
import com.checkin.app.model.Frequency
import com.checkin.app.model.IconType
import com.checkin.app.model.LaunchStrategy
import com.checkin.app.model.RewardType
import com.checkin.app.model.TimeMode
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object TaskStore {

    private const val FILE_NAME = "tasks.json"

    fun load(ctx: Context): MutableList<CheckinTask> {
        val file = File(ctx.filesDir, FILE_NAME)
        if (!file.exists()) return mutableListOf()
        return try {
            parseArray(JSONArray(file.readText()))
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    fun save(ctx: Context, tasks: List<CheckinTask>) {
        File(ctx.filesDir, FILE_NAME).writeText(toJson(tasks).toString())
    }

    fun toJson(tasks: List<CheckinTask>): JSONArray {
        val root = JSONArray()
        for (task in tasks) root.put(toObject(task))
        return root
    }

    fun parseArray(root: JSONArray): MutableList<CheckinTask> {
        val result = mutableListOf<CheckinTask>()
        for (i in 0 until root.length()) {
            val obj = root.optJSONObject(i) ?: continue
            val name = obj.optString("name")
            if (name.isBlank()) continue
            result.add(fromObject(obj, name))
        }
        return result
    }

    private fun fromObject(obj: JSONObject, name: String): CheckinTask {
        // 兼容旧版本字段：group / customUrl / timeOfDay
        val frequency = enumOf(obj.optString("frequency"), Frequency.values(), Frequency.DAILY)
        val reward = enumOf(obj.optString("reward"), RewardType.values(), RewardType.CASH)
        val strategy = enumOf(obj.optString("strategy"), LaunchStrategy.values(), LaunchStrategy.DEEPLINK_FIRST)
        val iconType = enumOf(obj.optString("iconType"), IconType.values(), IconType.PRESET)
        val timeMode = enumOf(obj.optString("timeMode"), TimeMode.values(), TimeMode.FREE)
        val legacyGroup = obj.optString("group")
        val platform = obj.optString("platform").ifBlank {
            when (legacyGroup) {
                "ALIPAY" -> "支付宝"
                "TAOBAO" -> "淘宝"
                else -> ""
            }
        }
        val link = obj.optString("link").ifBlank { obj.optString("customUrl") }
        val legacyIconVal = when (legacyGroup) {
            "ALIPAY" -> "支付宝"
            "TAOBAO" -> "淘宝"
            else -> "淘宝"
        }
        return CheckinTask(
            id = obj.optLong("id", System.currentTimeMillis()),
            name = name,
            platform = platform,
            iconType = iconType,
            iconVal = obj.optString("iconVal").ifBlank { legacyIconVal },
            imagePath = obj.optString("imagePath"),
            reward = reward,
            frequency = frequency,
            weekdays = parseIntSet(obj.optJSONArray("weekdays").orEmpty(obj.optJSONArray("weekDay"))),
            monthDays = parseIntSet(obj.optJSONArray("monthDays")),
            timeMode = timeMode,
            timeOfDay = obj.optString("timeOfDay", "09:00").ifBlank { "09:00" },
            strategy = strategy,
            link = link,
            backupUrl = obj.optString("backupUrl").ifBlank { obj.optString("h5") },
            packageName = obj.optString("packageName").ifBlank { obj.optString("pkg") },
            note = obj.optString("note"),
            doneDates = parseStringSet(obj.optJSONArray("doneDates"))
        )
    }

    private fun toObject(task: CheckinTask): JSONObject = JSONObject().apply {
        put("id", task.id)
        put("name", task.name)
        put("platform", task.platform)
        put("iconType", task.iconType.name)
        put("iconVal", task.iconVal)
        put("imagePath", task.imagePath)
        put("reward", task.reward.name)
        put("frequency", task.frequency.name)
        put("weekdays", intSetToArray(task.weekdays))
        put("monthDays", intSetToArray(task.monthDays))
        put("timeMode", task.timeMode.name)
        put("timeOfDay", task.timeOfDay)
        put("strategy", task.strategy.name)
        put("link", task.link)
        put("backupUrl", task.backupUrl)
        put("packageName", task.packageName)
        put("note", task.note)
        put("doneDates", stringSetToArray(task.doneDates))
    }

    private fun JSONArray?.orEmpty(fallback: JSONArray?): JSONArray? = this ?: fallback

    private inline fun <reified T : Enum<T>> enumOf(value: String, values: Array<T>, fallback: T): T =
        values.firstOrNull { it.name == value } ?: fallback

    private fun parseIntSet(array: JSONArray?): Set<Int> {
        val result = mutableSetOf<Int>()
        if (array == null) return result
        for (i in 0 until array.length()) {
            val value = array.optInt(i, -1)
            if (value > 0) result.add(value)
        }
        return result
    }

    private fun parseStringSet(array: JSONArray?): MutableSet<String> {
        val result = mutableSetOf<String>()
        if (array == null) return result
        for (i in 0 until array.length()) {
            val value = array.optString(i)
            if (value.isNotBlank()) result.add(value)
        }
        return result
    }

    private fun intSetToArray(values: Set<Int>): JSONArray {
        val array = JSONArray()
        values.sorted().forEach { array.put(it) }
        return array
    }

    private fun stringSetToArray(values: Set<String>): JSONArray {
        val array = JSONArray()
        values.sorted().forEach { array.put(it) }
        return array
    }
}
