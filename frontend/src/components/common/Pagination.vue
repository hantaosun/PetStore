<template>
  <div v-if="totalPages > 0" class="pagination">
    <span class="page-info">共 {{ totalElements }} 件</span>
    <div class="page-controls">
      <button class="page-btn" :disabled="current <= 0" @click="$emit('change', 0)">&laquo;</button>
      <button class="page-btn" :disabled="current <= 0" @click="$emit('change', current - 1)">&lsaquo;</button>
      <button
        v-for="p in visiblePages"
        :key="p"
        class="page-btn"
        :class="{ active: p === current }"
        @click="$emit('change', p)"
      >{{ p + 1 }}</button>
      <button class="page-btn" :disabled="current >= totalPages - 1" @click="$emit('change', current + 1)">&rsaquo;</button>
      <button class="page-btn" :disabled="current >= totalPages - 1" @click="$emit('change', totalPages - 1)">&raquo;</button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  current: { type: Number, default: 0 },
  totalPages: { type: Number, default: 0 },
  totalElements: { type: Number, default: 0 }
})

defineEmits(['change'])

const visiblePages = computed(() => {
  const total = props.totalPages
  const cur = props.current
  const pages = []
  let start = Math.max(0, cur - 2)
  let end = Math.min(total - 1, cur + 2)
  if (end - start < 4) {
    if (start === 0) end = Math.min(total - 1, start + 4)
    else start = Math.max(0, end - 4)
  }
  for (let i = start; i <= end; i++) pages.push(i)
  return pages
})
</script>

<style scoped>
.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  margin-top: 32px;
  padding: 16px 0;
}

.page-info {
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
  white-space: nowrap;
}

.page-controls {
  display: flex;
  align-items: center;
  gap: 4px;
}

.page-btn {
  min-width: 36px;
  height: 36px;
  padding: 0 8px;
  border: 1.5px solid var(--color-border);
  border-radius: var(--radius-md);
  background: var(--color-bg-card);
  color: var(--color-text-muted);
  font-size: var(--font-size-sm);
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition-fast);
  display: flex;
  align-items: center;
  justify-content: center;
}

.page-btn:hover:not(:disabled):not(.active) {
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.page-btn.active {
  background: var(--color-primary);
  border-color: var(--color-primary);
  color: #fff;
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}
</style>
