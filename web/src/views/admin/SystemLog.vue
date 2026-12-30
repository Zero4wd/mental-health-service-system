<template>
  <div class="page">
    <div class="page-header">
      <h2>系统日志</h2>
      <div class="header-ops">
        <el-input v-model="query.keyword" placeholder="操作/详情关键词" clearable style="width: 220px" @keyup.enter="load(1)" @clear="load(1)" />
        <el-button type="primary" :icon="Search" @click="load(1)">查询</el-button>
      </div>
    </div>
    <div class="page-card">
      <el-table :data="rows" v-loading="loading" empty-text="暂无系统日志">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="userId" label="用户ID" width="90" />
        <el-table-column prop="action" label="操作" width="160" show-overflow-tooltip :align="actionAlign" />
        <el-table-column prop="detail" label="详情" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP 地址" width="140" />
        <el-table-column label="时间" width="170" :formatter="(r) => formatDateTime(r.createTime)" />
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
  </div>
</template>

<script setup>
import { useTablePrefs } from '@/composables/useTablePrefs'
import { onMounted, reactive, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { getLogs } from '@/api/admin'
import { formatDateTime } from '@/utils/format'

const { actionFixed, actionAlign } = useTablePrefs()

const loading = ref(false)
const rows = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '' })

async function load(page = 1) {
  query.page = page
  loading.value = true
  try {
    const res = await getLogs({ page: query.page, size: query.size, keyword: query.keyword || undefined })
    rows.value = res.list || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

onMounted(() => load(1))
</script>
