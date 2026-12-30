<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>学生数据</h2>
        <div class="header-sub">已获授权的学生数据（隐私受控）。学生完成授权后，可在此查看其测评与咨询记录。</div>
      </div>
      <div class="header-ops">
        <el-tag type="info" effect="plain">{{ studentIds.length }} 位学生已授权</el-tag>
      </div>
    </div>

    <div class="page-card">
      <div class="panel-title">
        已授权学生列表
        <span class="panel-extra">点击卡片查看心理数据</span>
      </div>
      <div v-loading="loading" class="student-grid" v-if="studentIds.length">
        <button
          v-for="sid in studentIds"
          :key="sid"
          type="button"
          class="student-cell"
          @click="loadData(sid)"
        >
          <span class="student-avatar">#{{ sid }}</span>
          <span class="student-name">学生 {{ sid }}</span>
          <span class="student-action">查看心理数据</span>
        </button>
      </div>
      <el-empty v-else-if="!loading" description="暂无已授权的学生数据，请学生先在本系统进行授权" />
    </div>

    <el-drawer v-model="detailVisible" title="学生心理数据" size="560px">
      <template v-if="detail">
        <el-descriptions :column="1" border title="基本信息">
          <el-descriptions-item label="学生ID">{{ detail.user?.id }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ detail.user?.nickname || detail.user?.realName || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="学号">{{ detail.user?.studentNo || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="学院">{{ detail.user?.college || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="年级">{{ detail.user?.grade || '未填写' }}</el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">测评记录</el-divider>
        <el-table :data="detail.scaleRecords || []" size="small" class="data-table" empty-text="暂无测评记录">
          <el-table-column prop="scaleName" label="量表" show-overflow-tooltip />
          <el-table-column prop="score" label="得分" width="80" />
          <el-table-column label="测评时间" :formatter="(r) => formatDateTime(r.createTime)" />
        </el-table>

        <el-divider content-position="left">咨询记录</el-divider>
        <el-table :data="detail.consultations || []" size="small" class="data-table" empty-text="暂无咨询记录">
          <el-table-column prop="id" label="编号" width="70" />
          <el-table-column prop="summary" label="咨询总结" show-overflow-tooltip />
          <el-table-column label="时间" :formatter="(r) => formatDateTime(r.createTime)" />
        </el-table>

        <el-divider content-position="left">求助记录</el-divider>
        <el-table :data="detail.helpRequests || []" size="small" class="data-table" empty-text="暂无求助记录">
          <el-table-column prop="id" label="编号" width="70" />
          <el-table-column prop="content" label="求助内容" show-overflow-tooltip />
        </el-table>
      </template>
      <el-empty v-else description="暂无数据" />
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getAuthorizedStudents, getStudentData } from '@/api/counselor'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const studentIds = ref([])
const detailVisible = ref(false)
const detail = ref(null)

async function load() {
  loading.value = true
  try {
    studentIds.value = (await getAuthorizedStudents()) || []
  } finally {
    loading.value = false
  }
}

async function loadData(sid) {
  detailVisible.value = true
  detail.value = null
  try {
    detail.value = await getStudentData(sid)
  } catch (e) {
    detailVisible.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.student-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(210px, 1fr));
  gap: 14px;
  padding: 6px 0;
}
.student-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px 16px 16px;
  border: 1px solid var(--border);
  border-radius: var(--radius-lg);
  background: var(--surface);
  cursor: pointer;
  font: inherit;
  text-align: center;
  transition: border-color var(--duration-medium) var(--ease-standard),
    box-shadow var(--duration-medium) var(--ease-standard),
    transform var(--duration-medium) var(--ease-spring);
}
.student-cell:hover {
  border-color: var(--brand-300);
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}
.student-avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border-radius: var(--radius-pill);
  background: var(--brand-100);
  color: var(--brand-700);
  font-size: 14px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}
.student-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-1);
}
.student-action {
  font-size: 12.5px;
  color: var(--brand-600);
  font-weight: 500;
}
</style>
