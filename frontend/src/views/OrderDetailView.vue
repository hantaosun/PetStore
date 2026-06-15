<template>
  <div class="order-detail-page">
    <div class="container">
      <Breadcrumb :items="[{ label: '我的订单', to: '/orders' }, { label: `订单 #${orderid}` }]" />

      <LoadingSpinner v-if="loading" text="加载订单详情..." />

      <template v-else-if="order">
        <div class="order-detail-header">
          <div>
            <h1 class="page-title">订单详情</h1>
            <p class="order-id-text">#{{ order.orderid }}</p>
          </div>
          <div class="order-status-badge" :class="getStatusClass(order.status)">
            {{ getStatusLabel(order.status) }}
          </div>
        </div>

        <div class="detail-grid">
          <!-- Left Column -->
          <div class="detail-main">
            <!-- Order Items -->
            <div class="detail-card card">
              <h3 class="detail-card-title">📦 商品清单</h3>
              <div class="order-items">
                <div
                  v-for="(item, idx) in orderItems"
                  :key="idx"
                  class="order-item-row"
                  :class="{ clickable: !!item.productid }"
                  @click="item.productid && router.push({ name: 'product-detail', params: { productid: item.productid } })"
                >
                  <img :src="getImageUrl(item.image) || FALLBACK_IMAGE" :alt="item.itemid" class="order-item-img" />
                  <div class="order-item-info">
                    <div class="order-item-name">{{ item.name || item.itemid }}</div>
                    <div class="order-item-attr">单价 ¥{{ Number(item.unitprice).toFixed(2) }}</div>
                  </div>
                  <div class="order-item-qty">× {{ item.quantity }}</div>
                  <div class="order-item-subtotal">
                    ¥{{ (Number(item.unitprice) * item.quantity).toFixed(2) }}
                  </div>
                </div>
              </div>
              <div class="order-total-row">
                <span>订单总计</span>
                <span class="order-total-price">¥{{ Number(order.totalprice).toFixed(2) }}</span>
              </div>
            </div>

            <!-- Shipping Info -->
            <div class="detail-card card">
              <h3 class="detail-card-title">🚚 收货信息</h3>
              <div class="info-grid">
                <div class="info-item">
                  <span class="info-key">收货人</span>
                  <span class="info-val">{{ order.shiptofirstname }} {{ order.shiptolastname }}</span>
                </div>
                <div class="info-item">
                  <span class="info-key">配送方式</span>
                  <span class="info-val">{{ order.courier }}</span>
                </div>
                <div class="info-item full-width">
                  <span class="info-key">收货地址</span>
                  <span class="info-val">
                    {{ order.shipaddr1 }}{{ order.shipaddr2 ? '，' + order.shipaddr2 : '' }}，
                    {{ order.shipcity }}，{{ order.shipstate }}，{{ order.shipzip }}，{{ order.shipcountry }}
                  </span>
                </div>
              </div>
            </div>

            <!-- Billing Info -->
            <div class="detail-card card">
              <h3 class="detail-card-title">💳 账单信息</h3>
              <div class="info-grid">
                <div class="info-item">
                  <span class="info-key">账单人</span>
                  <span class="info-val">{{ order.billtofirstname }} {{ order.billtolastname }}</span>
                </div>
                <div class="info-item">
                  <span class="info-key">支付方式</span>
                  <span class="info-val">{{ order.cardtype }} - 尾号 {{ String(order.creditcard || '').slice(-4) }}</span>
                </div>
                <div class="info-item">
                  <span class="info-key">有效期</span>
                  <span class="info-val">{{ order.exprdate }}</span>
                </div>
              </div>
            </div>
          </div>

          <!-- Right Column -->
          <div class="detail-sidebar">
            <!-- Order Summary -->
            <div class="detail-card card">
              <h3 class="detail-card-title">订单信息</h3>
              <div class="order-meta-list">
                <div class="meta-item">
                  <span class="meta-key">订单编号</span>
                  <span class="meta-val order-id-badge">#{{ order.orderid }}</span>
                </div>
                <div class="meta-item">
                  <span class="meta-key">下单日期</span>
                  <span class="meta-val">{{ formatDate(order.orderdate) }}</span>
                </div>
                <div class="meta-item">
                  <span class="meta-key">地区</span>
                  <span class="meta-val">{{ order.locale }}</span>
                </div>
                <div class="meta-item">
                  <span class="meta-key">订单金额</span>
                  <span class="meta-val text-primary font-bold">¥{{ Number(order.totalprice).toFixed(2) }}</span>
                </div>
              </div>
            </div>

            <!-- Action Buttons -->
            <div class="detail-actions">
              <button
                v-if="order.status === 'P'"
                class="btn btn-danger btn-block"
                :disabled="cancelling"
                @click="handleCancel"
              >{{ cancelling ? '取消中...' : '取消订单' }}</button>
              <button
                v-if="order.status === 'C' && !hasReturnRequest"
                class="btn btn-warning btn-block"
                @click="requestReturn"
              >📋 申请退货</button>
              <span v-if="hasReturnRequest" class="text-sm text-muted text-center py-2 d-block">退货申请状态：{{ returnStatus }}</span>
              <RouterLink to="/orders" class="btn btn-ghost btn-block">← 返回订单列表</RouterLink>
              <button class="btn btn-outline-primary btn-block" @click="reBuy">🛒 再次购买</button>
              <RouterLink to="/" class="btn btn-primary btn-block">继续购物</RouterLink>
            </div>
          </div>
        </div>
      </template>

      <EmptyState
        v-else
        icon="📦"
        title="订单未找到"
        description="该订单不存在或已被删除"
        action-to="/orders"
        action-text="返回订单列表"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import Breadcrumb from '@/components/common/Breadcrumb.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { useRouter } from 'vue-router'
