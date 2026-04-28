<template>
  <nav class="breadcrumb" aria-label="breadcrumb">
    <ol class="breadcrumb-list">
      <li class="breadcrumb-item">
        <RouterLink to="/" class="breadcrumb-link">
          <svg width="14" height="14" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z" stroke-width="2"/>
            <polyline points="9 22 9 12 15 12 15 22" stroke-width="2"/>
          </svg>
          首页
        </RouterLink>
      </li>
      <li
        v-for="(item, idx) in items"
        :key="idx"
        class="breadcrumb-item"
      >
        <span class="breadcrumb-sep">
          <svg width="12" height="12" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path d="m9 18 6-6-6-6" stroke-width="2" stroke-linecap="round"/>
          </svg>
        </span>
        <RouterLink
          v-if="item.to && idx < items.length - 1"
          :to="item.to"
          class="breadcrumb-link"
        >{{ item.label }}</RouterLink>
        <span v-else class="breadcrumb-current">{{ item.label }}</span>
      </li>
    </ol>
  </nav>
</template>

<script setup>
defineProps({
  items: {
    type: Array,
    default: () => []
    // [{ label: 'Category', to: '/category/FISH' }, { label: 'Product Name' }]
  }
})
</script>

<style scoped>
.breadcrumb {
  margin-bottom: 24px;
}

.breadcrumb-list {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
}

.breadcrumb-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.breadcrumb-link {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
  text-decoration: none;
  transition: color var(--transition-fast);
  padding: 4px 6px;
  border-radius: var(--radius-sm);
}

.breadcrumb-link:hover {
  color: var(--color-primary);
  background: var(--color-primary-bg);
}

.breadcrumb-sep {
  color: var(--color-text-light);
  display: flex;
  align-items: center;
}

.breadcrumb-current {
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-dark);
  padding: 4px 6px;
}
</style>
