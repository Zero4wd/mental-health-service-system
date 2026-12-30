package com.mentalhealth.app.ui.theme

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * 色彩工具（与 Web 端 utils/color.js 算法完全一致）
 *
 * Web 端通过 CSS 变量派生整套配色，App 端用同一套规则派生，
 * 保证「同一主题在网页和 App 上呈现一致」。
 */
object ColorMath {

    data class Rgb(val r: Int, val g: Int, val b: Int)

    /** h: 0-360，s/l: 0-100 */
    data class Hsl(val h: Float, val s: Float, val l: Float)

    private fun clamp(v: Float, min: Float, max: Float) = max(min, min(max, v))

    /** HEX 字符串 → RGB */
    fun hexToRgb(hex: String): Rgb {
        var h = hex.trim().removePrefix("#")
        if (h.length == 3) h = h.map { "$it$it" }.joinToString("")
        if (!h.matches(Regex("^[0-9a-fA-F]{6}$"))) return Rgb(0, 0, 0)
        return Rgb(
            h.substring(0, 2).toInt(16),
            h.substring(2, 4).toInt(16),
            h.substring(4, 6).toInt(16)
        )
    }

    /** RGB → HEX */
    fun rgbToHex(r: Int, g: Int, b: Int): String {
        fun part(v: Int) = clamp(v.toFloat(), 0f, 255f).roundToInt().toString(16).padStart(2, '0')
        return "#${part(r)}${part(g)}${part(b)}"
    }

    /** HEX → ARGB Int */
    fun hexToInt(hex: String): Int {
        val c = hexToRgb(hex)
        return (0xFF shl 24) or (c.r shl 16) or (c.g shl 8) or c.b
    }

    /** ARGB Int → HEX（不含 #） */
    fun intToHex(color: Int): String {
        return String.format("%06X", 0xFFFFFF and color)
    }

    /** HEX → HSL */
    fun hexToHsl(hex: String): Hsl {
        val c = hexToRgb(hex)
        val rn = c.r / 255f
        val gn = c.g / 255f
        val bn = c.b / 255f
        val maxV = max(rn, max(gn, bn))
        val minV = min(rn, min(gn, bn))
        val d = maxV - minV
        val l = (maxV + minV) / 2f
        var h = 0f
        var s = 0f
        if (abs(d) > 0.0001f) {
            s = if (l > 0.5f) d / (2f - maxV - minV) else d / (maxV + minV)
            h = when (maxV) {
                rn -> (gn - bn) / d + (if (gn < bn) 6f else 0f)
                gn -> (bn - rn) / d + 2f
                else -> (rn - gn) / d + 4f
            } * 60f
        }
        return Hsl(h, s * 100f, l * 100f)
    }

    /** HSL → HEX */
    fun hslToHex(h: Float, s: Float, l: Float): String {
        val hh = (((h % 360f) + 360f) % 360f) / 360f
        val ss = clamp(s, 0f, 100f) / 100f
        val ll = clamp(l, 0f, 100f) / 100f
        if (ss == 0f) {
            val v = (ll * 255f).roundToInt()
            return rgbToHex(v, v, v)
        }
        val q = if (ll < 0.5f) ll * (1 + ss) else ll + ss - ll * ss
        val p = 2 * ll - q
        fun hue2rgb(t: Float): Float {
            var tt = t
            if (tt < 0f) tt += 1f
            if (tt > 1f) tt -= 1f
            if (tt < 1f / 6f) return p + (q - p) * 6f * tt
            if (tt < 1f / 2f) return q
            if (tt < 2f / 3f) return p + (q - p) * (2f / 3f - tt) * 6f
            return p
        }
        return rgbToHex(
            (hue2rgb(hh + 1f / 3f) * 255f).roundToInt(),
            (hue2rgb(hh) * 255f).roundToInt(),
            (hue2rgb(hh - 1f / 3f) * 255f).roundToInt()
        )
    }

    /** 与白色混合，ratio 为混入比例（0~1） */
    fun mixWhite(hex: String, ratio: Float): String {
        val c = hexToRgb(hex)
        val k = clamp(ratio, 0f, 1f)
        return rgbToHex(
            (c.r + (255 - c.r) * k).roundToInt(),
            (c.g + (255 - c.g) * k).roundToInt(),
            (c.b + (255 - c.b) * k).roundToInt()
        )
    }

    /** 与黑色混合，ratio 为混入比例（0~1） */
    fun mixBlack(hex: String, ratio: Float): String {
        val c = hexToRgb(hex)
        val k = clamp(ratio, 0f, 1f)
        return rgbToHex(
            (c.r * (1 - k)).roundToInt(),
            (c.g * (1 - k)).roundToInt(),
            (c.b * (1 - k)).roundToInt()
        )
    }

