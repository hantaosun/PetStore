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
                @error="e => e.target.src = FALLBACK_IMAGE"
              />
              <div class="image-badge">
                <span>{{ catMeta.emoji }} {{ catMeta.label }}</span>
              </div>
            </div>
            <!-- Thumbnail row -->
            <div v-if="allImages.length > 1" class="thumbnails">
              <div
                v-for="(img, idx) in allImages"
                :key="idx"
                class="thumbnail"
                :class="{ active: selectedImageIdx === idx }"
                @click="selectedImageIdx = idx"
              >
                <img
                  :src="getImageUrl(img) || FALLBACK_IMAGE"
                  alt=""
                  @error="e => e.target.src = FALLBACK_IMAGE"
                />
              </div>
            </div>
            <div v-else-if="product.items?.length > 1" class="thumbnails">
              <div
                v-for="(item, idx) in product.items"
                :key="item.itemid"
                class="thumbnail"
                :class="{ active: selectedItemIdx === idx }"
                @click="selectedItemIdx = idx"
              >
                <img :src="mainImage" :alt="item.attr1" @error="e => e.target.src = FALLBACK_IMAGE" />
                <span class="thumb-label">{{ item.attr1 }}</span>
              </div>
            </div>
          </div>

          <!-- Product Info -->
          <div class="info-section">
            <div class="product-tags">
              <span class="badge badge-primary">{{ catMeta.label }}</span>
              <span v-if="selectedItem" class="badge" :class="selectedItem.inventory > 10 ? 'badge-success' : selectedItem.inventory > 0 ? 'badge-warning' : 'badge-danger'">
                <span class="status-dot"></span>
                {{ selectedItem.inventory > 10 ? '有货 (' + selectedItem.inventory + ')' : selectedItem.inventory > 0 ? '仅剩 ' + selectedItem.inventory + ' 件' : '缺货' }}
              </span>
              <button
                v-if="selectedItem && selectedItem.inventory === 0 && authStore.isLoggedIn"
                class="btn btn-sm"
                :class="stockSubscribed ? 'btn-ghost' : 'btn-warning'"
                :disabled="stockSubscribed"
                @click="subscribeStock"
              >
                {{ stockSubscribed ? '已订阅通知' : '到货通知' }}
              </button>
            </div>

            <h1 class="product-title">{{ product.name }}</h1>
            <p class="product-description">{{ cleanDesc }}</p>

            <!-- Price -->
            <div class="price-section">
              <div class="current-price">
                <span v-if="selectedItem?.discountPrice" style="text-decoration:line-through;color:var(--color-text-light);font-size:var(--font-size-lg);margin-right:8px;">¥{{ Number(selectedItem.listprice).toFixed(2) }}</span>
                <span class="price-symbol">¥</span>
                <span class="price-number" :class="{ 'text-danger': selectedItem?.discountPrice }">{{ selectedItem?.discountPrice ? Number(selectedItem.discountPrice).toFixed(2) : (selectedItem ? Number(selectedItem.listprice).toFixed(2) : priceRange) }}</span>
              </div>
              <div v-if="selectedItem" class="cost-hint">
                单价 ¥{{ Number(selectedItem.unitcost).toFixed(2) }}/只
              </div>
            </div>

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
                  <div class="option-price" :class="{ 'text-danger': item.discountPrice }">
                    <span v-if="item.discountPrice" style="text-decoration:line-through;color:var(--color-text-light);font-size:10px;margin-right:4px;">¥{{ Number(item.listprice).toFixed(2) }}</span>
                    ¥{{ item.discountPrice ? Number(item.discountPrice).toFixed(2) : Number(item.listprice).toFixed(2) }}
                  </div>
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
              <button
                v-if="authStore.isLoggedIn"
                class="btn btn-ghost btn-lg wishlist-btn"
                :class="{ favorited: isFavorited }"
                @click="toggleWishlist"
              >
                {{ isFavorited ? '❤️' : '🤍' }}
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

      <!-- Reviews Section -->
      <section v-if="product" class="reviews-section">
        <div class="section-header">
          <h2 class="section-title">商品评价</h2>
          <div v-if="reviewTotal > 0" class="review-stats">
            <span class="review-avg">★ {{ reviewAvg.toFixed(1) }}</span>
            <span class="review-count">({{ reviewTotal }} 条评价)</span>
          </div>
        </div>

        <!-- Write Review -->
        <div v-if="showReviewForm" class="review-form card">
          <h4>发表评价</h4>
          <div class="rating-stars">
            <span class="rating-label">评分：</span>
            <button v-for="i in 5" :key="i" class="star-btn" :class="{ active: newRating >= i }" @click="newRating = i">★</button>
          </div>
          <textarea v-model="newContent" class="form-control" rows="3" placeholder="分享您的购买体验..."></textarea>
          <div class="review-form-footer">
            <span class="char-count">{{ newContent.length }}/500</span>
            <div>
              <button class="btn btn-ghost btn-sm" @click="showReviewForm = false" style="margin-right:8px;">取消</button>
              <button class="btn btn-primary btn-sm" :disabled="submittingReview || newRating === 0" @click="submitReview">{{ submittingReview ? '提交中...' : '提交评价' }}</button>
            </div>
          </div>
        </div>
        <button v-else-if="canReview" class="btn btn-outline-primary btn-sm" @click="showReviewForm = true">✏️ 写评价</button>

        <!-- Review List -->
        <LoadingSpinner v-if="loadingReviews" text="加载评价中..." />
        <div v-else-if="reviews.length > 0" class="review-list">
          <div v-for="r in reviews" :key="r.id" class="review-item">
            <div class="review-item-header">
              <div class="review-user-info">
                <span class="review-avatar">
                  <img v-if="r.avatarUrl" :src="r.avatarUrl" class="review-avatar-img" @error="e => e.target.style.display='none'" />
                  <span v-else>{{ r.username?.charAt(0)?.toUpperCase() }}</span>
                </span>
                <span class="review-username">{{ r.username }}</span>
              </div>
              <div class="review-meta">
                <span class="review-item-stars">
                  <span v-for="i in 5" :key="i" :class="{ 'text-warning': i <= r.rating, 'text-light': i > r.rating }">★</span>
                </span>
                <span class="review-item-date">{{ formatDate(r.createdAt) }}</span>
              </div>
            </div>
            <p class="review-item-content">{{ r.content }}</p>
          </div>
        </div>
        <p v-else class="review-empty">暂无评价，成为第一个评价的人吧！</p>
      </section>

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
import { useAuthStore } from '@/stores/auth'
import { useHistoryStore } from '@/stores/history'
import { productApi } from '@/api/product'
import { reviewApi } from '@/api/review'
import { wishlistApi } from '@/api/wishlist'
import request from '@/api'
import { CATEGORY_META, parseProductDesc, getImageForProduct, getImageUrl, FALLBACK_IMAGE, formatDate } from '@/utils/helpers'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const appStore = useAppStore()
const authStore = useAuthStore()
const historyStore = useHistoryStore()

