import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import { getToken, removeToken } from '@/utils/auth'

/**
 * 全局 Axios 实例，统一携带 token 并处理业务错误。
 */
const service = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

service.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error),
)

service.interceptors.response.use(
  (response) => {
    const res = response.data
    const silent = response.config?.silentError
    if (res.code === 200) {
      return res.data
    }
    if (!silent) {
      ElMessage.error(res.message || '请求失败')
    }
    if (res.code === 401) {
      removeToken()
      router.replace('/login')
    }
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    const status = error.response?.status
    const silent = error.config?.silentError
    if (status === 401) {
      removeToken()
      router.replace('/login')
      if (!silent) {
        ElMessage.warning('登录已过期，请重新登录')
      }
    } else if (!silent) {
      if (status === 403) {
        ElMessage.error('无操作权限')
      } else if (status >= 500) {
        ElMessage.error('系统繁忙，请稍后重试')
      } else {
        ElMessage.error(error.response?.data?.message || error.message || '网络异常')
      }
    }
    return Promise.reject(error)
  },
)

export default service
