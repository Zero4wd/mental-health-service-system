<template>
  <div class="login-page">
    <!-- 主题快速切换 -->
    <el-popover
      v-model:visible="themeVisible"
      placement="bottom-end"
      :width="380"
      trigger="click"
      popper-class="theme-popover"
    >
      <template #reference>
        <button class="login-theme-btn" type="button" title="切换主题风格">
          <el-icon><Brush /></el-icon>
          <span>主题风格</span>
        </button>
      </template>
      <ThemePicker @applied="themeVisible = false" />
    </el-popover>

    <!-- 左侧品牌叙事区 -->
    <section class="brand-side">
      <div class="brand-glow glow-1"></div>
      <div class="brand-glow glow-2"></div>

      <div class="brand-inner">
        <div class="brand-logo">
          <span class="brand-logo-mark">
            <svg viewBox="0 0 32 32" width="20" height="20" aria-hidden="true">
              <path
                d="M16 27c-6.2-3.9-9.6-8.1-9.6-12.6C6.4 10.1 9.4 7 13.2 7c2 0 3.4 1 4.3 2.2.9-1.2 2.3-2.2 4.3-2.2 3.8 0 6.8 3.1 6.8 7.4 0 4.5-3.4 8.7-9.6 12.6z"
                fill="none" stroke="currentColor" stroke-width="2.2" stroke-linejoin="round" />
            </svg>
          </span>
          <span class="brand-logo-text">心晴 · 心理健康服务平台</span>
        </div>

        <h1 class="brand-title">
          每一次倾诉<br />都值得被认真对待
        </h1>
        <p class="brand-desc">
          面向大学生心理健康的多端协同辅助服务平台，融合心理测评、情绪追踪、
          AI 陪伴对话与咨询师工作站，为校园心理健康工作提供完整闭环。
        </p>

        <ul class="brand-features">
          <li><span class="feat-dot"></span>AI 心理助手 · 7×24 情绪陪伴</li>
          <li><span class="feat-dot"></span>专业量表测评与风险分层</li>
          <li><span class="feat-dot"></span>预约咨询 · 随访记录一体化</li>
          <li><span class="feat-dot"></span>个性化成长计划与知识推送</li>
        </ul>
      </div>
    </section>

    <!-- 右侧登录表单 -->
    <section class="form-side">
      <div class="login-card">
        <div class="login-header">
          <h2 class="login-title">欢迎回来</h2>
          <p class="login-subtitle">请使用心理服务人员或管理员账号登录</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="handleLogin">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" :prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              show-password
              placeholder="请输入密码"
              :prefix-icon="Lock"
            />
          </el-form-item>
          <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
            {{ loading ? '登录中...' : '登 录' }}
          </el-button>
        </el-form>

        <div class="login-links">
          <router-link to="/forget" class="forget-link">忘记密码？</router-link>
        </div>

        <div class="demo-accounts">
          <div class="demo-title">演示账号</div>
          <div class="demo-list">
            <button class="demo-chip" type="button" @click="fill('admin', 'admin123')">
              <b>管理员</b><span>admin / admin123</span>
            </button>
            <button class="demo-chip" type="button" @click="fill('counselor', 'admin123')">
              <b>服务人员</b><span>counselor / admin123</span>
            </button>
          </div>
        </div>

        <p class="login-tip">本系统数据仅用于心理健康教育与辅助，不构成医疗诊断</p>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Brush } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { usePermissionStore } from '@/stores/permission'
import ThemePicker from '@/components/ThemePicker.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const permissionStore = usePermissionStore()
const themeVisible = ref(false)

const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function fill(username, password) {
  form.username = username
  form.password = password
}

const roleHome = {
  COUNSELOR: '/counselor/workbench',
  ADMIN: '/admin/users',
  STUDENT: '/home'
}

async function handleLogin() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  loading.value = true
  try {
    const data = await userStore.login({ ...form })
    permissionStore.setRole(data.role)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect
    if (redirect) {
      router.push(redirect)
    } else {
      router.push(roleHome[data.role] || '/home')
    }
  } catch (e) {
    // 错误已由 Axios 拦截器提示
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.15fr 0.85fr;
  background: var(--bg-app);
  position: relative;
}

/* 主题切换入口 */
.login-theme-btn {
  position: absolute;
  top: 22px;
  right: 24px;
  z-index: 5;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 32px;
  padding: 0 13px;
  border-radius: var(--radius-pill);
  border: 1px solid var(--border);
  background: var(--surface);
  color: var(--text-2);
  font-size: 12.5px;
  font-family: inherit;
  cursor: pointer;
  box-shadow: var(--shadow-sm);
  transition: color var(--duration-short) var(--ease-standard),
    border-color var(--duration-short) var(--ease-standard),
    transform var(--duration-short) var(--ease-standard);
}
.login-theme-btn:hover {
  color: var(--brand-600);
  border-color: var(--brand-300);
  transform: translateY(-1px);
}
.login-theme-btn .el-icon {
  font-size: 15px;
}

