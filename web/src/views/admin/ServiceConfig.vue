<template>
  <div class="page">
    <div class="page-header">
      <h2>服务参数配置</h2>
      <div class="header-ops">
        <span class="muted">管理心理咨询服务的开放时间 / 时长 / 容量，学生端预约与求助实时生效</span>
        <el-button :icon="Refresh" @click="load">刷新</el-button>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col :span="15">
        <div class="page-card">
          <div class="panel-title">服务参数</div>
          <el-form label-width="150px" class="config-form">
            <el-form-item label="咨询服务开放">
              <el-switch
                v-model="openFlag"
                active-text="开放"
                inactive-text="关闭" />
              <div class="muted">关闭后学生端将无法发起新的咨询预约</div>
            </el-form-item>

            <el-form-item label="可预约时间段">
              <el-input v-model="timeSlots" placeholder='["09:00-12:00","14:00-17:00"]' />
              <div class="muted">JSON 数组格式，多个时间段用英文逗号分隔</div>
            </el-form-item>

            <el-form-item label="单次咨询时长（分钟）">
              <el-input-number v-model="duration" :min="10" :max="180" :step="5" />
            </el-form-item>

            <el-form-item label="每日可预约上限">
              <el-input-number v-model="dailyLimit" :min="1" :max="200" />
            </el-form-item>

            <el-form-item label="回访提醒天数">
              <el-input-number v-model="remindDays" :min="0" :max="60" />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" :loading="saving" @click="save">保存配置</el-button>
              <el-button @click="load">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>

      <el-col :span="9">
        <div class="page-card">
          <div class="panel-title">变更日志</div>
          <el-timeline v-loading="loading" class="config-timeline">
            <el-timeline-item
              v-for="log in logs"
              :key="log.id"
              :timestamp="formatDateTime(log.createTime)"
              placement="top">
              {{ log.operation }}
            </el-timeline-item>
            <el-empty v-if="!logs.length && !loading" description="暂无变更日志" :image-size="70" />
          </el-timeline>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { getServiceConfig, saveServiceConfig } from '@/api/admin'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const saving = ref(false)
const logs = ref([])

const openFlag = ref(true)
const timeSlots = ref('')
const duration = ref(50)
const dailyLimit = ref(20)
const remindDays = ref(3)

async function load() {
  loading.value = true
  try {
    const res = await getServiceConfig()
    const configs = (res && res.configs) || []
    const get = (key, def) => {
      const item = configs.find((c) => c.configKey === key)
      return item ? item.configValue : def
    }
    openFlag.value = get('service.open', 'true') === 'true'
    timeSlots.value = get('service.time_slots', '["09:00-12:00","14:00-17:00"]')
    duration.value = Number(get('service.duration', '50'))
    dailyLimit.value = Number(get('service.daily_limit', '20'))
    remindDays.value = Number(get('service.remind_days', '3'))
    logs.value = (res && res.logs) || []
  } finally {
    loading.value = false
  }
}

async function save() {
  if (!timeSlots.value) {
    ElMessage.warning('请填写可预约时间段')
    return
  }
  saving.value = true
  try {
    await saveServiceConfig({
      'service.open': String(openFlag.value),
      'service.time_slots': timeSlots.value,
      'service.duration': String(duration.value),
      'service.daily_limit': String(dailyLimit.value),
      'service.remind_days': String(remindDays.value)
    })
    ElMessage.success('服务参数已保存，学生端实时生效')
    load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.config-form {
  max-width: 720px;
}
.config-form .muted {
  font-size: 12px;
  line-height: 1.4;
  margin-top: 4px;
}
.config-timeline {
  max-height: 560px;
  overflow: auto;
}
</style>
