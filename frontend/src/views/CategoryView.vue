<template>
  <div class="category-page">
    <!-- Category Hero Banner -->
    <div v-if="authStore.preferences.banneropt" class="cat-hero" :style="{ backgroundImage: `url(${bannerImage})` }">
      <div class="cat-hero-overlay"></div>
      <div class="container cat-hero-content">
        <Breadcrumb :items="[{ label: catMeta.label }]" />
        <div class="cat-hero-info">
          <span class="cat-hero-emoji">{{ catMeta.emoji }}</span>
          <div>
            <h1 class="cat-hero-title">{{ catMeta.label }}</h1>
            <p class="cat-hero-desc">{{ catMeta.desc }}</p>
          </div>
        </div>
        <div class="cat-hero-badge">{{ totalElements }} 个商品</div>
      </div>
    </div>

    <div class="container cat-main">
      <!-- Toolbar -->
      <div class="toolbar">
        <div class="toolbar-left">
          <span class="result-count">
            共 <strong>{{ totalElements }}</strong> 件商品
          </span>
        </div>
        <div class="toolbar-right">
          <div class="sort-select-wrap">
            <select v-model="sortBy" class="form-control sort-select">
              <option value="default">默认排序</option>
              <option value="price-asc">价格从低到高</option>
              <option value="price-desc">价格从高到低</option>
              <option value="name">按名称</option>
            </select>
          </div>
          <div class="view-toggle">
            <button
              class="view-btn"
              :class="{ active: viewMode === 'grid' }"
              @click="viewMode = 'grid'"
              title="网格视图"
            >
              <svg width="16" height="16" fill="currentColor" viewBox="0 0 24 24">
                <rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/>
                <rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/>
              </svg>
            </button>
            <button
              class="view-btn"
              :class="{ active: viewMode === 'list' }"
              @click="viewMode = 'list'"
              title="列表视图"
            >
              <svg width="16" height="16" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path d="M8 6h13M8 12h13M8 18h13M3 6h.01M3 12h.01M3 18h.01" stroke-width="2" stroke-linecap="round"/>
              </svg>
            </button>
          </div>
        </div>
      </div>

      <!-- Loading State -->
      <LoadingSpinner v-if="loading" text="正在加载商品..." />

      <!-- Empty State -->
      <EmptyState
        v-else-if="!products.length"
        icon="🔍"
        title="暂无商品"
        description="该分类暂时没有可用商品"
        action-to="/"
        action-text="返回首页"
      />

      <!-- Grid View -->
      <div v-else-if="viewMode === 'grid'" class="products-grid">
        <ProductCard
          v-for="product in sortedProducts"
          :key="product.productid"
          :product="product"
          class="fade-in"
        />
      </div>

      <!-- List View -->
      <div v-else class="products-list">
        <div
          v-for="product in sortedProducts"
          :key="product.productid"
          class="product-list-item card"
          @click="goToProduct(product)"
        >
          <div class="list-item-image">
            <img
              :src="getImageForProduct(product)"
              :alt="product.name"
              loading="lazy"
              @error="e => e.target.src = FALLBACK_IMAGE"
            />
          </div>
          <div class="list-item-info">
            <h3 class="list-item-name">{{ product.name }}</h3>
            <p class="list-item-desc">{{ parseProductDesc(product.descn) }}</p>
            <div class="list-item-meta">
              <span class="badge badge-primary">{{ product.items?.length || 0 }} 个规格</span>
            </div>
          </div>
          <div class="list-item-price">
            <div class="price">¥{{ getMinPrice(product) }}</div>
            <button class="btn btn-primary btn-sm" @click.stop="goToProduct(product)">查看详情</button>
          </div>
        </div>
      </div>

      <Pagination
        :current="page"
        :total-pages="totalPages"
        :total-elements="totalElements"
        @change="onPageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Breadcrumb from '@/components/common/Breadcrumb.vue'
import ProductCard from '@/components/common/ProductCard.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import Pagination from '@/components/common/Pagination.vue'
import { useAuthStore } from '@/stores/auth'
import { categoryApi } from '@/api/category'
import { productApi } from '@/api/product'
import { CATEGORY_META, parseProductDesc, getImageForProduct, FALLBACK_IMAGE } from '@/utils/helpers'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const products = ref([])
const loading = ref(true)
const viewMode = ref('grid')
const sortBy = ref('default')
const page = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)

const catid = computed(() => route.params.catid)
const categoryData = ref(null)

const catMeta = computed(() => {
  const meta = CATEGORY_META[catid.value] || {
    label: catid.value,
    emoji: '🐾',
    color: '#FF6B35',
    bgColor: '#FFF3EE',
    desc: '',
    hero: 'https://images.unsplash.com/photo-1548199973-03cce0bbc87b?w=1400'
  }
  return {
    ...meta,
    desc: categoryData.value?.descn ? parseProductDesc(categoryData.value.descn) : meta.desc
  }
})

