<template>
  <div class="not-found-page">
    <div class="container">
      <div class="not-found-content">
        <div class="not-found-emoji">🐾</div>
        <h1 class="not-found-code">404</h1>
        <h2 class="not-found-title">页面迷路了！</h2>
        <p class="not-found-desc">您访问的页面似乎跑去找宠物玩耍了，找不到踪影...</p>
        <div class="not-found-actions">
          <RouterLink to="/" class="btn btn-primary btn-lg">回到首页</RouterLink>
          <button class="btn btn-ghost btn-lg" @click="$router.back()">← 返回上页</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.not-found-page {
  min-height: calc(100vh - var(--header-height));
  display: flex;
  align-items: center;
  justify-content: center;
}

.not-found-content {
  text-align: center;
  padding: 48px 24px;
}

.not-found-emoji {
  font-size: 80px;
  margin-bottom: 16px;
  animation: shake 1s ease-in-out infinite;
}

@keyframes shake {
  0%, 100% { transform: rotate(0); }
  25% { transform: rotate(-10deg); }
  75% { transform: rotate(10deg); }
}

.not-found-code {
  font-size: 8rem;
  font-weight: 900;
  color: var(--color-primary);
  line-height: 1;
  margin-bottom: 8px;
  letter-spacing: -4px;
}

.not-found-title {
  font-size: var(--font-size-2xl);
  font-weight: 700;
  color: var(--color-dark);
  margin-bottom: 16px;
}

.not-found-desc {
  font-size: var(--font-size-base);
  color: var(--color-text-muted);
  margin-bottom: 36px;
  max-width: 400px;
  margin-left: auto;
  margin-right: auto;
  line-height: 1.7;
}

.not-found-actions {
  display: flex;
  gap: 16px;
  justify-content: center;
  flex-wrap: wrap;
}
</style>
