<template>
  <footer class="app-footer">
    <div class="container footer-grid">
      <!-- Brand -->
      <div class="footer-brand">
        <div class="footer-logo">
          <span class="footer-logo-icon">🐾</span>
          <span class="footer-logo-name">Donkey's PetStore</span>
        </div>
        <p class="footer-desc">
          您的专属宠物购物平台，提供高品质的宠物及相关产品，让您和您的宠物都能获得最好的呵护。
        </p>
        <div class="footer-socials">
          <a href="https://codeforces.com/" class="social-btn" title="微信">💬</a>
          <a href="https://www.bing.com/" class="social-btn" title="微博">🔗</a>
          <a href="https://www.douyin.com/" class="social-btn" title="抖音">🎵</a>
        </div>
      </div>

      <!-- Categories -->
      <div class="footer-section">
        <h4 class="footer-heading">宠物分类</h4>
        <ul class="footer-links">
          <li v-for="cat in categories" :key="cat.catid">
            <RouterLink :to="`/category/${cat.catid}`" class="footer-link">
              {{ cat.emoji }} {{ cat.label }}
            </RouterLink>
          </li>
        </ul>
      </div>

      <!-- Help -->
      <div class="footer-section">
        <h4 class="footer-heading">帮助中心</h4>
        <ul class="footer-links">
          <li><RouterLink to="/orders" class="footer-link">查询订单</RouterLink></li>
          <li><RouterLink to="/info/shipping" class="footer-link">配送说明</RouterLink></li>
          <li><RouterLink to="/info/returns" class="footer-link">退换货政策</RouterLink></li>
          <li><RouterLink to="/info/aftermarket" class="footer-link">售后服务</RouterLink></li>
          <li><RouterLink to="/info/faq" class="footer-link">常见问题</RouterLink></li>
        </ul>
      </div>

      <!-- Account -->
      <div class="footer-section">
        <h4 class="footer-heading">我的账户</h4>
        <ul class="footer-links">
          <li><RouterLink to="/login" class="footer-link">登录 / 注册</RouterLink></li>
          <li><RouterLink to="/account" class="footer-link">账户信息</RouterLink></li>
          <li><RouterLink to="/orders" class="footer-link">订单记录</RouterLink></li>
          <li><RouterLink to="/cart" class="footer-link">购物车</RouterLink></li>
        </ul>
        <div class="footer-payments">
          <span class="payment-badge">微信支付</span>
          <span class="payment-badge">支付宝</span>
          <span class="payment-badge">银联</span>
        </div>
      </div>
    </div>

    <div class="footer-bottom">
      <div class="container footer-bottom-inner">
        <p class="copyright">
          &copy; {{ year }} Donkey's PetStore - 专业宠物商店. 保留所有权利.
        </p>
        <div class="footer-bottom-links">
          <RouterLink to="/info/privacy" class="footer-bottom-link">隐私政策</RouterLink>
          <RouterLink to="/info/terms" class="footer-bottom-link">服务条款</RouterLink>
          <RouterLink to="/info/cookies" class="footer-bottom-link">Cookie 设置</RouterLink>
        </div>
      </div>
    </div>
  </footer>
</template>

<script setup>
import { computed } from 'vue'
import { CATEGORY_META } from '@/utils/helpers'

const year = new Date().getFullYear()
const categories = computed(() =>
  Object.entries(CATEGORY_META).map(([catid, meta]) => ({ catid, ...meta }))
)
</script>

<style scoped>
.app-footer {
  background: var(--color-dark);
  color: rgba(255, 255, 255, 0.8);
  margin-top: auto;
}

.footer-grid {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr;
  gap: 48px;
  padding: 56px 24px 40px;
}

/* Brand */
.footer-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.footer-logo-icon { font-size: 28px; }

.footer-logo-name {
  font-size: 22px;
  font-weight: 800;
  color: #fff;
  letter-spacing: -0.5px;
}

.footer-desc {
  font-size: var(--font-size-sm);
  line-height: 1.7;
  color: rgba(255, 255, 255, 0.55);
  margin-bottom: 20px;
}

.footer-socials {
  display: flex;
  gap: 10px;
}

.social-btn {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  transition: background var(--transition-fast);
  text-decoration: none;
}

.social-btn:hover { background: var(--color-primary); }

/* Footer sections */
.footer-heading {
  font-size: var(--font-size-sm);
  font-weight: 700;
  color: #fff;
  text-transform: uppercase;
  letter-spacing: 1px;
  margin-bottom: 18px;
}

.footer-links {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.footer-link {
  font-size: var(--font-size-sm);
  color: rgba(255, 255, 255, 0.55);
  text-decoration: none;
  transition: color var(--transition-fast);
}

.footer-link:hover { color: var(--color-primary); }

.footer-payments {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-top: 20px;
}

.payment-badge {
  padding: 4px 10px;
  border-radius: var(--radius-sm);
  background: rgba(255, 255, 255, 0.08);
  font-size: 11px;
  color: rgba(255, 255, 255, 0.6);
}

/* Bottom bar */
.footer-bottom {
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.footer-bottom-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
}

.copyright {
  font-size: var(--font-size-xs);
  color: rgba(255, 255, 255, 0.35);
}

.footer-bottom-links {
  display: flex;
  gap: 20px;
}

.footer-bottom-link {
  font-size: var(--font-size-xs);
  color: rgba(255, 255, 255, 0.35);
  text-decoration: none;
  transition: color var(--transition-fast);
}

.footer-bottom-link:hover { color: rgba(255, 255, 255, 0.7); }

@media (max-width: 1024px) {
  .footer-grid {
    grid-template-columns: 1fr 1fr;
    gap: 32px;
  }
  .footer-brand { grid-column: 1 / -1; }
}

@media (max-width: 600px) {
  .footer-grid { grid-template-columns: 1fr; }
  .footer-bottom-inner { flex-direction: column; gap: 12px; text-align: center; }
}
</style>
