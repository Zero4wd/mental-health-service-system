<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>工作台</h2>
        <div class="header-sub">{{ greeting }}，{{ nickname }}。今天有 {{ todayAppointments.length }} 个预约、{{ pendingHelpCount }} 个待处理求助需要你关注。</div>
      </div>
      <div class="header-ops">
        <el-button :icon="RefreshLeft" @click="reset">重置布局</el-button>
        <el-button :icon="Refresh" :loading="loading" @click="load">刷新</el-button>
      </div>
    </div>

    <!-- 统计卡：可拖拽换位 -->
    <draggable
      v-model="statCards"
      item-key="id"
      tag="div"
      class="stat-grid"
      handle=".drag-handle"
      ghost-class="sortable-ghost"
      chosen-class="sortable-chosen"
      :animation="180"
    >
      <template #item="{ element }">
        <div class="stat-card sortable-item" :class="`stat-${element.tone}`">
          <div class="stat-icon"><el-icon><component :is="element.icon" /></el-icon></div>
          <div class="stat-body">
            <div class="stat-value">{{ element.value() }}</div>
            <div class="stat-label">{{ element.label }}</div>
          </div>
          <span class="drag-handle stat-handle" title="拖拽调整位置">
            <el-icon><Rank /></el-icon>
          </span>
        </div>
      </template>
    </draggable>

    <!-- 业务面板：可拖拽换位 -->
    <draggable
      v-model="panels"
      item-key="id"
      tag="div"
      class="panel-grid mt-16"
      handle=".drag-handle"
      ghost-class="sortable-ghost"
      chosen-class="sortable-chosen"
      :animation="180"
    >
      <template #item="{ element }">
        <div
          class="page-card sortable-item panel-cell"
          :style="{ gridColumn: 'span ' + element.span }"
        >
          <div class="panel-title">
            {{ element.title }}
            <span class="drag-handle panel-handle" title="拖拽调整位置">
              <el-icon><Rank /></el-icon>
            </span>
          </div>

          <el-table
            v-if="element.type === 'appointments'"
            :data="todayAppointments"
            v-loading="loading"
            class="data-table"
            size="small"
            empty-text="今日暂无预约安排"
          >
            <el-table-column v-if="actionFixed === 'left'" label="操作" width="100" :align="actionAlign">
              <template #default="{ row }">
                <el-button v-if="row.status === 0" type="primary" link size="small" @click="$router.push('/counselor/appointments')">去处理</el-button>
              </template>
            </el-table-column>
            <el-table-column prop="studentName" label="学生" />
            <el-table-column prop="appointmentTime" label="预约时间" width="150" :formatter="(r) => formatDateTime(r.appointmentTime)" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="statusTag(row.status)">{{ appointmentStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column v-if="actionFixed === 'right'" label="操作" width="100" :align="actionAlign">
              <template #default="{ row }">
                <el-button v-if="row.status === 0" type="primary" link size="small" @click="$router.push('/counselor/appointments')">去处理</el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-table
            v-else-if="element.type === 'reminders'"
            :data="reminders"
            v-loading="loadingReminder"
            class="data-table"
            size="small"
            empty-text="暂无待回访提醒"
          >
            <el-table-column v-if="actionFixed === 'left'" label="操作" width="90" :align="actionAlign">
              <template #default>
                <el-button type="primary" link size="small" @click="$router.push('/counselor/followups')">去回访</el-button>
              </template>
            </el-table-column>
            <el-table-column label="学生ID" prop="userId" width="90" />
            <el-table-column label="回访时间" width="150" :formatter="(r) => formatDateTime(r.followUpTime)" />
            <el-table-column v-if="actionFixed === 'right'" label="操作" width="90" :align="actionAlign">
              <template #default>
                <el-button type="primary" link size="small" @click="$router.push('/counselor/followups')">去回访</el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-table
            v-else
            :data="pendingHelp"
            v-loading="loadingHelp"
            class="data-table"
            size="small"
            empty-text="暂无待处理求助"
          >
            <el-table-column v-if="actionFixed === 'left'" label="操作" width="90" :align="actionAlign">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleHelp(row)">处理</el-button>
              </template>
            </el-table-column>
            <el-table-column label="学生ID" prop="userId" width="100" />
            <el-table-column prop="content" label="求助内容" show-overflow-tooltip />
            <el-table-column prop="contact" label="联系方式" width="130" />
            <el-table-column label="提交时间" width="160" :formatter="(r) => formatDateTime(r.createTime)" />
            <el-table-column v-if="actionFixed === 'right'" label="操作" width="90" :align="actionAlign">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleHelp(row)">处理</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </template>
    </draggable>
  </div>
</template>

<script setup>
import { useTablePrefs } from '@/composables/useTablePrefs'
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar, CircleCheck, Warning, Bell, Refresh, RefreshLeft, Rank } from '@element-plus/icons-vue'
import draggable from 'vuedraggable'
import { getTodaySchedule, getFollowUpReminders, getCounselorHelp, processHelp } from '@/api/counselor'
import { appointmentStatusText, formatDateTime } from '@/utils/format'
import { useUserStore } from '@/stores/user'
import { useSortableSections } from '@/composables/useSortableSections'

const { actionAlign } = useTablePrefs()

const userStore = useUserStore()
const loading = ref(false)
const loadingReminder = ref(false)
const loadingHelp = ref(false)
const todayAppointments = ref([])
const reminders = ref([])
const pendingHelp = ref([])

const nickname = computed(() => userStore.nickname)
const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '凌晨好'
  if (h < 12) return '早上好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const todayConfirmed = computed(() => todayAppointments.value.filter((a) => a.status === 1).length)
const pendingHelpCount = computed(() => pendingHelp.value.length)

function statusTag(status) {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

/** 处理紧急求助：标记为已处理并刷新列表 */
async function handleHelp(row) {
  try {
    await ElMessageBox.confirm(
      `确认已跟进处理该求助（学生ID：${row.userId}）？`,
      '处理求助',
      { type: 'warning', confirmButtonText: '确认处理', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  await processHelp(row.id, 1)
  ElMessage.success('求助已标记为处理中')
  await load()
}

/* ---------- 可拖拽区块 ---------- */

const { sections: statCards, reset: resetStats } = useSortableSections(
  'counselor-workbench-stats',
  () => [
    {
      id: 'stat-appointments',
      tone: 'teal',
      icon: Calendar,
      label: '今日预约',
      value: () => todayAppointments.value.length
    },
    {
      id: 'stat-confirmed',
      tone: 'green',
      icon: CircleCheck,
      label: '今日已确认',
      value: () => todayConfirmed.value
    },
    {
      id: 'stat-help',
      tone: 'amber',
      icon: Warning,
      label: '待处理求助',
      value: () => pendingHelpCount.value
    },
    {
      id: 'stat-reminder',
      tone: 'blue',
      icon: Bell,
      label: '待回访提醒',
      value: () => reminders.value.length
    }
  ]
)

const { sections: panels } = useSortableSections('counselor-workbench-panels', () => [
  { id: 'panel-appointments', type: 'appointments', title: '今日咨询安排', span: 1 },
  { id: 'panel-reminders', type: 'reminders', title: '回访提醒', span: 1 },
  { id: 'panel-help', type: 'help', title: '待处理紧急求助', span: 2 }
])

function reset() {
  resetStats()
  ElMessage.success('已恢复工作台默认布局')
}

async function load() {
  loading.value = true
  loadingReminder.value = true
  loadingHelp.value = true
  try {
    const [today, rem, help] = await Promise.all([
      getTodaySchedule(),
      getFollowUpReminders(),
      getCounselorHelp({ status: 0, page: 1, size: 10 })
    ])
    todayAppointments.value = today || []
    reminders.value = rem || []
    pendingHelp.value = (help && help.list) || []
  } finally {
    loading.value = false
    loadingReminder.value = false
    loadingHelp.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.header-sub {
  margin-top: 5px;
  font-size: 13px;
  color: var(--text-3);
  line-height: 1.6;
}

/* 统计卡网格 */
.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(212px, 1fr));
  gap: 16px;
}
.stat-card {
  position: relative;
}
.stat-handle {
  position: absolute;
  top: 8px;
  right: 8px;
  opacity: 0;
  transition: opacity var(--duration-short) var(--ease-standard);
}
.stat-card:hover .stat-handle,
.stat-handle:focus-visible {
  opacity: 1;
}

/* 面板网格 */
.panel-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  align-items: start;
}
.panel-cell {
  margin: 0;
  min-width: 0;
}
.panel-handle {
  margin-left: auto;
  opacity: 0;
  transition: opacity var(--duration-short) var(--ease-standard);
}
.panel-cell:hover .panel-handle,
.panel-handle:focus-visible {
  opacity: 1;
}

@media (max-width: 1100px) {
  .panel-grid {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
