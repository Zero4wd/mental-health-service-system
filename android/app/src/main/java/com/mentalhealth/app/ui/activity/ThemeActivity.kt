package com.mentalhealth.app.ui.activity

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityThemeBinding
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.theme.ColorMath
import com.mentalhealth.app.ui.theme.ThemeManager
import com.mentalhealth.app.ui.theme.ThemePresets
import com.mentalhealth.app.ui.theme.ThemeColors

/**
 * 主题设置页
 *
 * 与 Web 端「界面设置 → 主题风格与配色」共用同一套预设风格与种子色。
 *
 * 说明：Android 14 起系统不再支持运行时改写资源表，任意色值无法注入，
 * 因此 App 端的自定义限定在预设色板内（主色 × 强调色，共 49 种组合），
 * 取色器会把用户选出的颜色吸附到最接近的预设色，观感与网页端一致。
 */
class ThemeActivity : BaseActivity() {

    private lateinit var binding: ActivityThemeBinding

    /** 可自定义的配色项：key 对应 ThemeManager 的 setter */
    private val slotDefs = listOf(
        SlotDef("brand", "主色", "按钮、链接与选中态"),
        SlotDef("accent", "强调色", "点缀色与图表第二色")
    )

    private data class SlotDef(val key: String, val label: String, val desc: String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityThemeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        renderStatus()
        renderPresets()
        renderSlots()

        binding.btnReset.setOnClickListener {
            ThemeManager.resetAll(this)
            toast("已恢复默认配色")
        }
    }

    /* ---------------- 当前状态 ---------------- */

    private fun renderStatus() {
        val b = ThemeManager.effectiveBrandIndex()
        val a = ThemeManager.effectiveAccentIndex()
        binding.tvCurrent.text = if (ThemeManager.isCustom()) {
            "当前：自定义组合 · 主色 ${ThemePresets.all[b].name} × 强调色 ${ThemePresets.all[a].name}"
        } else {
            val preset = ThemePresets.byId(ThemeManager.currentPresetId())
            "当前：${preset.name} · ${preset.desc}"
        }
    }

    /* ---------------- 预设风格 ---------------- */

    private fun renderPresets() {
        val container = binding.presetContainer
        container.removeAllViews()
        val primary = ThemeColors.of(this, R.attr.mhColorPrimary)
        val divider = ThemeColors.of(this, R.attr.mhColorDivider)
        val currentId = ThemeManager.currentPresetId()
        val custom = ThemeManager.isCustom()

        ThemePresets.all.forEach { preset ->
            val item = layoutInflater.inflate(R.layout.item_theme_preset, container, false)

            val bar = item.findViewById<LinearLayout>(R.id.swatchBar)
            bar.removeAllViews()
            listOf(preset.brand, preset.accent, preset.bg).forEach { hex ->
                val swatch = View(this)
                swatch.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
                swatch.setBackgroundColor(ColorMath.hexToInt(hex))
                bar.addView(swatch)
            }

            item.findViewById<TextView>(R.id.tvName).text = preset.name
            item.findViewById<TextView>(R.id.tvDesc).text = preset.desc

            val selected = preset.id == currentId && !custom
            val bg = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = 24f
                setStroke(if (selected) 3 else 1, if (selected) primary else divider)
            }
            item.findViewById<View>(R.id.presetCard).background = bg

            item.setOnClickListener {
                ThemeManager.setPreset(this, preset.id)
                toast("已应用「${preset.name}」主题")
            }
            container.addView(item)
        }
    }

    /* ---------------- 自定义配色 ---------------- */

    private fun renderSlots() {
        val container = binding.slotContainer
        container.removeAllViews()

        slotDefs.forEach { slot ->
            val item = layoutInflater.inflate(R.layout.item_theme_slot, container, false)
            val hex = when (slot.key) {
                "brand" -> ThemeManager.currentBrandHex()
                else -> ThemeManager.currentAccentHex()
            }
            val color = ColorMath.hexToInt(hex)

            val dot = item.findViewById<View>(R.id.colorDot)
            dot.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(color)
                setStroke(1, 0x22000000)
            }

            item.findViewById<TextView>(R.id.tvLabel).text = slot.label
            item.findViewById<TextView>(R.id.tvDesc).text = slot.desc
            item.findViewById<TextView>(R.id.tvHex).text = hex.uppercase()

            item.setOnClickListener { openColorPicker(slot) }
            container.addView(item)
        }
    }

    /* ---------------- 取色器 ---------------- */

    private fun openColorPicker(slot: SlotDef) {
        val palette = if (slot.key == "brand") {
            ThemePresets.all.map { it.brand }
        } else {
            ThemePresets.all.map { it.accent }
        }
        val currentHex = when (slot.key) {
            "brand" -> ThemeManager.currentBrandHex()
            else -> ThemeManager.currentAccentHex()
        }

        val view = layoutInflater.inflate(R.layout.dialog_color_picker, null)
        val preview = view.findViewById<View>(R.id.preview)
        val tvHex = view.findViewById<TextView>(R.id.tvHex)
        val etHex = view.findViewById<EditText>(R.id.etHex)
        val seekHue = view.findViewById<SeekBar>(R.id.seekHue)
        val seekSat = view.findViewById<SeekBar>(R.id.seekSat)
        val seekLight = view.findViewById<SeekBar>(R.id.seekLight)

        val start = ColorMath.hexToHsl(currentHex)
        seekHue.progress = start.h.toInt().coerceIn(0, 360)
        seekSat.progress = start.s.toInt().coerceIn(0, 100)
        seekLight.progress = start.l.toInt().coerceIn(0, 100)

        fun hslHex(): String = ColorMath.hslToHex(
            seekHue.progress.toFloat(),
            seekSat.progress.toFloat(),
            seekLight.progress.toFloat()
        )

        fun refresh() {
            val hex = hslHex()
            preview.setBackgroundColor(ColorMath.hexToInt(hex))
            tvHex.text = hex.uppercase()
            if (!etHex.hasFocus()) etHex.setText(hex.uppercase())
        }

        val listener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) = refresh()
            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        }
        seekHue.setOnSeekBarChangeListener(listener)
        seekSat.setOnSeekBarChangeListener(listener)
        seekLight.setOnSeekBarChangeListener(listener)

        etHex.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                val norm = ColorMath.normalize(s?.toString()) ?: return
                val hsl = ColorMath.hexToHsl(norm)
                seekHue.progress = hsl.h.toInt().coerceIn(0, 360)
                seekSat.progress = hsl.s.toInt().coerceIn(0, 100)
                seekLight.progress = hsl.l.toInt().coerceIn(0, 100)
                preview.setBackgroundColor(ColorMath.hexToInt(norm))
                tvHex.text = norm.uppercase()
            }
        })

        refresh()

        AlertDialog.Builder(this)
            .setTitle("选择${slot.label}")
            .setView(view)
            .setPositiveButton("确定") { _, _ ->
                val picked = ColorMath.normalize(etHex.text.toString()) ?: hslHex()
                val nearest = ColorMath.nearest(picked, palette)
                val index = palette.indexOf(nearest)
                if (index >= 0) {
                    if (slot.key == "brand") ThemeManager.setBrandIndex(this, index)
                    else ThemeManager.setAccentIndex(this, index)
                    toast("已应用配色")
                }
            }
            .setNegativeButton("取消", null)
            .setNeutralButton("恢复预设") { _, _ ->
                if (slot.key == "brand") {
                    ThemeManager.setBrandIndex(this, -1)
                } else {
                    ThemeManager.setAccentIndex(this, -1)
                }
                toast("已恢复该项预设色")
            }
            .show()
    }
}
