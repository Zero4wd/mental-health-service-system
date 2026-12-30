<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>咨询服务</h2>
        <div class="header-sub">每次一对一咨询的服务过程与总结归档，双击行可快速查看详情。</div>
      </div>
      <div class="header-ops">
        <el-button type="primary" :icon="Search" @click="load(1)">刷新</el-button>
      </div>
    </div>
    <div class="page-card">
      <div class="panel-title">
        咨询记录
        <span class="panel-extra">共 {{ total }} 条</span>
      </div>
      <el-table :data="rows" v-loading="loading" class="data-table" empty-text="暂无咨询记录" @row-dblclick="openDetail">
        <el-table-column v-if="actionFixed === 'left'" label="操作" width="110" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <el-button type="primary" link @click="openDetail(row)">详情</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column label="学生ID" prop="userId" width="100" />
        <el-table-column label="关联预约" prop="appointmentId" width="100" />
        <el-table-column prop="serviceProcess" label="服务过程" min-width="220" show-overflow-tooltip />
        <el-table-column prop="summary" label="咨询总结" min-width="220" show-overflow-tooltip />
        <el-table-column label="创建时间" width="160" :formatter="(r) => formatDateTime(r.createTime)" />
        <el-table-column v-if="actionFixed === 'right'" label="操作" width="110" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <el-button type="primary" link @click="openDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        class="pager"
        background
        layout="total, prev, pager, next"
        :total="total"
        :page-size="query.size"
        :current-page="query.page"
        @current-change="load"
      />
    </div>

    <el-drawer v-model="detailVisible" title="咨询记录详情" size="480px">
      <el-descriptions v-if="detail" :column="1" border>
        <el-descriptions-item label="编号">{{ detail.id }}</el-descriptions-item>
        <el-descriptions-item label="学生ID">{{ detail.userId }}</el-descriptions-item>
        <el-descriptions-item label="服务人员ID">{{ detail.counselorId }}</el-descriptions-item>
        <el-descriptions-item label="关联预约">{{ detail.appointmentId }}</el-descriptions-item>
        <el-descriptions-item label="服务过程">{{ detail.serviceProcess }}</el-descriptions-item>
        <el-descriptions-item label="咨询总结">{{ detail.summary }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(detail.createTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-drawer>
  </div>
</template>

<script setup>
import { useTablePrefs } from '@/composables/useTablePrefs'
import { onMounted, reactive, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { getCounselorConsultations, getConsultationDetail } from '@/api/counselor'
import { formatDateTime } from '@/utils/format'

const { actionFixed, actionAlign } = useTablePrefs()

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10 })
const detailVisible = ref(false)
const detail = ref(null)

async function load(page = 1) {
  query.page = page
  loading.value = true
  try {
    const res = await getCounselorConsultations({ page: query.page, size: query.size })
    rows.value = res.list || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

async function openDetail(row) {
  detail.value = await getConsultationDetail(row.id)
  detailVisible.value = true
}

onMounted(() => load(1))
</script>
