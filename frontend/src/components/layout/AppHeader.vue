<template>
  <header class="app-header" :class="{ scrolled: isScrolled }">
    <div class="container header-inner">
      <!-- Logo -->
      <RouterLink to="/" class="logo">
        <div class="logo-icon">🐾</div>
        <div class="logo-text">
          <span class="logo-name">Donkey's PetStore</span>
          <span class="logo-tagline">专业宠物商店</span>
        </div>
      </RouterLink>

      <!-- Search Bar -->
      <form class="search-bar" @submit.prevent="handleSearch">
        <input
          v-model="searchQuery"
          type="text"
          placeholder="搜索宠物、品种、商品..."
          class="search-input"
        />
        <button type="submit" class="search-btn">
          <svg width="18" height="18" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <circle cx="11" cy="11" r="8" stroke-width="2"/>
            <path d="m21 21-4.35-4.35" stroke-width="2" stroke-linecap="round"/>
          </svg>
        </button>
      </form>

      <!-- Actions -->
      <nav class="header-actions">
        <!-- Categories Dropdown -->
        <div class="nav-dropdown" @mouseenter="showCats = true" @mouseleave="showCats = false">
          <button class="nav-btn" :class="{ active: showCats }">
            <svg width="18" height="18" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path d="M4 6h16M4 12h16M4 18h16" stroke-width="2" stroke-linecap="round"/>
            </svg>
            <span>分类</span>
          </button>
          <Transition name="dropdown">
            <div v-if="showCats" class="dropdown-menu">
              <RouterLink
                v-for="cat in categories"
                :key="cat.catid"
                :to="`/category/${cat.catid}`"
                class="dropdown-item"
                @click="showCats = false"
              >
                <span class="dropdown-emoji">{{ cat.emoji }}</span>
                <span>{{ cat.nameZh || cat.name }}</span>
              </RouterLink>
            </div>
          </Transition>
        </div>

        <!-- Cart -->
        <RouterLink to="/cart" class="nav-btn cart-btn">
          <div class="cart-icon-wrap">
            <svg width="20" height="20" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path d="M6 2 3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <line x1="3" y1="6" x2="21" y2="6" stroke-width="2" stroke-linecap="round"/>
              <path d="M16 10a4 4 0 0 1-8 0" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            <span v-if="cartCount > 0" class="cart-badge">{{ cartCount > 99 ? '99+' : cartCount }}</span>
          </div>
          <span class="nav-label">购物车</span>
        </RouterLink>

        <!-- User menu -->
        <div v-if="isLoggedIn" class="nav-dropdown" @mouseenter="showUser = true" @mouseleave="showUser = false">
          <button class="nav-btn user-btn" :class="{ active: showUser }">
            <div class="user-avatar">
              <img v-if="authStore.user?.avatarUrl" :src="authStore.user.avatarUrl" class="avatar-header-img" @error="e => e.target.style.display='none'" />
              <span v-else>{{ displayName.charAt(0).toUpperCase() }}</span>
            </div>
            <span class="nav-label">{{ displayName }}</span>
          </button>
          <Transition name="dropdown">
            <div v-if="showUser" class="dropdown-menu dropdown-right">
              <RouterLink to="/account" class="dropdown-item" @click="showUser = false">
                <span>👤</span> 账户设置
              </RouterLink>
              <RouterLink to="/orders" class="dropdown-item" @click="showUser = false">
                <span>📦</span> 我的订单
              </RouterLink>
              <RouterLink to="/wishlist" class="dropdown-item" @click="showUser = false">
                <span>💝</span> 我的心愿单
              </RouterLink>
              <div class="dropdown-divider"></div>
              <button class="dropdown-item logout-btn" @click="handleLogout">
                <span>🚪</span> 退出登录
              </button>
            </div>
          </Transition>
        </div>

        <template v-else>
          <RouterLink to="/login" class="nav-btn">
            <svg width="18" height="18" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" stroke-width="2" stroke-linecap="round"/>
              <circle cx="12" cy="7" r="4" stroke-width="2"/>
            </svg>
            <span class="nav-label">登录</span>
          </RouterLink>
          <RouterLink to="/register" class="btn btn-primary btn-sm">注册</RouterLink>
        </template>
      </nav>

      <!-- Mobile Menu Toggle -->
      <button class="mobile-menu-btn" @click="mobileOpen = !mobileOpen">
        <span></span><span></span><span></span>
      </button>
    </div>

    <!-- Mobile Navigation -->
    <Transition name="mobile-menu">
      <div v-if="mobileOpen" class="mobile-nav">
        <form class="search-bar mobile-search" @submit.prevent="handleSearch">
          <input v-model="searchQuery" type="text" placeholder="搜索宠物商品..." class="search-input" />
          <button type="submit" class="search-btn">🔍</button>
        </form>
        <div class="mobile-cats">
          <RouterLink
            v-for="cat in categories"
            :key="cat.catid"
            :to="`/category/${cat.catid}`"
            class="mobile-cat-item"
            @click="mobileOpen = false"
          >
            {{ cat.emoji }} {{ cat.nameZh || cat.name }}
          </RouterLink>
        </div>
        <div class="mobile-actions">
          <RouterLink to="/cart" class="mobile-link" @click="mobileOpen = false">🛒 购物车 ({{ cartCount }})</RouterLink>
          <template v-if="isLoggedIn">
            <RouterLink to="/account" class="mobile-link" @click="mobileOpen = false">👤 账户设置</RouterLink>
            <RouterLink to="/orders" class="mobile-link" @click="mobileOpen = false">📦 我的订单</RouterLink>
            <button class="mobile-link" @click="handleLogout">🚪 退出登录</button>
          </template>
          <template v-else>
            <RouterLink to="/login" class="mobile-link" @click="mobileOpen = false">登录</RouterLink>
            <RouterLink to="/register" class="mobile-link" @click="mobileOpen = false">注册</RouterLink>
          </template>
        </div>
      </div>
    </Transition>
  </header>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useCartStore } from '@/stores/cart'
