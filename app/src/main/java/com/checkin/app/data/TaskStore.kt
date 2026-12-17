package com.checkin.app.data

import android.content.Context
import com.checkin.app.model.CheckinTask
import com.checkin.app.model.Frequency
import com.checkin.app.model.GroupType
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object TaskStore {

    private const val FILE_NAME = "tasks.json"

    fun load(ctx: Context): MutableList<CheckinTask> {
        val file = File(ctx.filesDir, FILE_NAME)
        if (!file.exists()) return mutableListOf()

        return try {
            val root = JSONArray(file.readText())
            val result = mutableListOf<CheckinTask>()
            for (i in 0 until root.length()) {
                val obj = root.optJSONObject(i) ?: continue
                val name = obj.optString("name")
                if (name.isBlank()) continue

                val frequency = parseEnum(obj.optString("frequency"), Frequency.entries.toTypedArray()) { Frequency.DAILY }
                val group = parseEnum(obj.optString("group"), GroupType.entries.toTypedArray()) { GroupType.OTHER }

                result.add(
                    CheckinTask(
                        id = obj.optLong("id", System.currentTimeMillis()),
                        name = name,
                        note = obj.optString("note"),
                        frequency = frequency,
                        weekdays = parseIntSet(obj.optJSONArray("weekdays")),
                        monthDays = parseIntSet(obj.optJSONArray("monthDays")),
                        timeOfDay = obj.optString("timeOfDay", "09:00").ifBlank { "09:00" },
                        group = group,
                        customUrl = obj.optString("customUrl"),
                        imagePath = obj.optString("imagePath"),
                        doneDates = parseStringSet(obj.optJSONArray("doneDates"))
                    )
                )
            }
            result
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    fun save(ctx: Context, tasks: List<CheckinTask>) {
        val root = JSONArray()
        for (task in tasks) {
            val obj = JSONObject()
            obj.put("id", task.id)
            obj.put("name", task.name)
            obj.put("note", task.note)
            obj.put("frequency", task.frequency.name)
            obj.put("weekdays", intSetToArray(task.weekdays))
            obj.put("monthDays", intSetToArray(task.monthDays))
            obj.put("timeOfDay", task.timeOfDay)
            obj.put("group", task.group.name)
            obj.put("customUrl", task.customUrl)
            obj.put("imagePath", task.imagePath)
            obj.put("doneDates", stringSetToArray(task.doneDates))
            root.put(obj)
        }
        File(ctx.filesDir, FILE_NAME).writeText(root.toString())
    }

    private inline fun <reified T : Enum<T>> parseEnum(
        value: String,
        values: Array<T>,
        fallback: () -> T
    ): T = values.firstOrNull { it.name == value } ?: fallback()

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