const product = ref(null)
const relatedProducts = ref([])
const loading = ref(true)
const selectedItemIdx = ref(0)
const qty = ref(1)

// Reviews
const reviews = ref([])
const loadingReviews = ref(false)
const canReview = ref(false)
const showReviewForm = ref(false)
const submittingReview = ref(false)
const newRating = ref(0)
const newContent = ref('')
const reviewTotal = ref(0)
const reviewAvg = ref(0)
const isFavorited = ref(false)
const stockSubscribed = ref(false)
const selectedImageIdx = ref(0)

const allImages = computed(() => {
  if (!product.value) return []
  const imgs = product.value.images || []
  if (imgs.length > 0) return imgs
  const single = getImageForProduct(product.value)
  return single ? [single] : []
})

const catMeta = computed(() => {
  if (!product.value) return {}
  return CATEGORY_META[product.value.category] || { label: product.value.category, emoji: '🐾' }
})

const mainImage = computed(() => {
  if (allImages.value.length > 0) {
    const idx = Math.min(selectedImageIdx.value, allImages.value.length - 1)
    return getImageUrl(allImages.value[idx]) || getImageForProduct(product.value)
  }
  return getImageForProduct(product.value)
})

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
  if (!authStore.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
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
  reviews.value = []
  showReviewForm.value = false
  newRating.value = 0
  newContent.value = ''
  try {
    const productid = route.params.productid
    const res = await productApi.getById(productid)
    product.value = res.data?.data || null

    // Track in history
    if (product.value) {
      historyStore.addProduct(product.value)
    }

    // Load related products
    if (product.value) {
      const catRes = await productApi.getByCategory(product.value.category, { size: 50 })
      const page = catRes.data.data || { content: [] }
      relatedProducts.value = (page.content || [])
        .filter(p => p.productid !== productid)
        .slice(0, 4)

      // Load reviews
      loadReviews(productid)

      // Check if user can review
      if (authStore.isLoggedIn) {
        checkCanReview(productid)
        checkFavorited(productid)
        checkStockSubscription(productid)
      }
    }
  } finally {
    loading.value = false
  }
}

const loadReviews = async (productid) => {
  loadingReviews.value = true
  try {
    const res = await reviewApi.getProductReviews(productid, { page: 0, size: 20 })
    const pageData = res.data.data || { content: [] }
    reviews.value = pageData.content || []
    if (reviews.value.length > 0 && reviews.value[0].totalReviews != null) {
      reviewTotal.value = reviews.value[0].totalReviews
      reviewAvg.value = Number(reviews.value[0].avgRating) || 0
    }
  } catch {
    reviews.value = []
  } finally {
    loadingReviews.value = false
  }
}

