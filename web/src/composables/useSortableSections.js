import { ref, computed, watch, onMounted, onBeforeUnmount } from 'vue'
import { usePrefsStore } from '@/stores/prefs'
import { useUserStore } from '@/stores/user'

/**
 * 工作台区块拖拽排序
 *
 * 用法：
 *   const { sections, reset } = useSortableSections('counselor-workbench', () => [
 *     { id: 'stat-appointments', ... },
 *     { id: 'stat-help', ... }
 *   ])
 *
 * 顺序按「角色 + 页面」持久化到 localStorage，
 * 顶栏「界面设置 → 恢复当前页布局」可一键还原默认顺序。
 */
export function useSortableSections(pageKey, buildSections) {
  const prefs = usePrefsStore()
  const userStore = useUserStore()

  const role = computed(() => userStore.role || 'GUEST')
  const sections = ref([])
  const ready = ref(false)

  /** 按已保存的顺序重排；保存中没有的新区块追加到末尾 */
  function applySavedOrder(all) {
    const saved = prefs.dashOrder(role.value, pageKey)
    if (!saved || !saved.length) return all
    const rank = new Map(saved.map((id, i) => [id, i]))
    return all
      .slice()
      .sort((a, b) => {
        const ra = rank.has(a.id) ? rank.get(a.id) : Number.MAX_SAFE_INTEGER
        const rb = rank.has(b.id) ? rank.get(b.id) : Number.MAX_SAFE_INTEGER
        return ra - rb
      })
  }

  function init() {
    sections.value = applySavedOrder(buildSections())
  }

  watch(
    sections,
    (val) => {
      if (!ready.value) return
      prefs.saveDashOrder(role.value, pageKey, val.map((s) => s.id))
    },
    { deep: true }
  )

  /** 恢复该页默认顺序 */
  function reset() {
    prefs.resetDashOrder(role.value, pageKey)
    sections.value = buildSections()
  }

  function onGlobalReset() {
    reset()
  }

  onMounted(() => {
    init()
    ready.value = true
    window.addEventListener('app:reset-layout', onGlobalReset)
  })

  onBeforeUnmount(() => {
    window.removeEventListener('app:reset-layout', onGlobalReset)
  })

  return { sections, reset }
}
