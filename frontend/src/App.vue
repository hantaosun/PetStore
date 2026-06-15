<template>
  <div id="app-root">
    <AppHeader />
    <main class="page-wrapper">
      <RouterView v-slot="{ Component, route }">
        <Transition name="page" mode="out-in">
          <component :is="Component" :key="route.path" />
        </Transition>
      </RouterView>
    </main>
    <AppFooter />

    <!-- Toast Notifications -->
    <div class="toast-container">
      <TransitionGroup name="toast">
        <div
          v-for="toast in toasts"
          :key="toast.id"
          class="toast"
          :class="toast.type"
        >
          <span class="toast-icon">{{ toastIcon(toast.type) }}</span>
          {{ toast.message }}
        </div>
      </TransitionGroup>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import AppHeader from '@/components/layout/AppHeader.vue'
import AppFooter from '@/components/layout/AppFooter.vue'
import { useAppStore } from '@/stores/app'
import { useAuthStore } from '@/stores/auth'
import { useCartStore } from '@/stores/cart'

const appStore = useAppStore()
const authStore = useAuthStore()
const toasts = computed(() => appStore.toasts)

onMounted(() => {
  // 页面刷新后从 localStorage 恢复登录态（无需重新登录）
  if (localStorage.getItem('petstore_token')) {
    authStore.fetchCurrentUser()
    // 同步服务端购物车数据到本地
    useCartStore().syncWithServer()
  }
})

const toastIcon = (type) => {
  const icons = { success: '✓', error: '✕', warning: '⚠', info: 'ℹ' }
  return icons[type] || 'ℹ'
}
</script>

<style>
#app-root {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.toast-enter-active,
.toast-leave-active {
  transition: all 0.3s ease;
}

.toast-enter-from {
  opacity: 0;
  transform: translateX(40px);
}

.toast-leave-to {
  opacity: 0;
  transform: translateX(40px);
}
</style>
