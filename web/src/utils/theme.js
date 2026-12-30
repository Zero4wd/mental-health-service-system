import { ref } from 'vue'

/**
 * 主题版本号：角色切换 / 主题令牌变化时递增。
 * 图表相关的 computed 依赖它，从而在主题切换后自动重算色板。
 */
export const themeVersion = ref(0)

/**
 * 读取 CSS 设计令牌中的颜色值，供 ECharts 等无法直接使用 CSS 变量的场景使用。
 * 主题按角色作用域挂在 html[data-role] 上，getComputedStyle 能正确取到当前角色的值。
 */
export function cssVar(name, fallback = '') {
  if (typeof window === 'undefined' || !document.documentElement) return fallback
  const raw = getComputedStyle(document.documentElement).getPropertyValue(name)
  const value = raw ? raw.trim() : ''
  return value || fallback
}

/** 图表常用色板（随角色主题自动变化） */
export function chartPalette() {
  // 依赖 themeVersion，建立响应式追踪
  void themeVersion.value
  return {
    brand: cssVar('--brand-600', '#2f7a6c'),
    brandDeep: cssVar('--brand-700', '#235c50'),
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
    risk: [
      cssVar('--risk-1', '#4a9b6e'),
      cssVar('--risk-2', '#d99b3f'),
      cssVar('--risk-3', '#d3685c'),
      cssVar('--risk-4', '#b4403a')
    ]
  }
}

/** 递增主题版本，触发所有依赖色板的视图重算 */
export function bumpThemeVersion() {
  themeVersion.value += 1
}
