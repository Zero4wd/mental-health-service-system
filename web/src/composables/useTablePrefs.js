import { computed } from 'vue'
import { usePrefsStore } from '@/stores/prefs'

/**
 * 表格界面偏好
 * - actionFixed：操作列停靠位置（right / left），可在「界面设置」中切换
 * - actionAlign：操作列对齐方式，随停靠位置联动
 *
 * 用法：
 *   const { actionFixed, actionAlign } = useTablePrefs()
 *   <el-table-column label="操作" :fixed="actionFixed" :align="actionAlign" />
 */
export function useTablePrefs() {
  const prefs = usePrefsStore()
  return {
    actionFixed: computed(() => prefs.actionFixed),
    actionAlign: computed(() => prefs.actionAlign)
  }
}
