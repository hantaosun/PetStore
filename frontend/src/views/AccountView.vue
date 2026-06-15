<template>
  <div class="account-page">
    <div class="container">
      <div class="account-layout">
        <!-- Sidebar Nav -->
        <aside class="account-sidebar">
          <div class="user-card card">
            <div class="user-avatar-lg">
              <img v-if="authStore.user?.avatarUrl" :src="authStore.user.avatarUrl" class="sidebar-avatar-img" @error="e => e.target.style.display='none'" />
              <span v-else>{{ displayName.charAt(0).toUpperCase() }}</span>
            </div>
            <div class="user-details">
              <h3 class="user-name">{{ displayName }}</h3>
              <p class="user-email">{{ user?.email }}</p>
            </div>
          </div>

          <nav class="sidebar-nav">
            <button
              v-for="tab in tabs"
              :key="tab.id"
              class="sidebar-nav-item"
              :class="{ active: activeTab === tab.id }"
              @click="activeTab = tab.id"
            >
              <span class="sidebar-nav-icon">{{ tab.icon }}</span>
              <span>{{ tab.label }}</span>
            </button>
          </nav>
        </aside>

        <!-- Main Content -->
        <div class="account-main">
          <!-- Profile Tab -->
          <div v-if="activeTab === 'profile'" class="tab-panel card fade-in">
            <div class="panel-header">
              <h2 class="panel-title">个人信息</h2>
              <button v-if="!editingProfile" class="btn btn-outline btn-sm" @click="editingProfile = true">✏️ 编辑</button>
              <div v-else class="panel-header-actions">
                <button class="btn btn-ghost btn-sm" @click="cancelEdit">取消</button>
                <button class="btn btn-primary btn-sm" :disabled="saving" @click="saveProfile">
                  {{ saving ? '保存中...' : '💾 保存' }}
                </button>
              </div>
            </div>

            <div v-if="saveSuccess" class="alert alert-success mb-4">✅ 信息更新成功</div>

            <!-- Avatar -->
            <div class="avatar-section">
              <div class="avatar-preview">
                <img v-if="avatarUrl" :src="avatarUrl" class="avatar-img" @error="avatarUrl = ''" />
                <span v-else class="avatar-placeholder">{{ authStore.displayName?.charAt(0)?.toUpperCase() }}</span>
              </div>
              <label class="btn btn-outline btn-sm" style="cursor:pointer">
                {{ uploading ? '上传中...' : '更换头像' }}
                <input type="file" accept="image/*" hidden @change="uploadAvatar" :disabled="uploading" />
              </label>
            </div>

            <div class="profile-grid">
              <div class="form-group grid-col-2">
                <label class="form-label">昵称</label>
                <input v-if="editingProfile" v-model="profileForm.nickname" class="form-control" placeholder="您的昵称" />
                <p v-else class="info-text">{{ user?.nickname || '—' }}</p>
              </div>
              <div class="form-group">
                <label class="form-label">名字</label>
                <input v-if="editingProfile" v-model="profileForm.firstname" class="form-control" placeholder="名" />
                <p v-else class="info-text">{{ user?.firstname || '—' }}</p>
              </div>
              <div class="form-group">
                <label class="form-label">姓氏</label>
                <input v-if="editingProfile" v-model="profileForm.lastname" class="form-control" placeholder="姓" />
                <p v-else class="info-text">{{ user?.lastname || '—' }}</p>
              </div>
              <div class="form-group grid-col-2">
                <label class="form-label">电子邮箱</label>
                <input v-if="editingProfile" v-model="profileForm.email" type="email" class="form-control" />
                <p v-else class="info-text">{{ user?.email || '—' }}</p>
              </div>
              <div class="form-group grid-col-2">
                <label class="form-label">手机号</label>
                <input v-if="editingProfile" v-model="profileForm.phone" class="form-control" />
                <p v-else class="info-text">{{ user?.phone || '—' }}</p>
              </div>
              <div class="form-group grid-col-2">
                <label class="form-label">详细地址</label>
                <input v-if="editingProfile" v-model="profileForm.addr1" class="form-control" />
                <p v-else class="info-text">{{ user?.addr1 || '—' }}</p>
              </div>
              <div class="form-group">
                <label class="form-label">地址补充</label>
                <input v-if="editingProfile" v-model="profileForm.addr2" class="form-control" />
                <p v-else class="info-text">{{ user?.addr2 || '—' }}</p>
              </div>
              <div class="form-group">
                <label class="form-label">城市</label>
                <input v-if="editingProfile" v-model="profileForm.city" class="form-control" />
                <p v-else class="info-text">{{ user?.city || '—' }}</p>
              </div>
              <div class="form-group">
                <label class="form-label">省份</label>
                <input v-if="editingProfile" v-model="profileForm.state" class="form-control" />
                <p v-else class="info-text">{{ user?.state || '—' }}</p>
              </div>
              <div class="form-group">
                <label class="form-label">邮政编码</label>
                <input v-if="editingProfile" v-model="profileForm.zip" class="form-control" />
                <p v-else class="info-text">{{ user?.zip || '—' }}</p>
              </div>
              <div class="form-group">
                <label class="form-label">国家</label>
                <select v-if="editingProfile" v-model="profileForm.country" class="form-control">
                  <option value="China">中国</option>
                  <option value="USA">美国</option>
                  <option value="Other">其他</option>
                </select>
                <p v-else class="info-text">{{ user?.country || '—' }}</p>
              </div>
            </div>
          </div>

          <!-- Preferences Tab -->
          <div v-if="activeTab === 'preferences'" class="tab-panel card fade-in">
            <div class="panel-header">
              <h2 class="panel-title">偏好设置</h2>
              <button class="btn btn-primary btn-sm" :disabled="saving" @click="savePreferences">
                {{ saving ? '保存中...' : '💾 保存' }}
              </button>
            </div>

            <div v-if="saveSuccess" class="alert alert-success mb-4">✅ 设置已更新</div>

            <div class="form-group">
              <label class="form-label">界面语言</label>
              <select v-model="prefForm.langpref" class="form-control">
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
                  :class="{ active: prefForm.favcategory === catid }"
                >
                  <input type="radio" v-model="prefForm.favcategory" :value="catid" style="display:none" />
                  <span>{{ meta.emoji }}</span>
                  <span class="fav-label">{{ meta.label }}</span>
                </label>
              </div>
            </div>

            <div class="pref-toggles">
              <label class="pref-toggle">
                <div class="pref-info">
                  <span class="pref-name">个性化推荐列表</span>
                  <span class="pref-desc">根据偏好展示商品</span>
                </div>
                <input type="checkbox" v-model="prefForm.mylistopt" class="toggle-input" />
                <div class="toggle-switch"></div>
              </label>
              <label class="pref-toggle">
                <div class="pref-info">
                  <span class="pref-name">显示分类横幅</span>
                  <span class="pref-desc">在首页显示宣传图</span>
                </div>
                <input type="checkbox" v-model="prefForm.banneropt" class="toggle-input" />
                <div class="toggle-switch"></div>
              </label>
            </div>
          </div>

          <!-- Security Tab -->
          <div v-if="activeTab === 'security'" class="tab-panel card fade-in">
            <div class="panel-header">
              <h2 class="panel-title">账户安全</h2>
            </div>

            <div v-if="pwdSuccess" class="alert alert-success mb-4">✅ 密码已更新</div>
            <div v-if="pwdError" class="alert alert-danger mb-4">⚠ {{ pwdError }}</div>

            <h3 class="sub-heading">修改密码</h3>
            <form @submit.prevent="changePassword">
              <div class="form-group">
                <label class="form-label">当前密码</label>
                <input v-model="pwdForm.oldPassword" type="password" class="form-control" placeholder="请输入当前密码" />
              </div>
              <div class="form-group">
                <label class="form-label">新密码</label>
                <input v-model="pwdForm.newPassword" type="password" class="form-control" placeholder="请设置新密码（6位以上）" />
              </div>
              <div class="form-group">
                <label class="form-label">确认新密码</label>
                <input v-model="pwdForm.confirmPassword" type="password" class="form-control" placeholder="再次输入新密码" />
              </div>
              <button type="submit" class="btn btn-primary" :disabled="saving">
                {{ saving ? '更新中...' : '🔒 更新密码' }}
              </button>
            </form>

            <hr class="divider" />

            <h3 class="sub-heading">账户信息</h3>
            <div class="security-info">
              <div class="security-row">
                <span>用户名</span>
                <span class="font-semibold">{{ user?.username }}</span>
              </div>
              <div class="security-row">
                <span>账户状态</span>
                <span class="badge badge-success">正常</span>
              </div>
            </div>
          </div>

          <!-- Address Tab -->
          <div v-if="activeTab === 'address'" class="tab-panel card fade-in">
            <div class="panel-header">
              <h2 class="panel-title">收货地址</h2>
              <button class="btn btn-primary btn-sm" @click="showAddressForm = true" v-if="!showAddressForm">+ 添加地址</button>
            </div>

            <div v-if="showAddressForm" class="address-form mb-4">
              <div class="grid-2">
                <div class="form-group">
                  <label class="form-label">收件人 *</label>
                  <input v-model="addrForm.contactName" class="form-control" placeholder="收件人姓名" />
                </div>
                <div class="form-group">
                  <label class="form-label">电话</label>
                  <input v-model="addrForm.phone" class="form-control" placeholder="手机号" />
                </div>
              </div>
              <div class="form-group">
                <label class="form-label">地址 *</label>
                <input v-model="addrForm.addr1" class="form-control" placeholder="详细地址" />
              </div>
              <div class="grid-3">
                <div class="form-group">
                  <label class="form-label">城市 *</label>
                  <input v-model="addrForm.city" class="form-control" placeholder="城市" />
                </div>
                <div class="form-group">
                  <label class="form-label">省/州</label>
                  <input v-model="addrForm.state" class="form-control" placeholder="省" />
                </div>
                <div class="form-group">
                  <label class="form-label">邮编</label>
                  <input v-model="addrForm.zip" class="form-control" placeholder="邮编" />
                </div>
              </div>
              <label class="checkbox-row">
                <input type="checkbox" v-model="addrForm.isDefaultBool" /> 设为默认地址
              </label>
              <div class="btn-row">
                <button class="btn btn-primary btn-sm" :disabled="savingAddr" @click="saveAddress">{{ savingAddr ? '保存中...' : '保存' }}</button>
                <button class="btn btn-ghost btn-sm" @click="showAddressForm = false; resetAddrForm()">取消</button>
              </div>
            </div>

            <div v-if="addresses.length === 0" class="text-center text-muted py-4">暂无保存的地址</div>
            <div v-else class="address-list">
              <div v-for="addr in addresses" :key="addr.id" class="address-item">
                <div class="addr-info">
                  <div><strong>{{ addr.contactName }}</strong> {{ addr.phone || '' }}</div>
                  <div class="text-muted">{{ addr.addr1 }}{{ addr.addr2 ? ', ' + addr.addr2 : '' }}</div>
                  <div class="text-muted">{{ addr.city }}, {{ addr.state || '' }} {{ addr.zip || '' }}, {{ addr.country }}</div>
                  <span v-if="addr.isDefault === 1" class="badge badge-primary" style="font-size:10px">默认</span>
                </div>
                <div class="addr-actions">
                  <button class="btn btn-ghost btn-sm" @click="editAddress(addr)">编辑</button>
                  <button class="btn btn-sm" style="color:var(--color-danger)" @click="deleteAddress(addr.id)">删除</button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useAppStore } from '@/stores/app'
