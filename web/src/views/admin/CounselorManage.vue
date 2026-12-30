<template>
  <div class="page">
    <div class="page-header">
      <h2>服务人员管理</h2>
      <div class="header-ops">
        <el-input v-model="keyword" placeholder="用户名/姓名" clearable style="width: 200px" @keyup.enter="load" @clear="load" />
        <el-button type="primary" :icon="Search" @click="load">查询</el-button>
        <el-button type="success" :icon="Plus" @click="openCreate">新增服务人员</el-button>
      </div>
    </div>
    <div class="page-card">
      <el-table :data="rows" v-loading="loading" empty-text="暂无服务人员">
        <el-table-column v-if="actionFixed === 'left'" label="操作" width="150" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              link
              @click="toggleStatus(row)"
            >{{ row.status === 1 ? '停用' : '启用' }}</el-button>
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户名" width="130" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="realName" label="姓名" width="110" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" show-overflow-tooltip />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="160" :formatter="(r) => formatDateTime(r.createTime)" />
        <el-table-column v-if="actionFixed === 'right'" label="操作" width="150" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              link
              @click="toggleStatus(row)"
            >{{ row.status === 1 ? '停用' : '启用' }}</el-button>
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="muted-count">共 {{ rows.length }} 名服务人员</div>
    </div>

    <el-dialog v-model="createVisible" title="新增服务人员" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="用户名" required>
          <el-input v-model="form.username" placeholder="登录用户名" />
        </el-form-item>
        <el-form-item label="密码" required>
          <el-input v-model="form.password" type="password" show-password placeholder="初始密码" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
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
import { getUsers, createUser, updateUserStatus, deleteUser } from '@/api/admin'
import { formatDateTime } from '@/utils/format'

const { actionFixed, actionAlign } = useTablePrefs()

const loading = ref(false)
const rows = ref([])
const keyword = ref('')

const createVisible = ref(false)
const saving = ref(false)
const form = reactive({ username: '', password: '', nickname: '', realName: '', phone: '', email: '' })

async function load() {
  loading.value = true
  try {
    rows.value = (await getUsers({ roleCode: 'COUNSELOR', keyword: keyword.value || undefined })) || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, { username: '', password: '', nickname: '', realName: '', phone: '', email: '' })
  createVisible.value = true
}

async function doCreate() {
  if (!form.username || !form.password) {
    ElMessage.warning('请填写用户名与密码')
    return
  }
  saving.value = true
  try {
    await createUser({ ...form, roleCode: 'COUNSELOR' })
    ElMessage.success('服务人员已创建')
    createVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row) {
  const next = row.status === 1 ? 0 : 1
  try {
    await ElMessageBox.confirm(`确认${next === 1 ? '启用' : '停用'}账号「${row.username}」？`, '状态变更', { type: 'warning' })
  } catch {
    return
  }
  await updateUserStatus(row.id, next)
  ElMessage.success('状态已更新')
  load()
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除服务人员「${row.username}」？该操作不可恢复。`, '删除人员', { type: 'warning' })
  } catch {
    return
  }
  await deleteUser(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>
