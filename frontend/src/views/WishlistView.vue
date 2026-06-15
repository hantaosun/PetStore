<template>
  <div class="wishlist-page">
    <div class="container">
      <h1 class="page-title">我的心愿单</h1>

      <LoadingSpinner v-if="loading" text="加载中..." />

      <EmptyState
        v-else-if="!products.length"
        icon="💝"
        title="心愿单是空的"
        description="还没有收藏任何商品，快去发现心仪的宠物吧！"
        action-to="/"
        action-text="去逛逛"
      />

      <div v-else class="products-grid">
        <ProductCard
          v-for="product in products"
          :key="product.productid"
          :product="product"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import ProductCard from '@/components/common/ProductCard.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { wishlistApi } from '@/api/wishlist'

const products = ref([])
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await wishlistApi.getWishlist({ size: 50 })
    const page = res.data.data || { content: [] }
    products.value = page.content || []
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.wishlist-page {
  padding: 40px 0 64px;
}

.page-title {
  font-size: var(--font-size-3xl);
  font-weight: 900;
  color: var(--color-dark);
  margin-bottom: 32px;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 24px;
}
</style>
