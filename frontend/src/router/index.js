import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/',
    component: () => import('@/views/HomeView.vue'),
    name: 'home',
    meta: { title: '首页' }
  },
  {
    path: '/category/:catid',
    component: () => import('@/views/CategoryView.vue'),
    name: 'category',
    meta: { title: '分类商品' }
  },
  {
    path: '/product/:productid',
    component: () => import('@/views/ProductDetailView.vue'),
    name: 'product-detail',
    meta: { title: '商品详情' }
  },
  {
    path: '/item/:itemid',
    component: () => import('@/views/ItemDetailView.vue'),
    name: 'item-detail',
    meta: { title: '规格详情' }
  },
  {
    path: '/search',
    component: () => import('@/views/SearchView.vue'),
    name: 'search',
    meta: { title: '搜索结果' }
  },
  {
    path: '/cart',
    component: () => import('@/views/CartView.vue'),
    name: 'cart',
    meta: { title: '购物车' }
  },
  {
    path: '/checkout',
    component: () => import('@/views/CheckoutView.vue'),
    name: 'checkout',
    meta: { title: '结算', requiresAuth: true }
  },
  {
    path: '/order/success/:orderid',
    component: () => import('@/views/OrderSuccessView.vue'),
    name: 'order-success',
    meta: { title: '下单成功', requiresAuth: true }
  },
  {
    path: '/orders',
    component: () => import('@/views/OrderListView.vue'),
    name: 'orders',
    meta: { title: '我的订单', requiresAuth: true }
  },
  {
    path: '/orders/:orderid',
    component: () => import('@/views/OrderDetailView.vue'),
    name: 'order-detail',
    meta: { title: '订单详情', requiresAuth: true }
  },
  {
    path: '/wishlist',
    component: () => import('@/views/WishlistView.vue'),
    name: 'wishlist',
    meta: { title: '我的心愿单', requiresAuth: true }
  },
  {
    path: '/account',
    component: () => import('@/views/AccountView.vue'),
    name: 'account',
    meta: { title: '账户设置', requiresAuth: true }
  },
  {
    path: '/login',
    component: () => import('@/views/LoginView.vue'),
    name: 'login',
    meta: { title: '登录', guestOnly: true }
  },
  {
    path: '/register',
    component: () => import('@/views/RegisterView.vue'),
    name: 'register',
    meta: { title: '注册', guestOnly: true }
  },
  {
    path: '/info/:slug',
    component: () => import('@/views/InfoPage.vue'),
    name: 'info',
    meta: { title: '信息' }
  },
  {
    path: '/:pathMatch(.*)*',
    component: () => import('@/views/NotFoundView.vue'),
    name: 'not-found',
    meta: { title: '页面未找到' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    if (to.hash) return { el: to.hash, behavior: 'smooth' }
    return { top: 0, behavior: 'smooth' }
  }
})

// 全局前置导航守卫
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()

  // 动态设置页面标题
  document.title = to.meta.title
    ? `${to.meta.title} - Donkey's PetStore`
    : "Donkey's PetStore - 专业宠物商店"

  // requiresAuth：需要登录的页面（如结算、订单），未登录 → 跳转 /login（携带 redirect 参数用于登录后返回）
  if (to.meta.requiresAuth && !authStore.isLoggedIn) {
    next({ name: 'login', query: { redirect: to.fullPath } })
  // guestOnly：仅游客可访问的页面（登录页、注册页），已登录 → 重定向首页
  } else if (to.meta.guestOnly && authStore.isLoggedIn) {
    next({ name: 'home' })
  } else {
    next()
  }
})

export default router
