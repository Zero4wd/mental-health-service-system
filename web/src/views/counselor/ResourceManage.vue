<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>资源管理</h2>
        <div class="header-sub">维护学生端可用的心理知识库与自助工具资源，知识文章由管理员统一发布。</div>
      </div>
      <div class="header-ops">
        <el-tag type="info" effect="plain">{{ toolRows.length }} 个自助工具</el-tag>
      </div>
    </div>

    <el-tabs v-model="tab" class="page-card">
      <el-tab-pane label="心理健康知识库" name="knowledge">
        <div class="tab-ops">
          <span class="text-muted">知识文章由管理员统一发布，此处可浏览查看</span>
        </div>
        <el-table :data="knowledgeRows" v-loading="loadingK" class="data-table" empty-text="暂无知识文章">
          <el-table-column prop="id" label="编号" width="80" />
          <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
          <el-table-column prop="author" label="来源" width="140" />
          <el-table-column prop="viewCount" label="浏览量" width="100" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '已发布' : '待审核/下架' }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          class="pager"
          background
          layout="total, prev, pager, next"
          :total="knowledgeTotal"
          :page-size="knowledgeQuery.size"
          :current-page="knowledgeQuery.page"
          @current-change="loadKnowledge"
        />
      </el-tab-pane>

      <el-tab-pane label="自助心理工具" name="tool">
        <div class="tab-ops">
          <el-button type="primary" :icon="Plus" @click="openCreate">新增资源</el-button>
        </div>
        <el-table :data="toolRows" v-loading="loadingT" class="data-table" empty-text="暂无自助工具">
          <el-table-column v-if="actionFixed === 'left'" label="操作" width="150" :fixed="actionFixed" :align="actionAlign">
            <template #default="{ row }">
              <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
              <el-button type="danger" link @click="remove(row)">删除</el-button>
            </template>
          </el-table-column>
          <el-table-column prop="id" label="编号" width="80" />
          <el-table-column prop="name" label="名称" min-width="160" show-overflow-tooltip />
          <el-table-column label="类型" width="120">
            <template #default="{ row }">
              <el-tag>{{ typeText(row.type) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="时长" width="110">
            <template #default="{ row }">{{ row.duration ? row.duration + ' 秒' : '-' }}</template>
          </el-table-column>
          <el-table-column prop="tags" label="标签" min-width="140" show-overflow-tooltip />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '上架' : '下架' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column v-if="actionFixed === 'right'" label="操作" width="150" :fixed="actionFixed" :align="actionAlign">
            <template #default="{ row }">
              <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
              <el-button type="danger" link @click="remove(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="formVisible" :title="editingId ? '编辑资源' : '新增资源'" width="600px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="名称" required>
          <el-input v-model="form.name" placeholder="资源名称" />
        </el-form-item>
        <el-form-item label="类型" required>
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="放松训练" :value="1" />
            <el-option label="呼吸练习" :value="2" />
            <el-option label="白噪音" :value="3" />
            <el-option label="减压文章" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容/介绍">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="资源内容介绍或减压文章正文" />
        </el-form-item>
        <el-form-item label="音频链接">
          <el-input v-model="form.audioUrl" placeholder="音频资源 URL" />
        </el-form-item>
        <el-form-item label="时长(秒)">
          <el-input-number v-model="form.duration" :min="0" />
        </el-form-item>
        <el-form-item label="标签">
          <el-input v-model="form.tags" placeholder="逗号分隔，如：放松,冥想" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">关闭</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { useTablePrefs } from '@/composables/useTablePrefs'
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getKnowledgeList } from '@/api/student'
import { getCounselorResources, createCounselorResource, updateCounselorResource, deleteCounselorResource } from '@/api/counselor'

const { actionFixed, actionAlign } = useTablePrefs()

const tab = ref('knowledge')

// 知识库（只读浏览）
const loadingK = ref(false)
const knowledgeRows = ref([])
const knowledgeTotal = ref(0)
const knowledgeQuery = reactive({ page: 1, size: 10 })

async function loadKnowledge(page = 1) {
  knowledgeQuery.page = page
  loadingK.value = true
  try {
    const res = await getKnowledgeList({ ...knowledgeQuery })
    knowledgeRows.value = res.list || []
    knowledgeTotal.value = res.total || 0
  } finally {
    loadingK.value = false
  }
}

// 自助工具（CRUD）
const loadingT = ref(false)
const toolRows = ref([])
async function loadTools() {
  loadingT.value = true
  try {
    toolRows.value = (await getCounselorResources()) || []
  } finally {
    loadingT.value = false
  }
}

function typeText(type) {
  const map = { 1: '放松训练', 2: '呼吸练习', 3: '白噪音', 4: '减压文章' }
  return map[type] || '其他'
}

const formVisible = ref(false)
const editingId = ref(null)
const saving = ref(false)
const form = reactive({ name: '', type: 1, content: '', audioUrl: '', duration: 0, tags: '', status: 1 })

function openCreate() {
  editingId.value = null
  Object.assign(form, { name: '', type: 1, content: '', audioUrl: '', duration: 0, tags: '', status: 1 })
  formVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, {
    name: row.name, type: row.type, content: row.content, audioUrl: row.audioUrl,
    duration: row.duration || 0, tags: row.tags, status: row.status
  })
  formVisible.value = true
}

async function save() {
  if (!form.name || !form.type) {
    ElMessage.warning('请填写名称与类型')
    return
  }
  saving.value = true
  try {
    if (editingId.value) {
      await updateCounselorResource(editingId.value, { ...form })
    } else {
      await createCounselorResource({ ...form })
    }
    ElMessage.success('资源已保存')
    formVisible.value = false
    loadTools()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除资源「${row.name}」？`, '删除资源', { type: 'warning' })
  } catch {
    return
  }
  await deleteCounselorResource(row.id)
  ElMessage.success('资源已删除')
  loadTools()
}

onMounted(() => {
  loadKnowledge()
  loadTools()
})
</script>

<style scoped>
.tab-ops {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-4);
}
</style>
