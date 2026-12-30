<template>
  <el-table
    :data="data"
    v-loading="loading"
    :size="size"
    class="data-table"
    @selection-change="onSelectionChange"
  >
    <el-table-column v-if="($slots.actions) && (actionFixed === 'left')" label="操作" :width="actionWidth" :fixed="actionFixed" :align="actionAlign">
      <template #default="scope">
        <slot name="actions" :row="scope.row" :index="scope.$index" />
      </template>
    </el-table-column>
    <el-table-column v-if="selectable" type="selection" width="48" />
    <el-table-column
      v-for="col in columns"
      :key="col.prop"
      :prop="col.prop"
      :label="col.label"
      :width="col.width"
      :min-width="col.minWidth"
      :fixed="col.fixed"
      show-overflow-tooltip
    >
      <template #default="scope">
        <slot :name="col.prop" :row="scope.row">
          <span v-if="col.tag && col.tag[scope.row[col.prop]] !== undefined">
            <el-tag :type="col.tagType && col.tagType[scope.row[col.prop]]">{{ col.tag[scope.row[col.prop]] }}</el-tag>
          </span>
          <span v-else-if="col.formatter">{{ col.formatter(scope.row) }}</span>
          <span v-else>{{ scope.row[col.prop] }}</span>
        </slot>
      </template>
    </el-table-column>
    <el-table-column v-if="($slots.actions) && (actionFixed === 'right')" label="操作" :width="actionWidth" :fixed="actionFixed" :align="actionAlign">
      <template #default="scope">
        <slot name="actions" :row="scope.row" :index="scope.$index" />
      </template>
    </el-table-column>
  </el-table>
</template>

<script setup>
import { useTablePrefs } from '@/composables/useTablePrefs'

const { actionFixed, actionAlign } = useTablePrefs()
defineProps({
  data: { type: Array, default: () => [] },
  columns: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
  selectable: { type: Boolean, default: false },
  actionWidth: { type: Number, default: 220 },
  size: { type: String, default: 'default' }
})
const emit = defineEmits(['selection-change'])
function onSelectionChange(rows) {
  emit('selection-change', rows)
}
</script>
