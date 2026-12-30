<template>
  <div class="forget-page">
    <div class="forget-box">
      <div class="forget-header">
        <div class="forget-title">找回密码</div>
        <div class="forget-subtitle">大学生心理健康辅助服务系统</div>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" size="large">
        <el-form-item prop="account">
          <el-input v-model="form.account" placeholder="请输入用户名或手机号" :prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="code">
          <div class="code-row">
            <el-input v-model="form.code" placeholder="请输入验证码" :prefix-icon="Message" />
            <el-button class="code-btn" :disabled="countdown > 0" :loading="sending" @click="handleSendCode">
              {{ countdown > 0 ? `${countdown}s 后重发` : '发送验证码' }}
            </el-button>
          </div>
        </el-form-item>
        <el-form-item prop="newPassword">
          <el-input v-model="form.newPassword" type="password" show-password placeholder="请输入新密码" :prefix-icon="Lock" />
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" show-password placeholder="请再次输入新密码" :prefix-icon="Lock" @keyup.enter="handleReset" />
        </el-form-item>
        <el-button type="primary" class="reset-btn" :loading="loading" @click="handleReset">重置密码</el-button>
      </el-form>
      <div class="forget-links">
        <router-link to="/login" class="back-link">返回登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Message } from '@element-plus/icons-vue'
import { forgotPassword, resetPassword } from '@/api/auth'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const sending = ref(false)
const countdown = ref(0)
let timer = null

const form = reactive({
  account: '',
  code: '',
  newPassword: '',
  confirmPassword: ''
})

const rules = {
  account: [{ required: true, message: '请输入用户名或手机号', trigger: 'blur' }],
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于 6 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

function startCountdown() {
  countdown.value = 60
  timer = setInterval(() => {
    countdown.value -= 1
    if (countdown.value <= 0) {
      clearInterval(timer)
      timer = null
    }
  }, 1000)
}

async function handleSendCode() {
  if (!form.account) {
    ElMessage.warning('请先输入用户名或手机号')
    return
  }
  sending.value = true
  try {
    await forgotPassword({ account: form.account })
    ElMessage.success('验证码已发送（开发环境请查看后端日志）')
    startCountdown()
  } catch (e) {
    // 错误已由 Axios 拦截器提示
  } finally {
    sending.value = false
  }
}

async function handleReset() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  loading.value = true
  try {
    await resetPassword({
      account: form.account,
      code: form.code,
      newPassword: form.newPassword
    })
    ElMessage.success('密码重置成功，请使用新密码登录')
    router.push('/login')
  } catch (e) {
    // 错误已由 Axios 拦截器提示
  } finally {
    loading.value = false
  }
}

onBeforeUnmount(() => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
})
</script>

<style scoped>
.forget-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  background: radial-gradient(1200px 600px at 15% 10%, #1f5147 0%, transparent 55%),
    radial-gradient(900px 500px at 90% 90%, #23594c 0%, transparent 55%),
    linear-gradient(160deg, #173b34 0%, #102b26 100%);
}
.forget-box {
  width: 100%;
  max-width: 420px;
  background: var(--surface);
  border-radius: var(--radius-xl);
  padding: 40px 36px 30px;
  box-shadow: var(--shadow-lg);
  animation: card-in 600ms var(--ease-standard) both;
}
@keyframes card-in {
  from {
    opacity: 0;
    transform: translateY(16px);
  }
  to {
    opacity: 1;
    transform: none;
  }
}
.forget-header {
  text-align: center;
  margin-bottom: 28px;
}
.forget-title {
  font-size: 24px;
  font-weight: 700;
  letter-spacing: -0.015em;
  color: var(--text-1);
}
.forget-subtitle {
  font-size: 13.5px;
  color: var(--text-3);
  margin-top: 8px;
}
.code-row {
  display: flex;
  width: 100%;
  gap: 10px;
}
.code-btn {
  flex-shrink: 0;
  width: 124px;
}
.reset-btn {
  width: 100%;
  margin-top: 6px;
  height: 44px;
  font-size: 15px;
  font-weight: 600;
}
.forget-links {
  margin-top: 20px;
  text-align: center;
}
.back-link {
  font-size: 13px;
  color: var(--brand-600);
  text-decoration: none;
  transition: color var(--duration-short) var(--ease-standard);
}
.back-link:hover {
  color: var(--brand-700);
  text-decoration: underline;
}
</style>
