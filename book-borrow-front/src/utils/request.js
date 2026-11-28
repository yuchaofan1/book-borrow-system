import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  // 开发与生产统一走 /api：Vite 代理到 8080，Nginx 也代理到 8080
  baseURL: '/api',
  timeout: 5000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  response => {
    const body = response.data
    if (body.code === 200) {
      return body.data
    }
    ElMessage.error(body.message || '请求失败')
    return Promise.reject(new Error(body.message || '请求失败'))
  },
  error => {
    const status = error.response?.status
    const message = error.response?.data?.message

    if (status === 401) {
      localStorage.removeItem('user')
      localStorage.removeItem('token')
      ElMessage.error(message || '登录已过期，请重新登录')
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
      return Promise.reject(error)
    }
    if (status === 403) {
      ElMessage.error(message || '无权访问')
      return Promise.reject(error)
    }
    ElMessage.error(message || '网络异常，请稍后重试')
    return Promise.reject(error)
  }
)

export default request
