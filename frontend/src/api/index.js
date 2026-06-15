import axios from 'axios'

/**
 * 全局 axios 实例。
 * - 请求拦截器：自动从 localStorage 注入 JWT Token
 * - 响应拦截器：统一处理 401（清除登录态并跳转登录页）
 */
const request = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' }
})

// 请求拦截器：自动附带 Token
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('petstore_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器：统一处理错误
request.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response) {
      const { status } = error.response
      if (status === 401) {
        // Token 过期或无效 → 清除本地状态并跳转登录页
        localStorage.removeItem('petstore_token')
        localStorage.removeItem('petstore_user')
        // 避免在登录页自身再跳转造成死循环
        if (!window.location.pathname.includes('/login')) {
          window.location.href = '/login'
        }
      }
    }
    return Promise.reject(error)
  }
)

export default request
