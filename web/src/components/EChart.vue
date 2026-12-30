<template>
  <div ref="chartRef" :style="{ width: width, height: height }"></div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import { cssVar } from '@/utils/theme'

const props = defineProps({
  option: { type: Object, required: true },
  width: { type: String, default: '100%' },
  height: { type: String, default: '360px' }
})

const chartRef = ref(null)
let chart = null

/* ---------- 主题感知：色板随角色主题变化 ---------- */

/** 从 CSS 令牌读取当前主题色板（管理员=松石绿，咨询师=晨曦橙） */
function palette() {
  return {
    brand: cssVar('--brand-600', '#2f7a6c'),
    brandSoft: cssVar('--brand-300', '#8fc4b8'),
    accent: cssVar('--accent-500', '#e29a6b'),
    info: cssVar('--info', '#5b7fa6'),
    success: cssVar('--success', '#3f8f63'),
    warning: cssVar('--warning', '#d8942f'),
    danger: cssVar('--danger', '#d05a4e'),
    text1: cssVar('--text-1', '#1b201e'),
    text2: cssVar('--text-2', '#5b625e'),
    text3: cssVar('--text-3', '#909793'),
    border: cssVar('--border', '#ebe8e2'),
    borderLight: cssVar('--el-border-color-lighter', '#f0ede8'),
    surface: cssVar('--surface', '#ffffff')
  }
}

/** 旧硬编码色 → 当前主题色（兼容大小写） */
function buildColorMap(p) {
  return {
    '#409eff': p.brand,
    '#67c23a': p.success,
    '#e6a23c': p.warning,
    '#f56c6c': p.danger,
    '#f5222d': p.danger,
    '#1e88e5': p.brand,
    '#909399': p.text3,
    '#303133': p.text1,
    '#606266': p.text2,
    '#c0c4cc': p.text3,
    '#dcdfe6': p.border
  }
}

const FONT_FAMILY = "'PingFang SC', 'HarmonyOS Sans SC', 'Microsoft YaHei', -apple-system, sans-serif"

/** 深拷贝 + 递归替换旧色值 */
function applyColorMap(node, map) {
  if (!node || typeof node !== 'object') return
  if (Array.isArray(node)) {
    node.forEach((n) => applyColorMap(n, map))
    return
  }
  Object.keys(node).forEach((key) => {
    const value = node[key]
    if (typeof value === 'string') {
      const mapped = map[value.toLowerCase()]
      if (mapped) node[key] = mapped
    } else if (value && typeof value === 'object') {
      applyColorMap(value, map)
    }
  })
}

/** 坐标轴统一样式（仅在页面未自定义时补齐） */
function styleAxis(axis, isCategory, p) {
  if (!axis || typeof axis !== 'object') return
  axis.axisLine = axis.axisLine || { show: true, lineStyle: { color: p.border } }
  axis.axisTick = axis.axisTick || { show: false }
  axis.axisLabel = axis.axisLabel || {}
  axis.axisLabel.color = axis.axisLabel.color || p.text3
  axis.axisLabel.fontSize = axis.axisLabel.fontSize || 12
  if (isCategory) {
    axis.axisLine.lineStyle = axis.axisLine.lineStyle || { color: p.border }
  } else {
    axis.splitLine = axis.splitLine || { show: true, lineStyle: { color: p.borderLight, type: 'dashed' } }
  }
}

/** 为整个 option 注入统一主题 */
function themeOption(raw) {
  let cloned
  try {
    cloned = JSON.parse(JSON.stringify(raw))
  } catch (e) {
    cloned = raw
  }
  if (!cloned) return raw

  const p = palette()
  const PALETTE = [p.brand, p.accent, p.info, p.success, p.danger, p.brandSoft]

  applyColorMap(cloned, buildColorMap(p))

  cloned.textStyle = cloned.textStyle || {}
  cloned.textStyle.fontFamily = cloned.textStyle.fontFamily || FONT_FAMILY
  cloned.textStyle.color = cloned.textStyle.color || p.text2

  // 坐标轴
  const axisList = (v) => (Array.isArray(v) ? v : v ? [v] : [])
  axisList(cloned.xAxis).forEach((a) => styleAxis(a, true, p))
  axisList(cloned.yAxis).forEach((a) => styleAxis(a, false, p))

  // 提示框
  cloned.tooltip = cloned.tooltip || {}
  cloned.tooltip.backgroundColor = 'rgba(255, 255, 255, 0.97)'
  cloned.tooltip.borderColor = p.border
  cloned.tooltip.borderWidth = 1
  cloned.tooltip.padding = [10, 14]
  cloned.tooltip.textStyle = { color: p.text1, fontSize: 13, fontFamily: FONT_FAMILY }
  cloned.tooltip.extraCssText =
    'box-shadow: 0 8px 24px rgba(30,35,33,0.10); border-radius: 10px; backdrop-filter: blur(6px);'

  // 图例
  cloned.legend = cloned.legend || {}
  cloned.legend.icon = cloned.legend.icon || 'roundRect'
  cloned.legend.itemWidth = cloned.legend.itemWidth || 10
  cloned.legend.itemHeight = cloned.legend.itemHeight || 10
  cloned.legend.itemGap = cloned.legend.itemGap || 16
  cloned.legend.textStyle = cloned.legend.textStyle || { color: p.text2, fontSize: 12 }

  // 序列缺省色板
  const series = cloned.series || []
  const list = Array.isArray(series) ? series : [series]
  list.forEach((s) => {
    if (!s) return
    if (s.type === 'pie' && Array.isArray(s.data)) {
      s.data.forEach((d, idx) => {
        if (d && !d.itemStyle) {
          d.itemStyle = { color: PALETTE[idx % PALETTE.length] }
        }
      })
    }
    if (s.type === 'bar' && s.itemStyle && !s.itemStyle.color) {
      s.itemStyle.color = PALETTE[0]
    }
  })

  return cloned
}

function render() {
  if (!chartRef.value) return
  if (!chart) {
    chart = echarts.init(chartRef.value)
  }
  chart.setOption(themeOption(props.option), true)
}

function resize() {
  chart && chart.resize()
}

function onThemeChange() {
  // 主题令牌变化后重绘，取用新的色板
  render()
}

onMounted(async () => {
  await nextTick()
  render()
  window.addEventListener('resize', resize)
  window.addEventListener('app:theme-change', onThemeChange)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  window.removeEventListener('app:theme-change', onThemeChange)
  chart && chart.dispose()
  chart = null
})

watch(() => props.option, () => render(), { deep: true })
</script>
