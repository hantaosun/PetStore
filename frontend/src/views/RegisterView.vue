<template>
  <div class="auth-page">
    <div class="auth-container register-container">
      <!-- Left Panel -->
      <div class="auth-left">
        <div class="auth-left-content">
          <RouterLink to="/" class="auth-logo">
            <span class="logo-icon">🐾</span>
            <span class="logo-name">Donkey's PetStore</span>
          </RouterLink>
          <h2 class="auth-left-title">加入我们！</h2>
          <p class="auth-left-desc">创建账户，开启您的专业宠物购物体验</p>
          <div class="auth-left-features">
            <div class="auth-feature">
              <span class="feature-icon">🎁</span>
              <span>新用户专享优惠</span>
            </div>
            <div class="auth-feature">
              <span class="feature-icon">📦</span>
              <span>订单全程追踪</span>
            </div>
            <div class="auth-feature">
              <span class="feature-icon">❤️</span>
              <span>个性化宠物推荐</span>
            </div>
          </div>
        </div>
        <div class="auth-left-pets">
          <div
            v-for="(img, idx) in petImages"
            :key="idx"
            class="pet-circle"
            :style="{ backgroundImage: `url(${img})`, animationDelay: `${idx * 0.3}s` }"
          ></div>
        </div>
      </div>

      <!-- Right Panel - Multi-step Register Form -->
      <div class="auth-right">
        <div class="auth-form-wrap">
          <!-- Register Step Indicator -->
          <div class="reg-steps">
            <div
              v-for="(step, idx) in regSteps"
              :key="idx"
              class="reg-step"
              :class="{ active: currentStep === idx, done: currentStep > idx }"
            >
              <div class="reg-step-dot">
                <svg v-if="currentStep > idx" width="12" height="12" fill="none" viewBox="0 0 24 24" stroke="white">
                  <path d="m5 12 5 5L20 7" stroke-width="3"/>
                </svg>
                <span v-else>{{ idx + 1 }}</span>
              </div>
              <span class="reg-step-label">{{ step }}</span>
            </div>
          </div>

          <h1 class="auth-title">{{ regSteps[currentStep] }}</h1>
          <p class="auth-subtitle">已有账户？<RouterLink to="/login" class="auth-link">立即登录</RouterLink></p>

          <div v-if="errorMsg" class="alert alert-danger mb-4">⚠ {{ errorMsg }}</div>
          <div v-if="stepError" class="alert alert-danger mb-4">⚠ {{ stepError }}</div>

          <form @submit.prevent="handleNext">
            <!-- Step 1: Account -->
            <div v-if="currentStep === 0" class="fade-in">
              <div class="form-group">
                <label class="form-label">用户昵称 *</label>
                <input v-model="form.nickname" type="text" class="form-control" :class="{ 'is-invalid': errors.nickname }" placeholder="怎么称呼您？（将显示在页面上）" />
                <span v-if="errors.nickname" class="form-error">{{ errors.nickname }}</span>
              </div>
              <div class="form-group">
                <label class="form-label">用户名 *</label>
                <input v-model="form.username" type="text" class="form-control" :class="{ 'is-invalid': errors.username }" placeholder="请设置登录用户名（3-25位）" />
                <span v-if="errors.username" class="form-error">{{ errors.username }}</span>
              </div>
              <div class="form-group">
                <label class="form-label">密码 *</label>
                <input v-model="form.password" type="password" class="form-control" :class="{ 'is-invalid': errors.password }" placeholder="请设置密码（6位以上）" />
                <span v-if="errors.password" class="form-error">{{ errors.password }}</span>
              </div>
              <div class="form-group">
                <label class="form-label">确认密码 *</label>
                <input v-model="form.confirmPassword" type="password" class="form-control" :class="{ 'is-invalid': errors.confirmPassword }" placeholder="再次输入密码" />
                <span v-if="errors.confirmPassword" class="form-error">{{ errors.confirmPassword }}</span>
              </div>
              <div class="form-group">
                <label class="form-label">电子邮箱 *</label>
                <input v-model="form.email" type="email" class="form-control" :class="{ 'is-invalid': errors.email }" placeholder="yourname@example.com" />
                <span v-if="errors.email" class="form-error">{{ errors.email }}</span>
              </div>
            </div>

            <!-- Step 2: Personal Info (optional) -->
            <div v-if="currentStep === 1" class="fade-in">
              <div class="grid-2">
                <div class="form-group">
                  <label class="form-label">名字</label>
                  <input v-model="form.firstname" type="text" class="form-control" placeholder="名（可选）" />
                </div>
                <div class="form-group">
                  <label class="form-label">姓氏</label>
                  <input v-model="form.lastname" type="text" class="form-control" placeholder="姓（可选）" />
                </div>
              </div>
              <div class="form-group">
                <label class="form-label">手机号</label>
                <input v-model="form.phone" type="tel" class="form-control" placeholder="手机号（可选）" />
              </div>
              <div class="form-group">
                <label class="form-label">详细地址</label>
                <input v-model="form.addr1" type="text" class="form-control" placeholder="街道地址（可选）" />
              </div>
              <div class="form-group">
                <label class="form-label">地址补充</label>
                <input v-model="form.addr2" type="text" class="form-control" placeholder="楼号/单元号（可选）" />
              </div>
              <div class="grid-3">
                <div class="form-group">
                  <label class="form-label">城市</label>
                  <input v-model="form.city" type="text" class="form-control" placeholder="城市（可选）" />
                </div>
                <div class="form-group">
                  <label class="form-label">省份</label>
                  <input v-model="form.state" type="text" class="form-control" placeholder="省（可选）" />
                </div>
                <div class="form-group">
                  <label class="form-label">邮编</label>
                  <input v-model="form.zip" type="text" class="form-control" placeholder="邮编（可选）" />
                </div>
              </div>
            </div>

            <!-- Step 3: Preferences -->
            <div v-if="currentStep === 2" class="fade-in">
              <div class="form-group">
                <label class="form-label">界面语言</label>
                <select v-model="form.langpref" class="form-control">
                  <option value="chinese">中文</option>
                  <option value="english">English</option>
                  <option value="japanese">日本語</option>
                </select>
              </div>
              <div class="form-group">
                <label class="form-label">最喜欢的宠物类型</label>
                <div class="fav-category-options">
                  <label
                    v-for="(meta, catid) in CATEGORY_META"
                    :key="catid"
                    class="fav-option"
                    :class="{ active: form.favcategory === catid }"
                  >
                    <input type="radio" v-model="form.favcategory" :value="catid" style="display:none" />
                    <span class="fav-emoji">{{ meta.emoji }}</span>
                    <span class="fav-label">{{ meta.label }}</span>
                  </label>
                </div>
              </div>
              <div class="form-group">
                <div class="pref-toggles">
                  <label class="pref-toggle">
                    <div class="pref-info">
                      <span class="pref-name">启用个性化列表</span>
                      <span class="pref-desc">根据您的偏好显示推荐商品</span>
                    </div>
                    <input type="checkbox" v-model="form.mylistopt" class="toggle-input" />
                    <div class="toggle-switch"></div>
                  </label>
                  <label class="pref-toggle">
                    <div class="pref-info">
                      <span class="pref-name">显示分类横幅</span>
                      <span class="pref-desc">在页面顶部显示分类宣传图</span>
                    </div>
                    <input type="checkbox" v-model="form.banneropt" class="toggle-input" />
                    <div class="toggle-switch"></div>
                  </label>
                </div>
              </div>
            </div>

            <!-- Navigation Buttons -->
            <div class="reg-nav-btns">
              <button
                v-if="currentStep > 0"
                type="button"
                class="btn btn-ghost"
                @click="currentStep--; stepError = ''; errorMsg = ''"
              >← 上一步</button>
              <div class="flex-1"></div>
              <button
                v-if="currentStep < regSteps.length - 1"
                type="submit"
                class="btn btn-primary"
              >下一步 →</button>
              <button
                v-if="currentStep > 0 && currentStep < regSteps.length - 1"
                type="button"
                class="btn btn-ghost btn-sm"
                @click="skipStep()"
                style="margin-top:8px;width:100%"
              >跳过，直接完成注册 →</button>
              <button
                v-if="currentStep === regSteps.length - 1"
                type="submit"
                class="btn btn-primary"
                :disabled="loading"
              >
                {{ loading ? '注册中...' : '🎉 完成注册' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useAppStore } from '@/stores/app'
import { CATEGORY_META } from '@/utils/helpers'

const router = useRouter()
const authStore = useAuthStore()
const appStore = useAppStore()

const loading = ref(false)
const currentStep = ref(0)
const errorMsg = ref('')
const stepError = ref('')
const errors = ref({})
const regSteps = ['账户信息', '个人信息', '偏好设置']

const petImages = [
  'https://images.unsplash.com/photo-1587300003388-59208cc962cb?w=100&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=100&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1452570053594-1b985d6ea890?w=100&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1544552866-d3ed42536cfd?w=100&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1585487000160-6ebcfceb0d03?w=100&auto=format&fit=crop',
]

const form = ref({
  nickname: '',
  username: '',
  password: '',
  confirmPassword: '',
  email: '',
  firstname: '',
  lastname: '',
  phone: '',
  addr1: '',
  addr2: '',
  city: '',
  state: '',
  zip: '',
  country: 'China',
  langpref: 'chinese',
  favcategory: 'DOGS',
  mylistopt: true,
  banneropt: true
})

const validateStep0 = () => {
  errors.value = {}
  stepError.value = ''
  if (!form.value.nickname || !form.value.nickname.trim()) errors.value.nickname = '请输入昵称'
  if (!form.value.username || form.value.username.length < 3) errors.value.username = '用户名至少3位'
  if (!form.value.password || form.value.password.length < 6) errors.value.password = '密码至少6位'
  if (form.value.password !== form.value.confirmPassword) errors.value.confirmPassword = '两次密码不一致'
  if (!form.value.email || !/\S+@\S+\.\S+/.test(form.value.email)) errors.value.email = '请输入有效的邮箱'
  const valid = Object.keys(errors.value).length === 0
  if (!valid) stepError.value = '请完善当前页面的信息'
  return valid
}

const handleNext = async () => {
  if (currentStep.value === 0 && !validateStep0()) return

  if (currentStep.value < regSteps.length - 1) {
    currentStep.value++
    return
  }

  // Final submit
  loading.value = true
  errorMsg.value = ''
  try {
    await authStore.register(form.value)
    appStore.success("注册成功！欢迎加入 Donkey's PetStore")
    router.push({ name: 'home' })
  } catch (err) {
    errorMsg.value = err.response?.data?.message || '注册失败，该用户名可能已存在'
    currentStep.value = 0
  } finally {
    loading.value = false
  }
}

const skipStep = () => {
  if (currentStep.value < regSteps.length - 1) {
    currentStep.value++
  }
}
</script>

<style scoped>
.register-container {
  max-width: 1100px;
}

/* Inherit base styles from login */
.auth-page {
  min-height: calc(100vh - var(--header-height));
  display: flex;
  align-items: stretch;
  padding: 24px;
}

.auth-container {
  display: flex;
  width: 100%;
  margin: 0 auto;
  border-radius: var(--radius-xl);
  overflow: hidden;
  box-shadow: var(--shadow-xl);
  min-height: 600px;
  align-self: center;
}

.auth-left {
  width: 320px;
  flex-shrink: 0;
  background: linear-gradient(135deg, var(--color-dark) 0%, #16213E 100%);
  padding: 48px 36px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.auth-logo { display: flex; align-items: center; gap: 10px; text-decoration: none; margin-bottom: 32px; }
.logo-icon { font-size: 28px; }
.logo-name { font-size: 22px; font-weight: 800; color: #fff; }

.auth-left-title { font-size: var(--font-size-2xl); font-weight: 900; color: #fff; margin-bottom: 12px; }
.auth-left-desc { font-size: var(--font-size-sm); color: rgba(255,255,255,0.6); line-height: 1.7; margin-bottom: 28px; }
.auth-left-features { display: flex; flex-direction: column; gap: 14px; }
.auth-feature { display: flex; align-items: center; gap: 12px; color: rgba(255,255,255,0.75); font-size: var(--font-size-sm); }
.feature-icon { font-size: 18px; width: 32px; height: 32px; background: rgba(255,255,255,0.1); border-radius: 50%; display: flex; align-items: center; justify-content: center; }

.auth-left-pets {
  display: flex;
  gap: -10px;
  margin-top: 24px;
}

.pet-circle {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background-size: cover;
  background-position: center;
  border: 3px solid rgba(255,255,255,0.3);
  margin-left: -10px;
  animation: float 3s ease-in-out infinite;
}

.pet-circle:first-child { margin-left: 0; }

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-6px); }
}

.auth-right {
  flex: 1;
  background: var(--color-bg-card);
  padding: 40px 48px;
  display: flex;
  align-items: flex-start;
  overflow-y: auto;
}

.auth-form-wrap { width: 100%; max-width: 520px; }

/* Register Steps */
.reg-steps {
  display: flex;
  align-items: center;
  gap: 0;
  margin-bottom: 28px;
  background: var(--color-bg);
  border-radius: var(--radius-full);
  padding: 6px;
}

.reg-step {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  padding: 8px 16px;
  border-radius: var(--radius-full);
  transition: all var(--transition-fast);
}

.reg-step.active { background: var(--color-primary-bg); }

.reg-step-dot {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: var(--color-border);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 700;
  color: var(--color-text-muted);
  transition: all var(--transition-fast);
  flex-shrink: 0;
}

.reg-step.active .reg-step-dot { background: var(--color-primary); color: #fff; }
.reg-step.done .reg-step-dot { background: var(--color-success); color: #fff; }

.reg-step-label {
  font-size: 12px;
  font-weight: 600;
  color: var(--color-text-muted);
  white-space: nowrap;
}

.reg-step.active .reg-step-label { color: var(--color-primary); }
.reg-step.done .reg-step-label { color: var(--color-success); }

.auth-title { font-size: var(--font-size-2xl); font-weight: 900; color: var(--color-dark); margin-bottom: 6px; }
.auth-subtitle { font-size: var(--font-size-sm); color: var(--color-text-muted); margin-bottom: 24px; }
.auth-link { color: var(--color-primary); font-weight: 600; }

/* Fav Category */
.fav-category-options {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 8px;
}

.fav-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 12px 8px;
  border: 2px solid var(--color-border);
  border-radius: var(--radius-md);
  cursor: pointer;
  text-align: center;
  transition: all var(--transition-fast);
}

.fav-option.active {
  border-color: var(--color-primary);
  background: var(--color-primary-bg);
}

.fav-emoji { font-size: 22px; }
.fav-label { font-size: 11px; font-weight: 600; color: var(--color-text-muted); }
.fav-option.active .fav-label { color: var(--color-primary); }

/* Pref Toggles */
.pref-toggles { display: flex; flex-direction: column; gap: 12px; }

.pref-toggle {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 16px;
  background: var(--color-bg);
  border-radius: var(--radius-md);
  cursor: pointer;
  user-select: none;
}

.pref-info { flex: 1; }
.pref-name { display: block; font-size: var(--font-size-sm); font-weight: 600; color: var(--color-dark); }
.pref-desc { display: block; font-size: 11px; color: var(--color-text-muted); margin-top: 2px; }

.toggle-input { display: none; }

.toggle-switch {
  width: 44px;
  height: 24px;
  border-radius: 12px;
  background: var(--color-border);
  position: relative;
  transition: background var(--transition-fast);
  flex-shrink: 0;
}

.toggle-switch::after {
  content: '';
  position: absolute;
  top: 3px;
  left: 3px;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: #fff;
  transition: transform var(--transition-fast);
  box-shadow: var(--shadow-sm);
}

.toggle-input:checked + .toggle-switch {
  background: var(--color-primary);
}

.toggle-input:checked + .toggle-switch::after {
  transform: translateX(20px);
}

/* Nav Buttons */
.reg-nav-btns {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 28px;
}

.flex-1 { flex: 1; }

@media (max-width: 768px) {
  .auth-left { display: none; }
  .auth-right { padding: 32px 20px; }
  .fav-category-options { grid-template-columns: repeat(3, 1fr); }
}
</style>
