import { createRouter, createWebHistory } from 'vue-router'
import { getToken, getRole, clearAuth } from '@/utils/auth'
import { ElMessage } from 'element-plus'

// 静态路由：登录页 + 布局框架
const Layout = () => import('@/layout/Layout.vue')

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/forget',
    name: 'ForgetPassword',
    component: () => import('@/views/login/ForgetPassword.vue'),
    meta: { title: '找回密码' }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/home/Home.vue'),
        meta: { title: '首页', roles: ['COUNSELOR', 'ADMIN'] }
      },
      // ---------- 心理服务人员端 ----------
      {
        path: 'counselor/workbench',
        name: 'CounselorWorkbench',
        component: () => import('@/views/counselor/Workbench.vue'),
        meta: { title: '工作台', roles: ['COUNSELOR'] }
      },
      {
        path: 'counselor/appointments',
        name: 'CounselorAppointments',
        component: () => import('@/views/counselor/AppointmentManage.vue'),
        meta: { title: '预约管理', roles: ['COUNSELOR'] }
      },
      {
        path: 'counselor/schedule',
        name: 'CounselorSchedule',
        component: () => import('@/views/counselor/Schedule.vue'),
        meta: { title: '咨询安排', roles: ['COUNSELOR'] }
      },
      {
        path: 'counselor/consultation',
        name: 'CounselorConsultation',
        component: () => import('@/views/counselor/ConsultationService.vue'),
        meta: { title: '咨询服务', roles: ['COUNSELOR'] }
      },
      {
        path: 'counselor/students',
        name: 'CounselorStudents',
        component: () => import('@/views/counselor/StudentData.vue'),
        meta: { title: '学生数据', roles: ['COUNSELOR'] }
      },
      {
        path: 'counselor/focus-students',
        name: 'CounselorFocusStudents',
        component: () => import('@/views/counselor/FocusStudents.vue'),
        meta: { title: '重点关注', roles: ['COUNSELOR'] }
      },
      {
        path: 'counselor/resources',
        name: 'CounselorResources',
        component: () => import('@/views/counselor/ResourceManage.vue'),
        meta: { title: '资源管理', roles: ['COUNSELOR'] }
      },
      {
        path: 'counselor/followups',
        name: 'CounselorFollowups',
        component: () => import('@/views/counselor/FollowUpManage.vue'),
        meta: { title: '回访管理', roles: ['COUNSELOR'] }
      },
      {
        path: 'counselor/stats',
        name: 'CounselorStats',
        component: () => import('@/views/counselor/ServiceStats.vue'),
        meta: { title: '服务统计', roles: ['COUNSELOR'] }
      },
      // ---------- 管理员端 ----------
      {
        path: 'admin/users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/UserManage.vue'),
        meta: { title: '用户管理', roles: ['ADMIN'] }
      },
      {
        path: 'admin/counselors',
        name: 'AdminCounselors',
        component: () => import('@/views/admin/CounselorManage.vue'),
        meta: { title: '服务人员管理', roles: ['ADMIN'] }
      },
      {
        path: 'admin/scales',
        name: 'AdminScales',
        component: () => import('@/views/admin/ScaleManage.vue'),
        meta: { title: '量表管理', roles: ['ADMIN'] }
      },
      {
        path: 'admin/knowledge',
        name: 'AdminKnowledge',
        component: () => import('@/views/admin/KnowledgeManage.vue'),
        meta: { title: '知识管理', roles: ['ADMIN'] }
      },
      {
        path: 'admin/reviews',
        name: 'AdminReviews',
        component: () => import('@/views/admin/ReviewManage.vue'),
        meta: { title: '内容审核', roles: ['ADMIN'] }
      },
      {
        path: 'admin/service',
        name: 'AdminService',
        component: () => import('@/views/admin/ServiceManage.vue'),
        meta: { title: '服务管理', roles: ['ADMIN'] }
      },
      {
        path: 'admin/service-config',
        name: 'AdminServiceConfig',
        component: () => import('@/views/admin/ServiceConfig.vue'),
        meta: { title: '服务参数配置', roles: ['ADMIN'] }
      },
      {
        path: 'admin/stats',
        name: 'AdminStats',
        component: () => import('@/views/admin/StatsOverview.vue'),
        meta: { title: '数据统计', roles: ['ADMIN'] }
      },
      {
        path: 'admin/configs',
        name: 'AdminConfigs',
        component: () => import('@/views/admin/ConfigManage.vue'),
        meta: { title: '系统配置', roles: ['ADMIN'] }
      },
      {
        path: 'admin/ai-config',
        name: 'AdminAiConfig',
        component: () => import('@/views/admin/AIConfig.vue'),
        meta: { title: 'AI 对话配置', roles: ['ADMIN'] }
      },
      {
        path: 'admin/permissions',
        name: 'AdminPermissions',
        component: () => import('@/views/admin/PermissionManage.vue'),
        meta: { title: '权限管理', roles: ['ADMIN'] }
      },
      {
        path: 'admin/logs',
        name: 'AdminLogs',
        component: () => import('@/views/admin/SystemLog.vue'),
        meta: { title: '系统日志', roles: ['ADMIN'] }
      }
    ]
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('@/views/error/403.vue'),
    meta: { title: '无权限' }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/403.vue'),
    meta: { title: '页面不存在' }
  }
]

// 未登录可访问白名单（登录页 + 找回密码页）
const whiteList = ['/login', '/forget']

const router = createRouter({
  history: createWebHistory(),
  routes
})

const roleHome = {
  COUNSELOR: '/counselor/workbench',
  ADMIN: '/admin/users'
}

// 登录守卫 + 角色权限控制（对应文档第 8 章角色权限矩阵）
router.beforeEach((to, from, next) => {
  document.title = (to.meta && to.meta.title ? to.meta.title + ' - ' : '') + '大学生心理健康辅助服务系统'

  const token = getToken()
  if (!token) {
    if (whiteList.includes(to.path)) {
      return next()
    }
    return next('/login')
  }

  if (to.path === '/login') {
    return next(roleHome[getRole()] || '/home')
  }

  const role = getRole()
  if (to.meta && to.meta.roles && to.meta.roles.length && !to.meta.roles.includes(role)) {
    ElMessage.warning('无权访问该页面')
    return next('/403')
  }

  next()
})

export default router