import { accountApi } from '@/api/account'
import { addressApi } from '@/api/address'
import { CATEGORY_META } from '@/utils/helpers'
import request from '@/api'

const authStore = useAuthStore()
const appStore = useAppStore()

const user = computed(() => authStore.user)
const displayName = computed(() => authStore.displayName || authStore.username)

const activeTab = ref('profile')
const editingProfile = ref(false)
const saving = ref(false)
const avatarUrl = ref(authStore.user?.avatarUrl || '')
const uploading = ref(false)

const uploadAvatar = async (e) => {
  const file = e.target.files[0]
  if (!file) return
  uploading.value = true
  try {
    const formData = new FormData()
    formData.append('file', file)
    const res = await request.post('/account/avatar', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
    avatarUrl.value = res.data?.data || ''
    authStore.updateUser({ avatarUrl: avatarUrl.value })
    appStore.success('头像上传成功')
  } catch (err) {
    appStore.error(err.response?.data?.message || '上传失败')
  } finally {
    uploading.value = false
  }
}
const saveSuccess = ref(false)
const pwdSuccess = ref(false)
const pwdError = ref('')

const tabs = [
  { id: 'profile', label: '个人信息', icon: '👤' },
  { id: 'preferences', label: '偏好设置', icon: '⚙️' },
  { id: 'address', label: '收货地址', icon: '📬' },
  { id: 'security', label: '账户安全', icon: '🔒' }
]

const profileForm = ref({
  nickname: user.value?.nickname || '',
  firstname: user.value?.firstname || '',
  lastname: user.value?.lastname || '',
  email: user.value?.email || '',
  phone: user.value?.phone || '',
  addr1: user.value?.addr1 || '',
  addr2: user.value?.addr2 || '',
  city: user.value?.city || '',
  state: user.value?.state || '',
  zip: user.value?.zip || '',
  country: user.value?.country || 'China'
})

const prefForm = ref({
  langpref: 'chinese',
  favcategory: 'DOGS',
  mylistopt: true,
  banneropt: true
})

const pwdForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// Address state
const addresses = ref([])
const showAddressForm = ref(false)
const savingAddr = ref(false)
const editingAddrId = ref(null)
const addrForm = ref({ contactName: '', phone: '', addr1: '', addr2: '', city: '', state: '', zip: '', country: 'China', isDefaultBool: false })
const resetAddrForm = () => {
  addrForm.value = { contactName: '', phone: '', addr1: '', addr2: '', city: '', state: '', zip: '', country: 'China', isDefaultBool: false }
  editingAddrId.value = null
}
const loadAddresses = async () => {
  try { const res = await addressApi.getAll(); addresses.value = res.data?.data || [] } catch { addresses.value = [] }
}
const editAddress = (addr) => {
  addrForm.value = { ...addr, isDefaultBool: addr.isDefault === 1 }
  editingAddrId.value = addr.id
  showAddressForm.value = true
}
const saveAddress = async () => {
  savingAddr.value = true
  try {
    const payload = { ...addrForm.value, isDefault: addrForm.value.isDefaultBool ? 1 : 0 }
    delete payload.isDefaultBool
    if (editingAddrId.value) {
      await addressApi.update(editingAddrId.value, payload)
    } else {
      await addressApi.add(payload)
    }
    showAddressForm.value = false; resetAddrForm(); await loadAddresses()
  } catch (err) {
    appStore.error(err.response?.data?.message || '保存地址失败')
  } finally { savingAddr.value = false }
}
const deleteAddress = async (id) => {
  if (!confirm('确认删除该地址？')) return
  await addressApi.delete(id)
  await loadAddresses()
}

onMounted(async () => {
  try {
    loadAddresses()
    const res = await accountApi.getProfile()
    if (res.data?.code === 200 && res.data?.data) {
      const p = res.data.data
      prefForm.value = {
        langpref: p.langpref || 'chinese',
        favcategory: p.favcategory || 'DOGS',
        mylistopt: p.mylistopt === 0 ? false : true,
        banneropt: p.banneropt === 0 ? false : true
      }
      authStore.updatePreferences(prefForm.value)
    }
  } catch {
    // use defaults
  }
})

const cancelEdit = () => {
  editingProfile.value = false
  profileForm.value = {
    nickname: user.value?.nickname || '',
    firstname: user.value?.firstname || '',
    lastname: user.value?.lastname || '',
    email: user.value?.email || '',
    phone: user.value?.phone || '',
    addr1: user.value?.addr1 || '',
    addr2: user.value?.addr2 || '',
    city: user.value?.city || '',
    state: user.value?.state || '',
    zip: user.value?.zip || '',
    country: user.value?.country || 'China'
  }
}

const saveProfile = async () => {
  saving.value = true
  try {
    await accountApi.updateAccount(profileForm.value)
    authStore.updateUser(profileForm.value)
    editingProfile.value = false
    saveSuccess.value = true
    appStore.success('个人信息更新成功')
    setTimeout(() => (saveSuccess.value = false), 3000)
  } catch (err) {
    appStore.error('更新失败，请重试')
  } finally {
    saving.value = false
  }
}

const savePreferences = async () => {
  saving.value = true
  try {
    await accountApi.updateProfile(prefForm.value)
    authStore.updatePreferences(prefForm.value)
    saveSuccess.value = true
    appStore.success('偏好设置已保存')
    setTimeout(() => (saveSuccess.value = false), 3000)
  } catch (err) {
    appStore.error('保存失败，请重试')
  } finally {
    saving.value = false
  }
}

const changePassword = async () => {
  pwdError.value = ''
  if (pwdForm.value.newPassword !== pwdForm.value.confirmPassword) {
    pwdError.value = '两次密码不一致'
    return
  }
  if (pwdForm.value.newPassword.length < 6) {
    pwdError.value = '密码至少6位'
    return
  }
  saving.value = true
  try {
    await accountApi.changePassword(pwdForm.value)
    pwdSuccess.value = true
    pwdForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
    appStore.success('密码更新成功')
    setTimeout(() => (pwdSuccess.value = false), 3000)
  } catch (err) {
    pwdError.value = '密码更新失败，当前密码可能不正确'
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.account-page { padding: 40px 0 80px; }

.account-layout {
  display: grid;
  grid-template-columns: 260px 1fr;
  gap: 32px;
  align-items: start;
}

/* Sidebar */
.account-sidebar { position: sticky; top: calc(var(--header-height) + 24px); }

.user-card {
  padding: 24px;
  text-align: center;
  margin-bottom: 16px;
}

.user-avatar-lg {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--color-primary), #E55A25);
  color: #fff;
  font-size: 28px;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  box-shadow: 0 8px 24px rgba(255, 107, 53, 0.25);
  overflow: hidden;
}

.sidebar-avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-name { font-size: var(--font-size-base); font-weight: 700; color: var(--color-dark); margin-bottom: 4px; }
.user-email { font-size: var(--font-size-sm); color: var(--color-text-muted); }

.sidebar-nav {
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border);
  overflow: hidden;
}

.sidebar-nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
  padding: 14px 20px;
  border: none;
  background: transparent;
  color: var(--color-text-muted);
  font-size: var(--font-size-sm);
  font-weight: 500;
  cursor: pointer;
  text-align: left;
  transition: all var(--transition-fast);
  border-left: 3px solid transparent;
}

