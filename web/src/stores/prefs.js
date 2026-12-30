import { defineStore } from 'pinia'
import { reactive } from 'vue'

/**
 * 界面偏好中心
 * 所有偏好保存在浏览器 localStorage，按角色区分，互不影响。
 * 1. tableActionPos —— 表格「操作」列停靠在右侧 / 左侧
 * 2. density       —— 页面密度：宽松 / 紧凑
 * 3. menu          —— 侧边栏菜单顺序与显隐（按角色）
 * 4. dash          —— 工作台卡片顺序（按角色 + 页面）
 */

const KEY = {
  tableAction: 'mh_pref_table_action',
  density: 'mh_pref_density',
  menu: (role) => `mh_pref_menu_${role}`,
  dash: (role, page) => `mh_pref_dash_${role}_${page}`
}

function read(key, fallback) {
  try {
    const raw = localStorage.getItem(key)
    if (raw === null) return fallback
    const val = JSON.parse(raw)
    return val === null || val === undefined ? fallback : val
  } catch (e) {
    return fallback
  }
}

function write(key, value) {
  try {
    localStorage.setItem(key, JSON.stringify(value))
  } catch (e) {
    /* 隐私模式下写入失败可忽略 */
  }
}

export const usePrefsStore = defineStore('prefs', {
  state: () => ({
    tableActionPos: read(KEY.tableAction, 'right'),
    density: read(KEY.density, 'comfortable'),
    /** { [role]: { order: string[], hidden: string[] } } */
    menuMap: reactive({}),
    /** { [`${role}:${page}`]: string[] } */
    dashMap: reactive({})
  }),

  getters: {
    /** 操作列停靠位置 */
    actionFixed: (state) => (state.tableActionPos === 'left' ? 'left' : 'right'),
    /** 表格操作列对齐方式 */
    actionAlign: (state) => (state.tableActionPos === 'left' ? 'left' : 'right')
  },

  actions: {
    // ---------- 通用偏好 ----------
    setTableActionPos(pos) {
      this.tableActionPos = pos === 'left' ? 'left' : 'right'
      write(KEY.tableAction, this.tableActionPos)
    },

    setDensity(density) {
      this.density = density === 'compact' ? 'compact' : 'comfortable'
      write(KEY.density, this.density)
      this.applyDensity()
    },

    applyDensity() {
      document.body.classList.toggle('density-compact', this.density === 'compact')
    },

    // ---------- 侧边栏菜单 ----------
    /** 初始化某角色的菜单偏好（无副作用初始化，只在缺失时写入） */
    ensureMenuPref(role) {
      if (!role) return
      if (!this.menuMap[role]) {
        this.menuMap[role] = read(KEY.menu(role), { order: [], hidden: [] })
      }
    },

    /** 只读获取某角色的菜单偏好 */
    menuPrefOf(role) {
      if (!role) return null
      return this.menuMap[role] || null
    },

    /**
     * 保存某角色的菜单偏好
     * 注意：原地修改属性而非整体替换对象。
     * 整体替换会让依赖该对象的 computed 失效 → 触发 vuedraggable 的 v-model 更新 →
     * 又回调 setter，形成更新循环。
     */
    saveMenuPref(role, pref) {
      if (!role) return
      const cur = this.menuMap[role] || (this.menuMap[role] = { order: [], hidden: [] })
      cur.order = pref.order || []
      cur.hidden = pref.hidden || []
      write(KEY.menu(role), { order: cur.order, hidden: cur.hidden })
    },

    /** 重置某角色的菜单偏好 */
    resetMenuPref(role) {
      if (!role) return
      this.menuMap[role] = { order: [], hidden: [] }
      write(KEY.menu(role), this.menuMap[role])
    },

    // ---------- 工作台卡片顺序 ----------
    /** 读取工作台卡片顺序，没有则返回 null */
    dashOrder(role, page) {
      const k = `${role}:${page}`
      if (!this.dashMap[k]) {
        this.dashMap[k] = read(KEY.dash(role, page), null)
      }
      return this.dashMap[k]
    },

    /** 保存工作台卡片顺序 */
    saveDashOrder(role, page, order) {
      if (!role || !page) return
      this.dashMap[`${role}:${page}`] = order
      write(KEY.dash(role, page), order)
    },

    /** 重置工作台卡片顺序 */
    resetDashOrder(role, page) {
      if (!role || !page) return
      this.dashMap[`${role}:${page}`] = null
      try {
        localStorage.removeItem(KEY.dash(role, page))
      } catch (e) {
        /* ignore */
      }
    }
  }
})
