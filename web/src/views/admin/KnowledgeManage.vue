<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>知识管理</h2>
        <div class="header-sub">维护学生端可见的心理科普文章：按分类组织、区分发布与草稿，发布后立即在学生端生效</div>
      </div>
      <div class="header-ops">
        <el-button :icon="Collection" @click="openCategoryManager">分类管理</el-button>
        <el-button type="primary" :icon="Plus" @click="openCreate">发布文章</el-button>
        <el-button :icon="Refresh" :loading="loading" @click="loadAll">刷新</el-button>
      </div>
    </div>

    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <div class="stat-card stat-teal">
          <div class="stat-icon"><el-icon><Reading /></el-icon></div>
          <div class="stat-body">
            <div class="stat-value">{{ stats.totalCount ?? 0 }}</div>
            <div class="stat-label">文章总数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-green">
          <div class="stat-icon"><el-icon><CircleCheck /></el-icon></div>
          <div class="stat-body">
            <div class="stat-value">{{ stats.publishedCount ?? 0 }}</div>
            <div class="stat-label">已发布</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-amber">
          <div class="stat-icon"><el-icon><EditPen /></el-icon></div>
          <div class="stat-body">
            <div class="stat-value">{{ stats.draftCount ?? 0 }}</div>
            <div class="stat-label">草稿箱</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-blue">
          <div class="stat-icon"><el-icon><View /></el-icon></div>
          <div class="stat-body">
            <div class="stat-value">{{ stats.totalViews ?? 0 }}</div>
            <div class="stat-label">累计阅读量</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="mt-16">
      <el-col :span="17">
        <div class="page-card">
          <div class="panel-title">文章列表</div>
          <div class="toolbar">
            <el-input
              v-model="query.keyword"
              placeholder="搜索标题 / 正文 / 标签"
              clearable
              style="width: 230px"
              :prefix-icon="Search"
              @keyup.enter="reload"
              @clear="reload" />
            <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 150px" @change="reload">
              <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
            <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 130px" @change="reload">
              <el-option label="已发布" :value="1" />
              <el-option label="草稿" :value="0" />
            </el-select>
            <el-button type="primary" :icon="Search" @click="reload">查询</el-button>
            <span class="spacer" />
            <span class="text-muted">共 {{ total }} 篇文章</span>
          </div>

          <el-table :data="rows" v-loading="loading" class="data-table" empty-text="暂无知识内容">
            <el-table-column v-if="actionFixed === 'left'" label="操作" width="180" :fixed="actionFixed" :align="actionAlign">
              <template #default="{ row }">
                <el-button type="primary" link @click="openPreview(row)">预览</el-button>
                <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
                <el-button v-if="row.status !== 1" type="success" link @click="publish(row)">发布</el-button>
                <el-button type="danger" link @click="remove(row)">删除</el-button>
              </template>
            </el-table-column>
            <el-table-column label="标题" min-width="260" show-overflow-tooltip>
              <template #default="{ row }">
                <div class="title-cell">
                  <span class="title-text">{{ row.title }}</span>
                  <span class="title-cat">{{ categoryName(row.categoryId) }} · {{ row.author || '心理健康中心' }} · {{ formatDateTime(row.createTime) }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="标签" width="150" show-overflow-tooltip>
              <template #default="{ row }">
                <div class="tag-cell">
                  <el-tag v-for="t in splitTags(row.tags)" :key="t" size="small" effect="plain">{{ t }}</el-tag>
                  <span v-if="!splitTags(row.tags).length" class="text-muted">—</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="阅读量" width="100" align="right">
              <template #default="{ row }">
                <span class="num">{{ row.viewCount ?? 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="96">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                  {{ row.status === 1 ? '已发布' : '草稿' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column v-if="actionFixed === 'right'" label="操作" width="180" :fixed="actionFixed" :align="actionAlign">
              <template #default="{ row }">
                <el-button type="primary" link @click="openPreview(row)">预览</el-button>
                <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
                <el-button v-if="row.status !== 1" type="success" link @click="publish(row)">发布</el-button>
                <el-button type="danger" link @click="remove(row)">删除</el-button>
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
            @current-change="onPageChange"
          />
        </div>
      </el-col>

      <el-col :span="7">
        <div class="page-card">
          <div class="panel-title">分类分布</div>
          <e-chart v-if="hasCategoryData" :option="categoryOption" height="200px" />
          <el-empty v-else description="暂无分类统计数据" :image-size="70" />
          <div class="category-list">
            <div v-for="c in categories" :key="c.id" class="category-item">
              <div class="cat-body">
                <div class="cat-name">{{ c.name }}</div>
                <div class="cat-meta">{{ categoryStat(c.id).totalCount ?? 0 }} 篇 · 已发布 {{ categoryStat(c.id).publishedCount ?? 0 }}</div>
              </div>
              <div class="cat-views num">{{ categoryStat(c.id).viewCount ?? 0 }} 阅读</div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 文章预览 -->
    <el-drawer v-model="previewVisible" title="文章预览" size="520px">
      <template v-if="previewRow">
        <h3 class="preview-title">{{ previewRow.title }}</h3>
        <div class="preview-meta">
          <el-tag size="small" effect="plain">{{ categoryName(previewRow.categoryId) }}</el-tag>
          <el-tag size="small" :type="previewRow.status === 1 ? 'success' : 'info'">
            {{ previewRow.status === 1 ? '已发布' : '草稿' }}
          </el-tag>
          <span class="text-muted">{{ previewRow.author || '心理健康中心' }}</span>
          <span class="text-muted">{{ formatDateTime(previewRow.createTime) }}</span>
          <span class="text-muted">{{ previewRow.viewCount ?? 0 }} 次阅读</span>
        </div>
        <div class="preview-body" v-html="renderMarkdown(previewRow.content)"></div>
      </template>
    </el-drawer>

    <!-- 编辑 / 发布 -->
    <el-dialog v-model="dialogVisible" :title="editing ? '编辑文章' : '发布文章'" width="720px" top="6vh">
      <el-form :model="form" label-width="88px" class="knowledge-form">
        <el-form-item label="标题" required>
          <el-input v-model="form.title" placeholder="一句话点明文章主题" maxlength="60" show-word-limit />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="分类">
              <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%">
                <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="作者">
              <el-input v-model="form.author" placeholder="心理健康中心" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="标签">
          <el-input v-model="form.tags" placeholder="多个标签用逗号分隔，如：情绪,调节" />
        </el-form-item>
        <el-form-item label="封面图">
          <el-input v-model="form.cover" placeholder="图片 URL（可选）" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">发布</el-radio>
            <el-radio :value="0">草稿</el-radio>
          </el-radio-group>
          <div class="muted">发布后学生端立即可见；草稿仅管理员可见</div>
        </el-form-item>
        <el-form-item label="正文内容" required>
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="14"
            placeholder="支持 Markdown：## 小标题、- 列表项、**加粗**"
            resize="vertical" />
          <div class="muted">建议按「概念 → 方法 → 行动建议」组织小节，用 ## 标注小标题、- 标注要点，便于移动端阅读</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
        <el-button type="primary" :loading="saving" @click="doSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 分类管理 -->
    <el-dialog v-model="categoryVisible" title="知识分类管理" width="560px">
      <div class="toolbar">
        <el-input v-model="newCategory.name" placeholder="新增分类名称" style="width: 220px" />
        <el-input-number v-model="newCategory.sort" :min="0" :max="999" :step="1" controls-position="right" style="width: 130px" />
        <el-button type="primary" :icon="Plus" @click="addCategory">新增</el-button>
      </div>
      <el-table :data="categories" class="data-table" empty-text="暂无分类">
        <el-table-column v-if="actionFixed === 'left'" label="操作" width="90" :align="actionAlign">
          <template #default="{ row }">
            <el-button type="danger" link @click="removeCategory(row)">删除</el-button>
          </template>
        </el-table-column>
        <el-table-column label="分类名称" min-width="160">
          <template #default="{ row }">
            <el-input v-model="row.name" size="small" @change="saveCategory(row)" />
          </template>
        </el-table-column>
        <el-table-column label="排序" width="110">
          <template #default="{ row }">
            <el-input-number v-model="row.sort" size="small" :min="0" :max="999" controls-position="right" @change="saveCategory(row)" />
          </template>
        </el-table-column>
        <el-table-column label="文章数" width="90" align="right">
          <template #default="{ row }">
            <span class="num">{{ categoryStat(row.id).totalCount ?? 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column v-if="actionFixed === 'right'" label="操作" width="90" :align="actionAlign">
          <template #default="{ row }">
            <el-button type="danger" link @click="removeCategory(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="categoryVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { useTablePrefs } from '@/composables/useTablePrefs'
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search, Reading, CircleCheck, EditPen, View, Collection } from '@element-plus/icons-vue'
import EChart from '@/components/EChart.vue'
import {
  getAdminKnowledgeList,
  getAdminKnowledgeStats,
  createKnowledge,
  updateKnowledge,
  deleteKnowledge,
  getKnowledgeCategories,
  createKnowledgeCategory,
  updateKnowledgeCategory,
  deleteKnowledgeCategory
} from '@/api/admin'
import { formatDateTime } from '@/utils/format'
import { chartPalette } from '@/utils/theme'

const { actionFixed, actionAlign } = useTablePrefs()

const loading = ref(false)
const saving = ref(false)
const rows = ref([])
const categories = ref([])
const stats = ref({})
const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '', categoryId: undefined, status: undefined })

const dialogVisible = ref(false)
const editing = ref(false)
const editingId = ref(null)
const form = reactive({ title: '', categoryId: undefined, author: '', tags: '', cover: '', status: 1, content: '' })

const previewVisible = ref(false)
const previewRow = ref(null)

const categoryVisible = ref(false)
const newCategory = reactive({ name: '', sort: 0 })

/* ---------- 数据加载 ---------- */

async function load() {
  loading.value = true
  try {
    const res = await getAdminKnowledgeList({
      categoryId: query.categoryId,
      keyword: query.keyword || undefined,
      status: query.status,
      page: query.page,
      size: query.size
    })
    rows.value = (res && res.list) || []
    total.value = (res && res.total) || 0
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  categories.value = (await getKnowledgeCategories()) || []
}

async function loadStats() {
  try {
    stats.value = (await getAdminKnowledgeStats()) || {}
  } catch (e) {
    stats.value = {}
  }
}

function loadAll() {
  load()
  loadStats()
}

function reload() {
  query.page = 1
  load()
}

function onPageChange(page) {
  query.page = page
  load()
}

/* ---------- 辅助方法 ---------- */

function categoryName(id) {
  const c = categories.value.find((x) => x.id === id)
  return c ? c.name : '未分类'
}

function categoryStat(id) {
  const list = stats.value.categoryStats || []
  const row = list.find((x) => Number(x.categoryId) === Number(id))
  return row || {}
}

function splitTags(tags) {
  if (!tags) return []
  return String(tags).split(/[,，]/).map((t) => t.trim()).filter(Boolean)
}

const palette = computed(() => chartPalette())

const hasCategoryData = computed(() => (stats.value.categoryStats || []).length > 0)

const categoryOption = computed(() => {
  const list = stats.value.categoryStats || []
  // 按文章数降序，横向条形图可完整显示分类名称，避免饼图标签被卡片裁切
  const data = list
    .map((r) => ({
      name: categoryName(r.categoryId),
      value: Number(r.totalCount) || 0,
      itemStyle: { color: palette.value.brand, borderRadius: [0, 4, 4, 0] }
    }))
    .sort((a, b) => a.value - b.value)
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { show: false },
    grid: { left: 8, right: 36, top: 12, bottom: 8, containLabel: true },
    xAxis: { type: 'value', minInterval: 1 },
    yAxis: {
      type: 'category',
      data: data.map((d) => d.name),
      axisLabel: { fontSize: 12 }
    },
    series: [{
      type: 'bar',
      name: '文章数',
      barMaxWidth: 22,
      itemStyle: { color: palette.value.brand, borderRadius: [0, 4, 4, 0] },
      label: { show: true, position: 'right', formatter: '{c} 篇', color: palette.value.text2, fontSize: 12 },
      data
    }]
  }
})

/** 轻量 Markdown 渲染：与 Android 端 markdownToSpannable 保持一致的语义 */
function renderMarkdown(raw) {
  if (!raw) return '<p class="empty-line">正文内容为空</p>'
  const escape = (s) =>
    String(s)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
  const lines = escape(raw).split('\n')
  const out = []
  let inList = false
  const closeList = () => {
    if (inList) {
      out.push('</ul>')
      inList = false
    }
  }
  lines.forEach((line) => {
    const trimmed = line.trim()
    if (!trimmed) {
      closeList()
      return
    }
    const heading = trimmed.match(/^(#{1,3})\s+(.*)$/)
    if (heading) {
      closeList()
      const level = Math.min(4, heading[1].length + 1)
      out.push(`<h${level} class="md-h">${bold(heading[2])}</h${level}>`)
      return
    }
    if (/^[-*]\s+/.test(trimmed)) {
      if (!inList) {
        out.push('<ul class="md-list">')
        inList = true
      }
      out.push(`<li>${bold(trimmed.replace(/^[-*]\s+/, ''))}</li>`)
      return
    }
    closeList()
    out.push(`<p>${bold(trimmed)}</p>`)
  })
  closeList()
  return out.join('')
}

function bold(text) {
  return String(text).replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
}

/* ---------- 交互 ---------- */

function openCreate() {
  editing.value = false
  editingId.value = null
  Object.assign(form, {
    title: '',
    categoryId: categories.value.length ? categories.value[0].id : undefined,
    author: '心理健康中心',
    tags: '',
    cover: '',
    status: 1,
    content: ''
  })
  dialogVisible.value = true
}

function openEdit(row) {
  editing.value = true
  editingId.value = row.id
  Object.assign(form, {
    title: row.title || '',
    categoryId: row.categoryId ?? undefined,
    author: row.author || '',
    tags: row.tags || '',
    cover: row.cover || '',
    status: row.status ?? 1,
    content: row.content || ''
  })
  dialogVisible.value = true
}

function openPreview(row) {
  previewRow.value = row
  previewVisible.value = true
}

async function doSave() {
  if (!form.title.trim() || !form.content.trim()) {
    ElMessage.warning('请填写标题与正文内容')
    return
  }
  saving.value = true
  try {
    const payload = { ...form, categoryId: form.categoryId || undefined }
    if (editing.value) {
      await updateKnowledge({ id: editingId.value, ...payload })
    } else {
      await createKnowledge(payload)
    }
    ElMessage.success(editing.value ? '文章已更新' : '文章已发布')
    dialogVisible.value = false
    loadAll()
  } finally {
    saving.value = false
  }
}

async function publish(row) {
  try {
    await ElMessageBox.confirm(`确认发布文章「${row.title}」？发布后学生端立即可见。`, '发布文章', {
      type: 'success',
      confirmButtonText: '确认发布'
    })
  } catch {
    return
  }
  await updateKnowledge({ id: row.id, title: row.title, content: row.content, status: 1 })
  ElMessage.success('已发布')
  loadAll()
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除文章「${row.title}」？该操作不可恢复。`, '删除文章', {
      type: 'warning',
      confirmButtonText: '确认删除'
    })
  } catch {
    return
  }
  await deleteKnowledge(row.id)
  ElMessage.success('已删除')
  if (rows.value.length === 1 && query.page > 1) query.page -= 1
  loadAll()
}

/* ---------- 分类管理 ---------- */

function openCategoryManager() {
  newCategory.name = ''
  newCategory.sort = categories.value.length + 1
  categoryVisible.value = true
}

async function addCategory() {
  if (!newCategory.name.trim()) {
    ElMessage.warning('请填写分类名称')
    return
  }
  await createKnowledgeCategory({ name: newCategory.name.trim(), sort: newCategory.sort })
  ElMessage.success('分类已新增')
  newCategory.name = ''
  await loadCategories()
  loadStats()
}

async function saveCategory(row) {
  if (!row.name || !row.name.trim()) {
    ElMessage.warning('分类名称不能为空')
    await loadCategories()
    return
  }
  await updateKnowledgeCategory({ id: row.id, name: row.name.trim(), sort: row.sort })
  ElMessage.success('分类已保存')
  await loadCategories()
}

async function removeCategory(row) {
  const cnt = categoryStat(row.id).totalCount ?? 0
  const tip = cnt > 0
    ? `分类「${row.name}」下还有 ${cnt} 篇文章，删除后这些文章将变为「未分类」。确认删除？`
    : `确认删除分类「${row.name}」？`
  try {
    await ElMessageBox.confirm(tip, '删除分类', { type: 'warning', confirmButtonText: '确认删除' })
  } catch {
    return
  }
  await deleteKnowledgeCategory(row.id)
  ElMessage.success('分类已删除')
  await loadCategories()
  loadStats()
}

onMounted(async () => {
  await loadCategories()
  loadAll()
})
</script>

<style scoped>
.header-sub {
  margin-top: 6px;
  font-size: 13px;
  color: var(--text-3);
  line-height: 1.6;
}
.stat-row {
  margin-bottom: 4px;
}
.mt-16 {
  margin-top: 16px;
}

/* 标题单元格：主标题 + 次级信息（分类 · 作者 · 时间） */
.title-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
  line-height: 1.35;
  min-width: 0;
}
.title-text {
  font-weight: 600;
  color: var(--text-1);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.title-cat {
  font-size: 12px;
  color: var(--text-3);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.tag-cell {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}

.category-list {
  margin-top: 16px;
  border-top: 1px solid var(--border);
  padding-top: 8px;
}
.category-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 10px 2px;
  border-bottom: 1px solid var(--border);
}
.category-item:last-child {
  border-bottom: none;
}
.cat-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-1);
}
.cat-meta {
  font-size: 12px;
  color: var(--text-3);
  margin-top: 2px;
}
.cat-views {
  font-size: 12px;
  color: var(--text-2);
  white-space: nowrap;
}

/* 预览 */
.preview-title {
  margin: 0 0 10px;
  font-size: 19px;
  font-weight: 700;
  color: var(--text-1);
  line-height: 1.4;
}
.preview-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--border);
  font-size: 12px;
}
.preview-body {
  margin-top: 16px;
  font-size: 14px;
  line-height: 1.85;
  color: var(--text-1);
}
.preview-body :deep(p) {
  margin: 0 0 12px;
}
.preview-body :deep(.md-h) {
  margin: 18px 0 8px;
  font-size: 15px;
  font-weight: 700;
  color: var(--brand-700);
}
.preview-body :deep(.md-list) {
  margin: 0 0 12px;
  padding-left: 20px;
}
.preview-body :deep(.md-list li) {
  margin-bottom: 6px;
}
.preview-body :deep(.empty-line) {
  color: var(--text-3);
}

.knowledge-form .muted {
  font-size: 12px;
  line-height: 1.5;
  margin-top: 4px;
  color: var(--text-3);
}
</style>
