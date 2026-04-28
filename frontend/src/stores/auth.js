import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  const user = ref(JSON.parse(localStorage.getItem('petstore_user') || 'null'))
  const token = ref(localStorage.getItem('petstore_token') || null)

  const isLoggedIn = computed(() => !!user.value && !!token.value)
  const username = computed(() => user.value?.userid || '')
  const displayName = computed(() => {
    if (!user.value) return ''
    return `${user.value.firstname} ${user.value.lastname}`.trim() || user.value.userid
  })

  async function login(credentials) {
    const res = await authApi.login(credentials)
    user.value = res.data.user
    token.value = res.data.token
    localStorage.setItem('petstore_user', JSON.stringify(res.data.user))
    localStorage.setItem('petstore_token', res.data.token)
    return res
  }

  async function register(data) {
    const res = await authApi.register(data)
    user.value = res.data.user
    token.value = res.data.token
    localStorage.setItem('petstore_user', JSON.stringify(res.data.user))
    localStorage.setItem('petstore_token', res.data.token)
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
    }
  }

  async function fetchCurrentUser() {
    if (!token.value) return
    try {
      const res = await authApi.getCurrentUser()
      user.value = res.data
      localStorage.setItem('petstore_user', JSON.stringify(res.data))
    } catch {
      logout()
    }
  }

  function updateUser(data) {
    user.value = { ...user.value, ...data }
    localStorage.setItem('petstore_user', JSON.stringify(user.value))
  }

  return {
    user,
    token,
    isLoggedIn,
    username,
    displayName,
    login,
    register,
    logout,
    fetchCurrentUser,
    updateUser
  }
})