import { orderApi } from '@/api/order'
import { useAppStore } from '@/stores/app'
import { useCartStore } from '@/stores/cart'
import { formatDate, getOrderStatusLabel, getImageUrl, FALLBACK_IMAGE } from '@/utils/helpers'
import request from '@/api'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const cartStore = useCartStore()
const order = ref(null)
const loading = ref(true)
const cancelling = ref(false)
const hasReturnRequest = ref(false)
const returnStatus = ref('')

const checkReturnRequest = async (orderId) => {
  try {
    const res = await request.get(`/returns/check/${orderId}`)
    const data = res.data?.data
    hasReturnRequest.value = data?.hasReturn || false
    if (data?.status) {
      const map = { P: '待审核', A: '已通过', R: '已拒绝', C: '已完成' }
      returnStatus.value = map[data.status] || data.status
    }
  } catch { /* ignore */ }
}

const requestReturn = async () => {
  const reason = prompt('请输入退货原因：')
  if (!reason) return
  try {
    await request.post('/returns', { orderId: parseInt(orderid.value), reason })
    appStore.success('退货申请已提交')
    hasReturnRequest.value = true
    returnStatus.value = '待审核'
  } catch (err) {
    appStore.error(err.response?.data?.message || '申请失败')
  }
}

const orderid = computed(() => route.params.orderid)

const orderItems = computed(() => order.value?.items || order.value?.lineItems || [])

const getStatusLabel = (status) => getOrderStatusLabel(status)

const getStatusClass = (status) => {
  const map = { P: 'status-pending', S: 'status-shipping', C: 'status-done' }
  return map[status] || 'status-pending'
}

const reBuy = () => {
  if (!order.value?.items) return
  for (const item of order.value.items) {
    cartStore.addItem({
      itemid: item.itemid,
      productid: item.productid,
      productName: item.name || item.productid,
      name: item.name || item.itemid,
      listprice: Number(item.listprice || item.unitprice || 0),
      image: item.image,
      quantity: item.quantity || 1
    })
  }
  appStore.success('已加入购物车')
  router.push('/cart')
}

