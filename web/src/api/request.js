import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, clearAuth } from '@/utils/auth'
import router from '@/router'

// Axios 实例：baseURL /api，由 Vite 代理转发到后端 8080
const service = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 请求拦截器：携带 JWT token（Authorization: Bearer <token>）
service.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器：后端统一返回 HTTP 200 + {code, message, data}
// code=200 成功；401 未登录/失效；403 无权限；其余业务错误
service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res && typeof res === 'object' && 'code' in res) {
      if (res.code === 200) {
        return res.data
      }
      if (res.code === 401) {
        clearAuth()
        ElMessage.error(res.message || '登录状态已失效，请重新登录')
        router.push('/login')
        return Promise.reject(new Error(res.message))
      }
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  (error) => {
    ElMessage.error(error.message || '网络异常，请稍后重试')
    return Promise.reject(error)
  }
)

export default service
