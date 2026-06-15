import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'
import { accountApi } from '@/api/account'
import { useCartStore } from '@/stores/cart'

export const useAuthStore = defineStore('auth', () => {
  const user = ref(parseUser())
  const preferences = ref(parsePrefs())
  function parsePrefs() {
    try {
      return JSON.parse(localStorage.getItem('petstore_prefs')) || { langpref: 'chinese', favcategory: 'DOGS', mylistopt: true, banneropt: true }
    } catch { return { langpref: 'chinese', favcategory: 'DOGS', mylistopt: true, banneropt: true } }
  }
  function savePrefs() {
    localStorage.setItem('petstore_prefs', JSON.stringify(preferences.value))
  }
  function parseUser() {
    try {
      return JSON.parse(localStorage.getItem('petstore_user')) || null
    } catch {
      localStorage.removeItem('petstore_user')
      return null
    }
  }
  const token = ref(localStorage.getItem('petstore_token') || null)

  const isLoggedIn = computed(() => !!user.value && !!token.value)
  const username = computed(() => user.value?.username || '')
  const displayName = computed(() => {
    if (!user.value) return ''
    return user.value.nickname || user.value.username
  })

  async function login(credentials) {
    const res = await authApi.login(credentials)
    const data = res.data.data || res.data
    user.value = data.user
    token.value = data.token
    localStorage.setItem('petstore_user', JSON.stringify(data.user))
    localStorage.setItem('petstore_token', data.token)
    // Sync cart from server
    useCartStore().syncWithServer()
    return res
  }

  async function register(data) {
    const res = await authApi.register(data)
    const body = res.data.data || res.data
    user.value = body.user
    token.value = body.token
    localStorage.setItem('petstore_user', JSON.stringify(body.user))
    localStorage.setItem('petstore_token', body.token)
    // Sync cart from server
    useCartStore().syncWithServer()
    return res
  }

  async function logout() {
    try {
      await authApi.logout()
    } catch {
      // ignore errors on logout
    } finally {
      user.value = null
      token.value = null
      localStorage.removeItem('petstore_user')
      localStorage.removeItem('petstore_token')
      localStorage.removeItem('petstore_cart_items')
      localStorage.removeItem('petstore_cart_selected')
      useCartStore().clearCart()
    }
  }

  async function fetchPreferences() {
    if (!token.value) return
    try {
      const res = await accountApi.getProfile()
      const p = res.data?.data || res.data
      if (p) {
        preferences.value = {
          langpref: p.langpref || 'chinese',
          favcategory: p.favcategory || 'DOGS',
          mylistopt: p.mylistopt === 0 ? false : true,
          banneropt: p.banneropt === 0 ? false : true
        }
        savePrefs()
      }
    } catch { /* keep defaults */ }
  }

  async function fetchCurrentUser() {
    if (!token.value) return
    try {
      const res = await authApi.getCurrentUser()
      const data = res.data.data || res.data
      user.value = data
      localStorage.setItem('petstore_user', JSON.stringify(data))
      // Sync cart from server
      useCartStore().syncWithServer()
      // Also load preferences
      await fetchPreferences()
    } catch {
      logout()
    }
  }

  function updateUser(data) {
    user.value = { ...user.value, ...data }
    localStorage.setItem('petstore_user', JSON.stringify(user.value))
  }

  function updatePreferences(data) {
    preferences.value = { ...preferences.value, ...data }
    savePrefs()
  }

  return {
    user,
    token,
    isLoggedIn,
    username,
    displayName,
    preferences,
    login,
    register,
    logout,
    fetchCurrentUser,
    fetchPreferences,
    updateUser,
    updatePreferences
  }
})
