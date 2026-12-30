<template>
  <div class="page">
    <div class="page-header">
      <h2>内容审核</h2>
      <div class="header-ops">
        <el-select v-model="query.status" placeholder="审核状态" clearable style="width: 130px" @change="load">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已驳回" :value="2" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      </div>
    </div>
    <div class="page-card">
      <el-table :data="rows" v-loading="loading" empty-text="暂无待审核内容">
        <el-table-column v-if="actionFixed === 'left'" label="操作" width="170" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" link @click="doReview(row, 1)">通过</el-button>
              <el-button type="danger" link @click="openReject(row)">驳回</el-button>
            </template>
            <el-tag v-else type="info">已处理</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="内容类型" width="100">
          <template #default="{ row }">{{ contentTypeText(row.contentType) }}</template>
        </el-table-column>
        <el-table-column prop="contentId" label="内容ID" width="90" />
        <el-table-column label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag :type="reviewStatusTag(row.status)">{{ reviewStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reviewComment" label="审核意见" show-overflow-tooltip />
        <el-table-column label="审核时间" width="160" :formatter="(r) => formatDateTime(r.reviewTime)" />
        <el-table-column v-if="actionFixed === 'right'" label="操作" width="170" :fixed="actionFixed" :align="actionAlign">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" link @click="doReview(row, 1)">通过</el-button>
              <el-button type="danger" link @click="openReject(row)">驳回</el-button>
            </template>
            <el-tag v-else type="info">已处理</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="rejectVisible" title="驳回内容" width="460px">
      <el-form label-width="90px">
        <el-form-item label="驳回意见">
          <el-input v-model="rejectComment" type="textarea" :rows="3" placeholder="填写驳回原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectVisible = false">关闭</el-button>
        <el-button type="danger" :loading="submitting" @click="doReject">确认驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { useTablePrefs } from '@/composables/useTablePrefs'
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getReviews, reviewContent } from '@/api/admin'
import { formatDateTime } from '@/utils/format'

const { actionFixed, actionAlign } = useTablePrefs()

const loading = ref(false)
const rows = ref([])
const query = reactive({ status: 0 })

const rejectVisible = ref(false)
const rejectComment = ref('')
const rejectTarget = ref(null)
const submitting = ref(false)

function contentTypeText(t) {
  return { 0: '知识文章', 1: '咨询内容', 2: '求助内容', 3: '其他' }[t] ?? '未知'
}
function reviewStatusText(s) {
  return { 0: '待审核', 1: '已通过', 2: '已驳回' }[s] ?? '未知'
}
function reviewStatusTag(s) {
  return { 0: 'warning', 1: 'success', 2: 'danger' }[s] ?? 'info'
}

async function load() {
  loading.value = true
  try {
    rows.value = (await getReviews({ status: query.status })) || []
  } finally {
    loading.value = false
  }
}

async function doReview(row, status) {
  await reviewContent(row.id, status, '')
  ElMessage.success(status === 1 ? '已通过' : '已处理')
  load()
}

function openReject(row) {
  rejectTarget.value = row
  rejectComment.value = ''
  rejectVisible.value = true
}

async function doReject() {
  submitting.value = true
  try {
    await reviewContent(rejectTarget.value.id, 2, rejectComment.value)
    ElMessage.success('已驳回')
    rejectVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>
