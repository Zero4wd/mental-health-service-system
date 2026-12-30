<template>
  <div class="page">
    <div class="page-header">
      <h2>服务管理</h2>
      <div class="header-ops">
        <el-button type="primary" :icon="Refresh" @click="load">刷新数据</el-button>
      </div>
    </div>

    <el-row :gutter="16" class="stat-row">
      <el-col :span="8">
        <div class="stat-card stat-teal">
          <div class="stat-icon"><el-icon><Calendar /></el-icon></div>
          <div class="stat-body">
            <div class="stat-value">{{ stats.appointmentCount ?? 0 }}</div>
            <div class="stat-label">累计预约量</div>
          </div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stat-card stat-blue">
          <div class="stat-icon"><el-icon><EditPen /></el-icon></div>
          <div class="stat-body">
            <div class="stat-value">{{ stats.assessmentCount ?? 0 }}</div>
            <div class="stat-label">累计测评次数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stat-card stat-amber">
          <div class="stat-icon"><el-icon><Warning /></el-icon></div>
          <div class="stat-body">
            <div class="stat-value">{{ stats.pendingHelpCount ?? 0 }}</div>
            <div class="stat-label">待处理求助</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="mt-16">
      <el-col :span="12">
        <div class="page-card">
          <div class="panel-title">今日情绪打卡</div>
          <div class="big-num">{{ stats.todayMoodCount ?? 0 }}<span class="unit"> 人次</span></div>
          <el-progress :percentage="moodPercent" :stroke-width="10" striped striped-flow />
          <div class="muted">占累计用户的比例</div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="page-card">
          <div class="panel-title">求助工单概览</div>
          <div class="help-grid">
            <div class="help-item">
              <div class="n">{{ stats.helpCount ?? 0 }}</div>
              <div class="l">累计求助</div>
            </div>
            <div class="help-item">
              <div class="n warning">{{ stats.pendingHelpCount ?? 0 }}</div>
              <div class="l">待处理</div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="mt-16">
      <el-col :span="24">
        <div class="page-card">
          <div class="panel-title">预约总览</div>
          <div class="tab-ops">
            <el-select v-model="apptQuery.status" placeholder="预约状态" clearable style="width: 140px" @change="loadAppointments(1)">
              <el-option label="待确认" :value="0" />
              <el-option label="已确认" :value="1" />
              <el-option label="已完成" :value="2" />
              <el-option label="已取消" :value="3" />
            </el-select>
            <el-button type="primary" :icon="Search" @click="loadAppointments(1)">查询</el-button>
          </div>
          <el-table :data="apptRows" v-loading="apptLoading" empty-text="暂无预约记录">
            <el-table-column v-if="actionFixed === 'left'" label="操作" width="240" :fixed="actionFixed" :align="actionAlign">
              <template #default="{ row }">
                <el-button v-if="row.status === 0" type="success" link @click="apptConfirm(row)">确认</el-button>
                <el-button v-if="row.status === 1" type="primary" link @click="apptComplete(row)">完成</el-button>
                <el-button v-if="row.status === 0 || row.status === 1" type="danger" link @click="apptCancel(row)">取消</el-button>
                <el-button type="danger" link @click="apptDelete(row)">删除</el-button>
              </template>
            </el-table-column>
            <el-table-column prop="id" label="编号" width="80" />
            <el-table-column label="学生ID" prop="userId" width="100" />
            <el-table-column label="咨询师ID" prop="counselorId" width="100" />
            <el-table-column label="预约时间" width="160" :formatter="(r) => formatDateTime(r.appointmentTime)" />
            <el-table-column prop="reason" label="预约事由" show-overflow-tooltip />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="apptStatusTag(row.status)">{{ appointmentStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column v-if="actionFixed === 'right'" label="操作" width="240" :fixed="actionFixed" :align="actionAlign">
              <template #default="{ row }">
                <el-button v-if="row.status === 0" type="success" link @click="apptConfirm(row)">确认</el-button>
                <el-button v-if="row.status === 1" type="primary" link @click="apptComplete(row)">完成</el-button>
                <el-button v-if="row.status === 0 || row.status === 1" type="danger" link @click="apptCancel(row)">取消</el-button>
                <el-button type="danger" link @click="apptDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            class="pager"
            background
            layout="total, prev, pager, next"
            :total="apptTotal"
            :page-size="apptQuery.size"
            :current-page="apptQuery.page"
            @current-change="loadAppointments"
          />
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="mt-16">
      <el-col :span="24">
        <div class="page-card">
          <div class="panel-title">平台服务运行说明</div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="预约服务">学生端在线预约，服务人员端确认/完成，形成完整咨询服务闭环</el-descriptions-item>
            <el-descriptions-item label="测评服务">量表库由管理员维护，学生端自助测评并生成档案</el-descriptions-item>
            <el-descriptions-item label="求助服务">学生紧急求助工单，服务人员端处理流转，管理员可监控待办</el-descriptions-item>
            <el-descriptions-item label="回访服务">服务人员制定回访计划并按期提醒，保障服务持续性</el-descriptions-item>
          </el-descriptions>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { useTablePrefs } from '@/composables/useTablePrefs'
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Search, Calendar, EditPen, Warning } from '@element-plus/icons-vue'
import { getAdminStatistics, getAdminAppointments, updateAdminAppointment, deleteAdminAppointment } from '@/api/admin'
import { formatDateTime, appointmentStatusText } from '@/utils/format'

const { actionFixed, actionAlign } = useTablePrefs()

const stats = ref({})

const moodPercent = computed(() => {
  const total = (stats.value.studentCount ?? 0) + (stats.value.counselorCount ?? 0) + (stats.value.adminCount ?? 0)
  if (!total) return 0
  return Math.min(100, Math.round(((stats.value.todayMoodCount ?? 0) / total) * 100))
})

async function load() {
  stats.value = (await getAdminStatistics()) || {}
}

// 预约总览
const apptLoading = ref(false)
const apptRows = ref([])
const apptTotal = ref(0)
const apptQuery = reactive({ page: 1, size: 10, status: undefined })

function apptStatusTag(status) {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

async function loadAppointments(page = 1) {
  apptQuery.page = page
  apptLoading.value = true
  try {
    const res = await getAdminAppointments({ ...apptQuery })
    apptRows.value = res.list || []
    apptTotal.value = res.total || 0
  } finally {
    apptLoading.value = false
  }
}

async function updateAppt(row, status, actionText) {
  try {
    await ElMessageBox.confirm(`确认${actionText}该预约 #${row.id}？`, '预约处理', { type: 'warning' })
  } catch {
    return
  }
  await updateAdminAppointment(row.id, { status })
  ElMessage.success(`已${actionText}`)
  loadAppointments(apptQuery.page)
}

function apptConfirm(row) {
  return updateAppt(row, 1, '确认')
}

function apptComplete(row) {
  return updateAppt(row, 2, '完成')
}

async function apptCancel(row) {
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
  await updateAdminAppointment(row.id, { status: 3, cancelReason: value })
  ElMessage.success('预约已取消')
  loadAppointments(apptQuery.page)
}

async function apptDelete(row) {
  try {
    await ElMessageBox.confirm(`确认删除预约 #${row.id}？该操作不可恢复。`, '删除预约', { type: 'warning' })
  } catch {
    return
  }
  await deleteAdminAppointment(row.id)
  ElMessage.success('预约已删除')
  loadAppointments(apptQuery.page)
}

function loadAll() {
  load()
  loadAppointments(1)
}

onMounted(loadAll)
</script>

<style scoped>
.stat-row {
  margin-bottom: 4px;
}
.mt-16 { margin-top: 16px; }
.big-num {
  font-size: 42px;
  font-weight: 700;
  color: var(--brand-600);
  margin: 12px 0;
  font-variant-numeric: tabular-nums;
  letter-spacing: -0.02em;
}
.big-num .unit { font-size: 16px; color: var(--text-3); font-weight: 400; }
.muted { color: var(--text-3); font-size: 13px; margin-top: 8px; }
.help-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.help-item {
  border: 1px solid var(--border);
  background: var(--surface-muted);
  border-radius: var(--radius-md);
  padding: 18px 16px;
  text-align: center;
  transition: border-color var(--duration-short) var(--ease-standard);
}
.help-item:hover { border-color: var(--brand-300); }
.help-item .n {
  font-size: 28px;
  font-weight: 700;
  color: var(--brand-600);
  font-variant-numeric: tabular-nums;
}
.help-item .n.warning { color: var(--warning); }
.help-item .l { color: var(--text-3); font-size: 13px; margin-top: 4px; }
.tab-ops { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
</style>
