import { defineStore } from 'pinia'
import { getRole } from '@/utils/auth'

// 角色权限矩阵（RBAC）：
// 心理服务人员（COUNSELOR）：工作台/预约管理/咨询安排/咨询服务/学生数据/重点关注/资源管理/回访管理/服务统计
// 管理员（ADMIN）：用户管理/服务人员管理/量表管理/知识管理/内容审核/服务管理/服务参数配置/数据统计/系统配置/权限管理/系统日志
export const MENU_CONFIG = {
  COUNSELOR: {
    title: '心理服务人员端',
    menus: [
      { path: '/counselor/workbench', title: '工作台', icon: 'HomeFilled' },
      { path: '/counselor/appointments', title: '预约管理', icon: 'Calendar' },
      { path: '/counselor/schedule', title: '咨询安排', icon: 'Clock' },
      { path: '/counselor/consultation', title: '咨询服务', icon: 'ChatDotRound' },
      { path: '/counselor/students', title: '学生数据', icon: 'User' },
      { path: '/counselor/focus-students', title: '重点关注', icon: 'Warning' },
      { path: '/counselor/resources', title: '资源管理', icon: 'FolderOpened' },
      { path: '/counselor/followups', title: '回访管理', icon: 'Phone' },
      { path: '/counselor/stats', title: '服务统计', icon: 'TrendCharts' }
    ]
  },
  ADMIN: {
    title: '管理员端',
    menus: [
      { path: '/admin/users', title: '用户管理', icon: 'UserFilled' },
      { path: '/admin/counselors', title: '服务人员管理', icon: 'Avatar' },
      { path: '/admin/scales', title: '量表管理', icon: 'EditPen' },
      { path: '/admin/knowledge', title: '知识管理', icon: 'Reading' },
      { path: '/admin/reviews', title: '内容审核', icon: 'Checked' },
      { path: '/admin/service', title: '服务管理', icon: 'OfficeBuilding' },
      { path: '/admin/service-config', title: '服务参数配置', icon: 'Tools' },
      { path: '/admin/stats', title: '数据统计', icon: 'DataAnalysis' },
      { path: '/admin/configs', title: '系统配置', icon: 'Setting' },
      { path: '/admin/ai-config', title: 'AI 对话配置', icon: 'Cpu' },
      { path: '/admin/permissions', title: '权限管理', icon: 'Lock' },
      { path: '/admin/logs', title: '系统日志', icon: 'Document' }
    ]
  }
}

export const usePermissionStore = defineStore('permission', {
  state: () => ({
    role: getRole() || ''
  }),
  getters: {
    menus: (state) => {
      const cfg = MENU_CONFIG[state.role]
      return cfg ? cfg.menus : []
    },
    moduleTitle: (state) => {
      const cfg = MENU_CONFIG[state.role]
      return cfg ? cfg.title : ''
    }
  },
  actions: {
    setRole(role) {
      this.role = role
    }
  }
})
