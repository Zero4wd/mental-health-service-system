<template>
  <div class="theme-picker">
    <!-- ---------- 预设风格 ---------- -->
    <div class="tp-block">
      <div class="tp-head">
        <span class="tp-label">主题风格</span>
        <span class="tp-current">{{ currentLabel }}</span>
      </div>

      <div class="tp-grid">
        <!-- 跟随角色默认 -->
        <button
          type="button"
          class="tp-card is-auto"
          :class="{ 'is-active': theme.presetId === 'auto' }"
          @click="choose('auto')"
        >
          <span class="tp-swatches">
            <i v-for="c in autoSwatches" :key="c" :style="{ background: c }"></i>
          </span>
          <span class="tp-name">跟随角色</span>
          <span class="tp-desc">{{ autoDesc }}</span>
        </button>

        <!-- 各预设风格 -->
        <button
          v-for="p in theme.presets"
          :key="p.id"
          type="button"
          class="tp-card"
          :class="{ 'is-active': theme.presetId === p.id }"
          @click="choose(p.id)"
        >
          <span class="tp-swatches">
            <i v-for="c in swatchesOf(p)" :key="c" :style="{ background: c }"></i>
          </span>
          <span class="tp-name">{{ p.name }}</span>
          <span class="tp-desc">{{ p.desc }}</span>
        </button>
      </div>
    </div>

    <!-- ---------- 自定义配色 ---------- -->
    <div class="tp-block">
      <div class="tp-head">
        <span class="tp-label">自定义配色</span>
        <el-button link type="primary" size="small" :disabled="!theme.hasCustom" @click="resetCustom">
          重置自定义
        </el-button>
      </div>
      <p class="tp-hint">
        微调任意一项即可改变整个网页配色，其余色阶与图表色板会自动派生，始终保持协调。
      </p>

      <div class="tp-slots">
        <div v-for="slot in slots" :key="slot.key" class="tp-slot" :data-slot="slot.key">
          <el-color-picker
            :model-value="colors[slot.key]"
            size="small"
            :predefine="predefined"
            @click="activeSlotKey = slot.key"
            @change="(v) => onChange(slot.key, v)"
          />
          <div class="tp-slot-meta">
            <span class="tp-slot-label">{{ slot.label }}</span>
            <span class="tp-slot-desc">{{ slot.desc }}</span>
          </div>
          <span class="tp-slot-hex">{{ (colors[slot.key] || '').toUpperCase() }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { useThemeStore, CUSTOM_SLOTS } from '@/stores/theme'
import { ROLE_DEFAULT_THEME, getPreset } from '@/utils/theme-presets'

const theme = useThemeStore()
const slots = CUSTOM_SLOTS

/** 主题已应用，通知父组件收起浮层 */
const emit = defineEmits(['applied'])

const colors = computed(() => theme.effectiveColors)

/** 当前打开的取色器归属槽位（取色面板 teleport 到 body，无法就近查找） */
const activeSlotKey = ref('')

/** 当前角色与跟随目标（角色由主题中心维护，保持响应式） */
const role = computed(() => theme.role || '')

const currentLabel = computed(() => {
  if (theme.presetId === 'auto') return '跟随角色默认'
  const p = getPreset(theme.presetId)
  return p ? p.name : '跟随角色默认'
})

/** 跟随角色时展示的色带 */
const autoSwatches = computed(() => {
  const id = ROLE_DEFAULT_THEME[role.value] || 'teal'
  const p = getPreset(id)
  return p ? [p.colors.brand, p.colors.accent, p.colors.aside, p.colors.bg] : []
})

const autoDesc = computed(() => {
  const id = ROLE_DEFAULT_THEME[role.value] || 'teal'
  const p = getPreset(id)
  return p ? `当前：${p.name}` : '按角色自动匹配'
})

/** 预设色带：主色 / 强调色 / 侧栏 / 底色 */
function swatchesOf(p) {
  return [p.colors.brand, p.colors.accent, p.colors.aside, p.colors.bg]
}

const predefined = [
  '#2f7a6c',
  '#e8612c',
  '#3f5fbf',
  '#7a4fbf',
  '#4f8a5b',
  '#c05b7c',
  '#4a5568',
  '#d8942f',
  '#d05a4e',
  '#5b7fa6'
]

function choose(id) {
  theme.setPreset(id)
  emit('applied')
}

function onChange(key, value) {
  if (!value) return
  const next = String(value).toLowerCase()
  const cur = (theme.effectiveColors[key] || '').toLowerCase()
  if (next === cur) return
  theme.setCustomColor(key, value)
  emit('applied')
}

/**
 * 预置色块点击即时生效。
 * Element Plus 的取色器默认只在点「确定」时才提交 change 事件，
 * 这里在捕获阶段拦截预置色点击，直接写入自定义配色，做到点一下就换色。
 * 取色面板被 teleport 到 body，不在 .tp-slot 内，因此用打开面板的取色器归属判断槽位。
 */
function handleDocClick(e) {
  const target = e.target
  if (!target || !target.closest) return
  const btn = target.closest('.el-color-predefine__color-selector')
  if (!btn) return
  const label = btn.getAttribute('aria-label') || ''
  const m = label.match(/#([0-9a-fA-F]{6})/)
  if (!m) return
  const key = activeSlotKey.value
  if (!key) return
  onChange(key, '#' + m[1])
}

onMounted(() => document.addEventListener('click', handleDocClick, true))
onBeforeUnmount(() => document.removeEventListener('click', handleDocClick, true))

function resetCustom() {
  theme.resetCustom()
  ElMessage.success('已恢复所选主题的默认配色')
}
</script>

<style scoped>
.theme-picker {
  display: flex;
  flex-direction: column;
  gap: var(--space-6);
}

.tp-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: var(--space-3);
  margin-bottom: var(--space-2);
}

.tp-label {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-1);
}