const bannerImage = computed(() => {
  const html = categoryData.value?.bannername
  if (!html) return catMeta.value.hero
  const match = html.match(/src=["']([^"']+)["']/)
  return match ? match[1] : catMeta.value.hero
})

const sortedProducts = computed(() => {
  const list = [...products.value]
  switch (sortBy.value) {
    case 'price-asc':
      return list.sort((a, b) => getMinPriceNum(a) - getMinPriceNum(b))
    case 'price-desc':
      return list.sort((a, b) => getMinPriceNum(b) - getMinPriceNum(a))
    case 'name':
      return list.sort((a, b) => a.name.localeCompare(b.name))
    default:
      return list
  }
})

const getMinPriceNum = (p) => {
  const items = p.items || []
  if (!items.length) return 0
  return Math.min(...items.map(i => Number(i.listprice)))
}

const getMinPrice = (p) => getMinPriceNum(p).toFixed(2)

const loadProducts = async (p = 0) => {
  loading.value = true
  page.value = p
  try {
    const [prodRes, catRes] = await Promise.all([
      productApi.getByCategory(catid.value, { page: p, size: 20 }),
      categoryApi.getById(catid.value)
    ])
    const body = prodRes.data.data || { content: [] }
    products.value = body.content || []
    totalPages.value = body.totalPages || 0
    totalElements.value = body.totalElements || 0

    if (catRes.data?.code === 200 && catRes.data?.data) {
      categoryData.value = catRes.data.data
    }
  } finally {
    loading.value = false
  }
}

const onPageChange = (p) => {
  loadProducts(p)
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const goToProduct = (product) => {
  router.push({ name: 'product-detail', params: { productid: product.productid } })
}

watch(catid, () => loadProducts(0))
onMounted(() => loadProducts(0))
</script>

<style scoped>
/* Hero */
.cat-hero {
  background-size: cover;
  background-position: center;
  position: relative;
  height: 320px;
  display: flex;
  align-items: flex-end;
}

.cat-hero-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(26,26,46,0.8) 0%, rgba(26,26,46,0.2) 60%, transparent 100%);
}

.cat-hero-content {
  position: relative;
  z-index: 1;
  padding-bottom: 36px;
  width: 100%;
}

.cat-hero-content :deep(.breadcrumb-link),
.cat-hero-content :deep(.breadcrumb-current),
.cat-hero-content :deep(.breadcrumb-sep svg) {
  color: rgba(255, 255, 255, 0.7) !important;
}

.cat-hero-info {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 16px;
}

.cat-hero-emoji {
  font-size: 52px;
  line-height: 1;
}

.cat-hero-title {
  font-size: var(--font-size-4xl);
  font-weight: 900;
  color: #fff;
  margin-bottom: 8px;
}

.cat-hero-desc {
  font-size: var(--font-size-base);
  color: rgba(255, 255, 255, 0.75);
}

.cat-hero-badge {
  display: inline-flex;
  align-items: center;
  padding: 6px 16px;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(4px);
  border-radius: var(--radius-full);
  color: #fff;
  font-size: var(--font-size-sm);
  font-weight: 600;
  border: 1px solid rgba(255,255,255,0.2);
}

/* Main */
.cat-main {
  padding-top: 32px;
  padding-bottom: 64px;
}

/* Toolbar */
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 28px;
  padding: 16px 20px;
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border);
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.result-count {
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
}

.sort-select {
  padding: 8px 12px;
  font-size: var(--font-size-sm);
  width: auto;
  min-width: 140px;
}

.view-toggle {
  display: flex;
  border: 1.5px solid var(--color-border);
  border-radius: var(--radius-md);
  overflow: hidden;
}

.view-btn {
  padding: 8px 10px;
  background: transparent;
  border: none;
  cursor: pointer;
  color: var(--color-text-muted);
  transition: all var(--transition-fast);
  display: flex;
  align-items: center;
}

.view-btn.active,
.view-btn:hover {
  background: var(--color-primary-bg);
  color: var(--color-primary);
}

/* Products */
.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 24px;
}

/* List View */
.products-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.product-list-item {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 20px;
  cursor: pointer;
  transition: all var(--transition);
}

.product-list-item:hover {
  box-shadow: var(--shadow-md);
  transform: translateX(4px);
}

.list-item-image {
  width: 100px;
  height: 100px;
  border-radius: var(--radius-md);
  overflow: hidden;
  flex-shrink: 0;
}

.list-item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.list-item-info {
  flex: 1;
}

.list-item-name {
  font-size: var(--font-size-lg);
  font-weight: 700;
  color: var(--color-dark);
  margin-bottom: 6px;
}

.list-item-desc {
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
  line-height: 1.5;
  margin-bottom: 10px;
}

.list-item-price {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 12px;
  flex-shrink: 0;
}

@media (max-width: 768px) {
  .cat-hero { height: 240px; }
  .cat-hero-emoji { font-size: 36px; }
  .cat-hero-title { font-size: var(--font-size-3xl); }
  .toolbar { flex-direction: column; gap: 12px; }
  .product-list-item { flex-wrap: wrap; }
}
</style>
