<template>
  <div class="page">
    <div class="page-header">
      <h2>量表管理</h2>
      <div class="header-ops">
        <el-button type="success" :icon="Plus" @click="openCreate">新增量表</el-button>
        <el-button type="primary" :icon="Refresh" @click="load">刷新</el-button>
      </div>
    </div>
    <div class="page-card">
      <el-table :data="rows" v-loading="loading" empty-text="暂无量表">
        <el-table-column v-if="actionFixed === 'left'" label="操作" width="160" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button :type="row.status === 1 ? 'warning' : 'success'" link @click="toggleStatus(row)">
              {{ row.status === 1 ? '停用' : '启用' }}
            </el-button>
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="量表名称" width="180" />
        <el-table-column prop="type" label="类型" width="90">
          <template #default="{ row }">{{ scaleTypeText(row.type) }}</template>
        </el-table-column>
        <el-table-column prop="questionCount" label="题目数" width="80" />
        <el-table-column prop="level" label="适用层级" width="90">
          <template #default="{ row }">{{ row.level ?? '-' }}</template>
        </el-table-column>
        <el-table-column prop="description" label="说明" show-overflow-tooltip />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="actionFixed === 'right'" label="操作" width="160" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button :type="row.status === 1 ? 'warning' : 'success'" link @click="toggleStatus(row)">
              {{ row.status === 1 ? '停用' : '启用' }}
            </el-button>
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑量表' : '新增量表'" width="640px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="量表名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="量表类型">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="通用心理测评" :value="0" />
            <el-option label="情绪测评" :value="1" />
            <el-option label="压力测评" :value="2" />
            <el-option label="人格测评" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="适用层级">
          <el-input-number v-model="form.level" :min="0" :max="10" />
        </el-form-item>
        <el-form-item label="量表说明">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="停用" />
        </el-form-item>
        <template v-if="!editing">
          <el-divider content-position="left">量表题目</el-divider>
          <div v-for="(q, i) in form.questions" :key="i" class="question-item">
            <div class="q-head">
              <span>第 {{ i + 1 }} 题</span>
              <el-button type="danger" link size="small" @click="form.questions.splice(i, 1)">删除</el-button>
            </div>
            <el-input v-model="q.content" placeholder="题目内容" style="margin-bottom: 8px" />
            <el-input v-model="q.options" placeholder="选项（英文逗号分隔，如：A.非常符合,B.符合,C.不符合）" />
          </div>
          <el-button :icon="Plus" @click="addQuestion" style="margin-top: 8px">添加题目</el-button>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
        <el-button type="primary" :loading="saving" @click="doSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { useTablePrefs } from '@/composables/useTablePrefs'
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'
import { getScaleList } from '@/api/student'
import { createScale, updateScale, deleteScale, updateScaleStatus } from '@/api/admin'

const { actionFixed, actionAlign } = useTablePrefs()

const loading = ref(false)
const rows = ref([])
const dialogVisible = ref(false)
const editing = ref(false)
const saving = ref(false)
const editingId = ref(null)

const form = reactive({
  name: '', type: 0, level: 1, description: '', status: 1, questions: []
})

const defaultQuestion = () => ({ content: '', options: '', questionNo: 0 })

function scaleTypeText(t) {
  return ['通用', '情绪', '压力', '人格'][t] ?? '通用'
}

async function load() {
  loading.value = true
  try {
    rows.value = (await getScaleList()) || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editing.value = false
  editingId.value = null
  Object.assign(form, { name: '', type: 0, level: 1, description: '', status: 1, questions: [defaultQuestion()] })
  dialogVisible.value = true
}

function openEdit(row) {
  editing.value = true
  editingId.value = row.id
  Object.assign(form, {
    name: row.name, type: row.type ?? 0, level: row.level ?? 1,
    description: row.description || '', status: row.status ?? 1, questions: []
  })
  dialogVisible.value = true
}

function addQuestion() {
  form.questions.push(defaultQuestion())
}

async function doSave() {
  if (!form.name.trim()) {
    ElMessage.warning('请填写量表名称')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await updateScale({ id: editingId.value, name: form.name, type: form.type, level: form.level, description: form.description, status: form.status })
    } else {
      const questions = form.questions
        .filter((q) => q.content.trim())
        .map((q, i) => ({ content: q.content.trim(), options: q.options.trim(), questionNo: i + 1, sort: i + 1 }))
      if (!questions.length) {
        ElMessage.warning('请至少添加一道题目')
        return
      }
      await createScale({
        scale: { name: form.name, type: form.type, level: form.level, description: form.description, status: form.status },
        questions
      })
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row) {
  const next = row.status === 1 ? 0 : 1
  await updateScaleStatus(row.id, next)
  ElMessage.success('状态已更新')
  load()
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除量表「${row.name}」？该操作不可恢复。`, '删除量表', { type: 'warning' })
  } catch {
    return
  }
  await deleteScale(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.question-item {
  border: 1px solid var(--border);
  border-radius: 6px;
  padding: 10px;
  margin-bottom: 8px;
}
.q-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
  font-weight: 600;
}
</style>
