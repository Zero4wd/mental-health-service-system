/**
 * 预设主题风格库
 * ---------------------------------------------------------------
 * 每套风格只声明「种子色」，其余色阶由 utils/color.js 派生，
 * 因此新增风格或用户自定义主色时，整套配色仍然协调。
 *
 * 种子色：
 *   brand      主色（按钮、链接、选中态、图表主色）
 *   accent     强调色（少量点缀、侧栏高亮、图表第二色）
 *   bg         页面底色（同时决定中性色阶与文字色的色温）
 *   aside      侧边栏主色（渐变起点，终点自动压暗）
 *   asideAccent 侧边栏高亮色（菜单激活态、图标、Logo 底色）
 *   success / warning / danger / info  业务语义色（保持稳定，不随自定义变化）
 */

import { buildScale, buildNeutrals, buildElColor, mixWhite, mixBlack, hexToRgb } from './color'

/** 角色默认主题：未手动指定主题时按角色自动套用 */
export const ROLE_DEFAULT_THEME = {
  ADMIN: 'teal',
  COUNSELOR: 'dawn',
  STUDENT: 'teal'
}

/** 预设风格列表 */
export const THEME_PRESETS = [
  {
    id: 'teal',
    name: '松石绿',
    desc: '极简留白 · 沉稳专业',
    colors: {
      brand: '#2f7a6c',
      accent: '#e29a6b',
      bg: '#f8f7f4',
      aside: '#1c443b',
      asideAccent: '#9fe0d0',
      success: '#3f8f63',
      warning: '#d8942f',
      danger: '#d05a4e',
      info: '#5b7fa6'
    }
  },
  {
    id: 'dawn',
    name: '晨曦橙',
    desc: '明亮暖调 · 亲和力强',
    colors: {
      brand: '#e8612c',
      accent: '#f5b642',
      bg: '#fbf8f5',
      aside: '#2f2c5c',
      asideAccent: '#ffc24d',
      success: '#35a06b',
      warning: '#e89421',
      danger: '#e04f45',
      info: '#3f83c9'
    }
  },
  {
    id: 'indigo',
    name: '靛蓝静谧',
    desc: '理性克制 · 数据洞察',
    colors: {
      brand: '#3f5fbf',
      accent: '#4fb3a8',
      bg: '#f7f8fc',
      aside: '#1f2a4d',
      asideAccent: '#8fb0ff',
      success: '#3a8f6b',
      warning: '#cf8f2c',
      danger: '#cf5348',
      info: '#3f6fc0'
    }
  },
  {
    id: 'violet',
    name: '紫罗兰',
    desc: '温柔细腻 · 疗愈氛围',
    colors: {
      brand: '#7a4fbf',
      accent: '#e08fb0',
      bg: '#faf8fc',
      aside: '#2f2347',
      asideAccent: '#c4a6ff',
      success: '#4a8f66',
      warning: '#c98a2e',
      danger: '#c8505f',
      info: '#5f5fc0'
    }
  },
  {
    id: 'sage',
    name: '鼠尾草',
    desc: '自然平和 · 舒缓焦虑',
    colors: {
      brand: '#4f8a5b',
      accent: '#d9a441',
      bg: '#f7f9f5',
      aside: '#24362a',
      asideAccent: '#b6dba8',
      success: '#4a8f5c',
      warning: '#c8912f',
      danger: '#c3574c',
      info: '#4a7f9c'
    }
  },
  {
    id: 'rose',
    name: '玫瑰粉',
    desc: '柔和轻盈 · 情感共鸣',
    colors: {
      brand: '#c05b7c',
      accent: '#4fa3a8',
      bg: '#fcf7f8',
      aside: '#3a2430',
      asideAccent: '#f5b8c9',
      success: '#4f9068',
      warning: '#c98f31',
      danger: '#cc4f5c',
      info: '#4a7fa6'
    }
  },
  {
    id: 'slate',
    name: '墨韵灰',
    desc: '中性克制 · 极简专业',
    colors: {
      brand: '#4a5568',
      accent: '#b08968',
      bg: '#f6f6f7',
      aside: '#26292f',
      asideAccent: '#c2c9d4',
      success: '#4f8a63',
      warning: '#c48a2e',
      danger: '#c2504a',
      info: '#4a6f9c'
    }
  }
]

/** 按 id 取预设 */
export function getPreset(id) {
  return THEME_PRESETS.find((p) => p.id === id) || null
}

/**
 * 由种子色生成完整 CSS 令牌表
 * @param {object} colors 种子色集合（可被用户自定义覆盖）
 * @returns {object} CSS 变量名 → 值
 */