import { useAppStore } from '@/stores/app'
import { CATEGORY_META } from '@/utils/helpers'

const router = useRouter()
const authStore = useAuthStore()
const cartStore = useCartStore()
const appStore = useAppStore()

const isScrolled = ref(false)
const searchQuery = ref('')
const showCats = ref(false)
const showUser = ref(false)
const mobileOpen = ref(false)

const isLoggedIn = computed(() => authStore.isLoggedIn)
const displayName = computed(() => authStore.displayName || authStore.username)
const cartCount = computed(() => cartStore.totalItems)

const categories = computed(() =>
  Object.entries(CATEGORY_META).map(([catid, meta]) => ({
    catid,
    name: meta.label,
    nameZh: meta.label,
    emoji: meta.emoji
  }))
)

const handleSearch = () => {
  if (searchQuery.value.trim()) {
    router.push({ name: 'search', query: { keyword: searchQuery.value.trim() } })
    searchQuery.value = ''
    mobileOpen.value = false
  }
}

const handleLogout = async () => {
  await authStore.logout()
  showUser.value = false
  mobileOpen.value = false
  appStore.success('已成功退出登录')
  router.push({ name: 'home' })
}

const handleScroll = () => {
  isScrolled.value = window.scrollY > 20
}

onMounted(() => window.addEventListener('scroll', handleScroll))
onUnmounted(() => window.removeEventListener('scroll', handleScroll))
</script>

<style scoped>
.app-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: var(--header-height);
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-bottom: 1px solid transparent;
  z-index: 100;
  transition: all var(--transition);
}

.app-header.scrolled {
  border-bottom-color: var(--color-border);
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.06);
}

.header-inner {
  height: 100%;
  display: flex;
  align-items: center;
  gap: 20px;
}

/* Logo */
.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
  flex-shrink: 0;
}

.logo-icon {
  font-size: 28px;
  line-height: 1;
}