.tp-current {
  font-size: 12px;
  color: var(--brand-600);
  font-weight: 600;
}

.tp-hint {
  margin: 0 0 var(--space-3);
  font-size: 12.5px;
  line-height: 1.65;
  color: var(--text-3);
}

/* ---------- 预设卡片 ---------- */
.tp-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.tp-card {
  display: flex;
  flex-direction: column;
  gap: 3px;
  padding: 10px 11px 11px;
  border-radius: var(--radius-lg);
  border: 1px solid var(--border);
  background: var(--surface);
  cursor: pointer;
  text-align: left;
  font-family: inherit;
  transition: border-color var(--duration-short) var(--ease-standard),
    box-shadow var(--duration-short) var(--ease-standard),
    transform var(--duration-short) var(--ease-standard);
}

.tp-card:hover {
  border-color: var(--brand-300);
  transform: translateY(-1px);
  box-shadow: var(--shadow-sm);
}

.tp-card.is-active {
  border-color: var(--brand-600);
  box-shadow: 0 0 0 2px var(--shadow-brand-soft);
}

.tp-card.is-auto {
  border-style: dashed;
}

.tp-swatches {
  display: flex;
  gap: 4px;
  margin-bottom: 5px;
}

.tp-swatches i {
  flex: 1;
  height: 16px;
  border-radius: var(--radius-xs);
  border: 1px solid rgba(0, 0, 0, 0.06);
}

.tp-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-1);
}

.tp-desc {
  font-size: 11px;
  line-height: 1.4;
  color: var(--text-3);
}

/* ---------- 自定义项 ---------- */
.tp-slots {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.tp-slot {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  border-radius: var(--radius-md);
  border: 1px solid var(--border);
  background: var(--surface-muted);
}

.tp-slot-meta {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  line-height: 1.35;
}

.tp-slot-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-1);
}

.tp-slot-desc {
  font-size: 11px;
  color: var(--text-3);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.tp-slot-hex {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--text-2);
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: var(--radius-xs);
  padding: 3px 6px;
  flex-shrink: 0;
}
</style>
