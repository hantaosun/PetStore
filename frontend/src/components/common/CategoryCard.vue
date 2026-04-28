<template>
  <RouterLink :to="`/category/${category.catid}`" class="category-card">
    <div class="cat-image-wrap" :style="{ '--cat-color': meta.color }">
      <img
        :src="category.image || meta.hero"
        :alt="category.name"
        class="cat-image"
        loading="lazy"
        @error="e => e.target.src = meta.hero"
      />
      <div class="cat-overlay"></div>
    </div>
    <div class="cat-body" :style="{ background: meta.bgColor }">
      <div class="cat-emoji">{{ meta.emoji }}</div>
      <div class="cat-info">
        <h3 class="cat-name">{{ meta.label }}</h3>
        <p class="cat-desc">{{ meta.desc }}</p>
      </div>
      <div class="cat-arrow" :style="{ color: meta.color }">
        <svg width="16" height="16" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path d="m9 18 6-6-6-6" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </div>
    </div>
  </RouterLink>
</template>

<script setup>
import { computed } from 'vue'
import { CATEGORY_META } from '@/utils/helpers'

const props = defineProps({
  category: { type: Object, required: true }
})

const meta = computed(() => CATEGORY_META[props.category.catid] || {
  label: props.category.name,
  emoji: '🐾',
  color: '#FF6B35',
  bgColor: '#FFF3EE',
  desc: '',
  hero: 'https://images.unsplash.com/photo-1548199973-03cce0bbc87b?w=500'
})
</script>

<style scoped>
.category-card {
  display: flex;
  flex-direction: column;
  border-radius: var(--radius-lg);
  overflow: hidden;
  text-decoration: none;
  transition: transform var(--transition), box-shadow var(--transition);
  box-shadow: var(--shadow-sm);
}

.category-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-lg);
}

.cat-image-wrap {
  position: relative;
  height: 160px;
  overflow: hidden;
}

.cat-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.category-card:hover .cat-image {
  transform: scale(1.1);
}

.cat-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to bottom, transparent 40%, rgba(0,0,0,0.2));
}

.cat-body {
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  transition: filter var(--transition-fast);
}

.cat-emoji {
  font-size: 26px;
  flex-shrink: 0;
}

.cat-info { flex: 1; min-width: 0; }

.cat-name {
  font-size: var(--font-size-base);
  font-weight: 700;
  color: var(--color-dark);
  margin-bottom: 2px;
}

.cat-desc {
  font-size: 11px;
  color: var(--color-text-muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.cat-arrow {
  flex-shrink: 0;
  opacity: 0;
  transform: translateX(-4px);
  transition: all var(--transition-fast);
}

.category-card:hover .cat-arrow {
  opacity: 1;
  transform: translateX(0);
}
</style>
