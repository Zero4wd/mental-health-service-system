<template>
  <div class="page">
    <div class="page-header">
      <h2>AI 对话配置</h2>
      <div class="header-ops">
        <span class="muted">配置由后端实时读取，保存后立即对所有端（Web / Android）生效，无需重启</span>
        <el-button :icon="Refresh" @click="load">刷新</el-button>
      </div>
    </div>

    <div class="page-card">
      <el-descriptions :column="2" border size="small" class="status-box">
        <el-descriptions-item label="运行状态">
          <el-tag :type="enabled ? 'success' : 'danger'" size="small">
            {{ enabled ? '已启用（调用真实大模型）' : '已关闭（返回本地降级话术）' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="密钥状态">
          <el-tag :type="apiKeyMasked ? 'success' : 'danger'" size="small">
            {{ apiKeyMasked ? '已配置 ' + apiKeyMasked : '未配置（将走降级话术）' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="网关连通性">
          <el-tag :type="effective.callable ? 'success' : 'warning'" size="small">
            {{ effective.callable ? '大模型可调用' : '大模型不可调用，将返回降级话术' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="当前生效 Token 上限">
          <span class="mono">{{ effective.maxToken || '-' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="当前生效模型">
          <span class="mono">{{ effective.model || '-' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="当前生效超时">
          <span class="mono">{{ effective.timeout ? effective.timeout + ' 秒' : '-' }}</span>
        </el-descriptions-item>
      </el-descriptions>

      <el-form label-width="160px" class="config-form">
        <el-form-item label="启用 AI 对话">
          <div class="switch-row">
            <el-switch v-model="enabled" />
            <span class="switch-state">{{ enabled ? '已启用' : '已关闭' }}</span>
            <span class="muted">关闭后 AI 对话返回本地降级话术，不会调用大模型</span>
          </div>
        </el-form-item>

        <el-form-item label="API 地址">
          <el-input v-model="baseUrl" placeholder="https://tokenhub.tencentmaas.com/v1" />
          <div class="muted">OpenAI 兼容接口地址（如腾讯云 TokenHub / chatanywhere / OpenAI 等）</div>
        </el-form-item>

        <el-form-item label="模型名称">
          <el-input v-model="model" placeholder="deepseek/deepseek-flash" />
          <div class="muted">腾讯云 TokenHub 填“在线推理服务 ID”；其他供应商填模型名（如 gpt-3.5-turbo）</div>
        </el-form-item>

        <el-form-item label="API Key">
          <el-input
            v-model="apiKey"
            type="password"
            show-password
            :placeholder="apiKeyMasked ? '当前：' + apiKeyMasked + '（留空则不修改）' : '请输入 API Key'" />
          <div class="muted">密钥保存在数据库 sys_config，明文存储；留空表示保留当前密钥不修改</div>
        </el-form-item>

        <el-form-item label="每日对话上限">
          <el-input-number v-model="dailyLimit" :min="1" :max="1000000" />
        </el-form-item>

        <el-form-item label="单次最大 Token">
          <el-input-number v-model="maxToken" :min="100" :max="32768" :step="100" />
          <div class="muted">单次回复的 token 上限。推理类模型（思维链会占用额度）建议 ≥ 4096，否则正文可能被截断为空</div>
        </el-form-item>

        <el-form-item label="请求超时（秒）">
          <el-input-number v-model="timeout" :min="5" :max="300" :step="5" />
          <div class="muted">大模型响应超时时间。推理模型思考较慢，建议不低于 60 秒</div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="saving" @click="save">保存配置</el-button>
          <el-button @click="load">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { getAiConfig, saveAiConfig, getAiStatus } from '@/api/admin'

const loading = ref(false)
const saving = ref(false)
const apiKeyMasked = ref('')
const effective = ref({})

const enabled = ref(true)
const baseUrl = ref('')
const model = ref('')
const apiKey = ref('')
const dailyLimit = ref(1000000)
const maxToken = ref(4096)
const timeout = ref(60)

async function load() {
  loading.value = true
  try {
    const data = await getAiConfig()
    enabled.value = data.enabled === true || data.enabled === 'true'
    baseUrl.value = data.baseUrl || ''
    model.value = data.model || ''
    dailyLimit.value = Number(data.dailyLimit || 1000000)
    maxToken.value = Number(data.maxToken || 4096)
    timeout.value = Number(data.timeout || 60)
    apiKeyMasked.value = data.apiKeyMasked || ''
    apiKey.value = '' // 始终留空，避免误覆盖
    try {
      const st = await getAiStatus()
      effective.value = st || {}
    } catch (e) {
      effective.value = {}
    }
  } finally {
    loading.value = false
  }
}

async function save() {
  if (!baseUrl.value.trim() || !model.value.trim()) {
    ElMessage.warning('请填写 API 地址与模型名称')
    return
  }
  saving.value = true
  try {
    await saveAiConfig({
      'ai.enabled': String(enabled.value),
      'ai.base-url': baseUrl.value.trim(),
      'ai.model': model.value.trim(),
      'ai.daily-limit': String(dailyLimit.value),
      'ai.max-token': String(maxToken.value),
      'ai.timeout': String(timeout.value),
      'ai.api-key': apiKey.value // 空字符串 = 保留原值
    })
    ElMessage.success('AI 配置已保存，所有端实时生效')
    load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.config-form {
  max-width: 760px;
}
.status-box {
  margin-bottom: 18px;
}
.switch-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}
.switch-state {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-1);
}
.mono {
  font-family: Consolas, Monaco, 'Courier New', monospace;
  font-size: 13px;
}
.config-form .muted {
  font-size: 12px;
  line-height: 1.4;
  margin-top: 4px;
  color: var(--text-3);
}
</style>
