<template>
  <el-container class="layout">
    <el-aside :width="collapsed ? 'var(--aside-width-collapsed)' : 'var(--aside-width)'" class="layout-aside">
      <div class="logo" :class="{ 'is-collapsed': collapsed }">
        <div class="logo-mark">
          <svg viewBox="0 0 32 32" width="20" height="20" aria-hidden="true">
            <path
              d="M16 27c-6.2-3.9-9.6-8.1-9.6-12.6C6.4 10.1 9.4 7 13.2 7c2 0 3.4 1 4.3 2.2.9-1.2 2.3-2.2 4.3-2.2 3.8 0 6.8 3.1 6.8 7.4 0 4.5-3.4 8.7-9.6 12.6z"
              fill="none" stroke="currentColor" stroke-width="2" stroke-linejoin="round" />
          </svg>
        </div>
        <div v-if="!collapsed" class="logo-text">
          <span class="logo-title">心理辅助服务系统</span>
          <span class="logo-sub">MENTAL HEALTH</span>
        </div>
      </div>

      <!-- 菜单编辑提示条 -->
      <div v-if="menuEditing" class="menu-editing-tip">
        <el-icon><Rank /></el-icon>
        <span class="tip-text">拖拽调整顺序，点击眼睛隐藏</span>
        <button class="tip-done" type="button" @click="menuEditing = false">完成</button>
      </div>

      <!-- 菜单 -->
      <nav class="layout-menu" :class="{ 'is-editing': menuEditing }" aria-label="主导航">
        <draggable
          v-if="!collapsed"
          v-model="menuItems"
          item-key="path"
          tag="div"
          class="menu-list"
          handle=".drag-handle"
          ghost-class="sortable-ghost"
          chosen-class="sortable-chosen"
          :animation="180"
          :disabled="!menuEditing"
        >
          <template #item="{ element }">
            <a
              class="nav-item"
              :class="{
                'is-active': activeMenu === element.path,
                'is-hidden': isHidden(element.path)
              }"
              :href="element.path"
              :aria-current="activeMenu === element.path ? 'page' : undefined"
              @click.prevent="go(element.path)"
            >
              <el-icon class="nav-icon"><component :is="element.icon" /></el-icon>
              <span class="nav-text">{{ element.title }}</span>
              <span v-if="menuEditing" class="nav-tools">
                <span class="drag-handle" title="拖拽排序" @mousedown.stop @click.prevent.stop>
                  <el-icon><Rank /></el-icon>
                </span>
                <button
                  class="nav-eye"
                  type="button"
                  :title="isHidden(element.path) ? '显示该菜单' : '隐藏该菜单'"
                  :aria-label="isHidden(element.path) ? '显示该菜单' : '隐藏该菜单'"
                  @mousedown.stop
                  @pointerdown.stop
                  @click.prevent.stop="toggleVisible(element.path)"
                >
                  <el-icon><component :is="isHidden(element.path) ? 'View' : 'Hide'" /></el-icon>
                </button>
              </span>
            </a>
          </template>
        </draggable>

        <div v-else class="menu-list">
          <a
            v-for="m in visibleMenus"
            :key="m.path"
            class="nav-item nav-item-collapsed"
            :class="{ 'is-active': activeMenu === m.path }"
            :href="m.path"
            :title="m.title"
            :aria-label="m.title"
            :aria-current="activeMenu === m.path ? 'page' : undefined"
            @click.prevent="go(m.path)"
          >
            <el-icon class="nav-icon"><component :is="m.icon" /></el-icon>
          </a>
        </div>
      </nav>

      <div v-if="!collapsed" class="aside-foot">
        <div class="aside-foot-role">{{ moduleTitle }}</div>
        <div class="aside-foot-text">每一次倾诉，都值得被认真对待</div>
      </div>
    </el-aside>

    <el-container class="layout-body">
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" :title="collapsed ? '展开菜单' : '收起菜单'" @click="collapsed = !collapsed">
            <Expand v-if="collapsed" />
            <Fold v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>{{ moduleTitle }}</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <span class="header-date">{{ todayText }}</span>
          <el-popover
            v-model:visible="themeVisible"
            placement="bottom-end"
            :width="400"
            trigger="click"
            popper-class="theme-popover"
          >
            <template #reference>
              <el-icon class="header-icon-btn" title="切换主题风格"><Brush /></el-icon>
            </template>
            <ThemePicker @applied="themeVisible = false" />
          </el-popover>
          <el-tooltip content="界面设置" placement="bottom">
            <el-icon class="header-icon-btn" @click="prefDrawer = true"><Setting /></el-icon>
          </el-tooltip>
          <el-dropdown @command="onCommand">
            <span class="user-info">
              <el-avatar :size="32" class="user-avatar">{{ avatarText }}</el-avatar>
              <span class="user-meta">
                <span class="user-name">{{ nickname }}</span>
                <span class="user-role">{{ roleText }}</span>
              </span>
              <el-icon class="user-caret"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="prefs">界面设置</el-dropdown-item>
                <el-dropdown-item command="password">修改密码</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="layout-main">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>

    <!-- 界面设置抽屉 -->
    <el-drawer v-model="prefDrawer" title="界面设置" size="400px" append-to-body>
      <div class="pref-section">
        <div class="pref-label">主题风格与配色</div>
        <div class="pref-hint">可选多套预设风格，也可自定义主色、强调色等，自定义会保存在本机。</div>
        <ThemePicker />
      </div>

      <div class="pref-section">
        <div class="pref-label">表格操作列位置</div>
        <div class="pref-hint">把每张表右侧的「预览 / 编辑 / 删除」按钮组整体换到左侧。</div>
        <el-radio-group v-model="actionPosModel" class="pref-segment">
          <el-radio-button value="right">停靠右侧</el-radio-button>
          <el-radio-button value="left">停靠左侧</el-radio-button>
        </el-radio-group>
      </div>

      <div class="pref-section">
        <div class="pref-label">页面密度</div>
        <div class="pref-hint">紧凑模式压缩卡片内边距与表格行高，一屏显示更多内容。</div>
        <el-radio-group v-model="densityModel" class="pref-segment">
          <el-radio-button value="comfortable">宽松</el-radio-button>
          <el-radio-button value="compact">紧凑</el-radio-button>
        </el-radio-group>
      </div>

      <div class="pref-section">
        <div class="pref-label">侧边栏菜单</div>
        <div class="pref-hint">可拖拽调整菜单顺序，也可以隐藏暂时用不到的入口。</div>
        <div class="pref-actions">
          <el-button size="small" @click="toggleMenuEdit">
            {{ menuEditing ? '完成编辑' : '自定义菜单' }}
          </el-button>
          <el-button size="small" text type="danger" @click="resetMenu">恢复默认</el-button>
        </div>
      </div>

      <div class="pref-section">
        <div class="pref-label">当前页面布局</div>
        <div class="pref-hint">把统计卡、图表块拖到任意位置后，可在此一键恢复默认顺序。</div>
        <el-button size="small" @click="emitResetLayout">恢复当前页布局</el-button>
      </div>
    </el-drawer>

    <!-- 修改密码弹窗 -->
    <el-dialog v-model="pwdVisible" title="修改密码" width="460px" append-to-body>
      <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码（6-20位）" />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" :loading="pwdSubmitting" @click="submitPassword">确定</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { ref, computed, watch, onMounted, provide } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Expand, Fold, ArrowDown, Setting, Rank, Brush } from '@element-plus/icons-vue'
