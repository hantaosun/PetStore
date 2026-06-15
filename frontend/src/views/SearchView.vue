<template>
  <div class="search-page">
    <div class="container">
      <!-- Search Header -->
      <div class="search-header">
        <h1 class="search-title">
          <span v-if="keyword">搜索 "<em>{{ keyword }}</em>"</span>
          <span v-else>全部商品</span>
        </h1>

        <!-- Search Bar -->
        <form class="search-form" @submit.prevent="doSearch">
          <input
            v-model="searchInput"
            type="text"
            placeholder="搜索宠物名称、品种..."
            class="form-control search-big-input"
          />
          <button type="submit" class="btn btn-primary">搜索</button>
        </form>

        <!-- Category Filter Tabs -->
        <div class="filter-tabs">
          <button
            class="tag"
            :class="{ active: activeCategory === '' }"
            @click="activeCategory = ''"
          >全部</button>
          <button
            v-for="(meta, catid) in CATEGORY_META"
            :key="catid"
            class="tag"
            :class="{ active: activeCategory === catid }"
            @click="activeCategory = catid"
          >{{ meta.emoji }} {{ meta.label }}</button>
        </div>
      </div>

      <!-- Result count -->
      <div class="result-bar" v-if="!loading">
        <span class="result-count">
          找到 <strong>{{ totalElements }}</strong> 件商品
        </span>
        <div class="sort-select-wrap">
          <select v-model="sortBy" class="form-control" style="width: auto; padding: 8px 12px; font-size: 14px">
            <option value="default">默认排序</option>
            <option value="price-asc">价格从低到高</option>
            <option value="price-desc">价格从高到低</option>
          </select>
        </div>
      </div>

      <LoadingSpinner v-if="loading" text="搜索中..." />

      <EmptyState
        v-else-if="!allProducts.length"
        icon="🔍"
        title="没有找到相关商品"
        :description="`未找到与 '${keyword}' 相关的商品，请尝试其他关键词`"
        action-to="/"
        action-text="返回首页"
      />

      <div v-else class="products-grid">
        <ProductCard
          v-for="product in sortedProducts"
          :key="product.productid"
          :product="product"
        />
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
import ProductCard from '@/components/common/ProductCard.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import Pagination from '@/components/common/Pagination.vue'
import { productApi } from '@/api/product'
import { CATEGORY_META } from '@/utils/helpers'

const route = useRoute()
const router = useRouter()

const allProducts = ref([])
const loading = ref(false)
const searchInput = ref('')
const activeCategory = ref('')
const sortBy = ref('default')
const page = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)

const keyword = computed(() => route.query.keyword || '')

const sortedProducts = computed(() => {
  const list = [...allProducts.value]
  switch (sortBy.value) {
    case 'price-asc':
      return list.sort((a, b) => getMinPrice(a) - getMinPrice(b))
    case 'price-desc':
      return list.sort((a, b) => getMinPrice(b) - getMinPrice(a))
    default:
      return list
  }
})

const getMinPrice = (p) => {
  const items = p.items || []
  return items.length ? Math.min(...items.map(i => Number(i.listprice))) : 0
}

const doSearch = async () => {
  if (searchInput.value.trim()) {
    router.push({ name: 'search', query: { keyword: searchInput.value.trim() } })
  }
}

const loadResults = async (p = 0) => {
  loading.value = true
  page.value = p
  try {
    const params = { page: p, size: 20 }
    if (keyword.value) {
      searchInput.value = keyword.value
      params.keyword = keyword.value
    }
    if (activeCategory.value) {
      params.category = activeCategory.value
    }
    const res = await productApi.getList(params)
    const body = res.data.data || { content: [] }
    allProducts.value = body.content || []
    totalPages.value = body.totalPages || 0
    totalElements.value = body.totalElements || 0
  } finally {
    loading.value = false
  }
}

const onPageChange = (p) => {
  loadResults(p)
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

watch(() => route.query.keyword, () => { activeCategory.value = ''; loadResults(0) })
watch(activeCategory, () => loadResults(0))
onMounted(() => loadResults(0))
</script>

<style scoped>
.search-page { padding: 40px 0 64px; }

.search-header { margin-bottom: 32px; }

.search-title {
  font-size: var(--font-size-2xl);
  font-weight: 700;
  color: var(--color-dark);
  margin-bottom: 20px;
}

.search-title em {
  color: var(--color-primary);
  font-style: normal;
}

.search-form {
  display: flex;
  gap: 12px;
  max-width: 600px;
  margin-bottom: 20px;
}

.search-big-input { font-size: var(--font-size-base); }

.filter-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.result-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
  padding: 12px 0;
  border-bottom: 1px solid var(--color-border);
}

.result-count { font-size: var(--font-size-sm); color: var(--color-text-muted); }

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 24px;
}
</style>
