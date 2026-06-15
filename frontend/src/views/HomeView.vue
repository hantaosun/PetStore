<template>
  <div class="home-page">
    <!-- Hero Section -->
    <section class="hero" :style="{ backgroundImage: `url(${heroImages[heroIndex]})` }">
      <div class="hero-overlay"></div>
      <div class="container hero-content">
        <div class="hero-text fade-in">
          <div class="hero-badge">🐾 专业宠物商店</div>
          <h1 class="hero-title">
            找到你的<br />
            <span class="hero-highlight">完美伴侣</span>
          </h1>
          <p class="hero-subtitle">
            汇聚全球优质宠物，提供专业的宠物服务与产品。
            鱼类、犬类、猫咪、鸟类、爬行动物，应有尽有。
          </p>
          <div class="hero-actions">
            <RouterLink :to="exploreLink" class="btn btn-primary btn-lg">
              立即探索 →
            </RouterLink>
            <RouterLink to="/search" class="btn btn-lg hero-ghost-btn">
              查看全部商品
            </RouterLink>
          </div>
          <div class="hero-stats">
            <div class="stat">
              <span class="stat-num">16+</span>
              <span class="stat-label">优质品种</span>
            </div>
            <div class="stat-divider"></div>
            <div class="stat">
              <span class="stat-num">5</span>
              <span class="stat-label">宠物分类</span>
            </div>
            <div class="stat-divider"></div>
            <div class="stat">
              <span class="stat-num">28+</span>
              <span class="stat-label">商品规格</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Hero Dots -->
      <div class="hero-dots">
        <button
          v-for="(_, i) in heroImages"
          :key="i"
          class="hero-dot"
          :class="{ active: heroIndex === i }"
          @click="heroIndex = i"
        ></button>
      </div>

      <!-- Scroll indicator -->
      <div class="scroll-indicator">
        <div class="scroll-line"></div>
      </div>
    </section>

    <!-- Category Quick Nav -->
    <section class="quick-nav">
      <div class="container">
        <div class="quick-nav-list">
          <RouterLink
            v-for="(meta, catid) in CATEGORY_META"
            :key="catid"
            :to="`/category/${catid}`"
            class="quick-nav-item"
          >
            <div class="quick-nav-emoji" :style="{ background: meta.bgColor }">{{ meta.emoji }}</div>
            <span class="quick-nav-label">{{ meta.label }}</span>
          </RouterLink>
        </div>
      </div>
    </section>

    <!-- Main Content -->
    <div class="container main-content">
      <!-- Featured Categories -->
      <section class="section">
        <div class="section-header">
          <div>
            <h2 class="section-title">探索宠物分类</h2>
            <p class="section-subtitle">选择您心仪的宠物类型，开始您的养宠之旅</p>
          </div>
        </div>
        <LoadingSpinner v-if="loadingCategories" text="加载中..." />
        <div v-else class="grid-auto">
          <CategoryCard
            v-for="cat in categories"
            :key="cat.catid"
            :category="cat"
          />
        </div>
      </section>

      <!-- Personalized Favorites -->
      <section v-if="showFavSection" class="section">
        <div class="section-header">
          <div>
            <h2 class="section-title">💖 为你推荐</h2>
            <p class="section-subtitle">根据您的喜好精选</p>
          </div>
        </div>
        <div class="grid-4">
          <ProductCard v-for="p in favProducts" :key="p.productid" :product="p" />
        </div>
      </section>

      <!-- Featured Products - Fish -->
      <section class="section">
        <div class="section-header">
          <div>
            <h2 class="section-title">🐠 热门鱼类</h2>
            <p class="section-subtitle">来自世界各地的淡水和咸水鱼类</p>
          </div>
          <RouterLink to="/category/FISH" class="view-all">查看全部 →</RouterLink>
        </div>
        <LoadingSpinner v-if="loadingProducts" text="加载中..." />
        <div v-else class="grid-4">
          <ProductCard
            v-for="product in fishProducts"
            :key="product.productid"
            :product="product"
          />
        </div>
      </section>

      <!-- Feature Banner -->
      <section class="feature-banner">
        <div class="feature-banner-content">
          <div class="feature-text">
            <h2>🐕 专业犬类品种</h2>
            <p>从忠诚的黄金猎犬到活泼的吉娃娃，我们提供各类优质犬种</p>
            <RouterLink to="/category/DOGS" class="btn btn-primary">探索狗狗系列</RouterLink>
          </div>
          <div class="feature-images">
            <img
              src="https://images.unsplash.com/photo-1552053831-71594a27632d?w=400&auto=format&fit=crop"
              alt="Golden Retriever"
              class="feature-img feature-img-main"
            />
            <img
              src="https://images.unsplash.com/photo-1583511655857-d19b40a7a54e?w=200&auto=format&fit=crop"
              alt="Bulldog"
              class="feature-img feature-img-sm"
            />
          </div>
        </div>
      </section>

      <!-- Featured Products - Dogs -->
      <section class="section">
        <div class="section-header">
          <div>
            <h2 class="section-title">🐕 热门犬类</h2>
            <p class="section-subtitle">忠诚可爱的家犬品种，找到最适合您的伙伴</p>
          </div>
          <RouterLink to="/category/DOGS" class="view-all">查看全部 →</RouterLink>
        </div>
        <LoadingSpinner v-if="loadingProducts" text="加载中..." />
        <div v-else class="grid-4">
          <ProductCard
            v-for="product in dogProducts"
            :key="product.productid"
            :product="product"
          />
        </div>
      </section>

      <!-- Two Column Promo -->
      <section class="promo-grid">
        <RouterLink to="/category/CATS" class="promo-card promo-cats">
          <div class="promo-bg" style="background-image: url('https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=800&auto=format&fit=crop')"></div>
          <div class="promo-overlay"></div>
          <div class="promo-content">
            <span class="promo-tag">🐱 猫咪专区</span>
            <h3>波斯猫 & 无尾猫</h3>
            <p>优雅高贵的猫咪品种</p>
            <span class="promo-btn">立即选购 →</span>
          </div>
        </RouterLink>
        <RouterLink to="/category/BIRDS" class="promo-card promo-birds">
          <div class="promo-bg" style="background-image: url('https://images.unsplash.com/photo-1452570053594-1b985d6ea890?w=800&auto=format&fit=crop')"></div>
          <div class="promo-overlay"></div>
          <div class="promo-content">
            <span class="promo-tag">🦜 鸟类专区</span>
            <h3>亚马逊鹦鹉 & 雀鸟</h3>
            <p>色彩斑斓的羽毛朋友</p>
            <span class="promo-btn">立即选购 →</span>
          </div>
        </RouterLink>
      </section>

      <!-- All Products -->
      <section class="section">
        <div class="section-header">
          <div>
            <h2 class="section-title">🌟 所有商品</h2>
            <p class="section-subtitle">探索我们完整的宠物商品系列</p>
          </div>
          <RouterLink to="/category/REPTILES" class="view-all">爬行动物 →</RouterLink>
        </div>
        <LoadingSpinner v-if="loadingProducts" text="加载中..." />
        <div v-else class="grid-4">
          <ProductCard
            v-for="product in otherProducts"
            :key="product.productid"
            :product="product"
          />
        </div>
      </section>

      <!-- Recently Viewed -->
      <section v-if="recentProducts.length > 0" class="section">
        <div class="section-header">
          <h2 class="section-title">👀 最近浏览</h2>
        </div>
        <div class="grid-4">
          <ProductCard
            v-for="product in recentProducts"
            :key="product.productid"
            :product="product"
          />
        </div>
      </section>

      <!-- Trust Badges -->
      <section class="trust-section">
        <div class="trust-grid">
          <div class="trust-item">
            <div class="trust-icon">🚚</div>
            <h4>安全运输</h4>
            <p>专业宠物运输包装，全程护航</p>
          </div>
          <div class="trust-item">
            <div class="trust-icon">✅</div>
            <h4>品质保证</h4>
            <p>所有宠物均经兽医检疫认证</p>
          </div>
          <div class="trust-item">
            <div class="trust-icon">🔄</div>
            <h4>售后保障</h4>
            <p>7天无理由退换，全年售后服务</p>
          </div>
          <div class="trust-item">
            <div class="trust-icon">💳</div>
            <h4>安全支付</h4>
            <p>支持微信、支付宝、银联等多种支付</p>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import CategoryCard from '@/components/common/CategoryCard.vue'
