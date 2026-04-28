<template>
  <div class="product-detail-page">
    <div class="container">
      <LoadingSpinner v-if="loading" text="加载商品信息..." />

      <template v-else-if="product">
        <Breadcrumb :items="breadcrumbs" />

        <div class="product-detail-grid">
          <!-- Image Gallery -->
          <div class="image-section">
            <div class="main-image-wrap">
              <img
                :src="mainImage"
                :alt="product.name"
                class="main-image"
                @error="e => e.target.src = fallbackImage"
              />
              <div class="image-badge">
                <span>{{ catMeta.emoji }} {{ catMeta.label }}</span>
              </div>
            </div>
            <!-- Thumbnail row -->
            <div v-if="product.items?.length > 1" class="thumbnails">
              <div
                v-for="(item, idx) in product.items"
                :key="item.itemid"
                class="thumbnail"
                :class="{ active: selectedItemIdx === idx }"
                @click="selectedItemIdx = idx"
              >
                <img :src="mainImage" :alt="item.attr1" @error="e => e.target.src = fallbackImage" />
                <span class="thumb-label">{{ item.attr1 }}</span>
              </div>
            </div>
          </div>

          <!-- Product Info -->
          <div class="info-section">
            <div class="product-tags">
              <span class="badge badge-primary">{{ catMeta.label }}</span>
              <span v-if="selectedItem" class="badge badge-success">
                <span class="status-dot"></span> 有货
              </span>
            </div>

            <h1 class="product-title">{{ product.name }}</h1>
            <p class="product-description">{{ cleanDesc }}</p>

            <!-- Price -->
            <div class="price-section">
              <div class="current-price">
                <span class="price-symbol">¥</span>
                <span class="price-number">{{ selectedItem ? Number(selectedItem.listprice).toFixed(2) : priceRange }}</span>
              </div>
              <div v-if="selectedItem" class="cost-hint">
                单价 ¥{{ Number(selectedItem.unitcost).toFixed(2) }}/只
              </div>
            </div>

            <hr class="divider" />

            <!-- Item Selector -->
            <div class="selector-section">
              <div class="selector-label">
                <strong>选择规格</strong>
                <span v-if="selectedItem" class="selected-attr">{{ selectedItem.attr1 }}</span>
              </div>
              <div class="item-options">
                <button
                  v-for="(item, idx) in product.items"
                  :key="item.itemid"
                  class="item-option-btn"
                  :class="{ active: selectedItemIdx === idx, disabled: item.status !== 'P' }"
                  @click="selectedItemIdx = idx"
                  :disabled="item.status !== 'P'"
                >
                  <div class="option-attr">{{ item.attr1 || `规格 ${idx + 1}` }}</div>
                  <div class="option-price">¥{{ Number(item.listprice).toFixed(2) }}</div>
                  <div class="option-id">{{ item.itemid }}</div>
                </button>
              </div>
            </div>

            <!-- Quantity -->
            <div class="quantity-section">
              <div class="selector-label"><strong>数量</strong></div>
              <div class="quantity-control">
                <button class="quantity-btn" @click="qty > 1 ? qty-- : null">−</button>
                <input
                  v-model.number="qty"
                  type="number"
                  min="1"
                  max="99"
                  class="quantity-input"
                />
                <button class="quantity-btn" @click="qty < 99 ? qty++ : null">+</button>
              </div>
            </div>

            <!-- Actions -->
            <div class="action-buttons">
              <button
                class="btn btn-primary btn-lg flex-1"
                :disabled="!selectedItem"
                @click="addToCart"
              >
                🛒 加入购物车
              </button>
              <button
                class="btn btn-secondary btn-lg"
                :disabled="!selectedItem"
                @click="buyNow"
              >
                立即购买
              </button>
            </div>

            <!-- Product Meta -->
            <div class="product-meta">
              <div class="meta-row">
                <span class="meta-key">商品编号</span>
                <span class="meta-val">{{ product.productid }}</span>
              </div>
              <div v-if="selectedItem" class="meta-row">
                <span class="meta-key">规格编号</span>
                <span class="meta-val">{{ selectedItem.itemid }}</span>
              </div>
              <div class="meta-row">
                <span class="meta-key">供应商</span>
                <span class="meta-val">XYZ Pets ({{ selectedItem?.supplier || 1 }})</span>
              </div>
              <div class="meta-row">
                <span class="meta-key">库存</span>
                <span class="meta-val text-primary">充足</span>
              </div>
            </div>
          </div>
        </div>

        <!-- Related Products -->
        <section v-if="relatedProducts.length" class="related-section">
          <div class="section-header">
            <h2 class="section-title">相关商品</h2>
          </div>
          <div class="grid-4">
            <ProductCard
              v-for="rp in relatedProducts"
              :key="rp.productid"
              :product="rp"
            />
          </div>
        </section>
      </template>

      <EmptyState
        v-else
        icon="🔍"
        title="商品未找到"
        description="抱歉，该商品可能已下架或不存在"
        action-to="/"
        action-text="返回首页"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Breadcrumb from '@/components/common/Breadcrumb.vue'
