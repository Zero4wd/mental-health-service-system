package com.mentalhealth.app.ui.theme

import android.content.Context
import android.content.SharedPreferences

/**
 * 主题偏好存储（SharedPreferences）
 *
 * 保存内容：
 *   presetId        预设风格 id
 *   brandIndex      自定义主色在预设色板中的索引（-1 表示未自定义）
 *   accentIndex     自定义强调色在预设色板中的索引（-1 表示未自定义）
 *
 * 说明：Android 14 起系统已移除运行时改写资源值的内部接口，
 * 颜色无法在运行时任意注入，因此自定义采用「预设色板组合」的方式，
 * 与 Web 端共用同一套种子色，保证两端观感一致。
 */
object ThemeRepository {

    private const val PREFS = "mh_theme_pref"
    private const val KEY_PRESET = "presetId"
    private const val KEY_BRAND_INDEX = "brandIndex"
    private const val KEY_ACCENT_INDEX = "accentIndex"

    fun readPreset(context: Context): String =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_PRESET, ThemePresets.DEFAULT_ID) ?: ThemePresets.DEFAULT_ID

    fun readBrandIndex(context: Context): Int =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt(KEY_BRAND_INDEX, -1)

    fun readAccentIndex(context: Context): Int =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt(KEY_ACCENT_INDEX, -1)

    fun savePreset(context: Context, id: String) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_PRESET, id).apply()
    }

    fun saveBrandIndex(context: Context, index: Int) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putInt(KEY_BRAND_INDEX, index).apply()
    }

    fun saveAccentIndex(context: Context, index: Int) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putInt(KEY_ACCENT_INDEX, index).apply()
    }

    fun clearCustom(context: Context) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt(KEY_BRAND_INDEX, -1)
            .putInt(KEY_ACCENT_INDEX, -1)
            .apply()
    }

    fun clearAll(context: Context) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_PRESET, ThemePresets.DEFAULT_ID)
            .apply()
        clearCustom(context)
    }
}
