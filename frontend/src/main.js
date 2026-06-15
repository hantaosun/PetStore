/**
 * Donkey's PetStore 前端应用入口。
 * 全局注册：Pinia（状态管理）、Vue Router（路由）。
 * axios 拦截器（Token 注入 + 401 处理）在 api/index.js 中配置。
 */
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import './assets/styles/main.css'

const app = createApp(App)

app.use(createPinia())
app.use(router)

app.config.errorHandler = (err, instance, info) => {
  console.error('[Vue Error]', err)
  console.error('[Vue Error Info]', info)
  // Prevent the error from crashing the entire app
}

app.mount('#app')