import draggable from 'vuedraggable'
import { useUserStore } from '@/stores/user'
import { usePermissionStore } from '@/stores/permission'
import { usePrefsStore } from '@/stores/prefs'
import { useThemeStore } from '@/stores/theme'
import { updatePassword } from '@/api/auth'
import ThemePicker from '@/components/ThemePicker.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const permissionStore = usePermissionStore()
const prefs = usePrefsStore()
const themeStore = useThemeStore()

const collapsed = ref(false)
const menuEditing = ref(false)
const prefDrawer = ref(false)
const themeVisible = ref(false)

const moduleTitle = computed(() => permissionStore.moduleTitle)
const activeMenu = computed(() => route.path)
const currentTitle = computed(() => (route.meta && route.meta.title) || '')
const nickname = computed(() => userStore.nickname)
const role = computed(() => userStore.role || '')

const todayText = computed(() => {
  const d = new Date()
  const week = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'][d.getDay()]
  return `${d.getMonth() + 1}月${d.getDate()}日 ${week}`
})

const roleText = computed(() => {
  const map = { COUNSELOR: '心理服务人员', ADMIN: '系统管理员', STUDENT: '学生' }
  return map[userStore.role] || userStore.role
})

const avatarText = computed(() => (nickname.value || 'U').slice(0, 1).toUpperCase())

/* ---------------- 侧边栏菜单自定义 ---------------- */

const baseMenus = computed(() => permissionStore.menus)

// 初始化本角色的菜单偏好（切换账号时重新初始化）
watch(
  () => userStore.role,
  (r) => prefs.ensureMenuPref(r),
  { immediate: true }
)

const menuPref = computed(() => prefs.menuPrefOf(role.value))