const handleCancel = async () => {
  if (!confirm('确认取消该订单？取消后库存将恢复。')) return
  cancelling.value = true
  try {
    await orderApi.cancelOrder(orderid.value)
    appStore.success('订单已取消')
    order.value.status = 'X'
  } catch (err) {
    appStore.error(err.response?.data?.message || '取消失败')
  } finally {
    cancelling.value = false
  }
}

onMounted(async () => {
  try {
    const res = await orderApi.getOrderById(orderid.value)
    if (res.data && res.data.code === 200 && res.data.data) {
        order.value = res.data.data
    } else {
        order.value = null
    }
    if (order.value) checkReturnRequest(order.value.orderid)
  } catch {
    order.value = null
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.order-detail-page { padding: 32px 0 64px; }

.order-detail-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 32px;
}

.page-title { font-size: var(--font-size-3xl); font-weight: 900; color: var(--color-dark); }
.order-id-text { font-size: var(--font-size-base); color: var(--color-text-muted); margin-top: 4px; }

.order-status-badge {
  padding: 6px 16px;
  border-radius: var(--radius-full);
  font-size: var(--font-size-sm);
  font-weight: 700;
}

.status-pending { background: #FFF9EC; color: #D35400; }
.status-shipping { background: #EBF5FB; color: #1A5276; }
.status-done { background: #E8F8F5; color: #1E8449; }

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 24px;
  align-items: start;
}

.detail-card {
  padding: 24px;
  margin-bottom: 16px;
}

.detail-card-title {
  font-size: var(--font-size-base);
  font-weight: 700;
  color: var(--color-dark);
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--color-border);
}

/* Order Items */
.order-items { display: flex; flex-direction: column; gap: 12px; margin-bottom: 16px; }

.order-item-row {
  display: flex;
  align-items: center;
  gap: 16px;
}

.order-item-row.clickable {
  cursor: pointer;
  border-radius: var(--radius-md);
  transition: background var(--transition-fast);
}

.order-item-row.clickable:hover {
  background: var(--color-bg);
}

.order-item-img {
  width: 52px;
  height: 52px;
  border-radius: var(--radius-md);
  object-fit: cover;
  flex-shrink: 0;
}

.order-item-info { flex: 1; }
.order-item-name { font-size: var(--font-size-sm); font-weight: 600; color: var(--color-dark); }
.order-item-attr { font-size: var(--font-size-xs); color: var(--color-text-muted); }

.order-item-qty { font-size: var(--font-size-sm); color: var(--color-text-muted); width: 40px; text-align: center; }

.order-item-subtotal { font-size: var(--font-size-sm); font-weight: 700; color: var(--color-dark); width: 80px; text-align: right; }

.order-total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid var(--color-border);
  font-weight: 700;
}

.order-total-price { font-size: var(--font-size-2xl); color: var(--color-primary); font-weight: 900; }

/* Info Grid */
.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.info-item { display: flex; flex-direction: column; gap: 4px; }
.full-width { grid-column: 1 / -1; }
.info-key { font-size: var(--font-size-xs); color: var(--color-text-muted); text-transform: uppercase; letter-spacing: 0.5px; }
.info-val { font-size: var(--font-size-sm); font-weight: 600; color: var(--color-dark); }

/* Sidebar */
.detail-sidebar { position: sticky; top: calc(var(--header-height) + 24px); }

.order-meta-list { display: flex; flex-direction: column; gap: 1px; background: var(--color-border); border-radius: var(--radius-md); overflow: hidden; margin-bottom: 16px; }

.meta-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: var(--color-bg);
  font-size: var(--font-size-sm);
}

.meta-key { color: var(--color-text-muted); }
.meta-val { font-weight: 600; color: var(--color-dark); }
.order-id-badge { color: var(--color-primary); }

.detail-actions { display: flex; flex-direction: column; gap: 10px; }

@media (max-width: 1024px) {
  .detail-grid { grid-template-columns: 1fr; }
  .detail-sidebar { position: static; }
}
</style>
