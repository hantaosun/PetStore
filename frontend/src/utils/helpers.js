/**
 * Unified image URL resolution.
 *
 * All image paths flow through this single function, so every component
 * sees the same image for the same product, regardless of the source format.
 *
 * Supported input formats:
 *   - "/images/fish1.jpg"       (backend ProductVO.image / CartItemVO.image)
 *   - "../images/fish1.jpg"      (SQL descn HTML <image src="...">)
 *   - "fish1.jpg"                (bare filename)
 *
 * In dev mode (VITE_USE_BACKEND_IMAGES !== 'true'), filenames are mapped
 * to Unsplash placeholders via PLACEHOLDER_IMAGES so the UI works without
 * backend image files. In production, returns "/images/<filename>" served by
 * the Spring Boot backend.
 */

const DEFAULT_IMAGE = 'https://images.unsplash.com/photo-1548199973-03cce0bbc87b?w=500&auto=format&fit=crop'

export const FALLBACK_IMAGE = DEFAULT_IMAGE

//没连接上后端时放的图片
const PLACEHOLDER_IMAGES = {
  // Fish
  'fish1.jpg':  'https://images.unsplash.com/photo-1544552866-d3ed42536cfd?w=500&auto=format&fit=crop',
  'fish2.gif':  'https://images.unsplash.com/photo-1578507065211-1c4e99a5fd24?w=500&auto=format&fit=crop',
  'fish3.gif':  'https://images.unsplash.com/photo-1619944641317-fe8e4e7fb93e?w=500&auto=format&fit=crop',
  'fish4.gif':  'https://images.unsplash.com/photo-1559827291-72ee739d0d9a?w=500&auto=format&fit=crop',
  // Birds
  'bird1.gif':  'https://images.unsplash.com/photo-1444464666168-49d633b86797?w=500&auto=format&fit=crop',
  'bird4.gif':  'https://images.unsplash.com/photo-1552728089-57bdde30beb3?w=500&auto=format&fit=crop',
  // Cats
  'cat1.gif':   'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=500&auto=format&fit=crop',
  'cat3.gif':   'https://images.unsplash.com/photo-1533743983669-94fa5c4338ec?w=500&auto=format&fit=crop',
  // Dogs
  'dog1.gif':   'https://images.unsplash.com/photo-1552053831-71594a27632d?w=500&auto=format&fit=crop',
  'dog2.gif':   'https://images.unsplash.com/photo-1583511655857-d19b40a7a54e?w=500&auto=format&fit=crop',
  'dog4.gif':   'https://images.unsplash.com/photo-1587300003388-59208cc962cb?w=500&auto=format&fit=crop',
  'dog5.gif':   'https://images.unsplash.com/photo-1518715303843-586e350a49e0?w=500&auto=format&fit=crop',
  'dog6.gif':   'https://images.unsplash.com/photo-1560807707-8cc77767d783?w=500&auto=format&fit=crop',
  // Reptiles
  'lizard2.gif':'https://images.unsplash.com/photo-1585487000160-6ebcfceb0d03?w=500&auto=format&fit=crop',
  'lizard3.gif':'https://images.unsplash.com/photo-1530026186672-2cd00ffc50fe?w=500&auto=format&fit=crop',
  // Category Icons
  'birds_icon.gif':    'https://images.unsplash.com/photo-1452570053594-1b985d6ea890?w=200&auto=format&fit=crop',
  'cats_icon.gif':     'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=200&auto=format&fit=crop',
  'dogs_icon.gif':     'https://images.unsplash.com/photo-1587300003388-59208cc962cb?w=200&auto=format&fit=crop',
  'fish_icon.gif':     'https://images.unsplash.com/photo-1544552866-d3ed42536cfd?w=200&auto=format&fit=crop',
  'reptiles_icon.gif': 'https://images.unsplash.com/photo-1585487000160-6ebcfceb0d03?w=200&auto=format&fit=crop',
  // Banners
  'banner_birds.gif':    'https://images.unsplash.com/photo-1452570053594-1b985d6ea890?w=1200&auto=format&fit=crop',
  'banner_cats.gif':     'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=1200&auto=format&fit=crop',
  'banner_dogs.gif':     'https://images.unsplash.com/photo-1552053831-71594a27632d?w=1200&auto=format&fit=crop',
  'banner_fish.gif':     'https://images.unsplash.com/photo-1544552866-d3ed42536cfd?w=1200&auto=format&fit=crop',
  'banner_reptiles.gif': 'https://images.unsplash.com/photo-1585487000160-6ebcfceb0d03?w=1200&auto=format&fit=crop',
}