const hiddenSet = computed(() => new Set((menuPref.value && menuPref.value.hidden) || []))

/** 按用户偏好排序后的完整菜单（编辑态包含隐藏项） */
let orderCacheKey = null
let orderCacheValue = null
const orderedMenus = computed(() => {
  const base = baseMenus.value
  const pref = menuPref.value
  if (!pref || !pref.order || !pref.order.length) {
    orderCacheKey = null
    orderCacheValue = base
    return base
  }
  // 顺序与显隐都没变时返回同一个数组引用，
  // 避免 vuedraggable 因引用变化反复触发 v-model 更新。
  const key = pref.order.join('|') + '#' + (pref.hidden || []).join('|')
  if (key === orderCacheKey && orderCacheValue) return orderCacheValue
  const map = new Map(base.map((m) => [m.path, m]))
  const ordered = pref.order.filter((p) => map.has(p)).map((p) => map.get(p))
  base.forEach((m) => {
    if (!pref.order.includes(m.path)) ordered.push(m)
  })
  orderCacheKey = key
  orderCacheValue = ordered
  return ordered
})

/** 正常态展示的菜单（剔除隐藏项） */
const visibleMenus = computed(() => orderedMenus.value.filter((m) => !hiddenSet.value.has(m.path)))

/** 拖拽绑定：编辑态写入顺序，退出编辑后落地 */
const menuItems = computed({
  get() {
    return menuEditing.value ? orderedMenus.value : visibleMenus.value
  },
  set(list) {
    const pref = menuPref.value || { order: [], hidden: [] }
    const order = list.map((m) => m.path)
    // 内容未变化时必须跳过写入：
    // 写入会让 orderedMenus 重算 → draggable 的 v-model 更新 → 再次回调本 setter，
    // 形成更新循环（Vue 会报 Maximum recursive updates 并打断渲染）。
    const cur = pref.order || []
    const same = cur.length === order.length && cur.every((p, i) => p === order[i])
    if (same) return
    prefs.saveMenuPref(role.value, {
      order,
      hidden: pref.hidden || []
    })
  }
})

function isHidden(path) {
  return hiddenSet.value.has(path)
}

function toggleVisible(path) {
  const pref = menuPref.value || { order: [], hidden: [] }
  const hidden = Array.isArray(pref.hidden) ? [...pref.hidden] : []
  const idx = hidden.indexOf(path)
  if (idx >= 0) hidden.splice(idx, 1)
  else hidden.push(path)
  prefs.saveMenuPref(role.value, {
    order: pref.order || orderedMenus.value.map((m) => m.path),
    hidden
  })
}

function toggleMenuEdit() {
  menuEditing.value = !menuEditing.value
  if (menuEditing.value) {
    collapsed.value = false
    // 抽屉带遮罩，会挡住整个页面；进入编辑态时自动关闭，方便直接操作侧边栏
    prefDrawer.value = false
    ElMessage.info('拖拽菜单调整顺序，点击眼睛图标隐藏菜单')
  }
}

function resetMenu() {
  prefs.resetMenuPref(role.value)
  ElMessage.success('菜单已恢复默认')
}

function go(path) {
  if (menuEditing.value) return
  router.push(path)
}

/* ---------------- 界面偏好 ---------------- */

const actionPosModel = computed({
  get: () => prefs.tableActionPos,
  set: (v) => prefs.setTableActionPos(v)
})

const densityModel = computed({
  get: () => prefs.density,
  set: (v) => prefs.setDensity(v)
})

/** 供页面重置自身布局 */
function resetLayout() {
  window.dispatchEvent(new CustomEvent('app:reset-layout'))
}
provide('resetLayout', resetLayout)
function emitResetLayout() {
  resetLayout()
  prefDrawer.value = false
  ElMessage.success('已恢复当前页面默认布局')
}

/* ---------------- 修改密码 ---------------- */

const pwdVisible = ref(false)
const pwdSubmitting = ref(false)
const pwdFormRef = ref(null)
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度 6-20 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== pwdForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

async function onCommand(cmd) {
  if (cmd === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
    } catch (e) {
      return
    }
    await userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  } else if (cmd === 'password') {
    pwdForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
    pwdVisible.value = true
  } else if (cmd === 'prefs') {
    prefDrawer.value = true
  }
}

async function submitPassword() {
  if (!pwdFormRef.value) return
  try {
    await pwdFormRef.value.validate()
  } catch (e) {
    return
  }
  pwdSubmitting.value = true
  try {
    await updatePassword({ oldPassword: pwdForm.value.oldPassword, newPassword: pwdForm.value.newPassword })
    ElMessage.success('密码修改成功')
    pwdVisible.value = false
  } finally {
    pwdSubmitting.value = false
  }
}

