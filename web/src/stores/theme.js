import { defineStore } from 'pinia'
import {
  THEME_PRESETS,
  ROLE_DEFAULT_THEME,
  getPreset,
  resolveColors,
  buildTokens
} from '@/utils/theme-presets'
import { bumpThemeVersion } from '@/utils/theme'
import { getRole } from '@/utils/auth'
import { normalizeHex, isValidHex } from '@/utils/color'

/**
 * 主题中心
 * ---------------------------------------------------------------
 * 职责：
 * 1. 管理「预设风格 + 自定义配色」的当前取值
 * 2. 运行时把完整令牌表写进 documentElement 的内联样式
 *    （内联样式优先级高于任何 CSS 选择器，因此不会再和
 *      styles.css 里的 html[data-role] 规则打架）
 * 3. 持久化到 localStorage，刷新后保持
 * 4. 通知图表等依赖 CSS 变量的组件重绘
 *
 * presetId = 'auto' 表示跟随当前角色默认风格：
 *   管理员 → 松石绿，心理咨询师 → 晨曦橙
 */

const KEY = 'mh_theme_pref'

/** 可自定义的配色项 */
export const CUSTOM_SLOTS = [
  { key: 'brand', label: '主色', desc: '按钮、链接、选中态与图表主色' },
  { key: 'accent', label: '强调色', desc: '点缀色与图表第二色' },
  { key: 'bg', label: '页面底色', desc: '决定整体色温与文字深浅' },
  { key: 'aside', label: '侧边栏色', desc: '左侧导航背景' }
]

function readSaved() {
  try {
    const raw = localStorage.getItem(KEY)
    if (!raw) return null
    const val = JSON.parse(raw)
    return val && typeof val === 'object' ? val : null
  } catch (e) {
    return null
  }
}

function persist(state) {
  try {
    localStorage.setItem(
      KEY,
      JSON.stringify({ presetId: state.presetId, custom: state.custom })
    )
  } catch (e) {
    /* 隐私模式下写入失败可忽略 */
  }
}

export const useThemeStore = defineStore('theme', {
  state: () => {
    const saved = readSaved() || {}
    const custom = { brand: '', accent: '', bg: '', aside: '' }
    if (saved.custom && typeof saved.custom === 'object') {
      CUSTOM_SLOTS.forEach((s) => {
        const v = saved.custom[s.key]
        if (v && isValidHex(v)) custom[s.key] = normalizeHex(v)
      })
    }
    return {
      /** 'auto' 或某个预设 id */
      presetId: typeof saved.presetId === 'string' ? saved.presetId : 'auto',
      custom,
      /** 当前角色（响应式），决定 auto 模式下匹配哪套默认风格 */
      role: ''
    }
  },

  getters: {
    /** 全部预设风格 */
    presets: () => THEME_PRESETS,
    /** 当前使用的预设（auto 时按角色解析） */
    currentPreset(state) {
      const id = state.presetId === 'auto' ? ROLE_DEFAULT_THEME[state.role] || 'teal' : state.presetId
      return getPreset(id) || getPreset('teal')
    },
    /** 是否启用了自定义配色 */
    hasCustom: (state) => CUSTOM_SLOTS.some((s) => !!state.custom[s.key]),
    /** 自定义后的实际取值（供取色器回显） */
    effectiveColors(state) {
      const id = state.presetId === 'auto' ? ROLE_DEFAULT_THEME[state.role] || 'teal' : state.presetId
      return resolveColors(id, state.custom)
    }
  },

  actions: {
    /**
     * 应用主题到 DOM
     * @param {string} [role] 当前角色，缺省从本地登录态读取
     */
    applyTheme(role) {
      if (typeof document === 'undefined') return
      const r = role || getRole() || ''
      this.role = r
      const presetId =
        this.presetId === 'auto' ? ROLE_DEFAULT_THEME[r] || 'teal' : this.presetId
      const preset = getPreset(presetId) || getPreset('teal')
      const colors = resolveColors(presetId, this.custom)
      const tokens = buildTokens(colors)

      const root = document.documentElement
      Object.keys(tokens).forEach((key) => {
        root.style.setProperty(key, tokens[key])
      })
      root.setAttribute('data-theme', preset.id)
      root.setAttribute('data-theme-mode', this.presetId)

      // 递增主题版本 + 广播事件，图表等组件重新取色重绘
      bumpThemeVersion()
      window.dispatchEvent(
        new CustomEvent('app:theme-change', { detail: { presetId: preset.id, role: r } })
      )
    },

    /** 切换预设风格（会清空自定义配色） */
    setPreset(id) {
      if (id !== 'auto' && !getPreset(id)) return
      this.presetId = id
      this.custom = { brand: '', accent: '', bg: '', aside: '' }
      persist(this)
      this.applyTheme()
    },

    /** 修改单个自定义配色项 */
    setCustomColor(key, hex) {
      if (!CUSTOM_SLOTS.some((s) => s.key === key)) return
      if (!hex) {
        this.custom[key] = ''
      } else if (isValidHex(hex)) {
        this.custom[key] = normalizeHex(hex)
      } else {
        return
      }
      persist(this)
      this.applyTheme()
    },

    /** 只清空自定义配色，保留所选预设 */
    resetCustom() {
      this.custom = { brand: '', accent: '', bg: '', aside: '' }
      persist(this)
      this.applyTheme()
    },

    /** 完全恢复默认（跟随角色风格） */
    resetAll() {
      this.presetId = 'auto'
      this.custom = { brand: '', accent: '', bg: '', aside: '' }
      persist(this)
      this.applyTheme()
    }
  }
})