/* ---------- 品牌侧（跟随主题色） ---------- */
.brand-side {
  position: relative;
  overflow: hidden;
  padding: 56px 60px;
  display: flex;
  align-items: center;
  background: linear-gradient(158deg, var(--brand-800) 0%, var(--brand-900) 52%, var(--brand-950) 100%);
}
.brand-glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(90px);
  pointer-events: none;
}
.glow-1 {
  width: 460px;
  height: 460px;
  top: -140px;
  right: -120px;
  background: radial-gradient(circle, var(--shadow-brand-soft), transparent 70%);
}
.glow-2 {
  width: 380px;
  height: 380px;
  bottom: -150px;
  left: -100px;
  background: radial-gradient(circle, var(--accent-100), transparent 70%);
  opacity: 0.32;
}
.brand-inner {
  position: relative;
  z-index: 1;
  max-width: 520px;
  animation: brand-in 700ms var(--ease-standard) both;
}
@keyframes brand-in {
  from {
    opacity: 0;
    transform: translateY(14px);
  }
  to {
    opacity: 1;
    transform: none;
  }
}
.brand-logo {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 7px 16px 7px 7px;
  border-radius: var(--radius-pill);
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.12);
  margin-bottom: 34px;
}
.brand-logo-mark {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  color: var(--brand-950);
  background: linear-gradient(140deg, var(--brand-300), var(--brand-500));
}
.brand-logo-text {
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.04em;
  color: rgba(255, 255, 255, 0.9);
}
.brand-title {
  margin: 0 0 20px;
  font-size: clamp(32px, 4vw, 46px);
  line-height: 1.28;
  font-weight: 700;
  letter-spacing: -0.02em;
  color: #fff;
}
.brand-desc {
  margin: 0 0 34px;
  font-size: 15px;
  line-height: 1.85;
  color: rgba(255, 255, 255, 0.62);
  max-width: 440px;
}
.brand-features {
  list-style: none;
  margin: 0;
  padding: 0;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px 20px;
}
.brand-features li {
  display: flex;
  align-items: center;
  gap: 9px;
  font-size: 13.5px;
  color: rgba(255, 255, 255, 0.78);
}
.feat-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  flex-shrink: 0;
  background: var(--brand-300);
  box-shadow: 0 0 0 3px var(--shadow-brand-soft);
}

/* ---------- 表单侧 ---------- */
.form-side {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 32px;
  background: var(--bg-app);
}
.login-card {
  width: 100%;
  max-width: 400px;
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: var(--radius-xl);
  padding: 40px 36px 30px;
  box-shadow: var(--shadow-md);
  animation: card-in 600ms 120ms var(--ease-standard) both;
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
.login-header {
  margin-bottom: 26px;
}
.login-title {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  letter-spacing: -0.015em;
  color: var(--text-1);
}
.login-subtitle {
  margin: 8px 0 0;
  font-size: 13.5px;
  color: var(--text-3);
}
.login-btn {
  width: 100%;
  margin-top: 6px;
  height: 44px;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.04em;
}
.login-links {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}
.forget-link {
  font-size: 13px;
  color: var(--brand-600);
  text-decoration: none;
  transition: color var(--duration-short) var(--ease-standard);
}
.forget-link:hover {
  color: var(--brand-700);
  text-decoration: underline;
}

/* 演示账号 */
.demo-accounts {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px dashed var(--border);
}
.demo-title {
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.1em;
  color: var(--text-3);
  margin-bottom: 10px;
}
.demo-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}
.demo-chip {
  display: flex;
  flex-direction: column;
  gap: 2px;
  align-items: flex-start;
  padding: 9px 12px;
  border-radius: var(--radius-md);
  border: 1px solid var(--border);
  background: var(--surface-muted);
  cursor: pointer;
  text-align: left;
  font-family: inherit;
  transition: border-color var(--duration-short) var(--ease-standard),
    background-color var(--duration-short) var(--ease-standard),
    transform var(--duration-short) var(--ease-standard);
}
.demo-chip:hover {
  border-color: var(--brand-300);
  background: var(--brand-050);
  transform: translateY(-1px);
}
.demo-chip b {
  font-size: 13px;
  color: var(--text-1);
}
.demo-chip span {
  font-size: 11px;
  color: var(--text-3);
  font-family: var(--font-mono);
}

.login-tip {
  margin: 20px 0 0;
  text-align: center;
  font-size: 11.5px;
  line-height: 1.6;
  color: var(--text-3);
}

/* ---------- 响应式 ---------- */
@media (max-width: 980px) {
  .login-page {
    grid-template-columns: 1fr;
  }
  .brand-side {
    padding: 40px 32px;
  }
  .brand-title {
    font-size: 30px;
  }
  .brand-features {
    grid-template-columns: 1fr;
  }
  .form-side {
    padding: 32px 20px 48px;
  }
}
</style>
