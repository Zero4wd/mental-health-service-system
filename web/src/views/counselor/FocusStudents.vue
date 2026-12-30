<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>重点关注</h2>
        <div class="header-sub">测评风险分层 ≥ 3（较高风险 / 高风险）的学生自动进入列表，也可手动标记关注。</div>
      </div>
      <div class="header-ops">
        <el-button :icon="Plus" @click="openMarkDialog">手动标记</el-button>
        <el-button :icon="Refresh" @click="load">刷新</el-button>
      </div>
    </div>

    <div class="stat-grid">
      <div class="stat-card stat-teal">
        <div class="stat-icon"><el-icon><UserFilled /></el-icon></div>
        <div class="stat-body">
          <div class="stat-value">{{ list.length }}</div>
          <div class="stat-label">重点关注学生</div>
        </div>
      </div>
      <div class="stat-card stat-amber">
        <div class="stat-icon"><el-icon><Warning /></el-icon></div>
        <div class="stat-body">
          <div class="stat-value">{{ risk3Count }}</div>
          <div class="stat-label">较高风险（3 级）</div>
        </div>
      </div>
      <div class="stat-card stat-red">
        <div class="stat-icon"><el-icon><CircleCloseFilled /></el-icon></div>
        <div class="stat-body">
          <div class="stat-value">{{ risk4Count }}</div>
          <div class="stat-label">高风险（4 级）</div>
        </div>
      </div>
      <div class="stat-card stat-blue">
        <div class="stat-icon"><el-icon><Flag /></el-icon></div>
        <div class="stat-body">
          <div class="stat-value">{{ manualCount }}</div>
          <div class="stat-label">手动标记关注</div>
        </div>
      </div>
    </div>

    <div class="page-card mt-16">
      <div class="panel-title">
        重点关注学生列表
        <span class="panel-extra">共 {{ list.length }} 人</span>
      </div>
      <el-table v-loading="loading" :data="list" class="data-table" empty-text="暂无重点关注学生（当前所有测评风险均在 3 级以下）">
        <el-table-column v-if="actionFixed === 'left'" label="操作" width="220" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <el-button type="primary" link @click="showDetail(row)">查看</el-button>
            <el-button type="warning" link @click="goFollowUp">发起回访</el-button>
            <el-button v-if="row.focusSource === 1" type="danger" link @click="handleUnmark(row)">移出</el-button>
          </template>
        </el-table-column>
        <el-table-column label="姓名" min-width="120">
          <template #default="{ row }">{{ row.nickname || row.realName || row.username }}</template>
        </el-table-column>
        <el-table-column label="账号" prop="username" min-width="110" />
        <el-table-column label="学院" prop="college" min-width="140" show-overflow-tooltip />
        <el-table-column label="年级" prop="grade" width="80" />
        <el-table-column label="来源" width="130">
          <template #default="{ row }">
            <el-tag :type="row.focusSource === 2 ? 'danger' : 'primary'" effect="plain" size="small">
              {{ row.focusSource === 2 ? '风险分级自动' : '手动标记' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="风险等级" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.riskLevel" :type="row.riskLevel >= 4 ? 'danger' : 'warning'" effect="light">
              {{ riskLevelText(row.riskLevel) }}
            </el-tag>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
        <el-table-column label="历史最高总分" width="110">
          <template #default="{ row }">{{ row.totalScore ?? '—' }}</template>
        </el-table-column>
        <el-table-column label="最近测评 / 标记时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.assessTime || row.focusTime) }}</template>
        </el-table-column>
        <el-table-column v-if="actionFixed === 'right'" label="操作" width="220" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <el-button type="primary" link @click="showDetail(row)">查看</el-button>
            <el-button type="warning" link @click="goFollowUp">发起回访</el-button>
            <el-button v-if="row.focusSource === 1" type="danger" link @click="handleUnmark(row)">移出</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="markVisible" title="手动标记重点关注" width="460px">
      <el-form label-width="76px">
        <el-form-item label="学生">
          <el-select v-model="markForm.studentId" filterable placeholder="选择与本人有过预约的学生" style="width: 100%">
            <el-option
              v-for="s in candidates"
              :key="s.userId"
              :label="`${s.nickname || s.realName || s.username}（${s.username}）`"
              :value="s.userId" />
          </el-select>
        </el-form-item>
        <el-form-item label="关注原因">
          <el-input v-model="markForm.reason" type="textarea" :rows="3" maxlength="200" show-word-limit
                    placeholder="例如：咨询中反映持续低落，需持续跟进" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="markVisible = false">取消</el-button>
        <el-button type="primary" :loading="markLoading" @click="submitMark">确认标记</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="detailVisible" title="重点关注学生详情" size="480px">
      <template v-if="detail">
        <el-descriptions :column="1" border title="基本信息">
          <el-descriptions-item label="姓名">{{ detail.nickname || detail.realName || detail.username }}</el-descriptions-item>
          <el-descriptions-item label="账号">{{ detail.username }}</el-descriptions-item>
          <el-descriptions-item label="电话">{{ detail.phone || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="学院">{{ detail.college || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="年级">{{ detail.grade || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="关注来源">
            {{ detail.focusSource === 2 ? '风险分级自动（风险等级 ≥ 3）' : '咨询师手动标记' }}
          </el-descriptions-item>
          <el-descriptions-item label="关注原因">{{ detail.focusReason || '—' }}</el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">风险研判</el-divider>
        <div class="risk-banner" :class="detail.riskLevel >= 4 ? 'risk-banner-danger' : 'risk-banner-warning'">
          <div class="risk-level">{{ riskLevelText(detail.riskLevel) }}</div>
          <div class="risk-desc">
            {{ detail.riskLevel >= 4
              ? '建议尽快联系辅导员与本学生，安排紧急干预，必要时转介专业心理机构。'
              : '建议持续关注，定期回访，引导其预约心理咨询。' }}
          </div>
        </div>
        <el-descriptions :column="2" border class="mt-16">
          <el-descriptions-item label="历史最高总分">{{ detail.totalScore }}</el-descriptions-item>
          <el-descriptions-item label="最近测评">{{ formatDateTime(detail.assessTime) }}</el-descriptions-item>
        </el-descriptions>

        <el-alert
          class="mt-16"
          type="info"
          :closable="false"
          show-icon
          title="数据授权提示"
          description="如需查看该学生的完整测评记录与咨询记录，请其先在学生端完成数据授权，再通过「学生数据」页面查看。" />
      </template>
      <el-empty v-else description="暂无数据" />
    </el-drawer>
  </div>
</template>

<script setup>
import { useTablePrefs } from '@/composables/useTablePrefs'
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, UserFilled, Warning, CircleCloseFilled, Flag } from '@element-plus/icons-vue'
import {
  getFocusStudents,
  getFocusCandidates,
  markFocusStudent,
  unmarkFocusStudent
} from '@/api/counselor'
import { formatDateTime, riskLevelText } from '@/utils/format'

const { actionFixed, actionAlign } = useTablePrefs()

const router = useRouter()
const loading = ref(false)
const list = ref([])
const detailVisible = ref(false)
const detail = ref(null)

const markVisible = ref(false)
const markLoading = ref(false)
const candidates = ref([])
const markForm = reactive({ studentId: null, reason: '' })

const risk3Count = computed(() => list.value.filter((r) => r.riskLevel === 3).length)
const risk4Count = computed(() => list.value.filter((r) => r.riskLevel >= 4).length)
const manualCount = computed(() => list.value.filter((r) => r.focusSource === 1).length)

async function load() {
  loading.value = true
  try {
    list.value = (await getFocusStudents()) || []
  } finally {
    loading.value = false
  }
}

function showDetail(row) {
  detail.value = row
  detailVisible.value = true
}

function goFollowUp() {
  router.push('/counselor/followups')
}

/** 打开手动标记对话框并加载候选学生 */
async function openMarkDialog() {
  markForm.studentId = null
  markForm.reason = ''
  markVisible.value = true
  try {
    candidates.value = (await getFocusCandidates()) || []
  } catch (e) {
    candidates.value = []
  }
}

/** 提交手动标记 */
async function submitMark() {
  if (!markForm.studentId) {
    ElMessage.warning('请选择要标记的学生')
    return
  }
  markLoading.value = true
  try {
    await markFocusStudent(markForm.studentId, markForm.reason)
    ElMessage.success('已加入重点关注')
    markVisible.value = false
    await load()
  } finally {
    markLoading.value = false
  }
}

/** 移出重点关注 */
async function handleUnmark(row) {
  try {
    await ElMessageBox.confirm(
      `确认将「${row.nickname || row.realName || row.username}」移出重点关注？`,
      '移出确认',
      { type: 'warning' }
    )
  } catch (e) {
    return
  }
  await unmarkFocusStudent(row.userId)
  ElMessage.success('已移出重点关注')
  await load()
}

onMounted(load)
</script>

<style scoped>
.risk-banner {
  display: flex;
  gap: 12px;
  padding: 14px 16px;
  border-radius: var(--radius-lg);
  margin-bottom: 16px;
}
.risk-banner-danger {
  background: color-mix(in srgb, var(--danger) 10%, #fff);
  border: 1px solid color-mix(in srgb, var(--danger) 40%, #fff);
}
.risk-banner-warning {
  background: color-mix(in srgb, var(--warning) 12%, #fff);
  border: 1px solid color-mix(in srgb, var(--warning) 42%, #fff);
}
.risk-level {
  flex-shrink: 0;
  font-weight: 600;
  color: #fff;
  padding: 6px 12px;
  border-radius: var(--radius-sm);
  font-size: 14px;
}
.risk-banner-danger .risk-level {
  background: var(--danger);
}
.risk-banner-warning .risk-level {
  background: var(--warning);
}
.risk-desc {
  color: var(--text-2);
  font-size: 13px;
  line-height: 1.6;
}
.mt-16 {
  margin-top: 16px;
}
</style>
