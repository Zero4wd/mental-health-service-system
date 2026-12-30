package com.mentalhealth.app.ui.theme

import android.app.Activity
import android.content.Context
import com.mentalhealth.app.R

/**
 * 主题中心
 *
 * 职责：
 * 1. 管理当前预设风格与自定义配色组合
 * 2. 把当前主题映射为对应的 style 资源，由 Activity 通过
 *    ContextThemeWrapper 应用，实现全局换肤
 * 3. 持久化到 SharedPreferences，重启后保持
 * 4. 主题变化时通知已创建的 Activity 重建界面
 */
object ThemeManager {

    private var appContext: Context? = null
    private val liveActivities = mutableSetOf<Activity>()

    /** 初始化：在 Application.onCreate 中调用 */
    fun init(context: Context) {
        appContext = context.applicationContext
    }

    /** 当前预设 id */
    fun currentPresetId(): String {
        val ctx = appContext ?: return ThemePresets.DEFAULT_ID
        return ThemeRepository.readPreset(ctx)
    }

    /** 自定义主色索引（-1 表示未自定义） */
    fun brandIndex(): Int {
        val ctx = appContext ?: return -1
        return ThemeRepository.readBrandIndex(ctx)
    }

    /** 自定义强调色索引（-1 表示未自定义） */
    fun accentIndex(): Int {
        val ctx = appContext ?: return -1
        return ThemeRepository.readAccentIndex(ctx)
    }

    /**
     * 当前主题对应的 style 资源 id
     *
     * 主题由「主色 × 强调色」两个维度决定：
     * - 主色：自定义优先，未设置时跟随当前预设
     * - 强调色：自定义优先，未设置时跟随当前预设
     * 两者任一被自定义即视为组合主题，因此只改主色同样能生效。
     */
    fun currentThemeRes(): Int {
        return comboRes(effectiveBrandIndex(), effectiveAccentIndex())
    }

    /** 实际生效的主色索引（自定义优先，否则取当前预设索引） */
    fun effectiveBrandIndex(): Int {
        val b = brandIndex()
        if (b in 0..6) return b
        return presetIndex()
    }

    /** 实际生效的强调色索引（自定义优先，否则取当前预设索引） */
    fun effectiveAccentIndex(): Int {
        val a = accentIndex()
        if (a in 0..6) return a
        return presetIndex()
    }

    /** 当前预设风格在色板中的索引 */
    private fun presetIndex(): Int {
        val id = currentPresetId()
        val idx = ThemePresets.all.indexOfFirst { it.id == id }
        return if (idx >= 0) idx else 0
    }

    /** 是否处于自定义配色状态 */
    fun isCustom(): Boolean = brandIndex() in 0..6 || accentIndex() in 0..6

    /** 自定义组合 → style 资源 id（主色索引 × 强调色索引） */
    private fun comboRes(brand: Int, accent: Int): Int {
        val styles = intArrayOf(
            R.style.Theme_MentalHealth_C00, R.style.Theme_MentalHealth_C01,
            R.style.Theme_MentalHealth_C02, R.style.Theme_MentalHealth_C03,
            R.style.Theme_MentalHealth_C04, R.style.Theme_MentalHealth_C05,
            R.style.Theme_MentalHealth_C06,
            R.style.Theme_MentalHealth_C10, R.style.Theme_MentalHealth_C11,
            R.style.Theme_MentalHealth_C12, R.style.Theme_MentalHealth_C13,
            R.style.Theme_MentalHealth_C14, R.style.Theme_MentalHealth_C15,
            R.style.Theme_MentalHealth_C16,
            R.style.Theme_MentalHealth_C20, R.style.Theme_MentalHealth_C21,
            R.style.Theme_MentalHealth_C22, R.style.Theme_MentalHealth_C23,
            R.style.Theme_MentalHealth_C24, R.style.Theme_MentalHealth_C25,
            R.style.Theme_MentalHealth_C26,
            R.style.Theme_MentalHealth_C30, R.style.Theme_MentalHealth_C31,
            R.style.Theme_MentalHealth_C32, R.style.Theme_MentalHealth_C33,
            R.style.Theme_MentalHealth_C34, R.style.Theme_MentalHealth_C35,
            R.style.Theme_MentalHealth_C36,
            R.style.Theme_MentalHealth_C40, R.style.Theme_MentalHealth_C41,
            R.style.Theme_MentalHealth_C42, R.style.Theme_MentalHealth_C43,
            R.style.Theme_MentalHealth_C44, R.style.Theme_MentalHealth_C45,
            R.style.Theme_MentalHealth_C46,
            R.style.Theme_MentalHealth_C50, R.style.Theme_MentalHealth_C51,
            R.style.Theme_MentalHealth_C52, R.style.Theme_MentalHealth_C53,
            R.style.Theme_MentalHealth_C54, R.style.Theme_MentalHealth_C55,
            R.style.Theme_MentalHealth_C56,
            R.style.Theme_MentalHealth_C60, R.style.Theme_MentalHealth_C61,
            R.style.Theme_MentalHealth_C62, R.style.Theme_MentalHealth_C63,
            R.style.Theme_MentalHealth_C64, R.style.Theme_MentalHealth_C65,
            R.style.Theme_MentalHealth_C66
        )
        return styles[brand * 7 + accent]
    }

    /** 当前生效的主色 HEX */
    fun currentBrandHex(): String {
        val b = brandIndex()
        return if (b in 0..6) ThemePresets.all[b].brand else ThemePresets.byId(currentPresetId()).brand
    }

    /** 当前生效的强调色 HEX */
    fun currentAccentHex(): String {
        val a = accentIndex()
        return if (a in 0..6) ThemePresets.all[a].accent else ThemePresets.byId(currentPresetId()).accent
    }

    /** 切换预设风格（同时清空自定义配色） */
    fun setPreset(context: Context, id: String) {
        ThemeRepository.savePreset(context, id)
        ThemeRepository.clearCustom(context)
        notifyThemeChanged()
    }

    /** 设置自定义主色（预设色板索引） */
    fun setBrandIndex(context: Context, index: Int) {
        ThemeRepository.saveBrandIndex(context, index)
        notifyThemeChanged()
    }

    /** 设置自定义强调色（预设色板索引） */
    fun setAccentIndex(context: Context, index: Int) {
        ThemeRepository.saveAccentIndex(context, index)
        notifyThemeChanged()
    }

    /** 清空自定义配色，保留所选预设 */
    fun resetCustom(context: Context) {
        ThemeRepository.clearCustom(context)
        notifyThemeChanged()
    }

    /** 完全恢复默认 */
    fun resetAll(context: Context) {
        ThemeRepository.clearAll(context)
        notifyThemeChanged()
    }

    /** 登记 Activity，主题变化时用于重建界面 */
    fun register(activity: Activity) {
        synchronized(liveActivities) { liveActivities.add(activity) }
    }

    fun unregister(activity: Activity) {
        synchronized(liveActivities) { liveActivities.remove(activity) }
    }

    /** 通知所有存活 Activity 重建，以应用新配色 */
    private fun notifyThemeChanged() {
        val snapshot = synchronized(liveActivities) { liveActivities.toList() }
        snapshot.forEach { activity ->
            if (!activity.isFinishing && !activity.isDestroyed) {
                activity.runOnUiThread { activity.recreate() }
            }
        }
    }
}