import ProductCard from '@/components/common/ProductCard.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { useCartStore } from '@/stores/cart'
import { useAppStore } from '@/stores/app'
import { mockApi } from '@/utils/mockData'
import { CATEGORY_META, parseProductDesc } from '@/utils/helpers'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const appStore = useAppStore()

const product = ref(null)
const relatedProducts = ref([])
const loading = ref(true)
const selectedItemIdx = ref(0)
const qty = ref(1)
const fallbackImage = 'https://images.unsplash.com/photo-1548199973-03cce0bbc87b?w=500&auto=format&fit=crop'

const catMeta = computed(() => {
  if (!product.value) return {}
  return CATEGORY_META[product.value.category] || { label: product.value.category, emoji: '🐾' }
})

const mainImage = computed(() => product.value?.image || fallbackImage)

const selectedItem = computed(() => product.value?.items?.[selectedItemIdx.value] || null)

const priceRange = computed(() => {
  const items = product.value?.items || []
  if (!items.length) return '0.00'
  const min = Math.min(...items.map(i => Number(i.listprice)))
  const max = Math.max(...items.map(i => Number(i.listprice)))
  return min === max ? min.toFixed(2) : `${min.toFixed(2)} ~ ${max.toFixed(2)}`
})

const cleanDesc = computed(() => parseProductDesc(product.value?.descn || product.value?.desc || ''))

const breadcrumbs = computed(() => {
  if (!product.value) return []
  return [
    { label: catMeta.value.label, to: `/category/${product.value.category}` },
    { label: product.value.name }
  ]
})

const addToCart = () => {
  if (!selectedItem.value) return
  cartStore.addItem({
    itemid: selectedItem.value.itemid,
    productid: product.value.productid,
    productName: product.value.name,
    name: `${product.value.name} - ${selectedItem.value.attr1 || '标准'}`,
    attr1: selectedItem.value.attr1,
    listprice: Number(selectedItem.value.listprice),
    image: mainImage.value,
    quantity: qty.value
  })
  appStore.success(`已将 ${product.value.name}（${selectedItem.value.attr1}）加入购物车`)
}

const buyNow = () => {
  addToCart()
  router.push({ name: 'cart' })
}

const loadProduct = async () => {
  loading.value = true
  selectedItemIdx.value = 0
  qty.value = 1
  try {
    const productid = route.params.productid
    const res = await mockApi.getProductById(productid)
    product.value = res?.data || null

    // Load related products
    if (product.value) {
      const catRes = await mockApi.getProductsByCategory(product.value.category)
      relatedProducts.value = (catRes.data.content || [])
        .filter(p => p.productid !== productid)
        .slice(0, 4)
    }
  } finally {
    loading.value = false
  }
}

watch(() => route.params.productid, loadProduct)
onMounted(loadProduct)
</script>

<style scoped>
.product-detail-page {
  padding: 32px 0 64px;
}

.product-detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 56px;
  margin-bottom: 64px;
  align-items: start;
}

/* Image Section */
.image-section {
  position: sticky;
  top: calc(var(--header-height) + 24px);
}

