<template>
  <div class="auth-page">
    <div class="auth-container">
      <!-- Left Panel -->
      <div class="auth-left">
        <div class="auth-left-content">
          <RouterLink to="/" class="auth-logo">
            <span class="logo-icon">🐾</span>
            <span class="logo-name">Donkey's PetStore</span>
          </RouterLink>
          <h2 class="auth-left-title">欢迎回来！</h2>
          <p class="auth-left-desc">登录您的账户，继续探索我们的专业宠物商店</p>
          <div class="auth-left-features">
            <div class="auth-feature">
              <span class="feature-icon">🐠</span>
              <span>来自全球的优质宠物</span>
            </div>
            <div class="auth-feature">
              <span class="feature-icon">🚚</span>
              <span>安全配送到家</span>
            </div>
            <div class="auth-feature">
              <span class="feature-icon">💝</span>
              <span>专业售后保障</span>
            </div>
          </div>
        </div>
        <div class="auth-left-image">
          <img
            src="https://images.unsplash.com/photo-1587300003388-59208cc962cb?w=600&auto=format&fit=crop"
            alt="Pets"
          />
        </div>
      </div>

      <!-- Right Panel -->
      <div class="auth-right">
        <div class="auth-form-wrap">
          <!-- Login Form -->
          <template v-if="!showForgot">
            <h1 class="auth-title">登录账户</h1>
            <p class="auth-subtitle">还没有账户？<RouterLink to="/register" class="auth-link">免费注册</RouterLink></p>
            <p class="auth-subtitle"><a href="#" class="auth-link" @click.prevent="showForgot = true">忘记密码？</a></p>

            <div v-if="errorMsg" class="alert alert-danger">
              <span>⚠</span> {{ errorMsg }}
            </div>

            <!-- Demo Account Hint -->
            <div class="demo-hint">
              <span class="demo-label">演示账户：</span>
              <button class="demo-btn" @click="fillDemo('ACID')">ACID / ACID</button>
              <button class="demo-btn" @click="fillDemo('j2ee')">j2ee / j2ee</button>
            </div>

            <form @submit.prevent="handleLogin" class="auth-form">
            <div class="form-group">
              <label class="form-label">用户名</label>
              <div class="input-icon-wrap">
                <svg class="input-icon" width="18" height="18" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" stroke-width="2"/>
                  <circle cx="12" cy="7" r="4" stroke-width="2"/>
                </svg>
                <input
                  v-model="form.username"
                  type="text"
                  class="form-control input-with-icon"
                  :class="{ 'is-invalid': errors.username }"
                  placeholder="请输入用户名"
                  autocomplete="username"
                />
              </div>
              <span v-if="errors.username" class="form-error">{{ errors.username }}</span>
            </div>

            <div class="form-group">
              <label class="form-label">密码</label>
              <div class="input-icon-wrap">
                <svg class="input-icon" width="18" height="18" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2" stroke-width="2"/>
                  <path d="M7 11V7a5 5 0 0 1 10 0v4" stroke-width="2"/>
                </svg>
                <input
                  v-model="form.password"
                  :type="showPassword ? 'text' : 'password'"
                  class="form-control input-with-icon input-with-icon-right"
                  :class="{ 'is-invalid': errors.password }"
                  placeholder="请输入密码"
                  autocomplete="current-password"
                />
                <button type="button" class="toggle-password" @click="showPassword = !showPassword">
                  {{ showPassword ? '🙈' : '👁' }}
                </button>
              </div>
              <span v-if="errors.password" class="form-error">{{ errors.password }}</span>
            </div>

            <button
              type="submit"
              class="btn btn-primary btn-block btn-lg"
              :disabled="loading"
            >
              <span v-if="loading">登录中...</span>
              <span v-else>登录</span>
            </button>
          </form>
          </template>

          <!-- Forgot Password -->
          <div v-if="showForgot" class="forgot-form">
            <h3 class="forgot-title">重置密码</h3>
            <p class="auth-subtitle"><a href="#" class="auth-link" @click.prevent="showForgot = false">← 返回登录</a></p>
            <div v-if="forgotMsg" class="alert alert-info">{{ forgotMsg }}</div>
            <form @submit.prevent="handleReset" class="mt-3">
              <div class="form-group">
                <label class="form-label">用户名</label>
                <input v-model="forgotUsername" class="form-control" placeholder="请输入用户名" :disabled="forgotCodeSent" />
              </div>
              <div class="form-group">
                <label class="form-label">注册邮箱</label>
                <div class="input-row">
                  <input v-model="forgotEmail" type="email" class="form-control" placeholder="请输入注册邮箱" :disabled="forgotCodeSent" />
                  <button type="button" class="btn btn-outline btn-sm" :disabled="forgotLoading || forgotCodeSent" @click="handleForgot">{{ forgotCodeSent ? '已发送' : forgotLoading ? '发送中' : '获取验证码' }}</button>
                </div>
              </div>
              <div class="form-group">
                <label class="form-label">邮箱验证码</label>
                <input v-model="forgotCode" class="form-control" placeholder="请输入 6 位验证码" maxlength="6" />
              </div>
              <div class="form-group">
                <label class="form-label">新密码</label>
                <input v-model="newPassword" type="password" class="form-control" placeholder="请输入新密码" minlength="4" />
              </div>
              <button type="submit" class="btn btn-primary btn-block btn-sm" :disabled="!forgotCode || !newPassword">重置密码</button>
            </form>
          </div>

        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useAppStore } from '@/stores/app'
import { authApi } from '@/api/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const appStore = useAppStore()

