package com.checkin.app.ui

import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import android.widget.TextView
import com.checkin.app.model.CheckinTask
import com.checkin.app.model.IconType
import com.checkin.app.util.IconCatalog

/** 把任务的图标渲染到一个 TextView 上（背景色/文字/图片）。 */
object IconRender {

    fun apply(view: TextView, task: CheckinTask) {
        val ctx = view.context
        when (task.iconType) {
            IconType.PRESET -> {
                val preset = IconCatalog.presetByName(task.iconVal)
                val color = parseColor(preset?.color, "#607D8B")
                view.background = rounded(color)
                view.text = preset?.text ?: "签"
                view.setTextColor(Color.WHITE)
            }
            IconType.COLOR -> {
                view.background = rounded(parseColor(task.iconVal, "#607D8B"))
                view.text = (task.platform.ifBlank { task.name }).take(1)
                view.setTextColor(Color.WHITE)
            }
            IconType.EMOJI -> {
                view.background = rounded(Color.parseColor("#f1f3f6"))
                view.text = task.iconVal.ifBlank { "⭐" }
                view.setTextColor(Color.parseColor("#374151"))
            }
            IconType.IMAGE -> {
                val bmp = try {
                    if (task.imagePath.isNotBlank()) BitmapFactory.decodeFile(task.imagePath) else null
                } catch (e: Exception) { null }
                if (bmp != null) {
                    view.background = BitmapDrawable(ctx.resources, bmp)
                    view.text = ""
                } else {
                    view.background = rounded(Color.parseColor("#607D8B"))
                    view.text = (task.platform.ifBlank { task.name }).take(1)
                    view.setTextColor(Color.WHITE)
                }
            }
        }
    }

    fun rounded(color: Int): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        setColor(color)
        cornerRadius = 24f
    }

    fun parseColor(hex: String?, fallback: String): Int = try {
        Color.parseColor(if (hex.isNullOrBlank()) fallback else hex)
    } catch (e: Exception) {
        Color.parseColor(fallback)
    }
}
