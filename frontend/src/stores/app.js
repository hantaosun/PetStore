import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const toasts = ref([])
  let toastCounter = 0

  function showToast(message, type = 'info', duration = 3000) {
    const id = ++toastCounter
    toasts.value.push({ id, message, type })
    setTimeout(() => removeToast(id), duration)
  }

  function removeToast(id) {
    const idx = toasts.value.findIndex(t => t.id === id)
    if (idx > -1) toasts.value.splice(idx, 1)
  }

  const success = (msg, duration) => showToast(msg, 'success', duration)
  const error = (msg, duration) => showToast(msg, 'error', duration)
  const warning = (msg, duration) => showToast(msg, 'warning', duration)
  const info = (msg, duration) => showToast(msg, 'info', duration)

  return { toasts, showToast, removeToast, success, error, warning, info }
})
