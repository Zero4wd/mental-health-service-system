<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>咨询安排</h2>
        <div class="header-sub">安排与调整咨询时段，确认后即可填写服务过程与咨询总结。</div>
      </div>
      <div class="header-ops">
        <el-button type="success" :icon="Plus" @click="openCreate">新增安排</el-button>
        <el-button type="primary" :icon="Refresh" @click="load">刷新</el-button>
      </div>
    </div>

    <div class="stat-grid">
      <div class="stat-card stat-teal">
        <div class="stat-icon"><el-icon><Tickets /></el-icon></div>
        <div class="stat-body">
          <div class="stat-value">{{ rows.length }}</div>
          <div class="stat-label">安排总数</div>
        </div>
      </div>
      <div class="stat-card stat-amber">
        <div class="stat-icon"><el-icon><Clock /></el-icon></div>
        <div class="stat-body">
          <div class="stat-value">{{ countBy(0) }}</div>
          <div class="stat-label">待确认</div>
        </div>
      </div>
      <div class="stat-card stat-blue">
        <div class="stat-icon"><el-icon><Calendar /></el-icon></div>
        <div class="stat-body">
          <div class="stat-value">{{ countBy(1) }}</div>
          <div class="stat-label">已确认</div>
        </div>
      </div>
      <div class="stat-card stat-green">
        <div class="stat-icon"><el-icon><CircleCheck /></el-icon></div>
        <div class="stat-body">
          <div class="stat-value">{{ countBy(2) }}</div>
          <div class="stat-label">已完成</div>
        </div>
      </div>
    </div>

    <div class="page-card mt-16">
      <div class="panel-title">
        咨询安排列表
        <span class="panel-extra">共 {{ rows.length }} 条</span>
      </div>
      <el-table :data="rows" v-loading="loading" class="data-table" empty-text="暂无咨询安排">
        <el-table-column v-if="actionFixed === 'left'" label="操作" width="230" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <el-button v-if="row.status === 0 || row.status === 1" type="primary" link @click="openEdit(row)">调整</el-button>
            <el-button v-if="row.status === 1" type="primary" link @click="openConsult(row)">填写记录</el-button>
            <el-button v-if="row.status === 0 || row.status === 1" type="danger" link @click="cancel(row)">取消</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column label="学生ID" prop="userId" width="100" />
        <el-table-column label="咨询时间" width="170" :formatter="(r) => formatDateTime(r.appointmentTime)" />
        <el-table-column prop="reason" label="事由" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)">{{ appointmentStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="actionFixed === 'right'" label="操作" width="230" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <el-button v-if="row.status === 0 || row.status === 1" type="primary" link @click="openEdit(row)">调整</el-button>
            <el-button v-if="row.status === 1" type="primary" link @click="openConsult(row)">填写记录</el-button>
            <el-button v-if="row.status === 0 || row.status === 1" type="danger" link @click="cancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="formVisible" :title="editingId ? '调整咨询安排' : '新增咨询安排'" width="520px">
      <el-form :model="form" label-width="100px">
        <el-form-item v-if="!editingId" label="学生ID">
          <el-input-number v-model="form.userId" :min="1" placeholder="学生用户ID" />
        </el-form-item>
        <el-form-item label="咨询时间" required>
          <el-date-picker
            v-model="form.appointmentTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择咨询时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="事由/说明">
          <el-input v-model="form.reason" type="textarea" :rows="3" placeholder="咨询安排说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">关闭</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="consultVisible" title="填写咨询记录" width="640px">
      <el-form :model="consultForm" label-width="100px">
        <el-form-item label="预约">
          <span v-if="consultTarget">{{ consultTarget.id }}（学生 #{{ consultTarget.userId }}）</span>
        </el-form-item>
        <el-form-item label="服务过程" required>
          <el-input v-model="consultForm.serviceProcess" type="textarea" :rows="4" placeholder="记录本次服务过程" />
        </el-form-item>
        <el-form-item label="咨询总结" required>
          <el-input v-model="consultForm.summary" type="textarea" :rows="4" placeholder="填写咨询总结" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="consultVisible = false">关闭</el-button>
        <el-button type="primary" :loading="saving" @click="saveConsult">保存记录</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { useTablePrefs } from '@/composables/useTablePrefs'
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Plus, Tickets, Clock, Calendar, CircleCheck } from '@element-plus/icons-vue'
import { getCounselorSchedule, saveCounselorSchedule, cancelAppointmentByCounselor, saveConsultation } from '@/api/counselor'
import { formatDateTime, appointmentStatusText } from '@/utils/format'

const { actionFixed, actionAlign } = useTablePrefs()

const loading = ref(false)
const rows = ref([])

const formVisible = ref(false)
const editingId = ref(null)
const saving = ref(false)
const form = reactive({ userId: undefined, appointmentTime: '', reason: '' })

const consultVisible = ref(false)
const consultTarget = ref(null)
const consultForm = reactive({ appointmentId: undefined, serviceProcess: '', summary: '' })

function statusTag(status) {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

/** 按状态统计安排数量 */
function countBy(status) {
  return rows.value.filter((r) => r.status === status).length
}

async function load() {
  loading.value = true
  try {
    rows.value = (await getCounselorSchedule()) || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  Object.assign(form, { userId: undefined, appointmentTime: '', reason: '' })
  formVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, { userId: row.userId, appointmentTime: row.appointmentTime, reason: row.reason })
  formVisible.value = true
}

async function save() {
  if (!form.appointmentTime) {
    ElMessage.warning('请选择咨询时间')
    return
  }
  saving.value = true
  try {
    const payload = { appointmentTime: form.appointmentTime, reason: form.reason }
    if (editingId.value) {
      payload.appointmentId = editingId.value
    } else if (form.userId) {
      payload.userId = form.userId
    }
    await saveCounselorSchedule(payload)
    ElMessage.success('咨询安排已保存')
    formVisible.value = false
    load()
  } finally {
    saving.value = false
  }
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
  load()
}

function openConsult(row) {
  consultTarget.value = row
  consultForm.appointmentId = row.id
  consultForm.serviceProcess = ''
  consultForm.summary = ''
  consultVisible.value = true
}

async function saveConsult() {
  if (!consultForm.serviceProcess.trim() || !consultForm.summary.trim()) {
    ElMessage.warning('请完整填写服务过程与咨询总结')
    return
  }
  saving.value = true
  try {
    await saveConsultation({ ...consultForm })
    ElMessage.success('咨询记录已保存')
    consultVisible.value = false
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>