import ProductCard from '@/components/common/ProductCard.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import { useHistoryStore } from '@/stores/history'
import { useAuthStore } from '@/stores/auth'
import { categoryApi } from '@/api/category'
import { productApi } from '@/api/product'
import { CATEGORY_META } from '@/utils/helpers'

const categories = ref([])
const allProducts = ref([])
const loadingCategories = ref(true)
const loadingProducts = ref(true)
const historyStore = useHistoryStore()
const recentProducts = computed(() => historyStore.getRecent(4))

const heroImages = [
  'https://images.unsplash.com/photo-1587300003388-59208cc962cb?w=1600&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=1600&auto=format&fit=crop',
  'https://images.unsplash.com/photo-1552728089-57bdde30beb3?w=1600&auto=format&fit=crop',
]
const heroCategoryMap = ['DOGS', 'CATS', 'BIRDS']
const heroIndex = ref(0)
let heroTimer = null
const authStore = useAuthStore()
const favCat = computed(() => authStore.preferences.favcategory || 'DOGS')

const fishProducts = computed(() => allProducts.value.filter(p => p.category === 'FISH').slice(0, 4))
const dogProducts = computed(() => allProducts.value.filter(p => p.category === 'DOGS').slice(0, 4))
const otherProducts = computed(() =>
  allProducts.value.filter(p => ['CATS', 'BIRDS', 'REPTILES'].includes(p.category)).slice(0, 4)
)
const favProducts = computed(() =>
  allProducts.value.filter(p => p.category === favCat.value).slice(0, 4)
)
const showFavSection = computed(() =>
  authStore.isLoggedIn && authStore.preferences.mylistopt && favProducts.value.length > 0
)
const exploreLink = computed(() => `/category/${heroCategoryMap[heroIndex.value]}`)

