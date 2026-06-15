<template>
  <div class="cart-page">
    <div class="container">
      <div class="page-title-row">
        <h1 class="page-title">购物车</h1>
        <span class="item-badge">{{ cartStore.totalItems }} 件商品</span>
      </div>

      <EmptyState
        v-if="cartStore.isEmpty"
        icon="🛒"
        title="购物车是空的"
        description="还没有加入任何商品，快去挑选心仪的宠物吧！"
        action-to="/"
        action-text="去选购"
      />

      <div v-else class="cart-layout">
        <!-- Cart Items -->
        <div class="cart-items-section">
          <!-- All Select -->
          <div class="cart-toolbar">
            <label class="check-all">
              <input type="checkbox" v-model="allSelected" @change="toggleAll" />
              <span>全选 ({{ selected.length }}/{{ cartStore.items.length }})</span>
            </label>
            <button
              v-if="selected.length > 0"
              class="btn btn-sm"
              style="color: var(--color-danger); border-color: var(--color-danger);"
              @click="removeSelected"
            >
              删除所选 ({{ selected.length }})
            </button>
          </div>

          <TransitionGroup name="cart-item" tag="div" class="cart-items-list">
            <div
              v-for="item in cartStore.items"
              :key="item.itemid"
              class="cart-item card"
            >
              <div class="item-check">
                <input
                  type="checkbox"
                  :value="item.itemid"
                  v-model="selected"
                />
              </div>
              <div class="item-image" @click="goToProduct(item.productid)">
                <img
                  :src="getImageUrl(item.image) || FALLBACK_IMAGE"
                  :alt="item.name"
                  @error="e => e.target.src = FALLBACK_IMAGE"
                />
              </div>
              <div class="item-info">
                <div
                  class="item-name"
                  @click="goToProduct(item.productid)"
                >{{ item.name }}</div>
                <div class="item-meta">
                  <span class="item-id">{{ item.itemid }}</span>
                  <span v-if="item.attr1" class="item-attr">{{ item.attr1 }}</span>
                </div>
                <div class="item-price-mobile">¥{{ (Number(item.listprice) * item.quantity).toFixed(2) }}</div>
              </div>
              <div class="item-unit-price">¥{{ Number(item.listprice).toFixed(2) }}</div>
              <div class="item-qty">
                <div class="quantity-control">
                  <button
                    class="quantity-btn"
                    @click="cartStore.updateQuantity(item.itemid, item.quantity - 1)"
                  >−</button>
                  <input
                    type="number"
                    :value="item.quantity"
                    min="1"
                    max="99"
                    class="quantity-input"
                    @change="e => cartStore.updateQuantity(item.itemid, parseInt(e.target.value))"
                  />
                  <button
                    class="quantity-btn"
                    @click="cartStore.updateQuantity(item.itemid, item.quantity + 1)"
                  >+</button>
                </div>
              </div>
              <div class="item-subtotal">
                ¥{{ (Number(item.listprice) * item.quantity).toFixed(2) }}
              </div>
              <button
                class="item-remove"
                @click="cartStore.removeItem(item.itemid)"
                title="删除"
              >
                <svg width="18" height="18" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path d="M18 6 6 18M6 6l12 12" stroke-width="2" stroke-linecap="round"/>
                </svg>
              </button>
            </div>
          </TransitionGroup>

          <!-- Continue Shopping -->
          <div class="continue-shopping">
            <RouterLink to="/" class="view-all">← 继续购物</RouterLink>
            <button class="btn btn-ghost btn-sm" @click="cartStore.clearCart()">清空购物车</button>
          </div>
        </div>

        <!-- Order Summary -->
        <div class="summary-section">
          <div class="summary-card card">
            <h3 class="summary-title">订单摘要</h3>

            <div class="summary-rows">
              <div class="summary-row" v-for="item in selectedItems" :key="item.itemid">
                <span class="summary-item-name">{{ item.name }}</span>
                <span>× {{ item.quantity }}</span>
              </div>
              <div v-if="selected.length === 0" class="text-center text-muted" style="font-size:13px;padding:8px 0;">
                请选择要结算的商品
              </div>
            </div>

            <hr class="divider" />

            <div class="summary-total-row">
              <span>商品总价</span>
              <span class="summary-price">¥{{ selectedTotalPrice.toFixed(2) }}</span>
            </div>
            <div class="summary-total-row">
              <span>运费</span>
              <span v-if="selectedTotalPrice >= freeShippingThreshold" class="text-success font-semibold">免运费</span>
              <span v-else class="text-muted">¥10.00 <small>(满¥{{ freeShippingThreshold }}免运费)</small></span>
            </div>

            <hr class="divider" />

            <div class="summary-final">
              <span>合计</span>
              <span class="final-price">¥{{ selectedTotalPrice.toFixed(2) }}</span>
            </div>

            <button
              class="btn btn-primary btn-block btn-lg mt-4"
              :disabled="selected.length === 0"
              @click="goToCheckout"
            >
              去结算 →
            </button>

            <div class="summary-notes">
              <div class="note-item">✅ 品质保证</div>
              <div class="note-item">🚚 安全配送</div>
              <div class="note-item">🔄 支持退换</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import EmptyState from '@/components/common/EmptyState.vue'
import { useCartStore } from '@/stores/cart'
import { getImageUrl, FALLBACK_IMAGE } from '@/utils/helpers'
import request from '@/api'

const router = useRouter()
const cartStore = useCartStore()
const freeShippingThreshold = ref(99)

