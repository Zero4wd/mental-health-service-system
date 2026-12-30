<template>
  <div class="page-card home">
    <el-empty description="欢迎使用大学生心理健康辅助服务系统" />
    <div class="home-actions">
      <el-button type="primary" @click="goWorkbench">进入工作台</el-button>
    </div>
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
function goWorkbench() {
  router.push(roleHome[getRole()] || '/home')
}
</script>

<style scoped>
.home {
  min-height: 70vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
.home-actions {
  margin-top: 10px;
}
</style>
