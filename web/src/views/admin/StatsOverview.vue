<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>数据统计</h2>
        <div class="header-sub">平台整体运营概览：用户规模、增长趋势、风险分层与量表使用情况</div>
      </div>
      <div class="header-ops">
        <el-select v-model="days" style="width: 130px" @change="loadTrend">
          <el-option label="近 7 天" :value="7" />
          <el-option label="近 14 天" :value="14" />
          <el-option label="近 30 天" :value="30" />
        </el-select>
        <el-button :icon="RefreshLeft" @click="reset">重置布局</el-button>
        <el-button type="primary" :icon="Refresh" @click="loadAll">刷新</el-button>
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

    <!-- 图表：可拖拽换位 -->
    <draggable
      v-model="charts"
      item-key="id"
      tag="div"
      class="chart-grid mt-16"
      handle=".drag-handle"
      ghost-class="sortable-ghost"
      chosen-class="sortable-chosen"
      :animation="180"
    >
      <template #item="{ element }">
        <div
          class="page-card sortable-item chart-cell"
          :style="{ gridColumn: 'span ' + element.span }"
        >
          <div class="panel-title">
            {{ typeof element.title === 'function' ? element.title() : element.title }}
            <span class="drag-handle panel-handle" title="拖拽调整位置">
              <el-icon><Rank /></el-icon>
            </span>
          </div>
          <e-chart v-if="element.type === 'trend'" :option="trendOption" height="340px" />
          <e-chart v-else-if="element.type === 'role'" :option="roleOption" height="340px" />
          <e-chart v-else-if="element.type === 'risk'" :option="riskOption" height="300px" />
          <e-chart v-else :option="scaleOption" height="300px" />
        </div>
      </template>
    </draggable>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, RefreshLeft, Rank, User, Avatar, Setting, EditPen } from '@element-plus/icons-vue'
import draggable from 'vuedraggable'
import EChart from '@/components/EChart.vue'
import { getAdminStatistics, getUserTrend, getAdminRiskStats, getAdminScaleStats } from '@/api/admin'
import { chartPalette } from '@/utils/theme'
import { useSortableSections } from '@/composables/useSortableSections'

const stats = ref({})
const trend = ref([])
const days = ref(7)
const riskStats = ref({})
const scaleStats = ref([])

const palette = computed(() => chartPalette())

const trendOption = computed(() => {
  const rows = [...trend.value].sort((a, b) => String(a.date).localeCompare(String(b.date)))
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: rows.map((r) => String(r.date).slice(5)) },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      name: '新增用户',
      type: 'line',
      smooth: true,
      data: rows.map((r) => r.cnt ?? 0),
      areaStyle: { opacity: 0.15 },
      itemStyle: { color: palette.value.brand }
    }]
  }
})

const roleOption = computed(() => {
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} 人（{d}%）' },
    legend: { bottom: 0, icon: 'circle', itemWidth: 8, itemHeight: 8 },
    series: [{
      type: 'pie',
      radius: ['48%', '72%'],
      center: ['50%', '42%'],
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      // 标签置于图形内部，避免窄卡片中被裁切
      label: { show: true, position: 'inside', formatter: '{c}', color: '#fff', fontSize: 12, fontWeight: 600 },
      labelLine: { show: false },
      data: [
        { name: '学生', value: stats.value.studentCount ?? 0, itemStyle: { color: palette.value.brand } },
        { name: '服务人员', value: stats.value.counselorCount ?? 0, itemStyle: { color: palette.value.accent } },
        { name: '管理员', value: stats.value.adminCount ?? 0, itemStyle: { color: palette.value.info } }
      ]
    }]
  }
})

const riskOption = computed(() => {
  const levels = [
    { key: 'level1', name: '低风险', color: palette.value.risk[0] },
    { key: 'level2', name: '中风险', color: palette.value.risk[1] },
    { key: 'level3', name: '高风险', color: palette.value.risk[2] },
    { key: 'level4', name: '严重风险', color: palette.value.risk[3] }
  ]
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} 人（{d}%）' },
    legend: { bottom: 0, icon: 'circle', itemWidth: 8, itemHeight: 8 },
    series: [{
      type: 'pie',
      radius: ['48%', '72%'],
      center: ['50%', '42%'],
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, position: 'inside', formatter: '{c}', color: '#fff', fontSize: 12, fontWeight: 600 },
      labelLine: { show: false },
      data: levels.map((l) => ({ name: l.name, value: riskStats.value[l.key] ?? 0, itemStyle: { color: l.color } }))
    }]
  }
})

const scaleOption = computed(() => {
  const rows = [...scaleStats.value]
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 30, bottom: 60 },
    xAxis: { type: 'category', data: rows.map((r) => r.scaleName || ('量表#' + r.scaleId)), axisLabel: { interval: 0, rotate: 20 } },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      name: '使用次数',
      type: 'bar',
      barMaxWidth: 40,
      data: rows.map((r) => r.useCount ?? 0),
      itemStyle: { color: palette.value.brand, borderRadius: [4, 4, 0, 0] }
    }]
  }
})

/* ---------- 可拖拽区块 ---------- */

const { sections: statCards, reset: resetStats } = useSortableSections('admin-stats-cards', () => [
  { id: 'stat-student', tone: 'teal', icon: User, label: '学生用户', value: () => stats.value.studentCount ?? 0 },
  { id: 'stat-counselor', tone: 'blue', icon: Avatar, label: '服务人员', value: () => stats.value.counselorCount ?? 0 },
  { id: 'stat-admin', tone: 'amber', icon: Setting, label: '管理员', value: () => stats.value.adminCount ?? 0 },
  { id: 'stat-assessment', tone: 'green', icon: EditPen, label: '测评总次数', value: () => stats.value.assessmentCount ?? 0 }
])

const { sections: charts } = useSortableSections('admin-stats-charts', () => [
  { id: 'chart-trend', type: 'trend', title: () => `新增用户趋势（近 ${days.value} 天）`, span: 4 },
  { id: 'chart-role', type: 'role', title: '用户角色分布', span: 2 },
  { id: 'chart-risk', type: 'risk', title: '风险分层统计', span: 2 },
  { id: 'chart-scale', type: 'scale', title: '量表使用统计', span: 4 }
])

function reset() {
  resetStats()
  ElMessage.success('已恢复默认布局')
}

async function loadStats() {
  stats.value = (await getAdminStatistics()) || {}
}

async function loadTrend() {
  trend.value = (await getUserTrend({ days: days.value })) || []
}

async function loadRiskStats() {
  riskStats.value = (await getAdminRiskStats()) || {}
}

async function loadScaleStats() {
  scaleStats.value = (await getAdminScaleStats()) || []
}

async function loadAll() {
  await Promise.all([loadStats(), loadTrend(), loadRiskStats(), loadScaleStats()])
}

onMounted(loadAll)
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

/* 图表网格：6 栏基准，便于保持 2:1 的信息权重 */
.chart-grid {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 16px;
  align-items: start;
}
.chart-cell {
  margin: 0;
  min-width: 0;
}
.panel-handle {
  margin-left: auto;
  opacity: 0;
  transition: opacity var(--duration-short) var(--ease-standard);
}
.chart-cell:hover .panel-handle,
.panel-handle:focus-visible {
  opacity: 1;
}

@media (max-width: 1280px) {
  .chart-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .chart-cell {
    grid-column: span 1 !important;
  }
}
@media (max-width: 760px) {
  .chart-grid {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
