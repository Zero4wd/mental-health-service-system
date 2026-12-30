<template>
  <div class="page-card">
    <el-result icon="warning" title="无权限访问" sub-title="当前账号无权访问该页面，如有疑问请联系系统管理员">
      <template #extra>
        <el-button type="primary" @click="goHome">返回首页</el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { getRole } from '@/utils/auth'

const router = useRouter()
const roleHome = {
  COUNSELOR: '/counselor/workbench',
  ADMIN: '/admin/users',
  STUDENT: '/home'
}
function goHome() {
  router.push(roleHome[getRole()] || '/login')
}
</script>