const checkCanReview = async (productid) => {
  try {
    const res = await reviewApi.checkCanReview(productid)
    canReview.value = res.data?.data?.canReview || false
  } catch {
    canReview.value = false
  }
}

const checkStockSubscription = async (productid) => {
  // Check if any item is subscribed
  try {
    const items = product.value?.items || []
    for (const item of items) {
      if (item.inventory === 0) {
        const res = await request.get(`/notifications/stock/check/${item.itemid}`)
        if (res.data?.data?.subscribed) {
          stockSubscribed.value = true
          return
        }
      }
    }
  } catch { /* ignore */ }
}

const checkFavorited = async (productid) => {
  try {
    const res = await wishlistApi.check(productid)
    isFavorited.value = res.data?.data?.favorited || false
  } catch {
    isFavorited.value = false
  }
}

const subscribeStock = async () => {
  if (!selectedItem.value) return
  try {
    await request.post(`/notifications/stock/${selectedItem.value.itemid}`)
    stockSubscribed.value = true
    appStore.success('已订阅到货通知，到货后将提醒您')
  } catch (err) {
    appStore.error(err.response?.data?.message || '订阅失败')
  }
}

const toggleWishlist = async () => {
  try {
    if (isFavorited.value) {
      await wishlistApi.remove(product.value.productid)
      isFavorited.value = false
      appStore.success('已取消收藏')
    } else {
      await wishlistApi.add(product.value.productid)
      isFavorited.value = true
      appStore.success('已加入心愿单')
    }
  } catch (err) {
    appStore.error(err.response?.data?.message || '操作失败')
  }
}

const submitReview = async () => {
  if (newRating.value === 0) return
  submittingReview.value = true
  try {
    await reviewApi.createReview({
      productid: product.value.productid,
      rating: newRating.value,
      content: newContent.value
    })
    appStore.success('评价发表成功！')
    showReviewForm.value = false
    newRating.value = 0
    newContent.value = ''
    canReview.value = false
    loadReviews(product.value.productid)
  } catch (err) {
    appStore.error(err.response?.data?.message || '评价发表失败')
  } finally {
    submittingReview.value = false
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
.image-section {}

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
  align-items: center;
}

.wishlist-btn {
  font-size: 20px;
  padding: 0 12px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  transition: transform var(--transition-fast);
}

.wishlist-btn:hover {
  transform: scale(1.15);
}

.wishlist-btn.favorited {
  border-color: #FF6B6B;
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

}

@media (max-width: 768px) {
  .action-buttons { flex-direction: column; }
}

/* Reviews */
.reviews-section {
  padding-top: 48px;
  border-top: 1px solid var(--color-border);
}

.review-stats {
  display: flex;
  align-items: center;
  gap: 8px;
}

.review-avg {
  font-size: var(--font-size-lg);
  font-weight: 700;
  color: var(--color-warning);
}

.review-count {
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
}

/* Review Form */
.review-form {
  padding: 20px 24px;
  margin-bottom: 24px;
}

.review-form h4 {
  font-size: var(--font-size-base);
  font-weight: 700;
  margin-bottom: 12px;
  color: var(--color-dark);
}

.rating-stars {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 12px;
}

.rating-label {
  font-size: var(--font-size-sm);
  font-weight: 500;
  margin-right: 4px;
}

.star-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: var(--color-border-dark);
  padding: 0 2px;
  transition: all var(--transition-fast);
}

.star-btn.active {
  color: #F5A623;
}

.star-btn:hover {
  transform: scale(1.2);
  color: #F5A623;
}

.review-form-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
}

.char-count {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
}

/* Review List */
.review-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.review-item {
  padding: 16px 20px;
  background: var(--color-bg);
  border-radius: var(--radius-md);
}

.review-item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.review-user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.review-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: var(--color-primary);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--font-size-sm);
  font-weight: 700;
  overflow: hidden;
}

.review-avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.review-username {
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-dark);
}

.review-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.review-item-stars {
  font-size: 14px;
}

.text-warning { color: #F5A623; }
.text-light { color: var(--color-border-dark); }

.review-item-date {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
}

.review-item-content {
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
  line-height: 1.6;
  margin: 0;
}

.review-empty {
  text-align: center;
  padding: 32px;
  color: var(--color-text-muted);
  font-size: var(--font-size-sm);
}

.btn-outline-primary {
  border: 1px solid var(--color-primary);
  color: var(--color-primary);
  background: transparent;
}

.btn-outline-primary:hover {
  background: var(--color-primary-bg);
}
</style>