/**
 * Resolve any image path to a concrete URL.
 * Extracts the filename and returns either the backend URL or a dev placeholder.
 */
export function getImageUrl(imgPath) {
  if (!imgPath) return null
  const filename = imgPath.replace(/.*\//, '')
  if (import.meta.env.VITE_USE_BACKEND_IMAGES === 'true') {
    return `/images/${filename}`
  }
  return PLACEHOLDER_IMAGES[filename] || null
}

/**
 * Unified product image resolver — the ONE function every component should call
 * to get a product's image URL. Tries product.image, then parses descn, then
 * falls back to the default image.
 */
export function getImageForProduct(product) {
  if (!product) return DEFAULT_IMAGE
  const url = getImageUrl(product.image) || parseProductImage(product.descn)
  return url || DEFAULT_IMAGE
}

/**
 * Parse image path from SQL descn HTML string.
 */
export function parseProductImage(descn) {
  if (!descn) return null
  const match = descn.match(/src="([^"]+)"/)
  return match ? getImageUrl(match[1]) : null
}

/**
 * Parse description text (remove HTML tags)
 */
export function parseProductDesc(descn) {
  if (!descn) return ''
  return descn.replace(/<[^>]+>/g, '').trim()
}

function getDefaultImage() {
  return 'https://images.unsplash.com/photo-1548199973-03cce0bbc87b?w=500&auto=format&fit=crop'
}

/**
 * Format currency
 */
export function formatPrice(price) {
  return `¥${Number(price).toFixed(2)}`
}

/**
 * Format date
 */
export function formatDate(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('zh-CN', {
    year: 'numeric', month: 'long', day: 'numeric'
  })
}

/**
 * Get order status label
 */
export function getOrderStatusLabel(status) {
  const map = {
    'P': '待处理',
    'C': '已完成',
    'S': '已发货',
    'A': '待支付',
  }
  return map[status] || status || '处理中'
}

/**
 * Category metadata for UI display
 */
export const CATEGORY_META = {
  FISH: {
    label: '鱼类',
    emoji: '🐠',
    color: '#006994',
    bgColor: '#E3F2FD',
    desc: '来自世界各地的淡水和咸水鱼类',
    hero: 'https://images.unsplash.com/photo-1544552866-d3ed42536cfd?w=1400&auto=format&fit=crop'
  },
  DOGS: {
    label: '狗狗',
    emoji: '🐕',
    color: '#795548',
    bgColor: '#FFF3E0',
    desc: '忠诚可爱的家犬品种',
    hero: 'https://images.unsplash.com/photo-1587300003388-59208cc962cb?w=1400&auto=format&fit=crop'
  },
  CATS: {
    label: '猫咪',
    emoji: '🐱',
    color: '#9C27B0',
    bgColor: '#F3E5F5',
    desc: '优雅迷人的家猫品种',
    hero: 'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=1400&auto=format&fit=crop'
  },
  BIRDS: {
    label: '鸟类',
    emoji: '🦜',
    color: '#43A047',
    bgColor: '#E8F5E9',
    desc: '色彩斑斓、歌声悦耳的鸟类',
    hero: 'https://images.unsplash.com/photo-1452570053594-1b985d6ea890?w=1400&auto=format&fit=crop'
  },
  REPTILES: {
    label: '爬行动物',
    emoji: '🦎',
    color: '#FF6F00',
    bgColor: '#FFF8E1',
    desc: '独特神秘的爬行类宠物',
    hero: 'https://images.unsplash.com/photo-1585487000160-6ebcfceb0d03?w=1400&auto=format&fit=crop'
  }
}

/**
 * Truncate text
 */
export function truncate(str, maxLength = 80) {
  if (!str || str.length <= maxLength) return str
  return str.slice(0, maxLength) + '...'
}
