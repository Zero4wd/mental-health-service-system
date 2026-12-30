<template>
  <div class="page">
    <div class="page-header">
      <h2>用户管理</h2>
      <div class="header-ops">
        <el-select v-model="query.roleCode" placeholder="角色" clearable style="width: 130px" @change="load">
          <el-option label="学生" value="STUDENT" />
          <el-option label="服务人员" value="COUNSELOR" />
          <el-option label="管理员" value="ADMIN" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="用户名/姓名/学号" clearable style="width: 200px" @keyup.enter="load" @clear="load" />
        <el-button type="primary" :icon="Search" @click="load">查询</el-button>
        <el-button type="success" :icon="Plus" @click="openCreate">新增用户</el-button>
      </div>
    </div>
    <div class="page-card">
      <el-table :data="rows" v-loading="loading" empty-text="暂无用户数据">
        <el-table-column v-if="actionFixed === 'left'" label="操作" width="180" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              link
              @click="toggleStatus(row)"
            >{{ row.status === 1 ? '停用' : '启用' }}</el-button>
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="studentNo" label="学号" width="130" />
        <el-table-column prop="college" label="学院" show-overflow-tooltip />
        <el-table-column prop="grade" label="年级" width="80" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="160" :formatter="(r) => formatDateTime(r.createTime)" />
        <el-table-column v-if="actionFixed === 'right'" label="操作" width="180" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              link
              @click="toggleStatus(row)"
            >{{ row.status === 1 ? '停用' : '启用' }}</el-button>
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="muted-count">共 {{ rows.length }} 条记录（列表接口不分页）</div>
    </div>

    <el-dialog v-model="createVisible" :title="editingId ? '编辑用户' : '新增用户'" width="560px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="角色" required>
          <el-select v-model="form.roleCode" style="width: 100%">
            <el-option label="学生" value="STUDENT" />
            <el-option label="服务人员" value="COUNSELOR" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="用户名" required>
          <el-input v-model="form.username" :disabled="!!editingId" placeholder="登录用户名" />
        </el-form-item>
        <el-form-item :label="editingId ? '新密码' : '密码'" :required="!editingId">
          <el-input v-model="form.password" type="password" show-password :placeholder="editingId ? '留空则不修改密码' : '初始密码'" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="2">女</el-radio>
            <el-radio :value="0">保密</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="学号">
          <el-input v-model="form.studentNo" />
        </el-form-item>
        <el-form-item label="学院">
          <el-input v-model="form.college" />
        </el-form-item>
        <el-form-item label="年级">
          <el-input v-model="form.grade" />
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
        <el-button type="primary" :loading="saving" @click="doSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { useTablePrefs } from '@/composables/useTablePrefs'
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { getUsers, createUser, updateUser, updateUserStatus, deleteUser } from '@/api/admin'
import { formatDateTime } from '@/utils/format'

const { actionFixed, actionAlign } = useTablePrefs()

const loading = ref(false)
const rows = ref([])
const query = reactive({ roleCode: undefined, keyword: '' })

const createVisible = ref(false)
const editingId = ref(null)
const saving = ref(false)
const form = reactive({
  username: '', password: '', nickname: '', realName: '', gender: 0,
  studentNo: '', college: '', grade: '', phone: '', email: '', roleCode: 'STUDENT'
})

async function load() {
  loading.value = true
  try {
    rows.value = (await getUsers({ roleCode: query.roleCode, keyword: query.keyword || undefined })) || []
  } finally {
    loading.value = false
  }
}

function resetForm() {
  Object.assign(form, {
    username: '', password: '', nickname: '', realName: '', gender: 0,
    studentNo: '', college: '', grade: '', phone: '', email: '', roleCode: 'STUDENT'
  })
}

function openCreate() {
  editingId.value = null
  resetForm()
  createVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, {
    username: row.username, password: '', nickname: row.nickname || '', realName: row.realName || '',
    gender: row.gender ?? 0, studentNo: row.studentNo || '', college: row.college || '',
    grade: row.grade || '', phone: row.phone || '', email: row.email || '',
    roleCode: row.roleCode || 'STUDENT'
  })
  createVisible.value = true
}

async function doSave() {
  if (!form.username || !form.roleCode) {
    ElMessage.warning('请填写用户名与角色')
    return
  }
  if (!editingId.value && !form.password) {
    ElMessage.warning('请填写初始密码')
    return
  }
  saving.value = true
  try {
    const payload = { ...form }
    if (editingId.value) {
      if (!payload.password) delete payload.password
      await updateUser(editingId.value, payload)
      ElMessage.success('用户信息已更新')
    } else {
      await createUser(payload)
      ElMessage.success('用户已创建')
    }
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
    await ElMessageBox.confirm(`确认删除用户「${row.username}」？该操作不可恢复。`, '删除用户', { type: 'warning' })
  } catch {
    return
  }
  await deleteUser(row.id)
  ElMessage.success('用户已删除')
  load()
}

onMounted(load)
</script>