    /**
     * 由基准色生成完整色阶（900 → 050）
     * 深色档压暗并略提饱和度，浅色档提亮并快速降饱和度。
     */
    fun buildScale(base: String): Map<String, String> {
        val c = hexToHsl(base)
        val span = 100f - c.l
        val steps = listOf(
            Triple("900", c.l * 0.30f, c.s * 1.06f),
            Triple("800", c.l * 0.52f, c.s * 1.06f),
            Triple("700", c.l * 0.76f, c.s * 1.02f),
            Triple("600", c.l, c.s),
            Triple("500", c.l + span * 0.28f, c.s * 0.94f),
            Triple("400", c.l + span * 0.46f, c.s * 0.86f),
            Triple("300", c.l + span * 0.62f, c.s * 0.66f),
            Triple("200", c.l + span * 0.75f, c.s * 0.46f),
            Triple("100", c.l + span * 0.86f, c.s * 0.30f),
            Triple("050", c.l + span * 0.93f, c.s * 0.18f)
        )
        return steps.associate { (k, l, s) ->
            k to hslToHex(c.h, clamp(s, 0f, 100f), clamp(l, 0f, 99f))
        }
    }

    /**
     * 由背景色派生中性色阶（表面 / 边框 / 文字），保持与背景同色相，
     * 让页面呈现统一的「温度」。
     */
    fun buildNeutrals(bg: String): Map<String, String> {
        val c = hexToHsl(bg)
        fun n(l: Float, ratio: Float) = hslToHex(c.h, clamp(c.s * ratio, 0f, 22f), l)
        return mapOf(
            "surface" to n(99.4f, 0.16f),
            "surface_muted" to n(97.6f, 0.22f),
            "surface_sunken" to n(94.2f, 0.34f),
            "border" to n(89.6f, 0.5f),
            "border_strong" to n(82.5f, 0.62f),
            "text_1" to n(13.5f, 0.16f),
            "text_2" to n(39f, 0.12f),
            "text_3" to n(59.5f, 0.1f)
        )
    }

    /**
     * 找出与给定颜色最接近的候选色（HSL 加权距离）
     *
     * Android 端无法在运行时注入任意色值，自定义配色需落在预设色板内，
     * 因此取色时把用户选出的颜色吸附到最接近的预设色，保证观感协调。
     */
    fun nearest(hex: String, candidates: List<String>): String {
        val target = hexToHsl(hex)
        var best = candidates.firstOrNull() ?: return hex
        var bestDist = Float.MAX_VALUE
        candidates.forEach { c ->
            val t = hexToHsl(c)
            val dh = min(abs(target.h - t.h), 360f - abs(target.h - t.h))
            val d = dh * 0.6f + abs(target.s - t.s) * 0.5f + abs(target.l - t.l) * 0.4f
            if (d < bestDist) {
                bestDist = d
                best = c
            }
        }
        return best
    }

    /** 规范化 HEX（统一为 #rrggbb），非法输入返回 null */    fun normalize(hex: String?): String? {
        val raw = hex?.trim()?.removePrefix("#") ?: return null
        if (!raw.matches(Regex("^[0-9a-fA-F]{3}$")) && !raw.matches(Regex("^[0-9a-fA-F]{6}$"))) return null
        return "#" + hexToRgb(hex).let { rgbToHex(it.r, it.g, it.b) }
    }

    /** 相对亮度（WCAG），用于挑选按钮上的文字颜色 */
    fun luminance(color: Int): Double {
        fun f(v: Int): Double {
            val x = v / 255.0
            return if (x <= 0.03928) x / 12.92 else Math.pow((x + 0.055) / 1.055, 2.4)
        }
        val r = (color shr 16) and 0xFF
        val g = (color shr 8) and 0xFF
        val b = color and 0xFF
        return 0.2126 * f(r) + 0.7152 * f(g) + 0.0722 * f(b)
    }

    /** 在背景色上挑选黑或白文字（按 WCAG 对比度） */
    fun readableOn(color: Int): Int {
        val l = luminance(color)
        fun ratio(other: Double): Double =
            (maxOf(l, other) + 0.05) / (minOf(l, other) + 0.05)
        val white = luminance(0xFFFFFFFF.toInt())
        val dark = luminance(0xFF161A18.toInt())
        return if (ratio(white) >= ratio(dark)) 0xFFFFFFFF.toInt() else 0xFF161A18.toInt()
    }
}
