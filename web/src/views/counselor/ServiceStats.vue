<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>服务统计</h2>
        <div class="header-sub">你的咨询服务量与预约趋势回顾，用于工作量评估与服务改进。</div>
      </div>
      <div class="header-ops">
        <el-button type="primary" :icon="Refresh" @click="loadAll">刷新数据</el-button>
      </div>
    </div>

    <div class="stat-grid">
      <div class="stat-card stat-teal">
        <div class="stat-icon"><el-icon><Tickets /></el-icon></div>
        <div class="stat-body">
          <div class="stat-value">{{ stats.totalAppointments }}</div>
          <div class="stat-label">总预约</div>
        </div>
      </div>
      <div class="stat-card stat-blue">
        <div class="stat-icon"><el-icon><Calendar /></el-icon></div>
        <div class="stat-body">
          <div class="stat-value">{{ stats.todayAppointments }}</div>
          <div class="stat-label">今日预约</div>
        </div>
      </div>
      <div class="stat-card stat-green">
        <div class="stat-icon"><el-icon><CircleCheck /></el-icon></div>
        <div class="stat-body">
          <div class="stat-value">{{ stats.doneAppointments }}</div>
          <div class="stat-label">已完成咨询</div>
        </div>
      </div>
      <div class="stat-card stat-amber">
        <div class="stat-icon"><el-icon><ChatDotRound /></el-icon></div>
        <div class="stat-body">
          <div class="stat-value">{{ stats.doneFollowUps }}</div>
          <div class="stat-label">已回访数</div>
        </div>
      </div>
    </div>

    <div class="chart-grid mt-16">
      <div class="page-card">
        <div class="panel-title">预约状态分布</div>
        <e-chart :option="statusOption" height="320px" />
      </div>
      <div class="page-card">
        <div class="panel-title">近 7 日预约趋势</div>
        <e-chart :option="trendOption" height="320px" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Refresh, Calendar, CircleCheck, ChatDotRound, Tickets } from '@element-plus/icons-vue'
import EChart from '@/components/EChart.vue'
import { getCounselorAppointments, getTodaySchedule, getFollowUps } from '@/api/counselor'
import { chartPalette } from '@/utils/theme'

const palette = computed(() => chartPalette())

const loading = ref(false)
const appointments = ref([])
const todayAppointments = ref([])
const followUps = ref([])

const stats = computed(() => {
  const total = appointments.value.length
  const today = todayAppointments.value.length
  const done = appointments.value.filter((a) => a.status === 2).length
  const doneFollow = followUps.value.filter((f) => f.status === 1).length
  return { totalAppointments: total, todayAppointments: today, doneAppointments: done, doneFollowUps: doneFollow }
})

const statusOption = computed(() => {
  const names = ['待确认', '已确认', '已完成', '已取消']
  // 语义配色：等待=琥珀，已确认=品牌主色，已完成=绿，已取消=中性灰
  const colors = [
    palette.value.warning,
    palette.value.brand,
    palette.value.success,
    palette.value.text3
  ]
  const counts = names.map((_, i) => appointments.value.filter((a) => a.status === i).length)
  return {
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['42%', '68%'],
      itemStyle: { borderRadius: 6, borderColor: palette.value.surface, borderWidth: 2 },
      label: { formatter: '{b}: {c}' },
      data: names.map((name, i) => ({ name, value: counts[i], itemStyle: { color: colors[i] } }))
    }]
  }
})

const trendOption = computed(() => {
  const days = []
  const counts = []
  for (let i = 6; i >= 0; i--) {
    const d = new Date()
    d.setDate(d.getDate() - i)
    const key = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    days.push(key.slice(5))
    counts.push(appointments.value.filter((a) => String(a.appointmentTime || '').startsWith(key)).length)
  }
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: days },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      type: 'bar',
      data: counts,
      barWidth: 26,
      itemStyle: { color: palette.value.brand, borderRadius: [4, 4, 0, 0] }
    }]
  }
})

async function loadAll() {
  loading.value = true
  try {
    const [appt, today, fu] = await Promise.all([
      getCounselorAppointments({ page: 1, size: 100 }),
      getTodaySchedule(),
      getFollowUps({ page: 1, size: 100 })
    ])
    appointments.value = appt.list || []
    todayAppointments.value = today || []
    followUps.value = fu.list || []
  } finally {
    loading.value = false
  }
}

onMounted(loadAll)
</script>

<style scoped>
.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--space-4);
  align-items: start;
}
@media (max-width: 1100px) {
  .chart-grid {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
