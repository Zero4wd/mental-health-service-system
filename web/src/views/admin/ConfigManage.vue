<template>
  <div class="page">
    <div class="page-header">
      <h2>系统配置</h2>
      <div class="header-ops">
        <el-button type="success" :icon="Plus" @click="openCreate">新增配置</el-button>
        <el-button type="primary" :icon="Refresh" @click="load">刷新</el-button>
      </div>
    </div>
    <div class="page-card">
      <el-table :data="rows" v-loading="loading" empty-text="暂无系统配置">
        <el-table-column v-if="actionFixed === 'left'" label="操作" width="160" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="configKey" label="配置键" width="220" />
        <el-table-column prop="configValue" label="配置值" show-overflow-tooltip />
        <el-table-column prop="description" label="说明" show-overflow-tooltip />
        <el-table-column v-if="actionFixed === 'right'" label="操作" width="160" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑配置' : '新增配置'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="配置键" required>
          <el-input v-model="form.configKey" :disabled="editing" placeholder="如 system.name" />
        </el-form-item>
        <el-form-item label="配置值" required>
          <el-input v-model="form.configValue" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" />
        </el-form-item>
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
import { getConfigs, setConfig, deleteConfig } from '@/api/admin'

const { actionFixed, actionAlign } = useTablePrefs()

const loading = ref(false)
const rows = ref([])
const dialogVisible = ref(false)
const editing = ref(false)
const saving = ref(false)
const form = reactive({ configKey: '', configValue: '', description: '' })

async function load() {
  loading.value = true
  try {
    rows.value = (await getConfigs()) || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editing.value = false
  Object.assign(form, { configKey: '', configValue: '', description: '' })
  dialogVisible.value = true
}

function openEdit(row) {
  editing.value = true
  Object.assign(form, { configKey: row.configKey, configValue: row.configValue, description: row.description })
  dialogVisible.value = true
}

async function doSave() {
  if (!form.configKey.trim() || !form.configValue.trim()) {
    ElMessage.warning('请填写配置键与配置值')
    return
  }
  saving.value = true
  try {
    await setConfig({ ...form })
    ElMessage.success('配置已保存')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除配置「${row.configKey}」？`, '删除配置', { type: 'warning' })
  } catch {
    return
  }
  await deleteConfig(row.configKey)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>