onMounted(() => {
  prefs.applyDensity()
})

/* ---------------- 按角色切换主题 ---------------- */
// 管理员端默认松石绿，心理咨询师端默认晨曦橙；用户也可在「界面设置」里
// 手动挑选其他风格或自定义配色（自定义后两角色共用同一套配色）。
// 主题令牌由主题中心以内联样式写入 html，优先级高于 CSS 选择器，无需刷新页面。
watch(
  () => userStore.role,
  (r) => {
    const root = document.documentElement
    if (r) root.setAttribute('data-role', r)
    else root.removeAttribute('data-role')
    // 应用主题：presetId 为 auto 时按角色自动匹配预设风格
    themeStore.applyTheme(r)
  },
  { immediate: true }
)
</script>

<style scoped>
.layout {
  height: 100%;
  background: var(--bg-app);
}

/* ---------- 侧边栏 ---------- */
.layout-aside {
  background: var(--aside-bg);
  transition: width 0.25s var(--ease-standard);
  overflow-x: hidden;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  box-shadow: 1px 0 0 rgba(255, 255, 255, 0.05);
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 0 20px;
  color: #fff;
  flex-shrink: 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}
.logo.is-collapsed {
  justify-content: center;
  padding: 0;
}
.logo-mark {
  width: 32px;
  height: 32px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-md);
  color: var(--brand-900);
  background: var(--aside-accent);
}
.logo-text {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
  overflow: hidden;
}
.logo-title {
  font-size: 14.5px;
  font-weight: 600;
  letter-spacing: 0.01em;
  white-space: nowrap;
}
.logo-sub {
  font-size: 9.5px;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  color: rgba(255, 255, 255, 0.38);
  white-space: nowrap;
}

/* 菜单编辑提示 */
.menu-editing-tip {
  display: flex;
  align-items: center;
  gap: 7px;
  margin: 12px 12px 2px;
  padding: 7px 8px 7px 10px;
  border-radius: var(--radius-md);
  background: var(--aside-accent-soft);
  border: 1px solid var(--aside-accent-line);
  color: var(--aside-accent);
  font-size: 12px;
  line-height: 1.4;
}
.tip-text {
  flex: 1;
  min-width: 0;
}
.tip-done {
  flex-shrink: 0;
  padding: 2px 9px;
  border: 1px solid var(--aside-accent-line);
  border-radius: var(--radius-xs);
  background: var(--aside-accent-soft);
  color: var(--aside-accent);
  font-size: 12px;
  cursor: pointer;
  transition: background-color var(--duration-short) var(--ease-standard);
}
.tip-done:hover {
  background: var(--aside-accent-line);
}

/* 菜单 */
.layout-menu {
  flex: 1;
  padding: 14px 0 20px;
  overflow-y: auto;
}
.menu-list {
  display: block;
}
.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  height: 42px;
  margin: 2px 10px;
  padding: 0 12px;
  border-radius: var(--radius-md);
  color: rgba(255, 255, 255, 0.66);
  font-size: 14px;
  text-decoration: none;
  position: relative;
  transition: background-color var(--duration-short) var(--ease-standard),
    color var(--duration-short) var(--ease-standard),
    opacity var(--duration-short) var(--ease-standard);
}
.nav-item:hover {
  background: rgba(255, 255, 255, 0.07);
  color: #fff;
}
.nav-icon {
  font-size: 17px;
  color: rgba(255, 255, 255, 0.45);
  transition: color var(--duration-short) var(--ease-standard);
  flex-shrink: 0;
}
.nav-item:hover .nav-icon {
  color: var(--aside-accent);
}
.nav-text {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.nav-item.is-active {
  background: rgba(255, 255, 255, 0.11);
  color: #fff;
  font-weight: 600;
}
.nav-item.is-active .nav-icon {
  color: var(--aside-accent);
}
.nav-item.is-active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 18px;
  border-radius: 0 3px 3px 0;
  background: var(--aside-accent);
}
/* 编辑态：隐藏的菜单降透明 */
.nav-item.is-hidden {
  opacity: 0.4;
}
.nav-item.is-hidden .nav-text {
  text-decoration: line-through;
}
.nav-tools {
  display: flex;
  align-items: center;
  gap: 2px;
  flex-shrink: 0;
}
.layout-menu :deep(.drag-handle) {
  color: rgba(255, 255, 255, 0.5);
}
.layout-menu :deep(.drag-handle:hover) {
  color: var(--aside-accent);
  background: rgba(255, 255, 255, 0.1);
}
.nav-eye {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  padding: 0;
  border: none;
  border-radius: var(--radius-xs);
  background: transparent;
  color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  transition: color var(--duration-short) var(--ease-standard),
    background-color var(--duration-short) var(--ease-standard);
}
.nav-eye:hover {
  color: var(--aside-accent);
  background: rgba(255, 255, 255, 0.1);
}