export function buildTokens(colors) {
  const brand = buildScale(colors.brand)
  const accent = buildScale(colors.accent)
  const neutral = buildNeutrals(colors.bg)

  const asideEnd = mixBlack(colors.aside, 0.3)
  const asideAccent = colors.asideAccent

  const { r, g, b } = hexToRgb(colors.brand)

  const tokens = {
    /* ---------- 品牌色阶 ---------- */
    '--brand-900': brand['900'],
    '--brand-800': brand['800'],
    '--brand-700': brand['700'],
    '--brand-600': brand['600'],
    '--brand-500': brand['500'],
    '--brand-400': brand['400'],
    '--brand-300': brand['300'],
    '--brand-200': brand['200'],
    '--brand-100': brand['100'],
    '--brand-050': brand['050'],
    /* 更深一档，用于登录页品牌区渐变收尾 */
    '--brand-950': mixBlack(brand['900'], 0.18),

    /* ---------- 强调色阶 ---------- */
    '--accent-700': accent['700'],
    '--accent-600': accent['600'],
    '--accent-500': accent['500'],
    '--accent-200': accent['200'],
    '--accent-100': accent['100'],

    /* ---------- 中性色阶 ---------- */
    '--bg-app': colors.bg,
    '--surface': neutral.surface,
    '--surface-muted': neutral['surface-muted'],
    '--surface-sunken': neutral['surface-sunken'],
    '--border': neutral.border,
    '--border-strong': neutral['border-strong'],

    /* ---------- 文字层级 ---------- */
    '--text-1': neutral['text-1'],
    '--text-2': neutral['text-2'],
    '--text-3': neutral['text-3'],
    '--text-inverse': '#ffffff',

    /* ---------- 语义色 ---------- */
    '--success': colors.success,
    '--warning': colors.warning,
    '--danger': colors.danger,
    '--info': colors.info,

    /* ---------- 风险分层色（贴合业务语义） ---------- */
    '--risk-1': mixWhite(colors.success, 0.12),
    '--risk-2': mixWhite(colors.warning, 0.1),
    '--risk-3': mixWhite(colors.danger, 0.2),
    '--risk-4': mixBlack(colors.danger, 0.14),

    /* ---------- 阴影 ---------- */
    '--shadow-brand': `0 4px 12px rgba(${r}, ${g}, ${b}, 0.18)`,
    '--shadow-brand-soft': `rgba(${r}, ${g}, ${b}, 0.16)`,

    /* ---------- 侧边栏 ---------- */
    '--aside-bg': `linear-gradient(180deg, ${colors.aside} 0%, ${mixBlack(colors.aside, 0.14)} 62%, ${asideEnd} 100%)`,
    '--aside-accent': asideAccent,
    '--aside-accent-soft': hexToRgba(asideAccent, 0.16),
    '--aside-accent-line': hexToRgba(asideAccent, 0.32),

    /* ---------- 统计卡色调 ---------- */
    '--tone-1-bg': brand['100'],
    '--tone-1-fg': brand['800'],
    '--tone-2-bg': mixWhite(colors.success, 0.86),
    '--tone-2-fg': mixBlack(colors.success, 0.3),
    '--tone-3-bg': mixWhite(colors.warning, 0.85),
    '--tone-3-fg': mixBlack(colors.warning, 0.32),
    '--tone-4-bg': mixWhite(colors.info, 0.86),
    '--tone-4-fg': mixBlack(colors.info, 0.3),
    '--tone-5-bg': mixWhite(colors.danger, 0.86),
    '--tone-5-fg': mixBlack(colors.danger, 0.3)
  }

  /* ---------- Element Plus 主题变量 ---------- */
  Object.assign(tokens, buildElColor('primary', brand['600']))
  Object.assign(tokens, buildElColor('success', colors.success))
  Object.assign(tokens, buildElColor('warning', colors.warning))
  Object.assign(tokens, buildElColor('danger', colors.danger))
  Object.assign(tokens, buildElColor('error', colors.danger))
  Object.assign(tokens, buildElColor('info', colors.info))

  return tokens
}

/** HEX → rgba 字符串 */
function hexToRgba(hex, alpha) {
  const { r, g, b } = hexToRgb(hex)
  return `rgba(${r}, ${g}, ${b}, ${alpha})`
}

/**
 * 合并预设种子色与用户自定义覆盖
 * @param {string} presetId 预设 id
 * @param {object} custom 自定义覆盖（值为空表示沿用预设）
 */
export function resolveColors(presetId, custom) {
  const preset = getPreset(presetId) || getPreset('teal')
  const colors = { ...preset.colors }
  const c = custom || {}
  if (c.brand) colors.brand = c.brand
  if (c.accent) colors.accent = c.accent
  if (c.bg) colors.bg = c.bg
  if (c.aside) {
    colors.aside = c.aside
    // 侧栏被改动时，高亮色跟随强调色重新派生，保证冷暖关系协调
    if (!c.asideAccent) colors.asideAccent = mixWhite(colors.accent, 0.62)
  }
  if (c.asideAccent) colors.asideAccent = c.asideAccent
  return colors
}
