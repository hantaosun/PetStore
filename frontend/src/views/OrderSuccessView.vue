<template>
  <div class="order-success-page">
    <div class="container">
      <div class="success-card card">
        <div class="success-animation">
          <div class="check-circle">
            <svg width="48" height="48" fill="none" viewBox="0 0 24 24" stroke="white">
              <path d="m5 12 5 5L20 7" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </div>
        </div>

        <h1 class="success-title">🎉 订单提交成功！</h1>
        <p class="success-subtitle">感谢您的购买，我们将尽快为您处理订单</p>

        <div class="order-info-card">
          <div class="order-info-item">
            <span class="info-label">订单编号</span>
            <span class="info-value order-id">#{{ orderid }}</span>
          </div>
          <div class="order-info-item">
            <span class="info-label">下单时间</span>
            <span class="info-value">{{ currentTime }}</span>
          </div>
          <div class="order-info-item">
            <span class="info-label">订单状态</span>
            <span class="info-value"><span class="status-dot"></span> 待处理</span>
          </div>
        </div>

        <div class="success-steps">
          <div class="success-step">
            <div class="success-step-icon">📋</div>
            <div class="success-step-text">
              <strong>订单确认</strong>
              <span>已提交</span>
            </div>
          </div>
          <div class="success-step-arrow">→</div>
          <div class="success-step pending">
            <div class="success-step-icon">🔍</div>
            <div class="success-step-text">
              <strong>审核处理</strong>
              <span>进行中</span>
            </div>
          </div>
          <div class="success-step-arrow">→</div>
          <div class="success-step pending">
            <div class="success-step-icon">📦</div>
            <div class="success-step-text">
              <strong>打包发货</strong>
              <span>等待中</span>
            </div>
          </div>
          <div class="success-step-arrow">→</div>
          <div class="success-step pending">
            <div class="success-step-icon">🚚</div>
            <div class="success-step-text">
              <strong>物流配送</strong>
              <span>等待中</span>
            </div>
          </div>
        </div>

        <div class="success-actions">
          <RouterLink :to="`/orders/${orderid}`" class="btn btn-primary btn-lg">查看订单详情</RouterLink>
          <RouterLink to="/" class="btn btn-ghost btn-lg">继续购物</RouterLink>
          <RouterLink to="/orders" class="btn btn-ghost btn-lg">我的订单</RouterLink>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const orderid = computed(() => route.params.orderid)
const currentTime = new Date().toLocaleString('zh-CN')
</script>

<style scoped>
.order-success-page {
  padding: 64px 0;
  min-height: calc(100vh - var(--header-height));
  display: flex;
  align-items: center;
}

.success-card {
  max-width: 720px;
  margin: 0 auto;
  padding: 56px 48px;
  text-align: center;
}

.success-animation {
  margin-bottom: 28px;
}

.check-circle {
  width: 88px;
  height: 88px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--color-success), #00D2A0);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto;
  box-shadow: 0 0 0 16px rgba(0, 184, 148, 0.12);
  animation: popIn 0.5s ease;
}

@keyframes popIn {
  0% { transform: scale(0); opacity: 0; }
  70% { transform: scale(1.1); }
  100% { transform: scale(1); opacity: 1; }
}

.success-title {
  font-size: var(--font-size-3xl);
  font-weight: 900;
  color: var(--color-dark);
  margin-bottom: 12px;
}

.success-subtitle {
  font-size: var(--font-size-base);
  color: var(--color-text-muted);
  margin-bottom: 32px;
}

.order-info-card {
  background: var(--color-bg);
  border-radius: var(--radius-lg);
  padding: 24px;
  margin-bottom: 32px;
  display: flex;
  justify-content: space-around;
  gap: 16px;
}

.order-info-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
  text-align: center;
}

.info-label {
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-value {
  font-size: var(--font-size-base);
  font-weight: 700;
  color: var(--color-dark);
  display: flex;
  align-items: center;
  gap: 6px;
  justify-content: center;
}

.order-id { color: var(--color-primary); font-size: var(--font-size-lg); }

/* Success Steps */
.success-steps {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 40px;
  flex-wrap: wrap;
}

.success-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  background: #E8F8F5;
  border-radius: var(--radius-lg);
  padding: 16px 20px;
  min-width: 90px;
}

.success-step.pending {
  background: var(--color-bg);
  opacity: 0.6;
}

.success-step-icon { font-size: 24px; }

.success-step-text { text-align: center; }

.success-step-text strong {
  display: block;
  font-size: var(--font-size-xs);
  font-weight: 700;
  color: var(--color-dark);
}

.success-step-text span {
  font-size: 10px;
  color: var(--color-text-muted);
}

.success-step-arrow {
  color: var(--color-text-light);
  font-size: var(--font-size-lg);
}

/* Actions */
.success-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  flex-wrap: wrap;
}

@media (max-width: 640px) {
  .success-card { padding: 32px 20px; }
  .order-info-card { flex-direction: column; }
  .success-steps { gap: 8px; }
}
</style>