/* 折叠态菜单：仅显示图标 */
.nav-item-collapsed {
  justify-content: center;
  padding: 0;
  margin: 2px 12px;
}
.nav-item-collapsed .nav-icon {
  font-size: 18px;
}

/* 侧边栏底部文案 */
.aside-foot {
  padding: 16px 20px 20px;
  margin: 0 12px 16px;
  border-radius: var(--radius-lg);
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.06);
  flex-shrink: 0;
}
.aside-foot-role {
  font-size: 12px;
  font-weight: 600;
  color: var(--aside-accent);
  letter-spacing: 0.03em;
}
.aside-foot-text {
  margin-top: 4px;
  font-size: 11px;
  line-height: 1.5;
  color: rgba(255, 255, 255, 0.46);
}

/* ---------- 顶栏 ---------- */
.layout-body {
  min-width: 0;
}
.layout-header {
  height: 58px;
  padding: 0 24px;
  background: rgba(255, 255, 255, 0.82);
  backdrop-filter: saturate(180%) blur(14px);
  -webkit-backdrop-filter: saturate(180%) blur(14px);
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--border);
  position: sticky;
  top: 0;
  z-index: 10;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 14px;
}
.collapse-btn {
  font-size: 19px;
  cursor: pointer;
  color: var(--text-2);
  padding: 6px;
  border-radius: var(--radius-sm);
  transition: background-color var(--duration-short) var(--ease-standard),
    color var(--duration-short) var(--ease-standard);
}
.collapse-btn:hover {
  background: var(--brand-050);
  color: var(--brand-600);
}
.header-left :deep(.el-breadcrumb) {
  font-size: 13px;
}
.header-left :deep(.el-breadcrumb__inner) {
  color: var(--text-3);
  font-weight: 400;
}
.header-left :deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
  color: var(--text-1);
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}
.header-date {
  font-size: 12px;
  color: var(--text-3);
  padding-right: var(--space-4);
  border-right: 1px solid var(--border);
}
.header-icon-btn {
  font-size: 17px;
  cursor: pointer;
  color: var(--text-2);
  padding: 7px;
  border-radius: var(--radius-sm);
  transition: background-color var(--duration-short) var(--ease-standard),
    color var(--duration-short) var(--ease-standard);
}
.header-icon-btn:hover {
  background: var(--brand-050);
  color: var(--brand-600);
}
.header-right .user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 4px 10px 4px 4px;
  border-radius: var(--radius-pill);
  transition: background-color var(--duration-short) var(--ease-standard);
}
.header-right .user-info:hover {
  background: var(--brand-050);
}
.user-avatar {
  background: var(--brand-600);
  color: #fff;
  font-weight: 600;
}
.user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}
.user-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-1);
}
.user-role {
  font-size: 11px;
  color: var(--text-3);
}
.user-caret {
  font-size: 12px;
  color: var(--text-3);
}

/* ---------- 内容区 ---------- */
.layout-main {
  background: var(--bg-app);
  padding: 24px 26px 36px;
  overflow: auto;
}

/* 路由切换过渡 */
.fade-slide-enter-active {
  transition: opacity var(--duration-medium) var(--ease-standard),
    transform var(--duration-medium) var(--ease-standard);
}
.fade-slide-leave-active {
  transition: opacity 120ms var(--ease-standard);
}
.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(8px);
}
.fade-slide-leave-to {
  opacity: 0;
}

/* ---------- 界面设置抽屉 ---------- */
.pref-section {
  padding-bottom: var(--space-6);
  margin-bottom: var(--space-6);
  border-bottom: 1px solid var(--border);
}
.pref-section:last-child {
  border-bottom: none;
}
.pref-label {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-1);
  margin-bottom: 4px;
}
.pref-hint {
  font-size: 12.5px;
  color: var(--text-3);
  line-height: 1.6;
  margin-bottom: var(--space-3);
}
.pref-segment {
  display: flex;
}
.pref-segment :deep(.el-radio-button__inner) {
  width: 100%;
}
.pref-actions {
  display: flex;
  align-items: center;
  gap: var(--space-2);
}

/* 窄屏适配 */
@media (max-width: 900px) {
  .header-date {
    display: none;
  }
  .layout-main {
    padding: 16px 14px 24px;
  }
}
</style>
