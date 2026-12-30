<template>
  <div class="page">
    <div class="page-header">
      <h2>权限管理</h2>
      <div class="header-ops">
        <el-select v-model="currentRoleId" placeholder="选择角色" style="width: 220px" @change="loadPermissions">
          <el-option v-for="r in roles" :key="r.id" :label="r.roleName + '（' + r.roleCode + '）'" :value="r.id" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="loadPermissions">加载权限</el-button>
      </div>
    </div>

    <div class="page-card">
      <template v-if="currentRoleId">
        <div class="panel-title">「{{ currentRoleName }}」的权限配置</div>
        <el-tree
          ref="treeRef"
          :data="treeData"
          node-key="id"
          show-checkbox
          default-expand-all
          :props="{ label: 'permName', children: 'children' }"
          class="perm-tree"
        />
        <div class="muted">勾选状态即该角色最终拥有的权限，保存后立即生效。</div>
        <div class="ops">
          <el-button type="primary" :loading="saving" @click="save">保存权限</el-button>
          <el-button @click="reloadChecked">重置为当前权限</el-button>
        </div>
      </template>
      <el-empty v-else description="请先选择要配置的角色" />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getRoles, getRolePermissions, assignPermissions } from '@/api/admin'

const roles = ref([])
const currentRoleId = ref(null)
const rawPermissions = ref([])
const treeRef = ref(null)
const saving = ref(false)

const currentRoleName = computed(() => {
  const r = roles.value.find((x) => x.id === currentRoleId.value)
  return r ? r.roleName : ''
})

const treeData = computed(() => buildTree(rawPermissions.value))

function buildTree(perms) {
  const map = {}
  const roots = []
  perms.forEach((p) => {
    map[p.id] = { ...p, children: [] }
  })
  perms.forEach((p) => {
    const node = map[p.id]
    const parent = p.parentId && map[p.parentId] ? map[p.parentId] : null
    if (parent) {
      parent.children.push(node)
    } else {
      roots.push(node)
    }
  })
  return roots
}

async function loadRoles() {
  roles.value = (await getRoles()) || []
}

async function loadPermissions() {
  if (!currentRoleId.value) return
  rawPermissions.value = (await getRolePermissions(currentRoleId.value)) || []
  reloadChecked()
}

function reloadChecked() {
  setTimeout(() => {
    if (treeRef.value) {
      treeRef.value.setCheckedKeys(rawPermissions.value.map((p) => p.id))
    }
  }, 0)
}

async function save() {
  if (!treeRef.value) return
  const checked = treeRef.value.getCheckedKeys()
  const half = treeRef.value.getHalfCheckedKeys()
  saving.value = true
  try {
    await assignPermissions(currentRoleId.value, [...checked, ...half])
    ElMessage.success('权限已保存')
  } finally {
    saving.value = false
  }
}

onMounted(loadRoles)
</script>

<style scoped>
.perm-tree { margin: 12px 0; }
.ops { margin-top: 12px; }
.muted { color: var(--text-3); font-size: 13px; }
</style>
