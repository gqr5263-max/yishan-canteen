import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 请求拦截：自动携带 JWT
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('ys_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

//响应拦截：统一解包Result结构，并对401做兜底跳转
request.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && body.code === 200) {
      return body
    }
    ElMessage.error(body?.message || '请求失败，请稍后重试')
    return Promise.reject(new Error(body?.message || '请求失败'))
  },
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message

    if (status === 401) {
      localStorage.removeItem('ys_token')
      localStorage.removeItem('ys_user')
      if (!location.hash.includes('/login') && !location.pathname.includes('/login')) {
        location.replace('/login')
      }
      ElMessage.warning(message || '登录已过期，请重新登录')
    } else {
      ElMessage.error(message || '网络异常，请检查后端服务是否已启动')
    }
    return Promise.reject(error)
  }
)

export default request
