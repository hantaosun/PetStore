<template>
  <div class="empty-state">
    <div class="empty-icon">{{ icon }}</div>
    <h3 class="empty-title">{{ title }}</h3>
    <p class="empty-desc">{{ description }}</p>
    <slot>
      <RouterLink v-if="actionTo" :to="actionTo" class="btn btn-primary">
        {{ actionText || '去看看' }}
      </RouterLink>
    </slot>
  </div>
</template>

<script setup>
defineProps({
  icon: { type: String, default: '🐾' },
  title: { type: String, default: '暂无内容' },
  description: { type: String, default: '这里还没有内容哦' },
  actionTo: { type: String, default: null },
  actionText: { type: String, default: '去看看' }
})
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 64px 24px;
  text-align: center;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 20px;
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.empty-title {
  font-size: var(--font-size-xl);
  font-weight: 700;
  color: var(--color-dark);
  margin-bottom: 10px;
}

.empty-desc {
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
  margin-bottom: 24px;
  max-width: 320px;
}
</style>
