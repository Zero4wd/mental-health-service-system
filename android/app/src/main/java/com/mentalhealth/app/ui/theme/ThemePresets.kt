package com.mentalhealth.app.ui.theme

/**
 * 预设主题风格（与 Web 端 utils/theme-presets.js 完全一致）
 *
 * 每套风格只声明「种子色」，其余色阶由 ColorMath 派生，
 * 因此新增风格或用户自定义主色时，整套配色仍然协调。
 */
object ThemePresets {

    data class Preset(
        val id: String,
        val name: String,
        val desc: String,
        val brand: String,
        val accent: String,
        val bg: String,
        val aside: String,
        val asideAccent: String,
        val success: String,
        val warning: String,
        val danger: String,
        val info: String
    )

    /** 全部预设风格 */
    val all: List<Preset> = listOf(
        Preset(
            id = "teal", name = "松石绿", desc = "极简留白 · 沉稳专业",
            brand = "#2f7a6c", accent = "#e29a6b", bg = "#f8f7f4",
            aside = "#1c443b", asideAccent = "#9fe0d0",
            success = "#3f8f63", warning = "#d8942f", danger = "#d05a4e", info = "#5b7fa6"
        ),
        Preset(
            id = "dawn", name = "晨曦橙", desc = "明亮暖调 · 亲和力强",
            brand = "#e8612c", accent = "#f5b642", bg = "#fbf8f5",
            aside = "#2f2c5c", asideAccent = "#ffc24d",
            success = "#35a06b", warning = "#e89421", danger = "#e04f45", info = "#3f83c9"
        ),
        Preset(
            id = "indigo", name = "靛蓝静谧", desc = "理性克制 · 数据洞察",
            brand = "#3f5fbf", accent = "#4fb3a8", bg = "#f7f8fc",
            aside = "#1f2a4d", asideAccent = "#8fb0ff",
            success = "#3a8f6b", warning = "#cf8f2c", danger = "#cf5348", info = "#3f6fc0"
        ),
        Preset(
            id = "violet", name = "紫罗兰", desc = "温柔细腻 · 疗愈氛围",
            brand = "#7a4fbf", accent = "#e08fb0", bg = "#faf8fc",
            aside = "#2f2347", asideAccent = "#c4a6ff",
            success = "#4a8f66", warning = "#c98a2e", danger = "#c8505f", info = "#5f5fc0"
        ),
        Preset(
            id = "sage", name = "鼠尾草", desc = "自然平和 · 舒缓焦虑",
            brand = "#4f8a5b", accent = "#d9a441", bg = "#f7f9f5",
            aside = "#24362a", asideAccent = "#b6dba8",
            success = "#4a8f5c", warning = "#c8912f", danger = "#c3574c", info = "#4a7f9c"
        ),
        Preset(
            id = "rose", name = "玫瑰粉", desc = "柔和轻盈 · 情感共鸣",
            brand = "#c05b7c", accent = "#4fa3a8", bg = "#fcf7f8",
            aside = "#3a2430", asideAccent = "#f5b8c9",
            success = "#4f9068", warning = "#c98f31", danger = "#cc4f5c", info = "#4a7fa6"
        ),
        Preset(
            id = "slate", name = "墨韵灰", desc = "中性克制 · 极简专业",
            brand = "#4a5568", accent = "#b08968", bg = "#f6f6f7",
            aside = "#26292f", asideAccent = "#c2c9d4",
            success = "#4f8a63", warning = "#c48a2e", danger = "#c2504a", info = "#4a6f9c"
        )
    )

    /** App 端默认风格（学生端默认松石绿） */
    const val DEFAULT_ID = "teal"

    fun byId(id: String?): Preset {
        return all.firstOrNull { it.id == id } ?: all.first { it.id == DEFAULT_ID }
    }
}
