import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('lost-found-token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const body = response.data

    if (body && typeof body === 'object' && Object.prototype.hasOwnProperty.call(body, 'success')) {
      if (body.success === false) {
        return Promise.reject({
          response: {
            status: body.status || response.status,
            data: body
          },
          message: body.message,
          config: response.config
        })
      }
      return body.data
    }

    return body
  },
  (error) => {
    const status = error.response?.status
    const message =
      error.response?.data?.message ||
      error.message ||
      '请求失败，请稍后重试'

    if (status === 401) {
      localStorage.removeItem('lost-found-token')
      localStorage.removeItem('lost-found-user')
      if (window.location.pathname !== '/login') {
        ElMessage.error('登录状态已失效，请重新登录')
        window.location.href = '/login'
      }
    } else if (!error.config?.silentError) {
      ElMessage.error(message)
    }

    return Promise.reject(error)
  }
)

export default request