.sidebar-nav-item:hover { background: var(--color-bg); color: var(--color-primary); }

.sidebar-nav-item.active {
  background: var(--color-primary-bg);
  color: var(--color-primary);
  border-left-color: var(--color-primary);
  font-weight: 700;
}

.sidebar-nav-icon { font-size: 18px; }

/* Avatar */
.avatar-section {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--color-border);
}

.avatar-preview {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  overflow: hidden;
  background: var(--color-primary-bg);
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  font-size: 28px;
  font-weight: 800;
  color: var(--color-primary);
}

/* Main Panel */
.tab-panel {
  padding: 36px;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 28px;
}

.panel-title {
  font-size: var(--font-size-xl);
  font-weight: 700;
  color: var(--color-dark);
}

.panel-header-actions { display: flex; gap: 8px; }

.profile-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.grid-col-2 { grid-column: 1 / -1; }

.info-text {
  padding: 11px 16px;
  background: var(--color-bg);
  border-radius: var(--radius-md);
  font-size: var(--font-size-base);
  color: var(--color-dark);
  min-height: 46px;
}

/* Fav category */
.fav-category-options {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.fav-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 14px 16px;
  border: 2px solid var(--color-border);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  min-width: 80px;
  text-align: center;
}

.fav-option > span:first-child { font-size: 24px; }
.fav-label { font-size: 11px; font-weight: 600; color: var(--color-text-muted); }

