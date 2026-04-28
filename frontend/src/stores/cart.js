import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { cartApi } from '@/api/cart'

export const useCartStore = defineStore('cart', () => {
  // items: [{ itemid, productid, name, attr1, listprice, quantity, image, productName }]
  const items = ref(JSON.parse(localStorage.getItem('petstore_cart') || '[]'))
  const loading = ref(false)

  const totalItems = computed(() =>
    items.value.reduce((sum, item) => sum + item.quantity, 0)
  )

  const totalPrice = computed(() =>
    items.value.reduce((sum, item) => sum + item.listprice * item.quantity, 0)
  )

  const isEmpty = computed(() => items.value.length === 0)

  function saveToLocal() {
    localStorage.setItem('petstore_cart', JSON.stringify(items.value))
  }

  function addItem(product) {
    const existing = items.value.find(i => i.itemid === product.itemid)
    if (existing) {
      existing.quantity += product.quantity || 1
    } else {
      items.value.push({ ...product, quantity: product.quantity || 1 })
    }
    saveToLocal()
  }

  function removeItem(itemid) {
    const idx = items.value.findIndex(i => i.itemid === itemid)
    if (idx > -1) items.value.splice(idx, 1)
    saveToLocal()
  }

  function updateQuantity(itemid, quantity) {
    const item = items.value.find(i => i.itemid === itemid)
    if (item) {
      if (quantity <= 0) {
        removeItem(itemid)
      } else {
        item.quantity = quantity
        saveToLocal()
      }
    }
  }

  function clearCart() {
    items.value = []
    saveToLocal()
  }

  // Sync cart with server (call after login)
  async function syncWithServer() {
    try {
      loading.value = true
      const res = await cartApi.getCart()
      if (res.data && res.data.items) {
        items.value = res.data.items
        saveToLocal()
      }
    } catch {
      // fallback to local cart
    } finally {
      loading.value = false
    }
  }

  return {
    items,
    loading,
    totalItems,
    totalPrice,
    isEmpty,
    addItem,
    removeItem,
    updateQuantity,
    clearCart,
    syncWithServer
  }
})
