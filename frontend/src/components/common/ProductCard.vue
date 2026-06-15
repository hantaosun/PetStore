<template>
  <div class="product-card card card-hoverable" @click="goToProduct">
    <div class="product-image-wrap">
      <img
        :src="productImage"
        :alt="product.name"
        class="product-image"
        loading="lazy"
        @error="onImgError"
      />
      <div class="product-overlay">
        <button class="quick-view-btn" @click.stop="goToProduct">
          <svg width="16" height="16" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" stroke-width="2"/>
            <circle cx="12" cy="12" r="3" stroke-width="2"/>
          </svg>
          查看详情
        </button>
      </div>
      <div class="category-tag">{{ getCategoryMeta(product.category)?.emoji }} {{ getCategoryLabel(product.category) }}</div>
        <span v-if="hasDiscount" class="discount-badge">促销</span>
    </div>

    <div class="product-info">
      <h3 class="product-name">{{ product.name }}</h3>
      <p class="product-desc">{{ description }}</p>

      <div class="product-footer">
        <div class="price-range">
          <span v-if="hasDiscount" class="price-original">¥{{ minPrice }}</span>
          <span class="price-label">¥</span>
          <span class="price-value" :class="{ 'price-discount': hasDiscount }">{{ hasDiscount ? minDiscountPrice : minPrice }}</span>
          <span v-if="maxPrice !== minPrice && !hasDiscount" class="price-max"> ~ {{ maxPrice }}</span>
        </div>
        <button class="add-to-cart-btn" @click.stop="handleAddToCart" :disabled="!hasItems">
          <svg width="16" height="16" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path d="M12 5v14M5 12h14" stroke-width="2.5" stroke-linecap="round"/>
          </svg>
        </button>
      </div>

      <div class="item-count">
        <span class="status-dot"></span>
        {{ product.items?.length || 0 }} 个规格可选
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { useAppStore } from '@/stores/app'
import { useAuthStore } from '@/stores/auth'
import { CATEGORY_META, parseProductDesc, getImageForProduct, FALLBACK_IMAGE } from '@/utils/helpers'

const props = defineProps({
  product: { type: Object, required: true }
})

const router = useRouter()
const cartStore = useCartStore()
const appStore = useAppStore()
const authStore = useAuthStore()

const productImage = computed(() => getImageForProduct(props.product))

const description = computed(() => {
  const desc = props.product.desc || parseProductDesc(props.product.descn) || ''
  return desc.length > 60 ? desc.slice(0, 60) + '...' : desc
})

const hasDiscount = computed(() => props.product.items?.some(i => i.discountPrice != null))
const minDiscountPrice = computed(() => {
  const items = props.product.items?.filter(i => i.discountPrice != null) || []
  if (!items.length) return '0.00'
  return Math.min(...items.map(i => Number(i.discountPrice))).toFixed(2)
})
const hasItems = computed(() => props.product.items?.length > 0)

const minPrice = computed(() => {
  const items = props.product.items || []
  if (!items.length) return '0.00'
  return Math.min(...items.map(i => Number(i.listprice))).toFixed(2)
})

const maxPrice = computed(() => {
  const items = props.product.items || []
  if (!items.length) return '0.00'
  return Math.max(...items.map(i => Number(i.listprice))).toFixed(2)
})

const getCategoryMeta = (catid) => CATEGORY_META[catid]
const getCategoryLabel = (catid) => CATEGORY_META[catid]?.label || catid

const goToProduct = () => {
  router.push({ name: 'product-detail', params: { productid: props.product.productid } })
}

const handleAddToCart = () => {
  if (!hasItems.value) return
  if (!authStore.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: router.currentRoute.value.fullPath } })
    return
  }
  const items = props.product.items
  const firstItem = items[0]
  cartStore.addItem({
    itemid: firstItem.itemid,
    productid: props.product.productid,
    productName: props.product.name,
    name: `${props.product.name} - ${firstItem.attr1 || '标准'}`,
    attr1: firstItem.attr1,
    listprice: Number(firstItem.listprice),
    image: props.product.image,
    quantity: 1
  })
  appStore.success(`已将 ${props.product.name} 加入购物车`)
}

const onImgError = (e) => {
  e.target.src = FALLBACK_IMAGE
}
</script>

<style scoped>
.product-card {
  cursor: pointer;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.product-image-wrap {
  position: relative;
  aspect-ratio: 1 / 1;
  overflow: hidden;
  background: var(--color-bg);
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.product-card:hover .product-image {
  transform: scale(1.08);
}

.product-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity var(--transition);
}

.product-card:hover .product-overlay { opacity: 1; }

.quick-view-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 18px;
  background: #fff;
  color: var(--color-dark);
  border: none;
  border-radius: var(--radius-full);
  font-size: var(--font-size-sm);
  font-weight: 600;
  cursor: pointer;
  transform: translateY(8px);
  transition: transform var(--transition);
}

.product-card:hover .quick-view-btn {
  transform: translateY(0);
}

.category-tag {
  position: absolute;
  top: 12px;
  left: 12px;
  padding: 4px 10px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(4px);
  border-radius: var(--radius-full);
  font-size: 11px;
  font-weight: 600;
  color: var(--color-dark);
}

.product-info {
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.product-name {
  font-size: var(--font-size-base);
  font-weight: 700;
  color: var(--color-dark);
  margin-bottom: 6px;
  line-height: 1.3;
}

.product-desc {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
  line-height: 1.5;
  flex: 1;
  margin-bottom: 12px;
}

.product-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.price-range {
  display: flex;
  align-items: baseline;
  gap: 1px;
}

.price-label {
  font-size: var(--font-size-xs);
  font-weight: 600;
  color: var(--color-primary);
}

.price-value {
  font-size: var(--font-size-xl);
  font-weight: 800;
  color: var(--color-primary);
  line-height: 1;
}

.price-max {
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
}

.add-to-cart-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: var(--color-primary);
  color: #fff;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all var(--transition-fast);
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.3);
}

.add-to-cart-btn:hover {
  background: var(--color-primary-dark);
  transform: scale(1.1);
}

.add-to-cart-btn:disabled {
  background: var(--color-border-dark);
  box-shadow: none;
  cursor: not-allowed;
  transform: none;
}

.discount-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 3px 8px;
  background: var(--color-danger);
  color: #fff;
  border-radius: var(--radius-full);
  font-size: 10px;
  font-weight: 700;
}

.price-original {
  font-size: var(--font-size-xs);
  color: var(--color-text-light);
  text-decoration: line-through;
  margin-right: 4px;
}

.price-discount {
  color: var(--color-danger);
}

.item-count {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  color: var(--color-text-muted);
}
</style>