.fav-option.active {
  border-color: var(--color-primary);
  background: var(--color-primary-bg);
}

.fav-option.active .fav-label { color: var(--color-primary); }

/* Pref toggles */
.pref-toggles { display: flex; flex-direction: column; gap: 10px; margin-top: 20px; }

.pref-toggle {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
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
}

.toggle-input:checked + .toggle-switch { background: var(--color-primary); }
.toggle-input:checked + .toggle-switch::after { transform: translateX(20px); }

/* Security */
.sub-heading {
  font-size: var(--font-size-base);
  font-weight: 700;
  color: var(--color-dark);
  margin: 0 0 16px;
}

.security-info { display: flex; flex-direction: column; gap: 1px; background: var(--color-border); border-radius: var(--radius-md); overflow: hidden; }

.security-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 20px;
  background: var(--color-bg);
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
}

@media (max-width: 1024px) {
  .account-layout { grid-template-columns: 1fr; }
  .account-sidebar { position: static; }
  .sidebar-nav { display: flex; overflow-x: auto; }
  .sidebar-nav-item { border-left: none; border-bottom: 3px solid transparent; white-space: nowrap; }
  .sidebar-nav-item.active { border-left: none; border-bottom-color: var(--color-primary); }
}

@media (max-width: 640px) {
  .tab-panel { padding: 20px; }
  .profile-grid { grid-template-columns: 1fr; }
  .grid-col-2 { grid-column: auto; }
}
</style>
