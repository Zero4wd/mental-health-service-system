<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>预约管理</h2>
        <div class="header-sub">处理学生提交的咨询预约，确认时间安排并记录每次服务。</div>
      </div>
      <div class="header-ops">
        <el-select v-model="query.status" placeholder="预约状态" clearable style="width: 140px" @change="load(1)">
          <el-option label="待确认" :value="0" />
          <el-option label="已确认" :value="1" />
          <el-option label="已完成" :value="2" />
          <el-option label="已取消" :value="3" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="load(1)">查询</el-button>
        <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
      </div>
    </div>

    <div class="stat-grid">
      <div class="stat-card stat-teal">
        <div class="stat-icon"><el-icon><Tickets /></el-icon></div>
        <div class="stat-body">
          <div class="stat-value">{{ total }}</div>
          <div class="stat-label">预约总数</div>
        </div>
      </div>
      <div class="stat-card stat-amber">
        <div class="stat-icon"><el-icon><Clock /></el-icon></div>
        <div class="stat-body">
          <div class="stat-value">{{ statusCount[0] }}</div>
          <div class="stat-label">待确认</div>
        </div>
      </div>
      <div class="stat-card stat-blue">
        <div class="stat-icon"><el-icon><Calendar /></el-icon></div>
        <div class="stat-body">
          <div class="stat-value">{{ statusCount[1] }}</div>
          <div class="stat-label">已确认</div>
        </div>
      </div>
      <div class="stat-card stat-green">
        <div class="stat-icon"><el-icon><CircleCheck /></el-icon></div>
        <div class="stat-body">
          <div class="stat-value">{{ statusCount[2] }}</div>
          <div class="stat-label">已完成</div>
        </div>
      </div>
    </div>

    <div class="page-card mt-16">
      <div class="panel-title">
        预约记录
        <span class="panel-extra">共 {{ total }} 条</span>
      </div>
      <el-table :data="rows" v-loading="loading" class="data-table" empty-text="暂无预约记录">
        <el-table-column v-if="actionFixed === 'left'" label="操作" width="260" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="success" link @click="confirm(row)">确认</el-button>
            <el-button v-if="row.status === 1" type="primary" link @click="complete(row)">完成</el-button>
            <el-button v-if="row.status === 0 || row.status === 1" type="danger" link @click="cancel(row)">取消</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column label="学生ID" prop="userId" width="100" />
        <el-table-column label="预约时间" width="160" :formatter="(r) => formatDateTime(r.appointmentTime)" />
        <el-table-column prop="reason" label="预约事由" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)">{{ appointmentStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="actionFixed === 'right'" label="操作" width="260" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="success" link @click="confirm(row)">确认</el-button>
            <el-button v-if="row.status === 1" type="primary" link @click="complete(row)">完成</el-button>
            <el-button v-if="row.status === 0 || row.status === 1" type="danger" link @click="cancel(row)">取消</el-button>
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
  </div>
</template>

<script setup>
import { useTablePrefs } from '@/composables/useTablePrefs'
import { onMounted, reactive, ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Tickets, Clock, Calendar, CircleCheck } from '@element-plus/icons-vue'
import { getCounselorAppointments, confirmAppointment, completeAppointment, cancelAppointmentByCounselor } from '@/api/counselor'
import { formatDateTime, appointmentStatusText } from '@/utils/format'

const { actionFixed, actionAlign } = useTablePrefs()

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, status: undefined })

/** 当前页各状态计数（统计卡随筛选联动） */
const statusCount = computed(() => {
  const c = [0, 0, 0, 0]
  rows.value.forEach((r) => {
    if (r.status >= 0 && r.status <= 3) c[r.status] += 1
  })
  return c
})

function statusTag(status) {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

async function load(page = 1) {
  query.page = page
  loading.value = true
  try {
    const res = await getCounselorAppointments({ ...query })
    rows.value = res.list || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.status = undefined
  load(1)
}

async function confirm(row) {
  try {
    await ElMessageBox.confirm('确认接受该预约？', '确认预约', { type: 'warning' })
  } catch {
    return
  }
  await confirmAppointment(row.id)
  ElMessage.success('已确认预约')
  load(query.page)
}

async function complete(row) {
  try {
    await ElMessageBox.confirm('确认该次咨询已完成？', '完成预约', { type: 'warning' })
  } catch {
    return
  }
  await completeAppointment(row.id)
  ElMessage.success('已标记完成')
  load(query.page)
}

async function cancel(row) {
  let value = ''
  try {
    const res = await ElMessageBox.prompt('请输入取消原因（可选）', `取消预约 #${row.id}`, {
      confirmButtonText: '确认取消',
      cancelButtonText: '返回',
      inputPlaceholder: '取消原因'
    })
    value = res.value || ''
  } catch {
    return
  }
  await cancelAppointmentByCounselor(row.id, value)
  ElMessage.success('预约已取消')
  load(query.page)
}

onMounted(() => load(1))
</script>
