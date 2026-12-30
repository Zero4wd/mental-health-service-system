package com.mentalhealth.app.ui.theme

import android.content.Context
import android.graphics.Color
import android.util.TypedValue
import androidx.annotation.AttrRes
import androidx.core.content.ContextCompat

/**
 * 主题属性取色工具
 *
 * 为什么不用 ContextCompat.getColor(context, attr)：
 * 该 API 在解析 theme 属性时，若系统未对引用完成解引用，
 * TypedValue.resourceId 会保留「属性自身 id」而非颜色资源 id，
 * 随后 Resources#getColor 会抛出 NotFoundException。
 *
 * 这里按三种情况依次兜底，保证任意主题下都能取到正确颜色：
 * 1. 已解引用为直接颜色值（TYPE_INT_COLOR_*）→ 取 data
 * 2. 仍是引用（TYPE_REFERENCE）→ 用 data 指向的资源 id 取色
 * 3. 兜底用 resourceId 取色，失败则返回灰色
 */
object ThemeColors {

    /** 读取主题属性对应的颜色 */
    fun of(context: Context, @AttrRes attr: Int): Int {
        val tv = TypedValue()
        if (!context.theme.resolveAttribute(attr, tv, true)) return Color.GRAY

        // 1. 直接颜色值
        if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            return tv.data
        }

        // 2. 引用未解引用：data 指向目标资源
        if (tv.type == TypedValue.TYPE_REFERENCE && tv.data != 0) {
            runCatching { ContextCompat.getColor(context, tv.data) }
                .onSuccess { return it }
        }

        // 3. 兜底
        if (tv.resourceId != 0) {
            runCatching { ContextCompat.getColor(context, tv.resourceId) }
                .onSuccess { return it }
        }

        return Color.GRAY
    }

    /** 读取主题属性对应的颜色，失败时返回指定默认值 */
    fun of(context: Context, @AttrRes attr: Int, fallback: Int): Int {
        val tv = TypedValue()
        if (!context.theme.resolveAttribute(attr, tv, true)) return fallback
        if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            return tv.data
        }
        if (tv.type == TypedValue.TYPE_REFERENCE && tv.data != 0) {
            runCatching { ContextCompat.getColor(context, tv.data) }
                .onSuccess { return it }
        }
        if (tv.resourceId != 0) {
            runCatching { ContextCompat.getColor(context, tv.resourceId) }
                .onSuccess { return it }
        }
        return fallback
    }
}
