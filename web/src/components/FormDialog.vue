<template>
  <el-dialog
    :model-value="modelValue"
    :title="title"
    :width="width"
    :close-on-click-modal="false"
    append-to-body
    @update:model-value="(v) => emit('update:modelValue', v)"
    @open="onOpen"
    @closed="onClosed"
  >
    <template #header>
      <div class="dialog-title">
        <span class="dialog-title-bar"></span>
        <span>{{ title }}</span>
      </div>
    </template>
    <el-form ref="formRef" :model="formModel" :rules="rules" label-width="110px" v-loading="loading">
      <el-form-item v-for="field in visibleFields" :key="field.prop" :label="field.label" :prop="field.prop">
        <!-- 下拉 -->
        <el-select v-if="field.type === 'select'" v-model="formModel[field.prop]" :placeholder="field.placeholder || '请选择'" clearable :disabled="field.disabled" style="width: 100%">
          <el-option v-for="opt in field.options" :key="opt.value" :label="opt.label" :value="opt.value" />
        </el-select>
        <!-- 文本域 -->
        <el-input v-else-if="field.type === 'textarea'" v-model="formModel[field.prop]" type="textarea" :rows="field.rows || 3" :placeholder="field.placeholder || '请输入'" :disabled="field.disabled" />
        <!-- 数字 -->
        <el-input-number v-else-if="field.type === 'number'" v-model="formModel[field.prop]" :min="field.min" :max="field.max" :disabled="field.disabled" style="width: 100%" />
        <!-- 日期时间 -->
        <el-date-picker v-else-if="field.type === 'datetime'" v-model="formModel[field.prop]" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" :placeholder="field.placeholder || '请选择时间'" style="width: 100%" :disabled="field.disabled" />
        <el-date-picker v-else-if="field.type === 'date'" v-model="formModel[field.prop]" type="date" value-format="YYYY-MM-DD" :placeholder="field.placeholder || '请选择日期'" style="width: 100%" :disabled="field.disabled" />
        <!-- 开关 -->
        <el-switch v-else-if="field.type === 'switch'" v-model="formModel[field.prop]" :active-value="field.activeValue !== undefined ? field.activeValue : 1" :inactive-value="field.inactiveValue !== undefined ? field.inactiveValue : 0" :disabled="field.disabled" />
        <!-- 默认输入框 -->
        <el-input v-else v-model="formModel[field.prop]" :placeholder="field.placeholder || '请输入'" :disabled="field.disabled" :type="field.type === 'password' ? 'password' : 'text'" show-password />
      </el-form-item>
      <el-form-item v-for="field in hiddenFields" :key="field.prop" :prop="field.prop" style="display: none">
        <el-input v-model="formModel[field.prop]" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="emit('update:modelValue', false)">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="onSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  title: { type: String, default: '表单' },
  width: { type: String, default: '560px' },
  fields: { type: Array, default: () => [] },
  initial: { type: Object, default: () => ({}) },
  rules: { type: Object, default: () => ({}) },
  loading: { type: Boolean, default: false },
  submitting: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue', 'submit'])

const formRef = ref(null)
const formModel = reactive({})

const hiddenFields = computed(() => props.fields.filter((f) => f.type === 'hidden'))
const visibleFields = computed(() => props.fields.filter((f) => f.type !== 'hidden'))

function buildModel() {
  for (const key of Object.keys(formModel)) {
    delete formModel[key]
  }
  const base = { ...props.initial }
  Object.assign(formModel, base)
  // 确保所有字段都有默认值
  for (const f of props.fields) {
    if (!(f.prop in formModel)) {
      formModel[f.prop] = f.default !== undefined ? f.default : (f.type === 'select' ? '' : (f.type === 'number' ? undefined : ''))
    }
  }
}

function onOpen() {
  buildModel()
  formRef.value && formRef.value.clearValidate()
}

function onClosed() {
  emit('closed')
}

async function onSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  emit('submit', { ...formModel })
}
</script>

<style scoped>
.dialog-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-1);
}
.dialog-title-bar {
  width: 3px;
  height: 15px;
  border-radius: 999px;
  background: linear-gradient(180deg, var(--brand-500), var(--brand-700));
}
</style>
