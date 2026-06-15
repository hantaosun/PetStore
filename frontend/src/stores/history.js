import { defineStore } from 'pinia'
import { ref } from 'vue'

const MAX_HISTORY = 20

export const useHistoryStore = defineStore('history', () => {
  const items = ref(loadHistory())

  function loadHistory() {
    try {
      return JSON.parse(localStorage.getItem('petstore_history')) || []
    } catch {
      return []
    }
  }

  function saveHistory() {
    localStorage.setItem('petstore_history', JSON.stringify(items.value))
  }

  function addProduct(product) {
    const filtered = items.value.filter(p => p.productid !== product.productid)
    filtered.unshift({
      productid: product.productid,
      name: product.name,
      category: product.category,
      image: product.image,
      descn: product.descn
    })
    items.value = filtered.slice(0, MAX_HISTORY)
    saveHistory()
  }

  function getRecent(limit = 8) {
    return items.value.slice(0, limit)
  }

  return { items, addProduct, getRecent }
})
