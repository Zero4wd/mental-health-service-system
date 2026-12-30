<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>回访管理</h2>
        <div class="header-sub">定期跟进咨询后的学生状态，记录回访内容并闭环跟踪。</div>
      </div>
      <div class="header-ops">
        <el-select v-model="query.status" placeholder="回访状态" clearable style="width: 130px" @change="load(1)">
          <el-option label="待回访" :value="0" />
          <el-option label="已回访" :value="1" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="load(1)">查询</el-button>
        <el-button type="success" :icon="Plus" @click="openCreate">新建回访</el-button>
      </div>
    </div>

    <div class="page-card">
      <div class="panel-title">
        回访计划
        <span class="panel-extra">共 {{ total }} 条</span>
      </div>
      <el-table :data="rows" v-loading="loading" class="data-table" empty-text="暂无回访记录">
        <el-table-column v-if="actionFixed === 'left'" label="操作" width="120" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="success" link @click="finish(row)">标记完成</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="id" label="编号" width="70" />
        <el-table-column label="学生ID" prop="userId" width="90" />
        <el-table-column label="关联咨询" prop="consultationId" width="100" />
        <el-table-column label="回访时间" width="160" :formatter="(r) => formatDateTime(r.followUpTime)" />
        <el-table-column prop="content" label="回访内容" show-overflow-tooltip />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'warning' : 'success'">{{ row.status === 0 ? '待回访' : '已回访' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="actionFixed === 'right'" label="操作" width="120" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="success" link @click="finish(row)">标记完成</el-button>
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

    <el-dialog v-model="createVisible" title="新建回访计划" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="学生ID" required>
          <el-input-number v-model="form.userId" :min="1" style="width: 200px" placeholder="学生用户ID" />
        </el-form-item>
        <el-form-item label="关联咨询" required>
          <el-input-number v-model="form.consultationId" :min="1" style="width: 200px" placeholder="咨询记录ID" />
        </el-form-item>
        <el-form-item label="回访时间" required>
          <el-date-picker
            v-model="form.followUpTime"
            type="datetime"
            placeholder="选择回访时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item label="回访内容" required>
          <el-input v-model="form.content" type="textarea" :rows="3" placeholder="回访计划内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">关闭</el-button>
        <el-button type="primary" :loading="saving" @click="doCreate">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { useTablePrefs } from '@/composables/useTablePrefs'
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { getFollowUps, createFollowUp, updateFollowUp } from '@/api/counselor'
import { formatDateTime } from '@/utils/format'

const { actionFixed, actionAlign } = useTablePrefs()

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, status: undefined })

const createVisible = ref(false)
const saving = ref(false)
const form = reactive({ userId: undefined, consultationId: undefined, followUpTime: '', content: '' })

async function load(page = 1) {
  query.page = page
  loading.value = true
  try {
    const res = await getFollowUps({ ...query })
    rows.value = res.list || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

function openCreate() {
  form.userId = undefined
  form.consultationId = undefined
  form.followUpTime = ''
  form.content = ''
  createVisible.value = true
}

async function doCreate() {
  if (!form.userId || !form.consultationId || !form.followUpTime || !form.content.trim()) {
    ElMessage.warning('请完整填写回访计划信息')
    return
  }
  saving.value = true
  try {
    await createFollowUp({ ...form })
    ElMessage.success('回访计划已创建')
    createVisible.value = false
    load(1)
  } finally {
    saving.value = false
  }
}

async function finish(row) {
  try {
    await ElMessageBox.confirm('确认该次回访已完成？', '标记完成', { type: 'warning' })
  } catch {
    return
  }
  await updateFollowUp(row.id, 1)
  ElMessage.success('已标记完成')
  load(query.page)
}

onMounted(() => load(1))
</script>
