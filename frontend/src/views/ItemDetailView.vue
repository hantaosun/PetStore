<template>
  <div class="item-detail-page">
    <div class="container">
      <LoadingSpinner v-if="loading" text="加载中..." />
      <template v-else-if="item && product">
        <Breadcrumb :items="breadcrumbs" />
        <div class="item-detail-grid">
          <div class="image-wrap">
            <img :src="getImageForProduct(product)" :alt="product.name" class="item-image" @error="e => e.target.src = FALLBACK_IMAGE" />
          </div>
          <div class="item-info">
            <div class="item-tags">
              <span class="badge badge-primary">{{ product.category }}</span>
              <span v-if="item.inventory > 0" class="badge badge-success">有货 ({{ item.inventory }})</span>
              <span v-else class="badge badge-danger">缺货</span>
            </div>
            <h1 class="item-title">{{ product.name }}</h1>
            <p class="item-subtitle">{{ item.attr1 }}</p>
            <p class="item-desc">{{ cleanDesc }}</p>
            <div class="item-price">
              <span class="price-symbol">¥</span>
              <span class="price-num">{{ Number(item.listprice).toFixed(2) }}</span>
            </div>
            <div class="item-meta-grid">
              <div class="meta-item">
                <span class="meta-k">商品编号</span>
                <span class="meta-v">{{ item.itemid }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-k">单价成本</span>
                <span class="meta-v">¥{{ Number(item.unitcost).toFixed(2) }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-k">供应商</span>
                <span class="meta-v">{{ item.supplier }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-k">状态</span>
                <span class="meta-v text-primary">{{ item.status === 'P' ? '在售' : '停售' }}</span>
              </div>
            </div>
            <div class="quantity-row">
              <span class="selector-label"><strong>数量</strong></span>
              <div class="quantity-control">
                <button class="quantity-btn" @click="qty > 1 ? qty-- : null">−</button>
                <input v-model.number="qty" type="number" min="1" max="99" class="quantity-input" />
                <button class="quantity-btn" @click="qty < 99 ? qty++ : null">+</button>
              </div>
            </div>
            <div class="item-actions">
              <button class="btn btn-primary btn-lg flex-1" @click="addToCart">🛒 加入购物车</button>
              <button class="btn btn-secondary btn-lg" @click="buyNow">立即购买</button>
            </div>
          </div>
        </div>
      </template>
      <EmptyState v-else icon="🔍" title="规格未找到" description="该商品规格不存在" action-to="/" action-text="返回首页" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Breadcrumb from '@/components/common/Breadcrumb.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { useCartStore } from '@/stores/cart'
import { useAppStore } from '@/stores/app'
import { useAuthStore } from '@/stores/auth'
import { itemApi, productApi } from '@/api/product'
import { CATEGORY_META, parseProductDesc, getImageForProduct, FALLBACK_IMAGE } from '@/utils/helpers'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const appStore = useAppStore()
const authStore = useAuthStore()

const item = ref(null)
const product = ref(null)
const loading = ref(true)
const qty = ref(1)

const cleanDesc = computed(() => parseProductDesc(product.value?.descn || ''))
const catMeta = computed(() => product.value ? CATEGORY_META[product.value.category] || {} : {})

const breadcrumbs = computed(() => {
  if (!product.value) return []
  return [
    { label: catMeta.value.label || product.value.category, to: `/category/${product.value.category}` },
    { label: product.value.name, to: `/product/${product.value.productid}` },
    { label: item.value?.attr1 || item.value?.itemid }
  ]
})

const addToCart = () => {
  if (!item.value || !product.value) return
  if (!authStore.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
  cartStore.addItem({
    itemid: item.value.itemid,
    productid: product.value.productid,
    productName: product.value.name,
    name: `${product.value.name} - ${item.value.attr1}`,
    attr1: item.value.attr1,
    listprice: Number(item.value.listprice),
    image: product.value.image,
    quantity: qty.value
  })
  appStore.success('已加入购物车')
}

const buyNow = () => {
  addToCart()
  router.push({ name: 'cart' })
}

onMounted(async () => {
  const itemid = route.params.itemid
  try {
    const itemRes = await itemApi.getById(itemid)
    const itemData = itemRes.data?.data
    if (itemData) {
      item.value = itemData
      const prodRes = await productApi.getById(itemData.productid)
      const prodData = prodRes.data?.data
      if (prodData) {
        product.value = prodData
      }
    }
  } catch {
    // item not found
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.item-detail-page { padding: 32px 0 64px; }
.item-detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 48px;
  align-items: start;
}
.image-wrap {
  border-radius: var(--radius-xl);
  overflow: hidden;
  aspect-ratio: 1;
}
.item-image { width: 100%; height: 100%; object-fit: cover; }
.item-tags { display: flex; gap: 8px; margin-bottom: 16px; }
.item-title { font-size: var(--font-size-3xl); font-weight: 900; color: var(--color-dark); margin-bottom: 4px; }
.item-subtitle { font-size: var(--font-size-lg); color: var(--color-text-muted); margin-bottom: 16px; font-style: italic; }
.item-desc { font-size: var(--font-size-base); color: var(--color-text-muted); line-height: 1.7; margin-bottom: 20px; }
.item-price { display: flex; align-items: baseline; gap: 2px; margin-bottom: 20px; }
.price-symbol { font-size: var(--font-size-xl); font-weight: 700; color: var(--color-primary); }
.price-num { font-size: 2.5rem; font-weight: 900; color: var(--color-primary); }
.item-meta-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1px;
  background: var(--color-border);
  border-radius: var(--radius-md);
  overflow: hidden;
  margin-bottom: 24px;
}
.meta-item {
  padding: 12px 16px;
  background: var(--color-bg);
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.meta-k { font-size: var(--font-size-xs); color: var(--color-text-muted); }
.meta-v { font-size: var(--font-size-sm); font-weight: 600; color: var(--color-dark); }
.quantity-row { display: flex; align-items: center; gap: 16px; margin-bottom: 24px; }
.selector-label { font-size: var(--font-size-base); }
.item-actions { display: flex; gap: 12px; }
@media (max-width: 768px) {
  .item-detail-grid { grid-template-columns: 1fr; }
  .item-actions { flex-direction: column; }
}
</style>