onMounted(async () => {
  // Load categories
  try {
    const res = await categoryApi.getAll()
    categories.value = res.data.data || []
  } finally {
    loadingCategories.value = false
  }

  // Load products
  try {
    const res = await productApi.getList({ size: 50 })
    const page = res.data.data || { content: [] }
    allProducts.value = page.content || []
  } finally {
    loadingProducts.value = false
  }

  // Hero auto-rotate
  heroTimer = setInterval(() => {
    heroIndex.value = (heroIndex.value + 1) % heroImages.length
  }, 5000)
})

onUnmounted(() => {
  if (heroTimer) clearInterval(heroTimer)
})
</script>

<style scoped>
/* ===== Hero ===== */
.hero {
  position: relative;
  height: calc(100vh - var(--header-height));
  min-height: 560px;
  max-height: 800px;
  background-size: cover;
  background-position: center;
  transition: background-image 0.8s ease;
  display: flex;
  align-items: center;
}

.hero-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(26,26,46,0.75) 0%, rgba(26,26,46,0.3) 60%, transparent 100%);
}

.hero-content {
  position: relative;
  z-index: 1;
}

.hero-text {
  max-width: 580px;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 16px;
  background: rgba(255, 107, 53, 0.2);
  border: 1px solid rgba(255, 107, 53, 0.4);
  border-radius: var(--radius-full);
  color: #FFB088;
  font-size: var(--font-size-sm);
  font-weight: 600;
  margin-bottom: 20px;
  backdrop-filter: blur(4px);
}

.hero-title {
  font-size: clamp(2.5rem, 5vw, 4rem);
  font-weight: 900;
  color: #fff;
  line-height: 1.15;
  margin-bottom: 20px;
  letter-spacing: -1px;
}

.hero-highlight {
  background: linear-gradient(135deg, var(--color-primary), #FFB347);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.hero-subtitle {
  font-size: var(--font-size-lg);
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.6;
  margin-bottom: 32px;
  max-width: 460px;
}

.hero-actions {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 40px;
}

.hero-ghost-btn {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  border: 2px solid rgba(255, 255, 255, 0.4);
  backdrop-filter: blur(4px);
}

.hero-ghost-btn:hover {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.7);
}

.hero-stats {
  display: flex;
  align-items: center;
  gap: 24px;
}

.stat { text-align: center; }

.stat-num {
  display: block;
  font-size: var(--font-size-2xl);
  font-weight: 800;
  color: #fff;
  line-height: 1;
}

.stat-label {
  font-size: var(--font-size-xs);
  color: rgba(255, 255, 255, 0.6);
  font-weight: 500;
  margin-top: 4px;
  display: block;
}

.stat-divider {
  width: 1px;
  height: 36px;
  background: rgba(255, 255, 255, 0.2);
}

.hero-dots {
  position: absolute;
  bottom: 32px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
  z-index: 2;
}

.hero-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.4);
  border: none;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.hero-dot.active {
  background: #fff;
  width: 24px;
  border-radius: 4px;
}

.scroll-indicator {
  position: absolute;
  bottom: 32px;
  right: 40px;
  z-index: 2;
}

.scroll-line {
  width: 1px;
  height: 60px;
  background: linear-gradient(to bottom, rgba(255,255,255,0.7), transparent);
  animation: scrollDown 1.8s ease-in-out infinite;
}

@keyframes scrollDown {
  0%, 100% { transform: scaleY(1); opacity: 1; }
  50% { transform: scaleY(0.5); opacity: 0.4; }
}

/* ===== Quick Nav ===== */
.quick-nav {
  background: var(--color-bg-card);
  border-bottom: 1px solid var(--color-border);
  position: sticky;
  top: var(--header-height);
  z-index: 50;
}

