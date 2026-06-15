import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { cartApi } from '@/api/cart'

export const useCartStore = defineStore('cart', () => {
  const items = ref(loadLocalCart())
  const loading = ref(false)

  // 从 localStorage 恢复购物车数据（刷新保活兜底）
  function loadLocalCart() {
    try {
      const saved = localStorage.getItem('petstore_cart_items')
      return saved ? JSON.parse(saved) : []
    } catch { return [] }
  }
  function saveLocalCart() {
    localStorage.setItem('petstore_cart_items', JSON.stringify(items.value))
  }

  // 从 localStorage 恢复选中状态
  const selectedItemIds = ref(loadSelectedIds())
  function loadSelectedIds() {
    try {
      return JSON.parse(localStorage.getItem('petstore_cart_selected')) || []
    } catch {
      localStorage.removeItem('petstore_cart_selected')
      return []
    }
  }
  function saveSelectedIds() {
    localStorage.setItem('petstore_cart_selected', JSON.stringify(selectedItemIds.value))
  }

  const totalItems = computed(() =>
    items.value.reduce((sum, item) => sum + item.quantity, 0)
  )

  const totalPrice = computed(() =>
    items.value.reduce((sum, item) => sum + item.listprice * item.quantity, 0)
  )

  const isEmpty = computed(() => items.value.length === 0)

  const selectedItems = computed(() =>
    items.value.filter(i => selectedItemIds.value.includes(i.itemid))
  )

  const selectedTotalPrice = computed(() =>
    selectedItems.value.reduce((sum, item) => sum + item.listprice * item.quantity, 0)
  )

  const selectedTotalItems = computed(() =>
    selectedItems.value.reduce((sum, item) => sum + item.quantity, 0)
  )

  function setSelectedItemIds(ids) {
    selectedItemIds.value = ids
    saveSelectedIds()
  }

  function selectAll() {
    selectedItemIds.value = items.value.map(i => i.itemid)
    saveSelectedIds()
  }

  async function addItem(product) {
    const existing = items.value.find(i => i.itemid === product.itemid)
    if (existing) {
      existing.quantity += product.quantity || 1
    } else {
      items.value.push({ ...product, quantity: product.quantity || 1 })
    }
    saveLocalCart()

    try {
      await cartApi.addItem({ itemid: product.itemid, quantity: product.quantity || 1 })
    } catch {
      // fallback
    }
  }

  async function removeItem(itemid) {
    const idx = items.value.findIndex(i => i.itemid === itemid)
    if (idx > -1) items.value.splice(idx, 1)
    saveLocalCart()
    // 从选中列表中移除
    const selIdx = selectedItemIds.value.indexOf(itemid)
    if (selIdx > -1) {
      selectedItemIds.value.splice(selIdx, 1)
      saveSelectedIds()
    }
    try {
      await cartApi.removeItem(itemid)
    } catch {
      // fallback
    }
  }

  async function updateQuantity(itemid, quantity) {
    const item = items.value.find(i => i.itemid === itemid)
    if (item) {
      if (quantity <= 0) {
        await removeItem(itemid)
      } else {
        item.quantity = quantity
        saveLocalCart()
        try {
          await cartApi.updateItem({ itemid, quantity })
        } catch {
          // fallback
        }
      }
    }
  }

  async function clearCart() {
    items.value = []
    saveLocalCart()

    try {
      await cartApi.clearCart()
    } catch {
      // fallback
    }
  }

  // Sync cart from server (call after login)
  async function syncWithServer() {
    try {
      loading.value = true
      const res = await cartApi.getCart()
      const cartData = res.data
      if (cartData && cartData.code === 200 && cartData.data) {
        const serverItems = cartData.data.items || []
        // 服务端有数据就用服务端的，否则保留本地数据
        if (serverItems.length > 0) {
          items.value = serverItems
          saveLocalCart()
        }
      }
    } catch {
      // 服务器不可用，保留现有数据
    } finally {
      // 过滤已失效的选中状态
      const validIds = items.value.map(i => i.itemid)
      selectedItemIds.value = selectedItemIds.value.filter(id => validIds.includes(id))
      saveSelectedIds()
      loading.value = false
    }
  }

  // Push items to server (call before order submission)
  // Accepts optional items array; defaults to all items
  async function syncLocalToServer(itemList) {
    const list = itemList || items.value
    await cartApi.clearCart().catch(() => {})
    for (const item of list) {
      await cartApi.addItem({ itemid: item.itemid, quantity: item.quantity })
    }
  }

  return {
    items,
    loading,
    selectedItemIds,
    totalItems,
    totalPrice,
    isEmpty,
    selectedItems,
    selectedTotalPrice,
    selectedTotalItems,
    addItem,
    removeItem,
    updateQuantity,
    clearCart,
    syncWithServer,
    syncLocalToServer,
    setSelectedItemIds,
    selectAll
  }
})
