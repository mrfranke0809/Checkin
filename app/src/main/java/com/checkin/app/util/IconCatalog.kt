package com.checkin.app.util

data class IconPreset(val name: String, val color: String, val text: String)

object IconCatalog {

    val PRESETS = listOf(
        IconPreset("淘宝", "#FF5000", "淘"),
        IconPreset("京东", "#E1251B", "京"),
        IconPreset("支付宝", "#1677FF", "支"),
        IconPreset("美团", "#FFC300", "美"),
        IconPreset("拼多多", "#E02E24", "拼"),
        IconPreset("一淘", "#FF6A00", "一"),
        IconPreset("微信", "#07C160", "微"),
        IconPreset("抖音", "#111111", "抖"),
        IconPreset("微博", "#E6162D", "微"),
        IconPreset("饿了么", "#0097FF", "饿"),
        IconPreset("B站", "#FB7299", "B"),
        IconPreset("中国移动", "#0088CC", "移")
    )

    val COLORS = listOf(
        "#F44336", "#FF5000", "#FF9800", "#FFC300", "#4CAF50", "#009688",
        "#00BCD4", "#1677FF", "#3F51B5", "#9C27B0", "#E91E63", "#607D8B"
    )

    val EMOJIS = listOf("🧧", "💰", "🌱", "⚡", "🎁", "🎫", "⭐", "🔥", "💧", "🛍️", "📦", "🍔")

    fun presetByName(name: String): IconPreset? = PRESETS.firstOrNull { it.name == name }
}