.quick-nav-list {
  display: flex;
  justify-content: center;
  gap: 8px;
  padding: 12px 0;
  overflow-x: auto;
}

.quick-nav-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  border-radius: var(--radius-full);
  text-decoration: none;
  color: var(--color-text-muted);
  font-size: var(--font-size-sm);
  font-weight: 600;
  transition: all var(--transition-fast);
  white-space: nowrap;
}

.quick-nav-item:hover {
  background: var(--color-primary-bg);
  color: var(--color-primary);
}

.quick-nav-emoji {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

/* ===== Main Content ===== */
.main-content {
  padding-top: 56px;
}

.section {
  margin-bottom: 64px;
}

/* ===== Feature Banner ===== */
.feature-banner {
  background: linear-gradient(135deg, #FFF3EE 0%, #FFE8DC 100%);
  border-radius: var(--radius-xl);
  padding: 48px;
  margin-bottom: 64px;
  overflow: hidden;
}

.feature-banner-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 40px;
}

.feature-text {
  max-width: 400px;
}

.feature-text h2 {
  font-size: var(--font-size-3xl);
  font-weight: 800;
  color: var(--color-dark);
  margin-bottom: 12px;
}

.feature-text p {
  font-size: var(--font-size-base);
  color: var(--color-text-muted);
  margin-bottom: 24px;
  line-height: 1.6;
}

.feature-images {
  position: relative;
  flex-shrink: 0;
  width: 280px;
  height: 200px;
}

.feature-img {
  position: absolute;
  border-radius: var(--radius-lg);
  object-fit: cover;
  box-shadow: var(--shadow-lg);
}

.feature-img-main {
  width: 200px;
  height: 200px;
  top: 0;
  left: 0;
}

.feature-img-sm {
  width: 120px;
  height: 120px;
  bottom: -20px;
  right: 0;
  border: 4px solid #fff;
}

/* ===== Promo Grid ===== */
.promo-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
  margin-bottom: 64px;
}

.promo-card {
  position: relative;
  border-radius: var(--radius-xl);
  overflow: hidden;
  height: 280px;
  display: flex;
  align-items: flex-end;
  text-decoration: none;
  cursor: pointer;
}

.promo-bg {
  position: absolute;
  inset: 0;
  background-size: cover;
  background-position: center;
  transition: transform 0.5s ease;
}

.promo-card:hover .promo-bg { transform: scale(1.05); }

.promo-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(0,0,0,0.65) 0%, rgba(0,0,0,0.1) 100%);
}

.promo-content {
  position: relative;
  z-index: 1;
  padding: 28px;
  color: #fff;
}

.promo-tag {
  display: inline-block;
  padding: 4px 12px;
  background: var(--color-primary);
  border-radius: var(--radius-full);
  font-size: 11px;
  font-weight: 700;
  margin-bottom: 10px;
}

.promo-content h3 {
  font-size: var(--font-size-xl);
  font-weight: 800;
  margin-bottom: 6px;
  color: #fff;
}

.promo-content p {
  font-size: var(--font-size-sm);
  opacity: 0.85;
  margin-bottom: 16px;
}

.promo-btn {
  font-size: var(--font-size-sm);
  font-weight: 700;
  color: var(--color-accent);
  transition: letter-spacing var(--transition-fast);
}

.promo-card:hover .promo-btn { letter-spacing: 1px; }

/* ===== Trust Section ===== */
.trust-section {
  margin-bottom: 56px;
}

.trust-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.trust-item {
  text-align: center;
  padding: 32px 20px;
  background: var(--color-bg-card);
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border);
  transition: transform var(--transition), box-shadow var(--transition);
}

.trust-item:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
}

.trust-icon {
  font-size: 36px;
  margin-bottom: 16px;
}

.trust-item h4 {
  font-size: var(--font-size-base);
  font-weight: 700;
  color: var(--color-dark);
  margin-bottom: 8px;
}

.trust-item p {
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
  line-height: 1.5;
}

/* ===== Responsive ===== */
@media (max-width: 1024px) {
  .trust-grid { grid-template-columns: repeat(2, 1fr); }
  .feature-images { display: none; }
  .feature-banner { padding: 36px; }
}

@media (max-width: 768px) {
  .hero { height: 60vh; min-height: 440px; }
  .hero-stats { display: none; }
  .promo-grid { grid-template-columns: 1fr; }
  .feature-banner { padding: 24px; }
  .trust-grid { grid-template-columns: repeat(2, 1fr); }
  .quick-nav-label { display: none; }
}

@media (max-width: 480px) {
  .trust-grid { grid-template-columns: 1fr; }
  .hero-actions { flex-direction: column; }
}
</style>