.main-image-wrap {
  position: relative;
  border-radius: var(--radius-xl);
  overflow: hidden;
  aspect-ratio: 1;
  background: var(--color-bg);
  margin-bottom: 16px;
}

.main-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.main-image-wrap:hover .main-image { transform: scale(1.04); }

.image-badge {
  position: absolute;
  top: 16px;
  left: 16px;
  padding: 6px 14px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(4px);
  border-radius: var(--radius-full);
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-dark);
}

.thumbnails {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(80px, 1fr));
  gap: 10px;
}

.thumbnail {
  border-radius: var(--radius-md);
  overflow: hidden;
  cursor: pointer;
  border: 2px solid var(--color-border);
  transition: all var(--transition-fast);
  text-align: center;
}

.thumbnail.active { border-color: var(--color-primary); }

.thumbnail img {
  width: 100%;
  aspect-ratio: 1;
  object-fit: cover;
}

.thumb-label {
  display: block;
  font-size: 10px;
  padding: 4px;
  color: var(--color-text-muted);
  background: var(--color-bg);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* Info Section */
.product-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.product-title {
  font-size: var(--font-size-3xl);
  font-weight: 900;
  color: var(--color-dark);
  margin-bottom: 12px;
  line-height: 1.25;
}

.product-description {
  font-size: var(--font-size-base);
  color: var(--color-text-muted);
  line-height: 1.7;
  margin-bottom: 20px;
}

/* Price */
.price-section {
  display: flex;
  align-items: baseline;
  gap: 16px;
  margin-bottom: 8px;
}

.current-price {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.price-symbol {
  font-size: var(--font-size-xl);
  font-weight: 700;
  color: var(--color-primary);
}

.price-number {
  font-size: 2.5rem;
  font-weight: 900;
  color: var(--color-primary);
  line-height: 1;
}

.cost-hint {
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
}

/* Selector */
.selector-section {
  margin-bottom: 24px;
}

.selector-label {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
  font-size: var(--font-size-base);
}

.selected-attr {
  font-size: var(--font-size-sm);
  color: var(--color-primary);
  background: var(--color-primary-bg);
  padding: 2px 10px;
  border-radius: var(--radius-full);
}

.item-options {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(130px, 1fr));
  gap: 10px;
}

.item-option-btn {
  padding: 12px;
  border: 2px solid var(--color-border);
  border-radius: var(--radius-md);
  background: var(--color-bg-card);
  cursor: pointer;
  text-align: left;
  transition: all var(--transition-fast);
}

.item-option-btn:hover {
  border-color: var(--color-primary);
  background: var(--color-primary-bg);
}

.item-option-btn.active {
  border-color: var(--color-primary);
  background: var(--color-primary-bg);
  box-shadow: 0 0 0 3px rgba(255, 107, 53, 0.12);
}

.item-option-btn.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.option-attr {
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-dark);
}

.option-price {
  font-size: var(--font-size-xs);
  color: var(--color-primary);
  font-weight: 700;
  margin-top: 2px;
}

.option-id {
  font-size: 10px;
  color: var(--color-text-light);
  margin-top: 2px;
}

/* Quantity */
.quantity-section {
  margin-bottom: 28px;
}

/* Action Buttons */
.action-buttons {
  display: flex;
  gap: 12px;
  margin-bottom: 28px;
}

/* Product Meta */
.product-meta {
  background: var(--color-bg);
  border-radius: var(--radius-lg);
  padding: 20px;
}

.meta-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid var(--color-border);
  font-size: var(--font-size-sm);
}

.meta-row:last-child { border-bottom: none; }

.meta-key {
  color: var(--color-text-muted);
  font-weight: 500;
}

.meta-val {
  font-weight: 600;
  color: var(--color-dark);
}

/* Related */
.related-section {
  padding-top: 48px;
  border-top: 1px solid var(--color-border);
}

@media (max-width: 1024px) {
  .product-detail-grid {
    grid-template-columns: 1fr;
    gap: 32px;
  }

  .image-section { position: static; }
}

@media (max-width: 768px) {
  .action-buttons { flex-direction: column; }
}
</style>
