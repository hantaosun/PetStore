<template>
  <div class="orders-page">
    <div class="container">
      <div class="page-header">
        <h1 class="page-title">我的订单</h1>
        <RouterLink to="/" class="view-all">← 继续购物</RouterLink>
      </div>

      <!-- Status Filter -->
      <div class="status-tabs">
        <button
          v-for="s in statusTabs"
          :key="s.value"
          class="status-tab"
          :class="{ active: activeStatus === s.value }"
          @click="activeStatus = s.value"
        >
          {{ s.label }}
        </button>
      </div>

      <LoadingSpinner v-if="loading" text="加载订单中..." />

      <EmptyState
        v-else-if="!filteredOrders.length"
        icon="📦"
        :title="activeStatus === 'all' ? '暂无订单' : '暂无该类订单'"
        :description="activeStatus === 'all' ? '您还没有任何订单记录，快去购物吧！' : '当前状态下没有订单'"
        action-to="/"
        action-text="去选购"
      />

      <div v-else class="orders-list">
        <div
          v-for="order in filteredOrders"
          :key="order.orderid"
          class="order-card card"
          @click="goToDetail(order.orderid)"
        >
          <div class="order-card-header">
            <div class="order-meta">
              <span class="order-id">订单 #{{ order.orderid }}</span>
              <span class="order-date">{{ formatDate(order.orderdate) }}</span>
            </div>
            <div class="order-status-badge" :class="getStatusClass(order.status)">
              {{ getStatusLabel(order.status) }}
            </div>
          </div>

          <div class="order-items-preview">
            <div
              v-for="item in (order.items || []).slice(0, 3)"
              :key="item.itemid"
              class="order-preview-item"
            >
              <img :src="getImageUrl(item.image) || FALLBACK_IMAGE" :alt="item.name" @error="e => e.target.src = FALLBACK_IMAGE" />
            </div>
            <div v-if="(order.items || []).length > 3" class="more-items">
              +{{ order.items.length - 3 }}
            </div>
          </div>

          <div class="order-card-footer">
            <div class="order-info-row">
              <span class="order-info-label">配送方式：</span>
              <span>{{ order.courier || '顺丰速运' }}</span>
            </div>
            <div class="order-total">
              <span class="total-label">总计</span>
              <span class="total-amount">¥{{ Number(order.totalprice || 0).toFixed(2) }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Mock Data Notice -->
      <div v-if="isMockMode" class="mock-notice">
        <span>💡 当前为演示模式，连接后端后将显示真实订单数据</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { orderApi } from '@/api/order'
import { formatDate, getOrderStatusLabel, getImageUrl, FALLBACK_IMAGE } from '@/utils/helpers'

const router = useRouter()
const orders = ref([])
const loading = ref(true)
const activeStatus = ref('all')
const isMockMode = ref(false)

const statusTabs = [
  { value: 'all', label: '全部订单' },
  { value: 'P', label: '待处理' },
  { value: 'S', label: '已发货' },
  { value: 'C', label: '已完成' }
]

const getStatusLabel = (status) => getOrderStatusLabel(status)

const filteredOrders = computed(() => {
  const active = orders.value.filter(o => o.status !== 'X')
  if (activeStatus.value === 'all') return active
  return active.filter(o => o.status === activeStatus.value)
})

const getStatusClass = (status) => {
  const map = { P: 'status-pending', S: 'status-shipping', C: 'status-done', A: 'status-pending' }
  return map[status] || 'status-pending'
}

const goToDetail = (orderid) => {
  router.push({ name: 'order-detail', params: { orderid } })
}

onMounted(async () => {
  try {
    const res = await orderApi.getOrders()
    const page = res.data.data || { content: [] }
    orders.value = page.content || []
  } catch {
    // Mock empty state in dev
    isMockMode.value = true
    orders.value = []
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.orders-page { padding: 40px 0 64px; }

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 28px;
}

.page-title { font-size: var(--font-size-3xl); font-weight: 900; color: var(--color-dark); }

.status-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 28px;
  border-bottom: 1px solid var(--color-border);
  padding-bottom: 0;
}

.status-tab {
  padding: 12px 20px;
  border: none;
  background: none;
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-text-muted);
  cursor: pointer;
  border-bottom: 2px solid transparent;
  margin-bottom: -1px;
  transition: all var(--transition-fast);
}

.status-tab:hover { color: var(--color-primary); }
.status-tab.active { color: var(--color-primary); border-bottom-color: var(--color-primary); }

.orders-list { display: flex; flex-direction: column; gap: 16px; }

.order-card {
  padding: 20px 24px;
  cursor: pointer;
  transition: all var(--transition);
}

.order-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateX(4px);
}

.order-card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.order-meta { display: flex; align-items: center; gap: 16px; }

.order-id { font-size: var(--font-size-base); font-weight: 700; color: var(--color-dark); }
.order-date { font-size: var(--font-size-sm); color: var(--color-text-muted); }

.order-status-badge {
  padding: 4px 12px;
  border-radius: var(--radius-full);
  font-size: var(--font-size-xs);
  font-weight: 700;
}

.status-pending { background: #FFF9EC; color: #D35400; }
.status-shipping { background: #EBF5FB; color: #1A5276; }
.status-done { background: #E8F8F5; color: #1E8449; }

.order-items-preview {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.order-preview-item {
  width: 56px;
  height: 56px;
  border-radius: var(--radius-md);
  overflow: hidden;
}

.order-preview-item img { width: 100%; height: 100%; object-fit: cover; }

.more-items {
  width: 56px;
  height: 56px;
  border-radius: var(--radius-md);
  background: var(--color-bg);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--font-size-sm);
  font-weight: 700;
  color: var(--color-text-muted);
}

.order-card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 16px;
  border-top: 1px solid var(--color-border);
}

.order-info-row { font-size: var(--font-size-sm); color: var(--color-text-muted); }
.order-info-label { font-weight: 500; }

.order-total { display: flex; align-items: center; gap: 10px; }
.total-label { font-size: var(--font-size-sm); color: var(--color-text-muted); }
.total-amount { font-size: var(--font-size-xl); font-weight: 800; color: var(--color-primary); }

.mock-notice {
  margin-top: 24px;
  padding: 12px 20px;
  background: #FFF9EC;
  border-radius: var(--radius-md);
  font-size: var(--font-size-sm);
  color: #D35400;
  text-align: center;
}
</style>