const loadConfig = async () => {
  try {
    const res = await request.get('/config/public')
    freeShippingThreshold.value = Number(res.data?.data?.freeShippingThreshold) || 99
  } catch { /* use default */ }
}
loadConfig()

// 已选中的商品ID（与 store 同步，自动过滤已删除的商品）
const selected = computed({
  get: () => cartStore.selectedItemIds.filter(id =>
    cartStore.items.some(i => i.itemid === id)
  ),
  set: (val) => cartStore.setSelectedItemIds(val)
})

const selectedItems = computed(() =>
  cartStore.items.filter(i => selected.value.includes(i.itemid))
)

const selectedTotalPrice = computed(() =>
  selectedItems.value.reduce((sum, i) => sum + Number(i.listprice) * i.quantity, 0)
)

const allSelected = computed(() =>
  selected.value.length === cartStore.items.length && cartStore.items.length > 0
)

const toggleAll = () => {
  if (allSelected.value) {
    cartStore.setSelectedItemIds([])
  } else {
    cartStore.selectAll()
  }
}

const removeSelected = () => {
  selected.value.forEach(id => cartStore.removeItem(id))
  cartStore.setSelectedItemIds([])
}

const goToProduct = (productid) => {
  router.push({ name: 'product-detail', params: { productid } })
}

const goToCheckout = () => {
  router.push('/checkout')
}
</script>

<style scoped>
.cart-page { padding: 40px 0 64px; }

.page-title-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 32px;
}

.page-title {
  font-size: var(--font-size-3xl);
  font-weight: 900;
  color: var(--color-dark);
}

.item-badge {
  padding: 4px 14px;
  background: var(--color-primary-bg);
  color: var(--color-primary);
  border-radius: var(--radius-full);
  font-size: var(--font-size-sm);
  font-weight: 600;
}

.cart-layout {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 32px;
  align-items: start;
}

/* Cart Toolbar */
.cart-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 20px;
  background: var(--color-bg);
  border-radius: var(--radius-md);
  margin-bottom: 16px;
}

.check-all {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: var(--font-size-sm);
  font-weight: 500;
  cursor: pointer;
  user-select: none;
}

.check-all input[type=checkbox] {
  width: 16px;
  height: 16px;
  accent-color: var(--color-primary);
  cursor: pointer;
}

/* Cart Items */
.cart-items-list { display: flex; flex-direction: column; gap: 12px; }

.cart-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  transition: all var(--transition);
}

.cart-item:hover { box-shadow: var(--shadow-md); }

.item-check input[type=checkbox] {
  width: 16px;
  height: 16px;
  accent-color: var(--color-primary);
  cursor: pointer;
}

.item-image {
  width: 80px;
  height: 80px;
  border-radius: var(--radius-md);
  overflow: hidden;
  flex-shrink: 0;
  cursor: pointer;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition);
}

.item-image:hover img { transform: scale(1.08); }

.item-info { flex: 1; min-width: 0; }

.item-name {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--color-dark);
  margin-bottom: 6px;
  cursor: pointer;
  transition: color var(--transition-fast);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.item-name:hover { color: var(--color-primary); }

.item-meta {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.item-id, .item-attr {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: var(--radius-full);
  background: var(--color-bg);
  color: var(--color-text-muted);
}

.item-price-mobile { display: none; }

.item-unit-price {
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
  width: 80px;
  text-align: center;
  flex-shrink: 0;
}

.item-qty { flex-shrink: 0; }

.item-subtotal {
  font-size: var(--font-size-lg);
  font-weight: 700;
  color: var(--color-primary);
  width: 100px;
  text-align: right;
  flex-shrink: 0;
}

.item-remove {
  color: var(--color-text-light);
  cursor: pointer;
  border: none;
  background: none;
  padding: 6px;
  border-radius: var(--radius-sm);
  transition: all var(--transition-fast);
  flex-shrink: 0;
}

.item-remove:hover {
  color: var(--color-danger);
  background: #FDECEA;
}

/* Continue Shopping */
.continue-shopping {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  margin-top: 8px;
}

/* Summary Card */
.summary-card {
  padding: 28px;
  position: sticky;
  top: calc(var(--header-height) + 24px);
}

.summary-title {
  font-size: var(--font-size-lg);
  font-weight: 700;
  color: var(--color-dark);
  margin-bottom: 20px;
}

.summary-rows {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 200px;
  overflow-y: auto;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
}

.summary-item-name {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-right: 8px;
}

.summary-total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: var(--font-size-sm);
  margin-bottom: 10px;
}

.summary-price { font-weight: 600; color: var(--color-dark); }

.summary-final {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 700;
  font-size: var(--font-size-base);
}

.final-price {
  font-size: var(--font-size-2xl);
  font-weight: 900;
  color: var(--color-primary);
}

.summary-notes {
  display: flex;
  justify-content: space-around;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid var(--color-border);
}

.note-item { font-size: 11px; color: var(--color-text-muted); }

/* Cart item transitions */
.cart-item-enter-active,
.cart-item-leave-active { transition: all 0.3s ease; }
.cart-item-enter-from { opacity: 0; transform: translateX(-20px); }
.cart-item-leave-to { opacity: 0; transform: translateX(20px); }

@media (max-width: 1024px) {
  .cart-layout { grid-template-columns: 1fr; }
  .summary-card { position: static; }
}

@media (max-width: 640px) {
  .item-unit-price { display: none; }
  .item-price-mobile { display: block; font-size: var(--font-size-sm); color: var(--color-primary); font-weight: 600; margin-top: 4px; }
  .item-subtotal { display: none; }
}
</style>