const loading = ref(false)
const showPassword = ref(false)
const errorMsg = ref('')
const errors = ref({})

const form = ref({
  username: '',
  password: ''
})

const fillDemo = (user) => {
  form.value.username = user
  form.value.password = user
}

const validate = () => {
  errors.value = {}
  if (!form.value.username.trim()) errors.value.username = '请输入用户名'
  if (!form.value.password) errors.value.password = '请输入密码'
  return Object.keys(errors.value).length === 0
}

// Forgot password
const showForgot = ref(false)
const forgotUsername = ref('')
const forgotEmail = ref('')
const forgotMsg = ref('')
const forgotCode = ref('')
const forgotCodeSent = ref(false)
const forgotLoading = ref(false)
const newPassword = ref('')

const handleForgot = async () => {
  forgotLoading.value = true
  forgotMsg.value = ''
  try {
    await authApi.forgotPassword({ username: forgotUsername.value, email: forgotEmail.value })
    forgotCodeSent.value = true
    forgotMsg.value = '验证码已发送至邮箱，请查收并填入表单'
  } catch (err) {
    forgotMsg.value = err.response?.data?.message || '请求失败'
  } finally {
    forgotLoading.value = false
  }
}

const handleReset = async () => {
  try {
    await authApi.resetPassword({ code: forgotCode.value, newPassword: newPassword.value })
    appStore.success('密码已重置，请登录')
    showForgot.value = false
    forgotCode.value = ''
    newPassword.value = ''
    forgotCodeSent.value = false
  } catch (err) {
    appStore.error(err.response?.data?.message || '重置失败')
  }
}

const handleLogin = async () => {
  if (!validate()) return
  loading.value = true
  errorMsg.value = ''
  try {
    await authStore.login({
      username: form.value.username,
      password: form.value.password
    })
    appStore.success(`欢迎回来，${authStore.displayName}！`)
    const redirect = route.query.redirect
    router.push(redirect ? String(redirect) : { name: 'home' })
  } catch (err) {
    errorMsg.value = err.response?.data?.message || '用户名或密码错误，请重试'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: calc(100vh - var(--header-height));
  display: flex;
  align-items: stretch;
}

.auth-container {
  display: flex;
  width: 100%;
  max-width: 1100px;
  margin: 0 auto;
  border-radius: var(--radius-xl);
  overflow: hidden;
  box-shadow: var(--shadow-xl);
  min-height: 600px;
  align-self: center;
}

/* Left */
.auth-left {
  flex: 1;
  background: linear-gradient(135deg, var(--color-dark) 0%, #2C3E6B 100%);
  padding: 48px 40px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  position: relative;
  overflow: hidden;
}

.auth-left::before {
  content: '';
  position: absolute;
  top: -100px;
  right: -100px;
  width: 300px;
  height: 300px;
  border-radius: 50%;
  background: rgba(255, 107, 53, 0.1);
}

.auth-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
  margin-bottom: 40px;
}

.logo-icon { font-size: 28px; }

.logo-name {
  font-size: 22px;
  font-weight: 800;
  color: #fff;
}

.auth-left-title {
  font-size: var(--font-size-3xl);
  font-weight: 900;
  color: #fff;
  margin-bottom: 16px;
}

.auth-left-desc {
  font-size: var(--font-size-base);
  color: rgba(255, 255, 255, 0.65);
  line-height: 1.7;
  margin-bottom: 32px;
}

.auth-left-features {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.auth-feature {
  display: flex;
  align-items: center;
  gap: 14px;
  color: rgba(255, 255, 255, 0.8);
  font-size: var(--font-size-sm);
}

.feature-icon {
  font-size: 20px;
  width: 36px;
  height: 36px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.auth-left-image {
  border-radius: var(--radius-xl);
  overflow: hidden;
  height: 180px;
  margin-top: 32px;
}

.auth-left-image img { width: 100%; height: 100%; object-fit: cover; }

/* Right */
.auth-right {
  flex: 1;
  background: var(--color-bg-card);
  padding: 48px 44px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.auth-form-wrap { width: 100%; max-width: 380px; }

.auth-title {
  font-size: var(--font-size-2xl);
  font-weight: 900;
  color: var(--color-dark);
  margin-bottom: 8px;
}

.auth-subtitle {
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
  margin-bottom: 28px;
}

.auth-link {
  color: var(--color-primary);
  font-weight: 600;
}

/* Demo hint */
.demo-hint {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  background: #FFF9EC;
  border-radius: var(--radius-md);
  margin-bottom: 20px;
  font-size: var(--font-size-xs);
  flex-wrap: wrap;
}

.demo-label { color: var(--color-text-muted); }

.demo-btn {
  padding: 3px 10px;
  background: var(--color-warning);
  color: var(--color-dark);
  border-radius: var(--radius-full);
  font-size: 11px;
  font-weight: 600;
  cursor: pointer;
  border: none;
  transition: opacity var(--transition-fast);
}

.demo-btn:hover { opacity: 0.8; }

/* Input Icon Wrap */
.input-icon-wrap {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 14px;
  color: var(--color-text-light);
  pointer-events: none;
}

.input-with-icon { padding-left: 44px; }
.input-with-icon-right { padding-right: 44px; }

.toggle-password {
  position: absolute;
  right: 14px;
  background: none;
  border: none;
  cursor: pointer;
  font-size: 16px;
  padding: 4px;
}

@media (max-width: 768px) {
  .auth-container { flex-direction: column; border-radius: 0; }
  .auth-left { display: none; }
  .auth-right { padding: 40px 24px; }
}
</style>