.logo-text {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.logo-name {
  font-size: 18px;
  font-weight: 800;
  color: var(--color-primary);
  letter-spacing: -0.5px;
}

.logo-tagline {
  font-size: 10px;
  color: var(--color-text-muted);
  font-weight: 500;
  letter-spacing: 0.5px;
}

/* Search */
.search-bar {
  flex: 1;
  max-width: 440px;
  display: flex;
  align-items: center;
  background: var(--color-bg);
  border: 1.5px solid var(--color-border);
  border-radius: var(--radius-full);
  overflow: hidden;
  transition: border-color var(--transition-fast), box-shadow var(--transition-fast);
}

.search-bar:focus-within {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px rgba(255, 107, 53, 0.1);
}

.search-input {
  flex: 1;
  padding: 10px 16px;
  border: none;
  background: transparent;
  outline: none;
  font-size: var(--font-size-sm);
  color: var(--color-text);
}

.search-input::placeholder { color: var(--color-text-light); }

.search-btn {
  padding: 8px 14px;
  background: transparent;
  border: none;
  color: var(--color-text-muted);
  cursor: pointer;
  display: flex;
  align-items: center;
  transition: color var(--transition-fast);
}

.search-btn:hover { color: var(--color-primary); }

/* Header Actions */
.header-actions {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

.nav-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  padding: 8px 10px;
  border-radius: var(--radius-md);
  cursor: pointer;
  background: transparent;
  border: none;
  color: var(--color-text-muted);
  font-size: var(--font-size-xs);
  font-weight: 500;
  transition: all var(--transition-fast);
  text-decoration: none;
  white-space: nowrap;
}

.nav-btn:hover,
.nav-btn.active {
  background: var(--color-primary-bg);
  color: var(--color-primary);
}

.nav-label {
  font-size: 11px;
  font-weight: 500;
}

/* Cart */
.cart-btn {
  position: relative;
}

.cart-icon-wrap {
  position: relative;
}

.cart-badge {
  position: absolute;
  top: -8px;
  right: -8px;
  background: var(--color-primary);
  color: #fff;
  font-size: 10px;
  font-weight: 700;
  min-width: 18px;
  height: 18px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 4px;
  border: 2px solid #fff;
}

.avatar-header-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
}

/* User avatar */
.user-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
}

/* Dropdown */
.nav-dropdown {
  position: relative;
}

.dropdown-menu {
  position: absolute;
  top: calc(100% + 8px);
  left: 0;
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-lg);
  min-width: 180px;
  padding: 8px;
  z-index: 200;
}

.dropdown-menu.dropdown-right {
  left: auto;
  right: 0;
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  border-radius: var(--radius-md);
  font-size: var(--font-size-sm);
  color: var(--color-text);
  text-decoration: none;
  cursor: pointer;
  transition: background var(--transition-fast);
  width: 100%;
  border: none;
  background: none;
  text-align: left;
  font-family: inherit;
}

.dropdown-item:hover {
  background: var(--color-primary-bg);
  color: var(--color-primary);
}

.dropdown-emoji {
  font-size: 16px;
}

.dropdown-divider {
  border-top: 1px solid var(--color-border);
  margin: 6px 0;
}

.logout-btn {
  color: var(--color-danger) !important;
}

.logout-btn:hover {
  background: #FDECEA !important;
  color: var(--color-danger) !important;
}

/* Dropdown animation */
.dropdown-enter-active,
.dropdown-leave-active {
  transition: all 0.18s ease;
  transform-origin: top;
}

.dropdown-enter-from,
.dropdown-leave-to {
  opacity: 0;
  transform: scaleY(0.9) translateY(-4px);
}

/* Mobile */
.mobile-menu-btn {
  display: none;
  flex-direction: column;
  gap: 5px;
  padding: 8px;
  cursor: pointer;
  background: none;
  border: none;
  margin-left: auto;
}

.mobile-menu-btn span {
  display: block;
  width: 22px;
  height: 2px;
  background: var(--color-dark);
  border-radius: 2px;
  transition: all var(--transition-fast);
}

.mobile-nav {
  background: var(--color-bg-card);
  border-top: 1px solid var(--color-border);
  padding: 16px;
}

.mobile-search { max-width: 100%; margin-bottom: 16px; }

.mobile-cats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-bottom: 16px;
}

.mobile-cat-item {
  padding: 10px;
  text-align: center;
  background: var(--color-bg);
  border-radius: var(--radius-md);
  font-size: var(--font-size-sm);
  color: var(--color-text);
  text-decoration: none;
  transition: background var(--transition-fast);
}

.mobile-cat-item:hover { background: var(--color-primary-bg); color: var(--color-primary); }

.mobile-actions {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.mobile-link {
  padding: 12px 16px;
  border-radius: var(--radius-md);
  font-size: var(--font-size-sm);
  color: var(--color-text);
  text-decoration: none;
  cursor: pointer;
  background: none;
  border: none;
  text-align: left;
  font-family: inherit;
  transition: background var(--transition-fast);
}

.mobile-link:hover { background: var(--color-bg); }

/* Mobile menu animation */
.mobile-menu-enter-active,
.mobile-menu-leave-active {
  transition: all 0.25s ease;
}

.mobile-menu-enter-from,
.mobile-menu-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

@media (max-width: 768px) {
  .search-bar { display: none; }
  .header-actions { display: none; }
  .mobile-menu-btn { display: flex; }
  .logo-tagline { display: none; }
}
</style>
